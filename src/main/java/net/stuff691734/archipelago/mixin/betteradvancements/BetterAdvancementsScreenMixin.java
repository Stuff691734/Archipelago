package net.stuff691734.archipelago.mixin.betteradvancements;

import betteradvancements.common.gui.BetterAdvancementTab;
import betteradvancements.common.gui.BetterAdvancementsScreen;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.Minecraft;
import net.stuff691734.archipelago.Archipelago;
import net.stuff691734.archipelago.implementations.AdvancementImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BetterAdvancementsScreen.class)
public class BetterAdvancementsScreenMixin {
    @Redirect(method = "onAddAdvancementRoot", at = @At(value = "INVOKE", target = "Lbetteradvancements/common/gui/BetterAdvancementTab;create(Lnet/minecraft/client/Minecraft;Lbetteradvancements/common/gui/BetterAdvancementsScreen;ILnet/minecraft/advancements/Advancement;II)Lbetteradvancements/common/gui/BetterAdvancementTab;"), remap = false)
    public BetterAdvancementTab avoidAddingEmptyPages(Minecraft minecraft, BetterAdvancementsScreen screen, int index, Advancement advancement, int width, int height) {
        return Archipelago.logic.isTabDrawn(
                BetterAdvancementTab.create(minecraft, screen, index, advancement, width, height),
                new AdvancementImpl(advancement)
        );
    }
}
