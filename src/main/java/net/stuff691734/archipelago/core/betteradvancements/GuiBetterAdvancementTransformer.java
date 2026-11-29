package net.stuff691734.archipelago.core.betteradvancements;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.*;

import java.util.Iterator;

import static org.objectweb.asm.Opcodes.*;

public class GuiBetterAdvancementTransformer implements IClassTransformer {
    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || !transformedName.equals("betteradvancements.gui.GuiBetterAdvancement")) {
            // not the class we are looking for, no changes.
            return basicClass;
        }
        return transformClass(basicClass);
    }

    private byte[] transformClass(byte[] basicClass) {
        // setup
        ClassNode classNode = new ClassNode();
        ClassReader classReader = new ClassReader(basicClass);
        classReader.accept(classNode, 0);

        // find method
        classNode.methods.forEach((method) -> {
            ObfuscationReflectionHelper a;
            FMLDeobfuscatingRemapper b;
            // GuiBetterAdvancement.draw
            if (method.name.equals("draw")) {
                AbstractInsnNode drawSetHiddenTarget = null;
                Iterator<AbstractInsnNode> iterator = method.instructions.iterator();
                while (iterator.hasNext()) {
                    AbstractInsnNode node = iterator.next();
                    // DisplayInfo.isHidden
                    if (node.getOpcode() == INVOKEVIRTUAL && ((MethodInsnNode)node).name.equals("func_193224_j")) {
                        drawSetHiddenTarget = node;
                    }
                }
                if (drawSetHiddenTarget != null) {
                    method.instructions.insert(drawSetHiddenTarget, SetHidden());
                    method.instructions.remove(drawSetHiddenTarget);
                }
            }

            // GuiBetterAdvancement.isMouseOver
            if (method.name.equals("isMouseOver")) {
                AbstractInsnNode isMouseOverSetHiddenTarget = null;
                Iterator<AbstractInsnNode> iterator = method.instructions.iterator();
                while (iterator.hasNext()) {
                    AbstractInsnNode node = iterator.next();
                    // DisplayInfo.isHidden
                    if (node.getOpcode() == INVOKEVIRTUAL && ((MethodInsnNode)node).name.equals("func_193224_j")) {
                        isMouseOverSetHiddenTarget = node;
                    }
                }
                if (isMouseOverSetHiddenTarget != null) {
                    method.instructions.insert(isMouseOverSetHiddenTarget, SetHidden());
                    method.instructions.remove(isMouseOverSetHiddenTarget);
                }
            }

            // GuiBetterAdvancement.drawConnectivity
            if (method.name.equals("drawConnectivity")) {
                AbstractInsnNode drawConnectivityTarget = null;
                Iterator<AbstractInsnNode> iterator = method.instructions.iterator();
                while (iterator.hasNext()) {
                    AbstractInsnNode node = iterator.next();
                    // this.parent
                    // only for first one
                    if (drawConnectivityTarget == null && node.getOpcode() == GETFIELD && ((FieldInsnNode)node).name.equals("parent")) {
                        drawConnectivityTarget = node;
                    }
                }
                if (drawConnectivityTarget != null) {
                    method.instructions.insert(drawConnectivityTarget, DrawConnectivitySetHidden());

                }
            }
        });

        // cleanup
        ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        classNode.accept(writer);
        return writer.toByteArray();
    }

    public InsnList SetHidden() {
        InsnList instructions = new InsnList();

        instructions.add(new VarInsnNode(ALOAD, 0));
        instructions.add(new FieldInsnNode(GETFIELD, "betteradvancements/gui/GuiBetterAdvancement", "advancement", "Lnet/minecraft/advancements/Advancement;"));
        instructions.add(new MethodInsnNode(INVOKESTATIC, "net/stuff691734/archipelago/mixin/MixinHelper", "isHidden", "(Lnet/minecraft/advancements/DisplayInfo;Lnet/minecraft/advancements/Advancement;)Z", false));

        return instructions;
    }

    public InsnList DrawConnectivitySetHidden() {
        InsnList instructions = new InsnList();

        instructions.add(new FieldInsnNode(GETSTATIC, "net/stuff691734/archipelago/Archipelago", "logic", "Lnet/stuff691734/archipelagoLib/Logic;"));
        instructions.add(new InsnNode(SWAP));
        instructions.add(new TypeInsnNode(NEW, "net/stuff691734/archipelago/implementations/AdvancementImpl"));
        instructions.add(new InsnNode(DUP));
        instructions.add(new VarInsnNode(ALOAD, 0));
        instructions.add(new FieldInsnNode(GETFIELD, "betteradvancements/gui/GuiBetterAdvancement", "advancement", "Lnet/minecraft/advancements/Advancement;"));
        instructions.add(new MethodInsnNode(INVOKESPECIAL, "net/stuff691734/archipelago/implementations/AdvancementImpl", "<init>", "(Lnet/minecraft/advancements/Advancement;)V", false));
        instructions.add(new MethodInsnNode(INVOKEVIRTUAL, "net/stuff691734/archipelagoLib/Logic", "isDependencyDrawn", "(Ljava/lang/Object;Lnet/stuff691734/archipelagoLib/interfaces/AdvancementInterface;)Ljava/lang/Object;", false));
        instructions.add(new TypeInsnNode(CHECKCAST, "betteradvancements/gui/GuiBetterAdvancement"));

        return instructions;
    }
}
