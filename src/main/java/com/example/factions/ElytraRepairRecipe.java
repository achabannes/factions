package com.example.factions;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ElytraRepairRecipe extends CustomRecipe {

    public ElytraRepairRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        int elytra = 0;
        int membranes = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack s = container.getItem(i);
            if (s.isEmpty()) continue;
            if (s.is(Items.ELYTRA) && s.isDamaged()) {
                elytra++;
            } else if (s.is(Items.PHANTOM_MEMBRANE)) {
                membranes++;
            } else {
                return false;
            }
        }
        return elytra == 1 && membranes >= 1 && membranes <= 4;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registries) {
        ItemStack source = ItemStack.EMPTY;
        int membranes = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack s = container.getItem(i);
            if (s.is(Items.ELYTRA)) {
                source = s;
            } else if (s.is(Items.PHANTOM_MEMBRANE)) {
                membranes++;
            }
        }
        ItemStack out = source.copy();
        out.setCount(1);
        int restore = (source.getMaxDamage() / 4) * membranes; // 25% per membrane
        out.setDamageValue(Math.max(0, source.getDamageValue() - restore));
        return out;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ELYTRA_REPAIR;
    }
}