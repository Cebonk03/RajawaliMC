// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

public interface PositionSourceType<T extends PositionSource>
{
    public static final PositionSourceType<BlockPositionSource> BLOCK = register("block", new BlockPositionSource.Type());
    public static final PositionSourceType<EntityPositionSource> ENTITY = register("entity", new EntityPositionSource.Type());
    
    MapCodec<T> codec();
    
    StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec();
    
    default <S extends PositionSourceType<T>, T extends PositionSource> S register(final String id, final S type) {
        return Registry.register(BuiltInRegistries.POSITION_SOURCE_TYPE, id, type);
    }
}
