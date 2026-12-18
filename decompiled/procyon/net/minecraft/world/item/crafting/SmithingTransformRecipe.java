// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import org.bukkit.craftbukkit.inventory.CraftSmithingTransformRecipe;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.HolderLookup;
import java.util.Optional;

public class SmithingTransformRecipe implements SmithingRecipe
{
    final Optional<Ingredient> template;
    final Ingredient base;
    final Optional<Ingredient> addition;
    final TransmuteResult result;
    private PlacementInfo placementInfo;
    final boolean copyDataComponents;
    
    public SmithingTransformRecipe(final Optional<Ingredient> template, final Ingredient base, final Optional<Ingredient> addition, final TransmuteResult result) {
        this(template, base, addition, result, true);
    }
    
    public SmithingTransformRecipe(final Optional<Ingredient> template, final Ingredient base, final Optional<Ingredient> addition, final TransmuteResult result, final boolean copyDataComponents) {
        this.copyDataComponents = copyDataComponents;
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.result = result;
    }
    
    @Override
    public ItemStack assemble(final SmithingRecipeInput input, final HolderLookup.Provider registries) {
        return this.result.apply(input.base(), this.copyDataComponents);
    }
    
    @Override
    public Optional<Ingredient> templateIngredient() {
        return this.template;
    }
    
    @Override
    public Ingredient baseIngredient() {
        return this.base;
    }
    
    @Override
    public Optional<Ingredient> additionIngredient() {
        return this.addition;
    }
    
    @Override
    public RecipeSerializer<SmithingTransformRecipe> getSerializer() {
        return RecipeSerializer.SMITHING_TRANSFORM;
    }
    
    @Override
    public PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = PlacementInfo.createFromOptionals(List.of(this.template, Optional.of(this.base), this.addition));
        }
        return this.placementInfo;
    }
    
    @Override
    public List<RecipeDisplay> display() {
        return (List<RecipeDisplay>)List.of(new SmithingRecipeDisplay(Ingredient.optionalIngredientToDisplay(this.template), this.base.display(), Ingredient.optionalIngredientToDisplay(this.addition), this.result.display(), new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)));
    }
    
    @Override
    public org.bukkit.inventory.Recipe toBukkitRecipe(final NamespacedKey id) {
        final CraftItemStack result = CraftItemStack.asCraftMirror(new ItemStack(this.result.item(), this.result.count(), this.result.components()));
        final CraftSmithingTransformRecipe recipe = new CraftSmithingTransformRecipe(id, result, CraftRecipe.toBukkit(this.template), CraftRecipe.toBukkit(this.base), CraftRecipe.toBukkit(this.addition), this.copyDataComponents);
        return recipe;
    }
    
    public static class Serializer implements RecipeSerializer<SmithingTransformRecipe>
    {
        private static final MapCodec<SmithingTransformRecipe> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, SmithingTransformRecipe> STREAM_CODEC;
        
        @Override
        public MapCodec<SmithingTransformRecipe> codec() {
            return Serializer.CODEC;
        }
        
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SmithingTransformRecipe> streamCodec() {
            return Serializer.STREAM_CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Ingredient.CODEC.optionalFieldOf("template").forGetter(recipe -> recipe.template), Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base), Ingredient.CODEC.optionalFieldOf("addition").forGetter(recipe -> recipe.addition), TransmuteResult.CODEC.fieldOf("result").forGetter(recipe -> recipe.result)).apply(instance, SmithingTransformRecipe::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Optional<Ingredient>>)Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.template, (StreamCodec<? super RegistryFriendlyByteBuf, Ingredient>)Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.base, (StreamCodec<? super RegistryFriendlyByteBuf, Optional<Ingredient>>)Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, recipe -> recipe.addition, (StreamCodec<? super RegistryFriendlyByteBuf, TransmuteResult>)TransmuteResult.STREAM_CODEC, recipe -> recipe.result, SmithingTransformRecipe::new);
        }
    }
}
