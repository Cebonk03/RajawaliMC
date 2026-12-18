// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import com.mojang.datafixers.Products;
import io.netty.buffer.ByteBuf;
import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import java.util.Objects;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public abstract class AbstractCookingRecipe extends SingleItemRecipe
{
    private final CookingBookCategory category;
    private final float experience;
    private final int cookingTime;
    
    public AbstractCookingRecipe(final String group, final CookingBookCategory category, final Ingredient input, final ItemStack result, final float experience, final int cookingTime) {
        super(group, input, result);
        this.category = category;
        this.experience = experience;
        this.cookingTime = cookingTime;
    }
    
    @Override
    public abstract RecipeSerializer<? extends AbstractCookingRecipe> getSerializer();
    
    @Override
    public abstract RecipeType<? extends AbstractCookingRecipe> getType();
    
    public float experience() {
        return this.experience;
    }
    
    public int cookingTime() {
        return this.cookingTime;
    }
    
    public CookingBookCategory category() {
        return this.category;
    }
    
    protected abstract Item furnaceIcon();
    
    @Override
    public List<RecipeDisplay> display() {
        return (List<RecipeDisplay>)List.of(new FurnaceRecipeDisplay(this.input().display(), SlotDisplay.AnyFuel.INSTANCE, new SlotDisplay.ItemStackSlotDisplay(this.result()), new SlotDisplay.ItemSlotDisplay(this.furnaceIcon()), this.cookingTime, this.experience));
    }
    
    public static class Serializer<T extends AbstractCookingRecipe> implements RecipeSerializer<T>
    {
        private final MapCodec<T> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;
        
        public Serializer(final Factory<T> factory, final int defaultCookingTime) {
            this.codec = RecordCodecBuilder.mapCodec(instance -> {
                instance.group(Codec.STRING.optionalFieldOf("group", "").forGetter(SingleItemRecipe::group), CookingBookCategory.CODEC.fieldOf("category").orElse(CookingBookCategory.MISC).forGetter(AbstractCookingRecipe::category), Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleItemRecipe::input), ItemStack.STRICT_SINGLE_ITEM_CODEC.fieldOf("result").forGetter(SingleItemRecipe::result), Codec.FLOAT.fieldOf("experience").orElse(0.0f).forGetter(AbstractCookingRecipe::experience), Codec.INT.fieldOf("cookingtime").orElse(defaultCookingTime).forGetter(AbstractCookingRecipe::cookingTime));
                Objects.requireNonNull(factory);
                final Products.P6 p;
                return p.apply(instance, factory::create);
            });
            final StreamCodec<ByteBuf, String> string_UTF8 = ByteBufCodecs.STRING_UTF8;
            final Function<C, String> getter1 = SingleItemRecipe::group;
            final StreamCodec<ByteBuf, CookingBookCategory> stream_CODEC = CookingBookCategory.STREAM_CODEC;
            final Function<C, CookingBookCategory> getter2 = AbstractCookingRecipe::category;
            final StreamCodec<RegistryFriendlyByteBuf, Ingredient> contents_STREAM_CODEC = Ingredient.CONTENTS_STREAM_CODEC;
            final Function<C, Ingredient> getter3 = SingleItemRecipe::input;
            final StreamCodec<RegistryFriendlyByteBuf, ItemStack> stream_CODEC2 = ItemStack.STREAM_CODEC;
            final Function<C, ItemStack> getter4 = SingleItemRecipe::result;
            final StreamCodec<ByteBuf, Float> float1 = ByteBufCodecs.FLOAT;
            final Function<C, Float> getter5 = AbstractCookingRecipe::experience;
            final StreamCodec<ByteBuf, Integer> int1 = ByteBufCodecs.INT;
            final Function<C, Integer> getter6 = AbstractCookingRecipe::cookingTime;
            Objects.requireNonNull(factory);
            this.streamCodec = (StreamCodec<RegistryFriendlyByteBuf, T>)StreamCodec.composite((StreamCodec<? super Object, String>)string_UTF8, (Function<T, String>)getter1, (StreamCodec<? super Object, CookingBookCategory>)stream_CODEC, (Function<T, CookingBookCategory>)getter2, (StreamCodec<? super Object, Ingredient>)contents_STREAM_CODEC, (Function<T, Ingredient>)getter3, (StreamCodec<? super Object, ItemStack>)stream_CODEC2, (Function<T, ItemStack>)getter4, (StreamCodec<? super Object, Float>)float1, (Function<T, Float>)getter5, (StreamCodec<? super Object, Integer>)int1, (Function<T, Integer>)getter6, factory::create);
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
    public interface Factory<T extends AbstractCookingRecipe>
    {
        T create(final String p0, final CookingBookCategory p1, final Ingredient p2, final ItemStack p3, final float p4, final int p5);
    }
}
