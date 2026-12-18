// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import org.bukkit.craftbukkit.inventory.CraftTransmuteRecipe;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import net.minecraft.world.item.Item;
import org.bukkit.inventory.Recipe;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TransmuteRecipe implements CraftingRecipe
{
    final String group;
    final CraftingBookCategory category;
    final Ingredient input;
    final Ingredient material;
    final TransmuteResult result;
    private PlacementInfo placementInfo;
    
    public TransmuteRecipe(final String group, final CraftingBookCategory category, final Ingredient input, final Ingredient material, final TransmuteResult result) {
        this.group = group;
        this.category = category;
        this.input = input;
        this.material = material;
        this.result = result;
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        if (input.ingredientCount() != 2) {
            return false;
        }
        boolean flag = false;
        boolean flag2 = false;
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty()) {
                if (!flag && this.input.test(item)) {
                    if (this.result.isResultUnchanged(item)) {
                        return false;
                    }
                    flag = true;
                }
                else {
                    if (flag2 || !this.material.test(item)) {
                        return false;
                    }
                    flag2 = true;
                }
            }
        }
        return flag && flag2;
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        for (int i = 0; i < input.size(); ++i) {
            final ItemStack item = input.getItem(i);
            if (!item.isEmpty() && this.input.test(item)) {
                return this.result.apply(item);
            }
        }
        return ItemStack.EMPTY;
    }
    
    @Override
    public List<RecipeDisplay> display() {
        return (List<RecipeDisplay>)List.of(new ShapelessCraftingRecipeDisplay(List.of(this.input.display(), this.material.display()), this.result.display(), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }
    
    @Override
    public org.bukkit.inventory.Recipe toBukkitRecipe(final NamespacedKey id) {
        return new CraftTransmuteRecipe(id, CraftItemType.minecraftToBukkit(this.result.item().value()), CraftRecipe.toBukkit(this.input), CraftRecipe.toBukkit(this.material));
    }
    
    @Override
    public RecipeSerializer<TransmuteRecipe> getSerializer() {
        return RecipeSerializer.TRANSMUTE;
    }
    
    @Override
    public String group() {
        return this.group;
    }
    
    @Override
    public PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = PlacementInfo.create(List.of(this.input, this.material));
        }
        return this.placementInfo;
    }
    
    @Override
    public CraftingBookCategory category() {
        return this.category;
    }
    
    public static class Serializer implements RecipeSerializer<TransmuteRecipe>
    {
        private static final MapCodec<TransmuteRecipe> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, TransmuteRecipe> STREAM_CODEC;
        
        @Override
        public MapCodec<TransmuteRecipe> codec() {
            return Serializer.CODEC;
        }
        
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, TransmuteRecipe> streamCodec() {
            return Serializer.STREAM_CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.optionalFieldOf("group", "").forGetter(recipe -> recipe.group), CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(recipe -> recipe.category), Ingredient.CODEC.fieldOf("input").forGetter(recipe -> recipe.input), Ingredient.CODEC.fieldOf("material").forGetter(recipe -> recipe.material), TransmuteResult.CODEC.fieldOf("result").forGetter(recipe -> recipe.result)).apply(instance, TransmuteRecipe::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, String>)ByteBufCodecs.STRING_UTF8, recipe -> recipe.group, (StreamCodec<? super RegistryFriendlyByteBuf, CraftingBookCategory>)CraftingBookCategory.STREAM_CODEC, recipe -> recipe.category, (StreamCodec<? super RegistryFriendlyByteBuf, Ingredient>)Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.input, (StreamCodec<? super RegistryFriendlyByteBuf, Ingredient>)Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.material, (StreamCodec<? super RegistryFriendlyByteBuf, TransmuteResult>)TransmuteResult.STREAM_CODEC, transmuteRecipe -> transmuteRecipe.result, TransmuteRecipe::new);
        }
    }
}
