package com.example.factions.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmithingMenu.class)
public class SmithingMenuMixin {

    private static final String FIRE_TEAM = "Fire";

    @Unique
    private Player voidanvil$player;

    // Remember who opened this smithing table
    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("RETURN")
    )
    private void voidanvil$capturePlayer(int syncId, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        this.voidanvil$player = inventory.player;
    }

    // After vanilla computes the result, hide it if this is a netherite upgrade and the player isn't on Fire
    @Inject(method = "createResult", at = @At("TAIL"))
    private void voidanvil$gateNetherite(CallbackInfo ci) {
        Player p = this.voidanvil$player;
        if (p == null) return;

        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;

        // Slot 0 = template, slot 3 = result
        if (!menu.getSlot(0).getItem().is(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)) return;
        if (!menu.getSlot(3).hasItem()) return;

        Team team = p.getTeam();
        if (team != null && FIRE_TEAM.equals(team.getName())) return; // Fire may upgrade

        menu.getSlot(3).set(ItemStack.EMPTY);

        if (p instanceof ServerPlayer sp) {
            sp.displayClientMessage(
                    Component.literal("Only the Fire team can make netherite upgrades.")
                            .withStyle(ChatFormatting.RED), true);
        }
    }
}