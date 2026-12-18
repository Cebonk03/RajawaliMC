// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import com.mojang.datafixers.Products;
import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import java.util.Objects;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;

public abstract class SingleItemRecipe implements Recipe<SingleRecipeInput>
{
    private final Ingredient input;
    private final ItemStack result;
    private final String group;
    private PlacementInfo placementInfo;
    
    public SingleItemRecipe(final String group, final Ingredient input, final ItemStack result) {
        this.group = group;
        this.input = input;
        this.result = result;
    }
    
    @Override
    public abstract RecipeSerializer<? extends SingleItemRecipe> getSerializer();
    
    @Override
    public abstract RecipeType<? extends SingleItemRecipe> getType();
    
    @Override
    public boolean matches(final SingleRecipeInput input, final Level level) {
        return this.input.test(input.item());
    }
    
    @Override
    public String group() {
        return this.group;
    }
    
    public Ingredient input() {
        return this.input;
    }
    
    protected ItemStack result() {
        return this.result;
    }
    
    @Override
    public PlacementInfo placementInfo() {
        if (this.placementInfo == null) {
            this.placementInfo = PlacementInfo.create(this.input);
        }
        return this.placementInfo;
    }
    
    @Override
    public ItemStack assemble(final SingleRecipeInput input, final HolderLookup.Provider registries) {
        return this.result.copy();
    }
    
    public static class Serializer<T extends SingleItemRecipe> implements RecipeSerializer<T>
    {
        private final MapCodec<T> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;
        
        protected Serializer(final Factory<T> factory) {
            this.codec = RecordCodecBuilder.mapCodec(instance -> {
                instance.group(Codec.STRING.optionalFieldOf("group", "").forGetter(SingleItemRecipe::group), Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleItemRecipe::input), ItemStack.STRICT_CODEC.fieldOf("result").forGetter(SingleItemRecipe::result));
                Objects.requireNonNull(factory);
                final Products.P3 p;
                return p.apply(instance, factory::create);
            });
            final StreamCodec<ByteBuf, String> string_UTF8 = ByteBufCodecs.STRING_UTF8;
            final Function<C, String> getter1 = SingleItemRecipe::group;
            final StreamCodec<RegistryFriendlyByteBuf, Ingredient> contents_STREAM_CODEC = Ingredient.CONTENTS_STREAM_CODEC;
            final Function<C, Ingredient> getter2 = SingleItemRecipe::input;
            final StreamCodec<RegistryFriendlyByteBuf, ItemStack> stream_CODEC = ItemStack.STREAM_CODEC;
            final Function<C, ItemStack> getter3 = SingleItemRecipe::result;
            Objects.requireNonNull(factory);
            this.streamCodec = (StreamCodec<RegistryFriendlyByteBuf, T>)StreamCodec.composite((StreamCodec<? super Object, String>)string_UTF8, (Function<T, String>)getter1, (StreamCodec<? super Object, Ingredient>)contents_STREAM_CODEC, (Function<T, Ingredient>)getter2, (StreamCodec<? super Object, ItemStack>)stream_CODEC, (Function<T, ItemStack>)getter3, factory::create);
        }
        
        @Override
        public MapCodec<T> codec() {
            return this.codec;
        }
        
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
            return this.streamCodec;
        }
    }
    
    @FunctionalInterface
    public interface Factory<T extends SingleItemRecipe>
    {
        T create(final String p0, final Ingredient p1, final ItemStack p2);
    }
}
