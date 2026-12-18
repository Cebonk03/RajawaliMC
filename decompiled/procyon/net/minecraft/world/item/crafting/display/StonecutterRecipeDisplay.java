// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

record StonecutterRecipeDisplay(SlotDisplay input, SlotDisplay result, SlotDisplay craftingStation) implements RecipeDisplay {
    public static final MapCodec<StonecutterRecipeDisplay> MAP_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, StonecutterRecipeDisplay> STREAM_CODEC;
    public static final Type<StonecutterRecipeDisplay> TYPE;
    
    @Override
    public Type<StonecutterRecipeDisplay> type() {
        return StonecutterRecipeDisplay.TYPE;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SlotDisplay.CODEC.fieldOf("input").forGetter(StonecutterRecipeDisplay::input), SlotDisplay.CODEC.fieldOf("result").forGetter(StonecutterRecipeDisplay::result), SlotDisplay.CODEC.fieldOf("crafting_station").forGetter(StonecutterRecipeDisplay::craftingStation)).apply(instance, StonecutterRecipeDisplay::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, StonecutterRecipeDisplay::input, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, StonecutterRecipeDisplay::result, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, StonecutterRecipeDisplay::craftingStation, StonecutterRecipeDisplay::new);
        TYPE = new Type<StonecutterRecipeDisplay>(StonecutterRecipeDisplay.MAP_CODEC, StonecutterRecipeDisplay.STREAM_CODEC);
    }
}
