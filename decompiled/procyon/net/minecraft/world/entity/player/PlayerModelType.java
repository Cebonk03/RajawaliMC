// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.Objects;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum PlayerModelType implements StringRepresentable
{
    SLIM("slim", "slim"), 
    WIDE("wide", "default");
    
    public static final Codec<PlayerModelType> CODEC;
    private static final Function<String, PlayerModelType> NAME_LOOKUP;
    public static final StreamCodec<ByteBuf, PlayerModelType> STREAM_CODEC;
    private final String id;
    private final String legacyServicesId;
    
    private PlayerModelType(final String id, final String legacyServicesId) {
        this.id = id;
        this.legacyServicesId = legacyServicesId;
    }
    
    public static PlayerModelType byLegacyServicesName(final String name) {
        return Objects.requireNonNullElse(PlayerModelType.NAME_LOOKUP.apply(name), PlayerModelType.WIDE);
    }
    
    @Override
    public String getSerializedName() {
        return this.id;
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(PlayerModelType::values);
        NAME_LOOKUP = StringRepresentable.createNameLookup(values(), playerModelType -> playerModelType.legacyServicesId);
        STREAM_CODEC = ByteBufCodecs.BOOL.map(_boolean -> _boolean ? PlayerModelType.SLIM : PlayerModelType.WIDE, playerModelType -> playerModelType == PlayerModelType.SLIM);
    }
}
