package com.ninjacat.greatjourney.clanlands.mixin;

import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tocraft.walkers.screen.hud.VariantMenu;

/**
 * Walkers' variant menu (hold V) asks Warrior Cats Events to build a cat for the player's shape on the client, which
 * casts the client's level to a server level and crashes the game: five of the six crash reports on the hub PC
 * (2026-11-22 to 11-29) were this one key. A Clan cat has no variants to pick, so the menu is never drawn.
 */
@Mixin(value = VariantMenu.class, remap = false)
abstract class VariantMenuMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void clanlands$noVariantMenu(GuiGraphics graphics, CallbackInfo ci) {
        ci.cancel();
    }
}
