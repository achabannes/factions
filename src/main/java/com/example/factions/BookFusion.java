package com.example.factions;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.scores.Team;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BookFusion {
    private static final String REQUIRED_TEAM = "Void";

    private BookFusion() {}

    public static void register() {
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack held = player.getItemInHand(hand);

            if (hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer sp)) {
                return InteractionResultHolder.pass(held);
            }

            ItemStack main = sp.getMainHandItem();
            ItemStack off = sp.getOffhandItem();
            if (!main.is(Items.ENCHANTED_BOOK) || !off.is(Items.ENCHANTED_BOOK)) {
                return InteractionResultHolder.pass(held);
            }

            Team team = sp.getTeam();
            if (team == null || !REQUIRED_TEAM.equals(team.getName())) {
                msg(sp, "Fusion denied: You are not on the Void team.", ChatFormatting.RED);
                return InteractionResultHolder.fail(held);
            }

            Map<Enchantment, Integer> a = EnchantmentHelper.getEnchantments(main);
            Map<Enchantment, Integer> b = EnchantmentHelper.getEnchantments(off);
            Map<Enchantment, Integer> combined = new LinkedHashMap<>(a);

            int upgraded = 0, transferred = 0, capped = 0;

            for (Map.Entry<Enchantment, Integer> e : b.entrySet()) {
                Enchantment ench = e.getKey();
                int levelB = e.getValue();
                int cap = ench.getMaxLevel() + 1;
                Integer levelA = combined.get(ench);

                if (levelA == null) {
                    combined.put(ench, Math.min(levelB, cap));
                    transferred++;
                } else if (levelA == levelB) {
                    if (levelA < cap) {
                        combined.put(ench, levelA + 1);
                        upgraded++;
                    } else {
                        capped++;
                    }
                } else {
                    int merged = Math.min(Math.max(levelA, levelB), cap);
                    if (merged > levelA) {
                        combined.put(ench, merged);
                        upgraded++;
                    }
                }
            }

            if (upgraded == 0 && transferred == 0) {
                if (capped > 0) {
                    msg(sp, "Fusion denied: Enchantment is already at its Void limit (1 level above max).", ChatFormatting.RED);
                } else {
                    msg(sp, "No compatible enchantments to merge.", ChatFormatting.RED);
                }
                return InteractionResultHolder.fail(held);
            }

            ItemStack result = new ItemStack(Items.ENCHANTED_BOOK);
            for (Map.Entry<Enchantment, Integer> e : combined.entrySet()) {
                EnchantedBookItem.addEnchantment(result, new EnchantmentInstance(e.getKey(), e.getValue()));
            }

            sp.setItemInHand(InteractionHand.MAIN_HAND, result);
            sp.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);

            msg(sp, "Fusion successful!", ChatFormatting.DARK_PURPLE);
            if (upgraded > 0) msg(sp, "Upgraded enchantments: " + upgraded, ChatFormatting.LIGHT_PURPLE);
            if (transferred > 0) msg(sp, "Transferred enchantments: " + transferred, ChatFormatting.LIGHT_PURPLE);

            return InteractionResultHolder.success(result);
        });
    }

    private static void msg(ServerPlayer player, String text, ChatFormatting color) {
        player.sendSystemMessage(Component.literal(text).withStyle(color));
    }
}