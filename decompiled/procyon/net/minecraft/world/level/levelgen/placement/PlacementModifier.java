// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.Codec;

public abstract class PlacementModifier
{
    public static final Codec<PlacementModifier> CODEC;
    
    public abstract Stream<BlockPos> getPositions(final PlacementContext p0, final RandomSource p1, final BlockPos p2);
    
    public abstract PlacementModifierType<?> type();
    
    static {
        CODEC = BuiltInRegistries.PLACEMENT_MODIFIER_TYPE.byNameCodec().dispatch((Function<? super PlacementModifier, ? extends PlacementModifierType<?>>)PlacementModifier::type, (Function<? super PlacementModifierType<?>, ? extends MapCodec<? extends PlacementModifier>>)PlacementModifierType::codec);
    }
}
