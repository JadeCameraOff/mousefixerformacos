package ru.bestlion.mousefix;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public final class MouseFixTransformer implements IClassTransformer {
    private static final String MOUSE = "org/lwjgl/input/Mouse";
    private static final String BRIDGE = "ru/bestlion/mousefix/RawButtonBridge";

    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || transformedName == null || !transformedName.startsWith("net.minecraft.")) return basicClass;
        final boolean[] changed = new boolean[1];
        ClassReader reader = new ClassReader(basicClass);
        ClassWriter writer = new ClassWriter(reader, 0);
        reader.accept(new ClassVisitor(Opcodes.ASM5, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String methodName, String descriptor, String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, methodName, descriptor, signature, exceptions);
                return new MethodVisitor(Opcodes.ASM5, delegate) {
                    @Override
                    public void visitMethodInsn(int opcode, String owner, String calledName, String calledDescriptor, boolean isInterface) {
                        if (opcode == Opcodes.INVOKESTATIC && MOUSE.equals(owner)) {
                            if ("getEventButton".equals(calledName) && "()I".equals(calledDescriptor)) {
                                changed[0] = true;
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, BRIDGE, calledName, calledDescriptor, false);
                                return;
                            }
                            if ("getButtonName".equals(calledName) && "(I)Ljava/lang/String;".equals(calledDescriptor)) {
                                changed[0] = true;
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, BRIDGE, calledName, calledDescriptor, false);
                                return;
                            }
                            if ("getButtonCount".equals(calledName) && "()I".equals(calledDescriptor)) {
                                changed[0] = true;
                                super.visitMethodInsn(Opcodes.INVOKESTATIC, BRIDGE, calledName, calledDescriptor, false);
                                return;
                            }
                        }
                        super.visitMethodInsn(opcode, owner, calledName, calledDescriptor, isInterface);
                    }
                };
            }
        }, 0);
        if (changed[0]) {
            System.out.println("[MouseMacOSFixer] Transformed " + transformedName + " for distinct macOS mouse buttons");
            return writer.toByteArray();
        }
        return basicClass;
    }
}
