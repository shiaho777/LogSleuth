import com.android.build.api.instrumentation.AsmClassVisitorFactory
import com.android.build.api.instrumentation.ClassContext
import com.android.build.api.instrumentation.ClassData
import com.android.build.api.instrumentation.InstrumentationParameters
import com.android.build.api.instrumentation.InstrumentationScope
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.tree.ClassNode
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

subprojects {
    pluginManager.withPlugin("com.android.application") {
        extensions.configure<ApplicationAndroidComponentsExtension> {
            onVariants { variant ->
                variant.instrumentation.transformClassesWith(MochiViewportGuard::class.java, InstrumentationScope.ALL) {}
            }
        }
    }
}
