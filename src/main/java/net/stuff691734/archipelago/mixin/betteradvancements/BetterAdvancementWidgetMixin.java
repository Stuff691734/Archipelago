package net.stuff691734.archipelago.mixin.betteradvancements;

import betteradvancements.gui.BetterAdvancementEntryGui;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.DisplayInfo;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelago.implementations.AdvancementImpl;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BetterAdvancementEntryGui.class)
public class BetterAdvancementWidgetMixin {
    @Shadow(remap = false)
    @Final
    private Advancement advancement;

    @Shadow(remap = false)
    private BetterAdvancementEntryGui parent;

    @Redirect(method = "draw", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/DisplayInfo;isHidden()Z"), remap = false)
    public boolean drawSetNotHidden(DisplayInfo display) {
        return !Archipelago.logic.shouldShowAdvancement(new AdvancementImpl(this.advancement));
    }

    @Redirect(method = "isMouseOver", at = @At(value = "INVOKE", target = "Lnet/minecraft/advancements/DisplayInfo;isHidden()Z"), remap = false)
    public boolean isMouseOverSetNotHidden(DisplayInfo display) {
        return !Archipelago.logic.shouldShowAdvancement(new AdvancementImpl(this.advancement));
    }

    @Redirect(method = "drawConnectivity", at = @At(value = "FIELD", target = "Lbetteradvancements/gui/BetterAdvancementEntryGui;parent:Lbetteradvancements/gui/BetterAdvancementEntryGui;", opcode = Opcodes.GETFIELD), remap = false)
    public BetterAdvancementEntryGui parent(BetterAdvancementEntryGui thisWidget) {
        return Archipelago.logic.isDependencyDrawn(this.parent, new AdvancementImpl(this.advancement));
    }
}
