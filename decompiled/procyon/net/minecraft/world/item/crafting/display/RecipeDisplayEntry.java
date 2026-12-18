// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import io.papermc.paper.inventory.recipe.ItemOrExact;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import java.util.OptionalInt;

record RecipeDisplayEntry(RecipeDisplayId id, RecipeDisplay display, OptionalInt group, RecipeBookCategory category, Optional<List<Ingredient>> craftingRequirements) {
    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeDisplayEntry> STREAM_CODEC;
    
    public List<ItemStack> resultItems(final ContextMap context) {
        return this.display.result().resolveForStacks(context);
    }
    
    public boolean canCraft(final StackedItemContents stackedItemContents) {
        return !this.craftingRequirements.isEmpty() && stackedItemContents.canCraft(this.craftingRequirements.get(), null);
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, RecipeDisplayId>)RecipeDisplayId.STREAM_CODEC, RecipeDisplayEntry::id, (StreamCodec<? super RegistryFriendlyByteBuf, RecipeDisplay>)RecipeDisplay.STREAM_CODEC, RecipeDisplayEntry::display, (StreamCodec<? super RegistryFriendlyByteBuf, OptionalInt>)ByteBufCodecs.OPTIONAL_VAR_INT, RecipeDisplayEntry::group, (StreamCodec<? super RegistryFriendlyByteBuf, RecipeBookCategory>)ByteBufCodecs.registry((ResourceKey<? extends Registry<RecipeBookCategory>>)Registries.RECIPE_BOOK_CATEGORY), RecipeDisplayEntry::category, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()).apply(ByteBufCodecs::optional), RecipeDisplayEntry::craftingRequirements, RecipeDisplayEntry::new);
    }
}
