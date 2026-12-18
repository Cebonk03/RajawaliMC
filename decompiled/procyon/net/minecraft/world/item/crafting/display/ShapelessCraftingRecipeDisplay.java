// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import java.util.List;

record ShapelessCraftingRecipeDisplay(List<SlotDisplay> ingredients, SlotDisplay result, SlotDisplay craftingStation) implements RecipeDisplay {
    public static final MapCodec<ShapelessCraftingRecipeDisplay> MAP_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessCraftingRecipeDisplay> STREAM_CODEC;
    public static final Type<ShapelessCraftingRecipeDisplay> TYPE;
    
    @Override
    public Type<ShapelessCraftingRecipeDisplay> type() {
        return ShapelessCraftingRecipeDisplay.TYPE;
    }
    
    @Override
    public boolean isEnabled(final FeatureFlagSet enabledFeatures) {
        return this.ingredients.stream().allMatch(display -> display.isEnabled(enabledFeatures)) && super.isEnabled(enabledFeatures);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SlotDisplay.CODEC.listOf().fieldOf("ingredients").forGetter(ShapelessCraftingRecipeDisplay::ingredients), SlotDisplay.CODEC.fieldOf("result").forGetter(ShapelessCraftingRecipeDisplay::result), SlotDisplay.CODEC.fieldOf("crafting_station").forGetter(ShapelessCraftingRecipeDisplay::craftingStation)).apply(instance, ShapelessCraftingRecipeDisplay::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, List>)SlotDisplay.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, SlotDisplay, T1>)ByteBufCodecs.list()), ShapelessCraftingRecipeDisplay::ingredients, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, ShapelessCraftingRecipeDisplay::result, (StreamCodec<? super RegistryFriendlyByteBuf, SlotDisplay>)SlotDisplay.STREAM_CODEC, ShapelessCraftingRecipeDisplay::craftingStation, ShapelessCraftingRecipeDisplay::new);
        TYPE = new Type<ShapelessCraftingRecipeDisplay>(ShapelessCraftingRecipeDisplay.MAP_CODEC, ShapelessCraftingRecipeDisplay.STREAM_CODEC);
    }
}
