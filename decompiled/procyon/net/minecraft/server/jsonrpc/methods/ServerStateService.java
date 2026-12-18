// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import java.util.Optional;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.server.level.ServerPlayer;
import java.util.Iterator;
import java.util.UUID;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;

public class ServerStateService
{
    public static ServerState status(final MinecraftApi api) {
        return api.serverStateService().isReady() ? new ServerState(true, PlayerService.get(api), ServerStatus.Version.current()) : ServerState.NOT_STARTED;
    }
    
    public static boolean save(final MinecraftApi api, final boolean flush, final ClientInfo client) {
        return api.serverStateService().saveEverything(true, flush, true, client);
    }
    
    public static boolean stop(final MinecraftApi api, final ClientInfo client) {
        api.submit(() -> api.serverStateService().halt(false, client));
        return true;
    }
    
    public static boolean systemMessage(final MinecraftApi api, final SystemMessage message, final ClientInfo client) {
        final Component component = message.message().asComponent().orElse(null);
        if (component == null) {
            return false;
        }
        if (message.receivingPlayers().isPresent()) {
            if (message.receivingPlayers().get().isEmpty()) {
                return false;
            }
            for (final PlayerDto playerDto : message.receivingPlayers().get()) {
                ServerPlayer player;
                if (playerDto.id().isPresent()) {
                    player = api.playerListService().getPlayer(playerDto.id().get());
                }
                else {
                    if (!playerDto.name().isPresent()) {
                        continue;
                    }
                    player = api.playerListService().getPlayerByName(playerDto.name().get());
                }
                if (player != null) {
                    player.sendSystemMessage(component, message.overlay());
                }
            }
        }
        else {
            api.serverStateService().broadcastSystemMessage(component, message.overlay(), client);
        }
        return true;
    }
    
    record ServerState(boolean started, List<PlayerDto> players, ServerStatus.Version version) {
        public static final Codec<ServerState> CODEC;
        public static final ServerState NOT_STARTED;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.BOOL.fieldOf("started").forGetter(ServerState::started), PlayerDto.CODEC.codec().listOf().lenientOptionalFieldOf("players", List.of()).forGetter(ServerState::players), ServerStatus.Version.CODEC.fieldOf("version").forGetter(ServerState::version)).apply(instance, ServerState::new));
            NOT_STARTED = new ServerState(false, List.of(), ServerStatus.Version.current());
        }
    }
    
    record SystemMessage(Message message, boolean overlay, Optional<List<PlayerDto>> receivingPlayers) {
        public static final Codec<SystemMessage> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Message.CODEC.fieldOf("message").forGetter(SystemMessage::message), Codec.BOOL.fieldOf("overlay").forGetter(SystemMessage::overlay), PlayerDto.CODEC.codec().listOf().lenientOptionalFieldOf("receivingPlayers").forGetter(SystemMessage::receivingPlayers)).apply(instance, SystemMessage::new));
        }
    }
}
