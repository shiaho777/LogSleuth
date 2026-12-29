import com.android.build.api.instrumentation.AsmClassVisitorFactory
import com.android.build.api.instrumentation.ClassContext
import com.android.build.api.instrumentation.ClassData
import com.android.build.api.instrumentation.FramesComputationMode
import com.android.build.api.instrumentation.InstrumentationParameters
import com.android.build.api.instrumentation.InstrumentationScope
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.InsnList
import org.objectweb.asm.tree.InsnNode
import org.objectweb.asm.tree.JumpInsnNode
import org.objectweb.asm.tree.LabelNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.VarInsnNode

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

abstract class MochiViewportGuard : AsmClassVisitorFactory<InstrumentationParameters.None> {
    override fun isInstrumentable(classData: ClassData) =
        classData.className == "ui.feice.mochi.effect.overscroll.cresto.OffsetOverscrollEffect\$node\$1"

    override fun createClassVisitor(classContext: ClassContext, nextClassVisitor: ClassVisitor): ClassVisitor =
        object : ClassNode(Opcodes.ASM9) {
            override fun visitEnd() {
                val scope = "androidx/compose/ui/layout/MeasureScope"
                val measure = methods.single { it.name.startsWith("measure-") && it.desc.startsWith("(L$scope;") }
                val code = measure.instructions
                val calls = code.filterIsInstance<MethodInsnNode>()
                val read = calls.single { it.name.startsWith("getViewport-") }
                val write = calls.single { it.name.startsWith("setViewport-") }
                val receiver = read.previous.previous
                val skip = code.filterIsInstance<JumpInsnNode>().singleOrNull {
                    it.opcode == Opcodes.IFNE && it.label == write.next
                }
                check(
                    receiver is VarInsnNode && receiver.opcode == Opcodes.ALOAD && receiver.`var` == 0 &&
                        read.previous.opcode == Opcodes.GETFIELD && skip != null &&
                        code.indexOf(read) < code.indexOf(skip) && code.indexOf(skip) < code.indexOf(write)
                ) {
                    "Mochi viewport measurement changed. Review the lookahead guard before upgrading."
                }
                code.insertBefore(receiver, InsnList().apply {
                    add(VarInsnNode(Opcodes.ALOAD, 1))
                    add(MethodInsnNode(Opcodes.INVOKEINTERFACE, scope, "isLookingAhead", "()Z", true))
                    add(JumpInsnNode(Opcodes.IFNE, skip.label))
                })
                accept(nextClassVisitor)
            }
        }
}

abstract class MochiSurfaceRebind : AsmClassVisitorFactory<InstrumentationParameters.None> {
    override fun isInstrumentable(classData: ClassData) =
        classData.className == "ui.feice.mochi.utils.gl.GlLayerCapture"

    override fun createClassVisitor(classContext: ClassContext, nextClassVisitor: ClassVisitor): ClassVisitor =
        object : ClassNode(Opcodes.ASM9) {
            override fun visitEnd() {
                val code = methods.single { it.name == "copy" }.instructions
                val bindings = code.filterIsInstance<MethodInsnNode>().filter {
                    it.opcode == Opcodes.INVOKEVIRTUAL && it.owner == "android/graphics/HardwareRenderer" &&
                        it.name == "setSurface" && it.desc == "(Landroid/view/Surface;)V"
                }
                val message = "Mochi capture changed. Review the Android 11 null Surface fix before upgrading."
                check(bindings.size == 4) { message }
                for ((detach, rebind) in bindings.chunked(2)) {
                    val surface = rebind.previous
                    val argument = detach.previous
                    val renderer = argument.previous
                    val receiver = renderer.previous
                    check(
                        surface is FieldInsnNode && surface.opcode == Opcodes.GETFIELD && surface.name == "surface" &&
                            argument.opcode == Opcodes.ACONST_NULL &&
                            renderer is FieldInsnNode && renderer.opcode == Opcodes.GETFIELD && renderer.name == "renderer" &&
                            receiver is VarInsnNode && receiver.opcode == Opcodes.ALOAD && receiver.`var` == 0
                    ) { message }
                    code.remove(receiver)
                    code.remove(renderer)
                    code.remove(argument)
                    code.remove(detach)
                }
                accept(nextClassVisitor)
            }
        }
}

