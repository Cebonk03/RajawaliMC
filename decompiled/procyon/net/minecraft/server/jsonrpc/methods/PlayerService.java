// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import java.util.Iterator;
import java.util.Optional;
import java.util.ArrayList;
import java.util.function.Function;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import java.util.List;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.network.chat.Component;

public class PlayerService
{
    private static final Component DEFAULT_KICK_MESSAGE;
    
    public static List<PlayerDto> get(final MinecraftApi api) {
        return api.playerListService().getPlayers().stream().map((Function<? super Object, ? extends PlayerDto>)PlayerDto::from).toList();
    }
    
    public static List<PlayerDto> kick(final MinecraftApi api, final List<KickDto> kicks, final ClientInfo client) {
        final List<PlayerDto> list = new ArrayList<PlayerDto>();
        for (final KickDto kickDto : kicks) {
            final ServerPlayer serverPlayer = getServerPlayer(api, kickDto.player());
            if (serverPlayer != null) {
                api.playerListService().remove(serverPlayer, client);
                serverPlayer.connection.disconnect(kickDto.message.flatMap((Function<? super Message, ? extends Optional<? extends Component>>)Message::asComponent).orElse(PlayerService.DEFAULT_KICK_MESSAGE));
                list.add(kickDto.player());
            }
        }
        return list;
    }
    
    private static ServerPlayer getServerPlayer(final MinecraftApi api, final PlayerDto player) {
        if (player.id().isPresent()) {
            return api.playerListService().getPlayer(player.id().get());
        }
        return player.name().isPresent() ? api.playerListService().getPlayerByName(player.name().get()) : null;
    }
    
    static {
        DEFAULT_KICK_MESSAGE = Component.translatable("multiplayer.disconnect.kicked");
    }
    
    record KickDto(PlayerDto player, Optional<Message> message) {
        public static final MapCodec<KickDto> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(PlayerDto.CODEC.codec().fieldOf("player").forGetter(KickDto::player), Message.CODEC.optionalFieldOf("message").forGetter(KickDto::message)).apply(instance, KickDto::new));
        }
    }
}
