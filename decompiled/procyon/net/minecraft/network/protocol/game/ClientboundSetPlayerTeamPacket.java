// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.ChatFormatting;
import net.minecraft.world.scores.Team;
import net.minecraft.network.chat.Component;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.scores.PlayerTeam;
import com.google.common.collect.ImmutableList;
import java.util.Optional;
import java.util.Collection;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundSetPlayerTeamPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSetPlayerTeamPacket> STREAM_CODEC;
    private static final int METHOD_ADD = 0;
    private static final int METHOD_REMOVE = 1;
    private static final int METHOD_CHANGE = 2;
    private static final int METHOD_JOIN = 3;
    private static final int METHOD_LEAVE = 4;
    private static final int MAX_VISIBILITY_LENGTH = 40;
    private static final int MAX_COLLISION_LENGTH = 40;
    private final int method;
    private final String name;
    private final Collection<String> players;
    private final Optional<Parameters> parameters;
    
    private ClientboundSetPlayerTeamPacket(final String name, final int method, final Optional<Parameters> parameters, final Collection<String> players) {
        this.name = name;
        this.method = method;
        this.parameters = parameters;
        this.players = (Collection<String>)ImmutableList.copyOf((Collection<?>)players);
    }
    
    public static ClientboundSetPlayerTeamPacket createAddOrModifyPacket(final PlayerTeam team, final boolean useAdd) {
        return new ClientboundSetPlayerTeamPacket(team.getName(), useAdd ? 0 : 2, Optional.of(new Parameters(team)), (Collection<String>)(useAdd ? team.getPlayers() : ImmutableList.of()));
    }
    
    public static ClientboundSetPlayerTeamPacket createRemovePacket(final PlayerTeam team) {
        return new ClientboundSetPlayerTeamPacket(team.getName(), 1, Optional.empty(), (Collection<String>)ImmutableList.of());
    }
    
    public static ClientboundSetPlayerTeamPacket createPlayerPacket(final PlayerTeam team, final String playerName, final Action action) {
        return new ClientboundSetPlayerTeamPacket(team.getName(), (action == Action.ADD) ? 3 : 4, Optional.empty(), ImmutableList.of(playerName));
    }
    
    public static ClientboundSetPlayerTeamPacket createMultiplePlayerPacket(final PlayerTeam team, final Collection<String> players, final Action action) {
        return new ClientboundSetPlayerTeamPacket(team.getName(), (action == Action.ADD) ? 3 : 4, Optional.empty(), players);
    }
    
    private ClientboundSetPlayerTeamPacket(final RegistryFriendlyByteBuf buffer) {
        this.name = buffer.readUtf();
        this.method = buffer.readByte();
        if (shouldHaveParameters(this.method)) {
            this.parameters = Optional.of(new Parameters(buffer));
        }
        else {
            this.parameters = Optional.empty();
        }
        if (shouldHavePlayerList(this.method)) {
            this.players = buffer.readList(FriendlyByteBuf::readUtf);
        }
        else {
            this.players = (Collection<String>)ImmutableList.of();
        }
    }
    
    private void write(final RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(this.name);
        buffer.writeByte(this.method);
        if (shouldHaveParameters(this.method)) {
            this.parameters.orElseThrow(() -> new IllegalStateException("Parameters not present, but method is" + this.method)).write(buffer);
        }
        if (shouldHavePlayerList(this.method)) {
            buffer.writeCollection(this.players, FriendlyByteBuf::writeUtf);
        }
    }
    
    private static boolean shouldHavePlayerList(final int method) {
        return method == 0 || method == 3 || method == 4;
    }
    
    private static boolean shouldHaveParameters(final int method) {
        return method == 0 || method == 2;
    }
    
    public Action getPlayerAction() {
        return switch (this.method) {
            case 0,  3 -> Action.ADD;
            default -> null;
            case 4 -> Action.REMOVE;
        };
    }
    
    public Action getTeamAction() {
        return switch (this.method) {
            case 0 -> Action.ADD;
            case 1 -> Action.REMOVE;
            default -> null;
        };
    }
    
    @Override
    public PacketType<ClientboundSetPlayerTeamPacket> type() {
        return GamePacketTypes.CLIENTBOUND_SET_PLAYER_TEAM;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleSetPlayerTeamPacket(this);
    }
    
    public String getName() {
        return this.name;
    }
    
    public Collection<String> getPlayers() {
        return this.players;
    }
    
    public Optional<Parameters> getParameters() {
        return this.parameters;
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundSetPlayerTeamPacket::write, ClientboundSetPlayerTeamPacket::new);
    }
    
    public enum Action
    {
        ADD, 
        REMOVE;
    }
    
    public static class Parameters
    {
        private final Component displayName;
        private final Component playerPrefix;
        private final Component playerSuffix;
        private final Team.Visibility nametagVisibility;
        private final Team.CollisionRule collisionRule;
        private final ChatFormatting color;
        private final int options;
        
        public Parameters(final PlayerTeam team) {
            this.displayName = team.getDisplayName();
            this.options = team.packOptions();
            this.nametagVisibility = team.getNameTagVisibility();
            this.collisionRule = team.getCollisionRule();
            this.color = team.getColor();
            this.playerPrefix = team.getPlayerPrefix();
            this.playerSuffix = team.getPlayerSuffix();
        }
        
        public Parameters(final RegistryFriendlyByteBuf buffer) {
            this.displayName = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer);
            this.options = buffer.readByte();
            this.nametagVisibility = Team.Visibility.STREAM_CODEC.decode(buffer);
            this.collisionRule = Team.CollisionRule.STREAM_CODEC.decode(buffer);
            this.color = buffer.readEnum(ChatFormatting.class);
            this.playerPrefix = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer);
            this.playerSuffix = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buffer);
        }
        
        public Component getDisplayName() {
            return this.displayName;
        }
        
        public int getOptions() {
            return this.options;
        }
        
        public ChatFormatting getColor() {
            return this.color;
        }
        
        public Team.Visibility getNametagVisibility() {
            return this.nametagVisibility;
        }
        
        public Team.CollisionRule getCollisionRule() {
            return this.collisionRule;
        }
        
        public Component getPlayerPrefix() {
            return this.playerPrefix;
        }
        
        public Component getPlayerSuffix() {
            return this.playerSuffix;
        }
        
        public void write(final RegistryFriendlyByteBuf buffer) {
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, this.displayName);
            buffer.writeByte(this.options);
            Team.Visibility.STREAM_CODEC.encode(buffer, this.nametagVisibility);
            Team.CollisionRule.STREAM_CODEC.encode(buffer, GlobalConfiguration.get().collisions.enablePlayerCollisions ? this.collisionRule : Team.CollisionRule.NEVER);
            buffer.writeEnum(this.color);
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, this.playerPrefix);
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buffer, this.playerSuffix);
        }
    }
}