abstract class MochiCanvasEffects : AsmClassVisitorFactory<InstrumentationParameters.None> {
    private companion object {
        const val blur = "ui.feice.mochi.effect.content.MochiCachedBlurKt"
        const val blobs = "ui.feice.mochi.effect.metaball.MochiMetaballKt"
        const val shadows = "ui.feice.mochi.effect.shadow.MochiShadowKt"
        const val target = "io/github/shiaho777/logsleuth/compat/MochiCanvas"
    }

    override fun isInstrumentable(classData: ClassData) =
        classData.className == blur || classData.className == blobs || classData.className == shadows

    override fun createClassVisitor(classContext: ClassContext, nextClassVisitor: ClassVisitor): ClassVisitor =
        object : ClassNode(Opcodes.ASM9) {
            override fun visitEnd() {
                val message = "Mochi effect entry points changed. Review the Android canvas paths."
                if (classContext.currentClassData.className == shadows) {
                    val checks = methods.flatMap { it.instructions.filterIsInstance<MethodInsnNode>() }.filter {
                        it.opcode == Opcodes.INVOKESTATIC && it.desc == "()Z" &&
                            (it.name == "getSupportsShaders" || it.name == "getUsesDirectGl")
                    }
                    check(checks.size == 5) { message }
                    for (call in checks) {
                        call.owner = target
                        call.name = "useShadowShader"
                    }
                } else {
                    val isBlur = classContext.currentClassData.className == blur
                    val entry = if (isBlur) "mochiBlurLayer-TDGSqEk" else "drawMochiMetaball-7ibZrQg"
                    val method = checkNotNull(methods.singleOrNull { it.name == entry }) { message }
                    val fallback = LabelNode()
                    val prefix = InsnList()
                    if (isBlur) {
                        prefix.add(MethodInsnNode(Opcodes.INVOKESTATIC, target, "useCanvasBlur", "()Z", false))
                        prefix.add(JumpInsnNode(Opcodes.IFEQ, fallback))
                    }
                    var slot = 0
                    for (arg in Type.getArgumentTypes(method.desc)) {
                        prefix.add(VarInsnNode(arg.getOpcode(Opcodes.ILOAD), slot))
                        slot += arg.size
                    }
                    val descriptor = if (isBlur) method.desc else method.desc.removeSuffix("V") + "Z"
                    prefix.add(MethodInsnNode(Opcodes.INVOKESTATIC, target, entry.substringBefore('-'), descriptor, false))
                    if (!isBlur) prefix.add(JumpInsnNode(Opcodes.IFEQ, fallback))
                    prefix.add(InsnNode(if (isBlur) Opcodes.ARETURN else Opcodes.RETURN))
                    prefix.add(fallback)
                    method.instructions.insert(prefix)
                }
                accept(nextClassVisitor)
            }
        }
}

subprojects {
    pluginManager.withPlugin("com.android.application") {
        extensions.configure<com.android.build.api.dsl.ApplicationExtension> {
            sourceSets.getByName("main").java.srcDir(rootProject.file("mochi-compat/src/main/kotlin"))
        }
        extensions.configure<ApplicationAndroidComponentsExtension> {
            onVariants { variant ->
                variant.instrumentation.setAsmFramesComputationMode(FramesComputationMode.COMPUTE_FRAMES_FOR_INSTRUMENTED_METHODS)
                variant.instrumentation.transformClassesWith(MochiCanvasEffects::class.java, InstrumentationScope.ALL) {}
                variant.instrumentation.transformClassesWith(MochiViewportGuard::class.java, InstrumentationScope.ALL) {}
                variant.instrumentation.transformClassesWith(MochiSurfaceRebind::class.java, InstrumentationScope.ALL) {}
            }
        }
    }
}
