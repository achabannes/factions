package com.example.factions.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.Team;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(CraftingMenu.class)
public class CraftingMenuMixin {

    private static final String MOD_ID = "void-anvil";
    private static final String SKY_TEAM = "Sky";
    private static final String EARTH_TEAM = "Earth";
    private static final String WATER_TEAM = "Water";
    private static final String ORB_OF_ORIGIN_ID = "origins:orb_of_origin";

    // ---- Potion strengths (durations are in ticks: 20 ticks = 1 second) ----
    private static final int HEART_DURATION = 6000;    // 5 minutes
    private static final int HEART_LEVEL = 2;          // 2 = III (+6 hearts)
    private static final int DEFENSE_DURATION = 6000;  // 5 minutes
    private static final int DEFENSE_LEVEL = 1;        // 1 = II (-40% damage)
    private static final int SPEED_DURATION = 3600;    // 3 minutes
    private static final int SPEED_LEVEL = 3;          // 3 = IV (+80% speed)

    @Inject(method = "slotChangedCraftingGrid", at = @At("TAIL"))
    private static void voidanvil$gateCrafting(AbstractContainerMenu menu, Level level, Player player,
                                               CraftingContainer container, ResultContainer result,
                                               CallbackInfo ci) {
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) return;

        ItemStack out = result.getItem(0);
        if (out.isEmpty()) return;

        Recipe<?> recipe = result.getRecipeUsed();
        boolean ours = recipe != null && MOD_ID.equals(recipe.getId().getNamespace());
        String path = ours ? recipe.getId().getPath() : "";
        boolean earthPotion = ours && path.startsWith("earth_potion_");
        String itemId = BuiltInRegistries.ITEM.getKey(out.getItem()).toString();

        String required = null;
        if (out.is(Items.ELYTRA)) {
            required = SKY_TEAM;
        } else if (out.is(Items.TOTEM_OF_UNDYING) || out.is(Items.ENCHANTED_GOLDEN_APPLE) || earthPotion) {
            required = EARTH_TEAM;
        } else if (itemId.equals(ORB_OF_ORIGIN_ID)) {
            required = WATER_TEAM;
        }
        if (required == null) return;

        Team team = sp.getTeam();
        if (team != null && required.equals(team.getName())) {
            // Allowed. Potions get their effects here.
            if (earthPotion && voidanvil$applyPotion(out, path)) {
                sp.connection.send(new ClientboundContainerSetSlotPacket(
                        menu.containerId, menu.incrementStateId(), 0, out));
            }
            return;
        }

        // Not allowed: hide the result
        result.setItem(0, ItemStack.EMPTY);
        sp.connection.send(new ClientboundContainerSetSlotPacket(
                menu.containerId, menu.incrementStateId(), 0, ItemStack.EMPTY));
        sp.displayClientMessage(
                Component.literal("Only the " + required + " team can craft this.")
                        .withStyle(ChatFormatting.RED), true);
    }

    private static boolean voidanvil$applyPotion(ItemStack stack, String path) {
        List<MobEffectInstance> effects;
        String name;
        int color;

        if (path.equals("earth_potion_health")) {
            effects = List.of(new MobEffectInstance(MobEffects.HEALTH_BOOST, HEART_DURATION, HEART_LEVEL));
            name = "Heart Potion";
            color = 0xE6194B;
        } else if (path.equals("earth_potion_defense")) {
            effects = List.of(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, DEFENSE_DURATION, DEFENSE_LEVEL));
            name = "Defense Potion";
            color = 0x8E9AAF;
        } else if (path.equals("earth_potion_speed")) {
            effects = List.of(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, SPEED_DURATION, SPEED_LEVEL));
            name = "Speed Potion";
            color = 0x7FDBFF;
        } else {
            return false;
        }

        PotionUtils.setCustomEffects(stack, effects);
        stack.getOrCreateTag().putInt("CustomPotionColor", color);
        stack.setHoverName(Component.literal(name).withStyle(style -> style.withItalic(false)));
        return true;
    }
}