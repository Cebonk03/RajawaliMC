// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import java.util.List;

record ShapedCraftingRecipeDisplay(int width, int height, List<SlotDisplay> ingredients, SlotDisplay result, SlotDisplay craftingStation) implements RecipeDisplay {
    public static final MapCodec<ShapedCraftingRecipeDisplay> MAP_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ShapedCraftingRecipeDisplay> STREAM_CODEC;
    public static final Type<ShapedCraftingRecipeDisplay> TYPE;
    
    public ShapedCraftingRecipeDisplay {
        if (ingredients.size() != width * height) {
            throw new IllegalArgumentException("Invalid shaped recipe display contents");
        }
    }
    
    @Override
    public Type<ShapedCraftingRecipeDisplay> type() {
        return ShapedCraftingRecipeDisplay.TYPE;
    }
    
    @Override
    public boolean isEnabled(final FeatureFlagSet enabledFeatures) {
        return this.ingredients.stream().allMatch(slotDisplay -> slotDisplay.isEnabled(enabledFeatures)) && super.isEnabled(enabledFeatures);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("width").forGetter(ShapedCraftingRecipeDisplay::width), Codec.INT.fieldOf("height").forGetter(ShapedCraftingRecipeDisplay::height), SlotDisplay.CODEC.listOf().fieldOf("ingredients").forGetter(ShapedCraftingRecipeDisplay::ingredients), SlotDisplay.CODEC.fieldOf("result").forGetter(ShapedCraftingRecipeDisplay::result), SlotDisplay.CODEC.fieldOf("crafting_station").forGetter(ShapedCraftingRecipeDisplay::craftingStation)).apply(instance, ShapedCraftingRecipeDisplay::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ShapedCraftingRecipeDisplay::width, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ShapedCraftingRecipeDisplay::height, (StreamCodec<? super RegistryFriendlyByteBuf, List>)SlotDisplay.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, SlotDisplay, T3>)ByteBufCodecs.list()), ShapedCraftingRecipeDisplay::ingredients, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, ShapedCraftingRecipeDisplay::result, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, ShapedCraftingRecipeDisplay::craftingStation, ShapedCraftingRecipeDisplay::new);
        TYPE = new Type<ShapedCraftingRecipeDisplay>(ShapedCraftingRecipeDisplay.MAP_CODEC, ShapedCraftingRecipeDisplay.STREAM_CODEC);
    }
}
