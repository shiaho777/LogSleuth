import com.android.build.api.instrumentation.AsmClassVisitorFactory
import com.android.build.api.instrumentation.ClassContext
import com.android.build.api.instrumentation.ClassData
import com.android.build.api.instrumentation.InstrumentationParameters
import com.android.build.api.instrumentation.InstrumentationScope
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.InsnList
import org.objectweb.asm.tree.JumpInsnNode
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

subprojects {
    pluginManager.withPlugin("com.android.application") {
        extensions.configure<ApplicationAndroidComponentsExtension> {
            onVariants { variant ->
                variant.instrumentation.transformClassesWith(MochiViewportGuard::class.java, InstrumentationScope.ALL) {}
                variant.instrumentation.transformClassesWith(MochiSurfaceRebind::class.java, InstrumentationScope.ALL) {}
            }
        }
    }
}
