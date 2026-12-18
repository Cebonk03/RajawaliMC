// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

record FurnaceRecipeDisplay(SlotDisplay ingredient, SlotDisplay fuel, SlotDisplay result, SlotDisplay craftingStation, int duration, float experience) implements RecipeDisplay {
    public static final MapCodec<FurnaceRecipeDisplay> MAP_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, FurnaceRecipeDisplay> STREAM_CODEC;
    public static final Type<FurnaceRecipeDisplay> TYPE;
    
    @Override
    public Type<FurnaceRecipeDisplay> type() {
        return FurnaceRecipeDisplay.TYPE;
    }
    
    @Override
    public boolean isEnabled(final FeatureFlagSet enabledFeatures) {
        return this.ingredient.isEnabled(enabledFeatures) && this.fuel().isEnabled(enabledFeatures) && super.isEnabled(enabledFeatures);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SlotDisplay.CODEC.fieldOf("ingredient").forGetter(FurnaceRecipeDisplay::ingredient), SlotDisplay.CODEC.fieldOf("fuel").forGetter(FurnaceRecipeDisplay::fuel), SlotDisplay.CODEC.fieldOf("result").forGetter(FurnaceRecipeDisplay::result), SlotDisplay.CODEC.fieldOf("crafting_station").forGetter(FurnaceRecipeDisplay::craftingStation), Codec.INT.fieldOf("duration").forGetter(FurnaceRecipeDisplay::duration), Codec.FLOAT.fieldOf("experience").forGetter(FurnaceRecipeDisplay::experience)).apply(instance, FurnaceRecipeDisplay::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, FurnaceRecipeDisplay::ingredient, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, FurnaceRecipeDisplay::fuel, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, FurnaceRecipeDisplay::result, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, FurnaceRecipeDisplay::craftingStation, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, FurnaceRecipeDisplay::duration, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, FurnaceRecipeDisplay::experience, FurnaceRecipeDisplay::new);
        TYPE = new Type<FurnaceRecipeDisplay>(FurnaceRecipeDisplay.MAP_CODEC, FurnaceRecipeDisplay.STREAM_CODEC);
    }
}
