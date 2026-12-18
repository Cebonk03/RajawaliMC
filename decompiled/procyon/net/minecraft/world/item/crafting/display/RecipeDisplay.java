// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting.display;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

public interface RecipeDisplay
{
    public static final Codec<RecipeDisplay> CODEC = BuiltInRegistries.RECIPE_DISPLAY.byNameCodec().dispatch((Function<? super RecipeDisplay, ? extends Type<?>>)RecipeDisplay::type, (Function<? super Type<?>, ? extends MapCodec<? extends RecipeDisplay>>)Type::codec);
    public static final StreamCodec<RegistryFriendlyByteBuf, RecipeDisplay> STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.RECIPE_DISPLAY).dispatch((Function<? super RecipeDisplay, ?>)RecipeDisplay::type, (Function<? super Object, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends RecipeDisplay>>)Type::streamCodec);
    
    SlotDisplay result();
    
    SlotDisplay craftingStation();
    
    Type<? extends RecipeDisplay> type();
    
    default boolean isEnabled(final FeatureFlagSet enabledFeatures) {
        return this.result().isEnabled(enabledFeatures) && this.craftingStation().isEnabled(enabledFeatures);
    }
    
    record Type<T extends RecipeDisplay>(MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {}
}
