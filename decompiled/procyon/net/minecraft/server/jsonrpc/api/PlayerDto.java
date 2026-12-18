// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.api;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.MapCodec;
import java.util.UUID;
import java.util.Optional;

record PlayerDto(Optional<UUID> id, Optional<String> name) {
    public static final MapCodec<PlayerDto> CODEC;
    
    public static PlayerDto from(final GameProfile profile) {
        return new PlayerDto(Optional.of(profile.id()), Optional.of(profile.name()));
    }
    
    public static PlayerDto from(final NameAndId nameAndId) {
        return new PlayerDto(Optional.of(nameAndId.id()), Optional.of(nameAndId.name()));
    }
    
    public static PlayerDto from(final ServerPlayer player) {
        final GameProfile gameProfile = player.getGameProfile();
        return from(gameProfile);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(UUIDUtil.STRING_CODEC.optionalFieldOf("id").forGetter(PlayerDto::id), Codec.STRING.optionalFieldOf("name").forGetter(PlayerDto::name)).apply(instance, PlayerDto::new));
    }
}
