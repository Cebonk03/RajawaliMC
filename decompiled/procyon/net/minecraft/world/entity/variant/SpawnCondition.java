// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.variant;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

public interface SpawnCondition extends PriorityProvider.SelectorCondition<SpawnContext>
{
    public static final Codec<SpawnCondition> CODEC = BuiltInRegistries.SPAWN_CONDITION_TYPE.byNameCodec().dispatch((Function<? super SpawnCondition, ? extends MapCodec<? extends SpawnCondition>>)SpawnCondition::codec, mapCodec -> mapCodec);
    
    MapCodec<? extends SpawnCondition> codec();
}
