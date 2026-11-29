package com.example.factions.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.scores.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public class AnvilMenuMixin {

    // Vanilla reads enchantment levels back clamped to 255, so going higher is pointless.
    private static final int ANVIL_LEVEL_CAP = 255;
    private static final String REQUIRED_TEAM = "Void";

    @Unique
    private Player voidanvil$player;

    // Remember who opened this anvil
    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("RETURN")
    )
    private void voidanvil$capturePlayer(int syncId, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        this.voidanvil$player = inventory.player;
    }

    @Redirect(
            method = "createResult",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/Enchantment;getMaxLevel()I"
            )
    )
    private int voidanvil$maxLevel(Enchantment enchantment) {
        Player p = this.voidanvil$player;
        if (p != null) {
            Team team = p.getTeam();
            if (team != null && REQUIRED_TEAM.equals(team.getName())) {
                return ANVIL_LEVEL_CAP; // Void team: no clamping
            }
        }
        return enchantment.getMaxLevel(); // everyone else: vanilla clamp
    }
}