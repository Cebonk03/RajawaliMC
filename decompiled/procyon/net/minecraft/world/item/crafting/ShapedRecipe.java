// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import org.bukkit.inventory.Recipe;
import java.util.Iterator;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.CraftShapedRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.Items;
import java.util.function.Function;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.Level;
import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public class ShapedRecipe implements CraftingRecipe
{
    final ShapedRecipePattern pattern;
    final ItemStack result;
    final String group;
    final CraftingBookCategory category;
    final boolean showNotification;
    private PlacementInfo placementInfo;
    
    public ShapedRecipe(final String group, final CraftingBookCategory category, final ShapedRecipePattern pattern, final ItemStack result, final boolean showNotification) {
        this.group = group;
        this.category = category;
        this.pattern = pattern;
        this.result = result;
        this.showNotification = showNotification;
    }
    
    public ShapedRecipe(final String group, final CraftingBookCategory category, final ShapedRecipePattern pattern, final ItemStack result) {
        this(group, category, pattern, result, true);
    }
    
    @Override
    public RecipeSerializer<? extends ShapedRecipe> getSerializer() {
        return RecipeSerializer.SHAPED_RECIPE;
    }
    
    @Override
    public String group() {
        return this.group;
    }
    
    @Override
    public CraftingBookCategory category() {
        return this.category;
    }
    
    @VisibleForTesting
    public List<Optional<Ingredient>> getIngredients() {
        return this.pattern.ingredients();
    }
    
    @Override
    public PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = PlacementInfo.createFromOptionals(this.pattern.ingredients());
        }
        return this.placementInfo;
    }
    
    @Override
    public boolean showNotification() {
        return this.showNotification;
    }
    
    @Override
    public boolean matches(final CraftingInput input, final Level level) {
        return this.pattern.matches(input);
    }
    
    @Override
    public ItemStack assemble(final CraftingInput input, final HolderLookup.Provider registries) {
        return this.result.copy();
    }
    
    public int getWidth() {
        return this.pattern.width();
    }
    
    public int getHeight() {
        return this.pattern.height();
    }
    
    @Override
    public List<RecipeDisplay> display() {
        return (List<RecipeDisplay>)List.of(new ShapedCraftingRecipeDisplay(this.pattern.width(), this.pattern.height(), this.pattern.ingredients().stream().map(optional -> optional.map(Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE)).toList(), new SlotDisplay.ItemStackSlotDisplay(this.result), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }
    
    @Override
    public org.bukkit.inventory.ShapedRecipe toBukkitRecipe(final NamespacedKey id) {
        final CraftItemStack result = CraftItemStack.asCraftMirror(this.result);
        final CraftShapedRecipe recipe = new CraftShapedRecipe(id, result, this);
        recipe.setGroup(this.group);
        recipe.setCategory(CraftRecipe.getCategory(this.category()));
        Label_0366: {
            switch (this.pattern.height()) {
                case 1: {
                    switch (this.pattern.width()) {
                        case 1: {
                            recipe.shape("a");
                            break;
                        }
                        case 2: {
                            recipe.shape("ab");
                            break;
                        }
                        case 3: {
                            recipe.shape("abc");
                            break;
                        }
                    }
                    break;
                }
                case 2: {
                    switch (this.pattern.width()) {
                        case 1: {
                            recipe.shape("a", "b");
                            break;
                        }
                        case 2: {
                            recipe.shape("ab", "cd");
                            break;
                        }
                        case 3: {
                            recipe.shape("abc", "def");
                            break;
                        }
                    }
                    break;
                }
                case 3: {
                    switch (this.pattern.width()) {
                        case 1: {
                            recipe.shape("a", "b", "c");
                            break Label_0366;
                        }
                        case 2: {
                            recipe.shape("ab", "cd", "ef");
                            break Label_0366;
                        }
                        case 3: {
                            recipe.shape("abc", "def", "ghi");
                            break Label_0366;
                        }
                    }
                    break;
                }
            }
        }
        char c = 'a';
        for (final Optional<Ingredient> list : this.pattern.ingredients()) {
            final RecipeChoice choice = CraftRecipe.toBukkit(list);
            if (choice != RecipeChoice.empty()) {
                recipe.setIngredient(c, choice);
            }
            ++c;
        }
        return recipe;
    }
    
    public static class Serializer implements RecipeSerializer<ShapedRecipe>
    {
        public static final MapCodec<ShapedRecipe> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, ShapedRecipe> STREAM_CODEC;
        
        @Override
        public MapCodec<ShapedRecipe> codec() {
            return Serializer.CODEC;
        }
        
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ShapedRecipe> streamCodec() {
            return Serializer.STREAM_CODEC;
        }
        
        private static ShapedRecipe fromNetwork(final RegistryFriendlyByteBuf buffer) {
            final String utf = buffer.readUtf();
            final CraftingBookCategory craftingBookCategory = buffer.readEnum(CraftingBookCategory.class);
            final ShapedRecipePattern shapedRecipePattern = ShapedRecipePattern.STREAM_CODEC.decode(buffer);
            final ItemStack itemStack = ItemStack.STREAM_CODEC.decode(buffer);
            final boolean _boolean = buffer.readBoolean();
            return new ShapedRecipe(utf, craftingBookCategory, shapedRecipePattern, itemStack, _boolean);
        }
        
        private static void toNetwork(final RegistryFriendlyByteBuf buffer, final ShapedRecipe recipe) {
            buffer.writeUtf(recipe.group);
            buffer.writeEnum(recipe.category);
            ShapedRecipePattern.STREAM_CODEC.encode(buffer, recipe.pattern);
            ItemStack.STREAM_CODEC.encode(buffer, recipe.result);
            buffer.writeBoolean(recipe.showNotification);
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.optionalFieldOf("group", "").forGetter(shapedRecipe -> shapedRecipe.group), CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(shapedRecipe -> shapedRecipe.category), ShapedRecipePattern.MAP_CODEC.forGetter(shapedRecipe -> shapedRecipe.pattern), ItemStack.STRICT_CODEC.fieldOf("result").forGetter(shapedRecipe -> shapedRecipe.result), Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(shapedRecipe -> shapedRecipe.showNotification)).apply(instance, ShapedRecipe::new));
            STREAM_CODEC = StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);
        }
    }
}
