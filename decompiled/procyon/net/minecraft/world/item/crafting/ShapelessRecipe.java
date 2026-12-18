// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import java.util.function.Function;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.core.HolderLookup;
import io.papermc.paper.inventory.recipe.ItemOrExact;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.level.Level;
import java.util.Iterator;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.CraftShapelessRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.NamespacedKey;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public class ShapelessRecipe implements CraftingRecipe
{
    final String group;
    final CraftingBookCategory category;
    final ItemStack result;
    final List<Ingredient> ingredients;
    private PlacementInfo placementInfo;
    
    public ShapelessRecipe(final String group, final CraftingBookCategory category, final ItemStack result, final List<Ingredient> ingredients) {
        this.group = group;
        this.category = category;
        this.result = result;
        this.ingredients = ingredients;
    }
    
    @Override
    public org.bukkit.inventory.ShapelessRecipe toBukkitRecipe(final NamespacedKey id) {
        final CraftItemStack result = CraftItemStack.asCraftMirror(this.result);
        final CraftShapelessRecipe recipe = new CraftShapelessRecipe(id, result, this);
        recipe.setGroup(this.group);
        recipe.setCategory(CraftRecipe.getCategory(this.category()));
        for (final Ingredient list : this.ingredients) {
            recipe.addIngredient(CraftRecipe.toBukkit(list));
        }
        return recipe;
    }
    
    @Override
    public RecipeSerializer<ShapelessRecipe> getSerializer() {
        return RecipeSerializer.SHAPELESS_RECIPE;
    }
    
    @Override
    public String group() {
        return this.group;
    }
    
    @Override
    public CraftingBookCategory category() {
        return this.category;
    }
    
    @Override
    public PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = PlacementInfo.create(this.ingredients);
        }
        return this.placementInfo;
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() != this.ingredients.size()) {
            return false;
        }
        if (input.size() == 1 && this.ingredients.size() == 1) {
            return this.ingredients.getFirst().test(input.getItem(0));
        }
        input.stackedContents().initializeExtras(this, input);
        final boolean canCraft = input.stackedContents().canCraft(this, null);
        input.stackedContents().resetExtras();
        return canCraft;
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        return this.result.copy();
    }
    
    @Override
    public List<RecipeDisplay> display() {
        return (List<RecipeDisplay>)List.of(new ShapelessCraftingRecipeDisplay(this.ingredients.stream().map((Function<? super Object, ? extends SlotDisplay>)Ingredient::display).toList(), new SlotDisplay.ItemStackSlotDisplay(this.result), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }
    
    public static class Serializer implements RecipeSerializer<ShapelessRecipe>
    {
        private static final MapCodec<ShapelessRecipe> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessRecipe> STREAM_CODEC;
        
        @Override
        public MapCodec<ShapelessRecipe> codec() {
            return Serializer.CODEC;
        }
        
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ShapelessRecipe> streamCodec() {
            return Serializer.STREAM_CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group), CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(recipe -> recipe.category), ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.result), Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(recipe -> recipe.ingredients)).apply(instance, ShapelessRecipe::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, String>)ByteBufCodecs.STRING_UTF8, recipe -> recipe.group, (StreamCodec<? super RegistryFriendlyByteBuf, CraftingBookCategory>)CraftingBookCategory.STREAM_CODEC, recipe -> recipe.category, (StreamCodec<? super RegistryFriendlyByteBuf, ItemStack>)ItemStack.STREAM_CODEC, recipe -> recipe.result, (StreamCodec<? super RegistryFriendlyByteBuf, List<Ingredient>>)Ingredient.CONTENTS_STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, Ingredient, T4>)ByteBufCodecs.list()), recipe -> recipe.ingredients, ShapelessRecipe::new);
        }
    }
}
