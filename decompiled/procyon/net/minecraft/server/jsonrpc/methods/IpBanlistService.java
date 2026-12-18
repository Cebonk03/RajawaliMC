// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function4;
import java.util.Date;
import java.util.Objects;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import java.time.Instant;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import com.google.common.net.InetAddresses;
import java.util.Set;
import java.util.Optional;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import java.util.stream.Stream;
import java.util.Collection;
import net.minecraft.server.players.IpBanListEntry;
import java.util.function.Function;
import java.util.List;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;

public class IpBanlistService
{
    private static final String BAN_SOURCE = "Management server";
    
    public static List<IpBanDto> get(final MinecraftApi api) {
        return api.banListService().getIpBanEntries().stream().map((Function<? super IpBanListEntry, ?>)IpBan::from).map((Function<? super Object, ? extends IpBanDto>)IpBanDto::from).toList();
    }
    
    public static List<IpBanDto> add(final MinecraftApi api, final List<IncomingIpBanDto> ipBan, final ClientInfo client) {
        ipBan.stream().map(incomingIpBanDto -> banIp(api, incomingIpBanDto, client)).flatMap((Function<? super Object, ? extends Stream<?>>)Collection::stream).forEach(serverPlayer -> serverPlayer.connection.disconnect(Component.translatable("multiplayer.disconnect.ip_banned")));
        return get(api);
    }
    
    private static List<ServerPlayer> banIp(final MinecraftApi api, final IncomingIpBanDto ipBan, final ClientInfo client) {
        final IpBan ipBan2 = ipBan.toIpBan();
        if (ipBan2 != null) {
            return banIp(api, ipBan2, client);
        }
        if (ipBan.player().isPresent()) {
            final Optional<ServerPlayer> player = api.playerListService().getPlayer(ipBan.player().get().id(), ipBan.player().get().name());
            if (player.isPresent()) {
                return banIp(api, ipBan.toIpBan(player.get()), client);
            }
        }
        return List.of();
    }
    
    private static List<ServerPlayer> banIp(final MinecraftApi api, final IpBan ipBan, final ClientInfo client) {
        api.banListService().addIpBan(ipBan.toIpBanEntry(), client);
        return api.playerListService().getPlayersWithAddress(ipBan.ip());
    }
    
    public static List<IpBanDto> clear(final MinecraftApi api, final ClientInfo client) {
        api.banListService().clearIpBans(client);
        return get(api);
    }
    
    public static List<IpBanDto> remove(final MinecraftApi api, final List<String> ips, final ClientInfo client) {
        ips.forEach(string -> api.banListService().removeIpBan(string, client));
        return get(api);
    }
    
    public static List<IpBanDto> set(final MinecraftApi api, final List<IpBanDto> ipBans, final ClientInfo client) {
        final Set<IpBan> set = ipBans.stream().filter(ipBanDto -> InetAddresses.isInetAddress(ipBanDto.ip())).map((Function<? super Object, ?>)IpBanDto::toIpBan).collect((Collector<? super Object, ?, Set<IpBan>>)Collectors.toSet());
        final Set<IpBan> set2 = api.banListService().getIpBanEntries().stream().map((Function<? super IpBanListEntry, ?>)IpBan::from).collect((Collector<? super Object, ?, Set<IpBan>>)Collectors.toSet());
        set2.stream().filter(ipBan -> !set.contains(ipBan)).forEach(ipBan -> api.banListService().removeIpBan(ipBan.ip(), client));
        set.stream().filter(ipBan -> !set1.contains(ipBan)).forEach(ipBan -> api.banListService().addIpBan(ipBan.toIpBanEntry(), client));
        set.stream().filter(ipBan -> !set1.contains(ipBan)).flatMap(ipBan -> api.playerListService().getPlayersWithAddress(ipBan.ip()).stream()).forEach(serverPlayer -> serverPlayer.connection.disconnect(Component.translatable("multiplayer.disconnect.ip_banned")));
        return get(api);
    }
    
    record IncomingIpBanDto(Optional<PlayerDto> player, Optional<String> ip, Optional<String> reason, Optional<String> source, Optional<Instant> expires) {
        public static final MapCodec<IncomingIpBanDto> CODEC;
        
        IpBan toIpBan(final ServerPlayer player) {
            return new IpBan(player.getIpAddress(), this.reason().orElse(null), this.source().orElse("Management server"), this.expires());
        }
        
        IpBan toIpBan() {
            return (!this.ip().isEmpty() && InetAddresses.isInetAddress((String)this.ip().get())) ? new IpBan(this.ip().get(), this.reason().orElse(null), this.source().orElse("Management server"), this.expires()) : null;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(PlayerDto.CODEC.codec().optionalFieldOf("player").forGetter(IncomingIpBanDto::player), Codec.STRING.optionalFieldOf("ip").forGetter(IncomingIpBanDto::ip), Codec.STRING.optionalFieldOf("reason").forGetter(IncomingIpBanDto::reason), Codec.STRING.optionalFieldOf("source").forGetter(IncomingIpBanDto::source), ExtraCodecs.INSTANT_ISO8601.optionalFieldOf("expires").forGetter(IncomingIpBanDto::expires)).apply(instance, IncomingIpBanDto::new));
        }
    }
    
    record IpBan(String ip, String reason, String source, Optional<Instant> expires) {
        static IpBan from(final IpBanListEntry entry) {
            return new IpBan(Objects.requireNonNull(entry.getUser()), entry.getReason(), entry.getSource(), Optional.ofNullable(entry.getExpires()).map((Function<? super Date, ? extends Instant>)Date::toInstant));
        }
        
        IpBanListEntry toIpBanEntry() {
            return new IpBanListEntry(this.ip(), null, this.source(), this.expires().map((Function<? super Instant, ? extends Date>)Date::from).orElse(null), this.reason());
        }
    }
    
    record IpBanDto(String ip, Optional<String> reason, Optional<String> source, Optional<Instant> expires) {
        public static final MapCodec<IpBanDto> CODEC;
        
        private static IpBanDto from(final IpBan ipBan) {
            return new IpBanDto(ipBan.ip(), Optional.ofNullable(ipBan.reason()), Optional.of(ipBan.source()), ipBan.expires());
        }
        
        public static IpBanDto from(final IpBanListEntry entry) {
            return from(IpBan.from(entry));
        }
        
        private IpBan toIpBan() {
            return new IpBan(this.ip(), this.reason().orElse(null), this.source().orElse("Management server"), this.expires());
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("ip").forGetter(IpBanDto::ip), Codec.STRING.optionalFieldOf("reason").forGetter(IpBanDto::reason), Codec.STRING.optionalFieldOf("source").forGetter(IpBanDto::source), ExtraCodecs.INSTANT_ISO8601.optionalFieldOf("expires").forGetter(IpBanDto::expires)).apply(instance, IpBanDto::new));
        }
    }
}
