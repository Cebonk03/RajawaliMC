// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.GlobalPos;
import java.util.Optional;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.core.Holder;

record CommonPlayerSpawnInfo(Holder<DimensionType> dimensionType, ResourceKey<Level> dimension, long seed, GameType gameType, GameType previousGameType, boolean isDebug, boolean isFlat, Optional<GlobalPos> lastDeathLocation, int portalCooldown, int seaLevel) {
    public CommonPlayerSpawnInfo(final RegistryFriendlyByteBuf buffer) {
        this(DimensionType.STREAM_CODEC.decode(buffer), buffer.readResourceKey((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION), buffer.readLong(), GameType.byId(buffer.readByte()), GameType.byNullableId(buffer.readByte()), buffer.readBoolean(), buffer.readBoolean(), buffer.readOptional(FriendlyByteBuf::readGlobalPos), buffer.readVarInt(), buffer.readVarInt());
    }
    
    public void write(final RegistryFriendlyByteBuf buffer) {
        DimensionType.STREAM_CODEC.encode(buffer, this.dimensionType);
        buffer.writeResourceKey(this.dimension);
        buffer.writeLong(this.seed);
        buffer.writeByte(this.gameType.getId());
        buffer.writeByte(GameType.getNullableId(this.previousGameType));
        buffer.writeBoolean(this.isDebug);
        buffer.writeBoolean(this.isFlat);
        buffer.writeOptional(this.lastDeathLocation, FriendlyByteBuf::writeGlobalPos);
        buffer.writeVarInt(this.portalCooldown);
        buffer.writeVarInt(this.seaLevel);
    }
}
