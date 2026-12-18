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
import org.bukkit.craftbukkit.inventory.CraftSmithingTrimRecipe;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.inventory.Recipe;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.crafting.display.SmithingRecipeDisplay;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.ItemLike;
import java.util.Objects;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.core.Holder;

public class SmithingTrimRecipe implements SmithingRecipe
{
    final Ingredient template;
    final Ingredient base;
    final Ingredient addition;
    final Holder<TrimPattern> pattern;
    private PlacementInfo placementInfo;
    final boolean copyDataComponents;
    
    public SmithingTrimRecipe(final Ingredient template, final Ingredient base, final Ingredient addition, final Holder<TrimPattern> pattern) {
        this(template, base, addition, pattern, true);
    }
    
    public SmithingTrimRecipe(final Ingredient template, final Ingredient base, final Ingredient addition, final Holder<TrimPattern> pattern, final boolean copyDataComponents) {
        this.copyDataComponents = copyDataComponents;
        this.template = template;
        this.base = base;
        this.addition = addition;
        this.pattern = pattern;
    }
    
    @Override
    public ItemStack assemble(final SmithingRecipeInput input, final HolderLookup.Provider registries) {
        return applyTrim(registries, input.base(), input.addition(), this.pattern, this.copyDataComponents);
    }
    
    public static ItemStack applyTrim(final HolderLookup.Provider registries, final ItemStack base, final ItemStack addition, final Holder<TrimPattern> pattern) {
        return applyTrim(registries, base, addition, pattern, true);
    }
    
    public static ItemStack applyTrim(final HolderLookup.Provider registries, final ItemStack base, final ItemStack addition, final Holder<TrimPattern> pattern, final boolean copyDataComponents) {
        final Optional<Holder<TrimMaterial>> fromIngredient = TrimMaterials.getFromIngredient(registries, addition);
        if (!fromIngredient.isPresent()) {
            return ItemStack.EMPTY;
        }
        final ArmorTrim armorTrim = base.get((DataComponentType<? extends ArmorTrim>)DataComponents.TRIM);
        final ArmorTrim armorTrim2 = new ArmorTrim(fromIngredient.get(), pattern);
        if (Objects.equals(armorTrim, armorTrim2)) {
            return ItemStack.EMPTY;
        }
        final ItemStack itemStack = copyDataComponents ? base.copyWithCount(1) : new ItemStack(base.getItem(), 1);
        itemStack.set(DataComponents.TRIM, armorTrim2);
        return itemStack;
    }
    
    @Override
    public Optional<Ingredient> templateIngredient() {
        return Optional.of(this.template);
    }
    
    @Override
    public Ingredient baseIngredient() {
        return this.base;
    }
    
    @Override
    public Optional<Ingredient> additionIngredient() {
        return Optional.of(this.addition);
    }
    
    @Override
    public RecipeSerializer<SmithingTrimRecipe> getSerializer() {
        return RecipeSerializer.SMITHING_TRIM;
    }
    
    @Override
    public PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = PlacementInfo.create(List.of(this.template, this.base, this.addition));
        }
        return this.placementInfo;
    }
    
    @Override
    public List<RecipeDisplay> display() {
        final SlotDisplay slotDisplay = this.base.display();
        final SlotDisplay slotDisplay2 = this.addition.display();
        final SlotDisplay slotDisplay3 = this.template.display();
        return (List<RecipeDisplay>)List.of(new SmithingRecipeDisplay(slotDisplay3, slotDisplay, slotDisplay2, new SlotDisplay.SmithingTrimDemoSlotDisplay(slotDisplay, slotDisplay2, this.pattern), new SlotDisplay.ItemSlotDisplay(Items.SMITHING_TABLE)));
    }
    
    @Override
    public org.bukkit.inventory.Recipe toBukkitRecipe(final NamespacedKey id) {
        return new CraftSmithingTrimRecipe(id, CraftRecipe.toBukkit(this.template), CraftRecipe.toBukkit(this.base), CraftRecipe.toBukkit(this.addition), CraftTrimPattern.minecraftHolderToBukkit(this.pattern), this.copyDataComponents);
    }
    
    public static class Serializer implements RecipeSerializer<SmithingTrimRecipe>
    {
        private static final MapCodec<SmithingTrimRecipe> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, SmithingTrimRecipe> STREAM_CODEC;
        
        @Override
        public MapCodec<SmithingTrimRecipe> codec() {
            return Serializer.CODEC;
        }
        
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, SmithingTrimRecipe> streamCodec() {
            return Serializer.STREAM_CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Ingredient.CODEC.fieldOf("template").forGetter(recipe -> recipe.template), Ingredient.CODEC.fieldOf("base").forGetter(recipe -> recipe.base), Ingredient.CODEC.fieldOf("addition").forGetter(recipe -> recipe.addition), TrimPattern.CODEC.fieldOf("pattern").forGetter(recipe -> recipe.pattern)).apply(instance, SmithingTrimRecipe::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Ingredient>)Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.template, (StreamCodec<? super RegistryFriendlyByteBuf, Ingredient>)Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.base, (StreamCodec<? super RegistryFriendlyByteBuf, Ingredient>)Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.addition, (StreamCodec<? super RegistryFriendlyByteBuf, Holder<TrimPattern>>)TrimPattern.STREAM_CODEC, recipe -> recipe.pattern, SmithingTrimRecipe::new);
        }
    }
}
