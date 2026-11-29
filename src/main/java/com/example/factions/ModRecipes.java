package com.example.factions;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public final class ModRecipes {
    public static RecipeSerializer<ElytraRepairRecipe> ELYTRA_REPAIR;

    private ModRecipes() {}

    public static void register() {
        ELYTRA_REPAIR = Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                new ResourceLocation("void-anvil", "elytra_repair"),
                new SimpleCraftingRecipeSerializer<>(ElytraRepairRecipe::new)
        );
    }
}