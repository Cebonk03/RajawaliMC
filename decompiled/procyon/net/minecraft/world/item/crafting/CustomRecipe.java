// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import com.mojang.datafixers.Products;
import io.netty.buffer.ByteBuf;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import java.util.Objects;
import com.mojang.datafixers.kinds.App;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.CraftComplexRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.NamespacedKey;

public abstract class CustomRecipe implements CraftingRecipe
{
    private final CraftingBookCategory category;
    
    public CustomRecipe(final CraftingBookCategory category) {
        this.category = category;
    }
    
    @Override
    public boolean isSpecial() {
        return true;
    }
    
    @Override
    public CraftingBookCategory category() {
        return this.category;
    }
    
    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }
    
    @Override
    public abstract RecipeSerializer<? extends CustomRecipe> getSerializer();
    
    @Override
    public org.bukkit.inventory.Recipe toBukkitRecipe(final NamespacedKey id) {
        final CraftItemStack result = CraftItemStack.asCraftMirror(ItemStack.EMPTY);
        final CraftComplexRecipe recipe = new CraftComplexRecipe(id, result, this);
        recipe.setGroup(this.group());
        recipe.setCategory(CraftRecipe.getCategory(this.category()));
        return recipe;
    }
    
    public static class Serializer<T extends CraftingRecipe> implements RecipeSerializer<T>
    {
        private final MapCodec<T> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;
        
        public Serializer(final Factory<T> factory) {
            this.codec = RecordCodecBuilder.mapCodec(instance -> {
                instance.group(CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(CraftingRecipe::category));
                Objects.requireNonNull(factory);
                final Products.P1 p;
                return p.apply(instance, factory::create);
            });
            final StreamCodec<ByteBuf, CraftingBookCategory> stream_CODEC = CraftingBookCategory.STREAM_CODEC;
            final Function<C, CraftingBookCategory> getter = CraftingRecipe::category;
            Objects.requireNonNull(factory);
            this.streamCodec = (StreamCodec<RegistryFriendlyByteBuf, T>)StreamCodec.composite((StreamCodec<? super Object, CraftingBookCategory>)stream_CODEC, (Function<T, CraftingBookCategory>)getter, factory::create);
        }
        
        @Override
        public MapCodec<T> codec() {
            return this.codec;
        }
        
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
            return this.streamCodec;
        }
        
        @FunctionalInterface
        public interface Factory<T extends CraftingRecipe>
        {
            T create(final CraftingBookCategory p0);
        }
    }
}
