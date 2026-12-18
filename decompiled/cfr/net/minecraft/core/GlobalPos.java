/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record GlobalPos(ResourceKey<Level> dimension, BlockPos pos) {
    public static final MapCodec<GlobalPos> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)Level.RESOURCE_KEY_CODEC.fieldOf("dimension")).forGetter(GlobalPos::dimension), ((MapCodec)BlockPos.CODEC.fieldOf("pos")).forGetter(GlobalPos::pos)).apply((Applicative<GlobalPos, ?>)instance, GlobalPos::of));
    public static final Codec<GlobalPos> CODEC = MAP_CODEC.codec();
    public static final StreamCodec<ByteBuf, GlobalPos> STREAM_CODEC = StreamCodec.composite(ResourceKey.streamCodec(Registries.DIMENSION), GlobalPos::dimension, BlockPos.STREAM_CODEC, GlobalPos::pos, GlobalPos::of);
    private static transient /* synthetic */ String cHLoztCGCt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof GlobalPos)) return false;
        GlobalPos globalPos = (GlobalPos)obj;
        if (!this.dimension.equals(globalPos.dimension)) return false;
        if (!this.pos.equals(globalPos.pos)) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return this.dimension.hashCode() * 31 + this.pos.hashCode();
    }

    public static GlobalPos of(ResourceKey<Level> dimension, BlockPos pos) {
        return new GlobalPos(dimension, pos);
    }

    @Override
    public String toString() {
        return String.valueOf(this.dimension) + " " + String.valueOf(this.pos);
    }

    public boolean isCloseEnough(ResourceKey<Level> dimension, BlockPos pos, int maxDistance) {
        return this.dimension.equals(dimension) && this.pos.distChessboard(pos) <= maxDistance;
    }
}

