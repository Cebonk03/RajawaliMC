// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import java.util.Date;
import java.time.Instant;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Set;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.level.ServerPlayer;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.Util;
import java.util.Objects;
import net.minecraft.server.players.UserBanListEntry;
import java.util.function.Function;
import java.util.List;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;

public class BanlistService
{
    private static final String BAN_SOURCE = "Management server";
    
    public static List<UserBanDto> get(final MinecraftApi api) {
        return api.banListService().getUserBanEntries().stream().filter(userBanListEntry -> userBanListEntry.getUser() != null).map((Function<? super UserBanListEntry, ?>)UserBan::from).map((Function<? super Object, ? extends UserBanDto>)UserBanDto::from).toList();
    }
    
    public static List<UserBanDto> add(final MinecraftApi api, final List<UserBanDto> users, final ClientInfo client) {
        final List<CompletableFuture<Optional<UserBan>>> list = users.stream().map(userBanDto -> api.playerListService().getUser(userBanDto.player().id(), userBanDto.player().name()).thenApply(optional1 -> {
            Objects.requireNonNull(userBanDto);
            return optional1.map(userBanDto::toUserBan);
        })).toList();
        for (final Optional<UserBan> optional : Util.sequence((List<? extends CompletableFuture<Object>>)list).join()) {
            if (!optional.isEmpty()) {
                final UserBan userBan = optional.get();
                api.banListService().addUserBan(userBan.toBanEntry(), client);
                final ServerPlayer player = api.playerListService().getPlayer(optional.get().player().id());
                if (player == null) {
                    continue;
                }
                player.connection.disconnect(Component.translatable("multiplayer.disconnect.banned"));
            }
        }
        return get(api);
    }
    
    public static List<UserBanDto> clear(final MinecraftApi api, final ClientInfo client) {
        api.banListService().clearUserBans(client);
        return get(api);
    }
    
    public static List<UserBanDto> remove(final MinecraftApi api, final List<PlayerDto> players, final ClientInfo client) {
        final List<CompletableFuture<Optional<NameAndId>>> list = players.stream().map(playerDto -> api.playerListService().getUser(playerDto.id(), playerDto.name())).toList();
        for (final Optional<NameAndId> optional : Util.sequence((List<? extends CompletableFuture<Object>>)list).join()) {
            if (!optional.isEmpty()) {
                api.banListService().removeUserBan(optional.get(), client);
            }
        }
        return get(api);
    }
    
    public static List<UserBanDto> set(final MinecraftApi api, final List<UserBanDto> users, final ClientInfo client) {
        final List<CompletableFuture<Optional<UserBan>>> list = users.stream().map(userBanDto -> api.playerListService().getUser(userBanDto.player().id(), userBanDto.player().name()).thenApply(optional -> {
            Objects.requireNonNull(userBanDto);
            return optional.map(userBanDto::toUserBan);
        })).toList();
        final Set<UserBan> set = Util.sequence((List<? extends CompletableFuture<Object>>)list).join().stream().flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).collect((Collector<? super Object, ?, Set<UserBan>>)Collectors.toSet());
        final Set<UserBan> set2 = api.banListService().getUserBanEntries().stream().filter(userBanListEntry -> userBanListEntry.getUser() != null).map((Function<? super UserBanListEntry, ?>)UserBan::from).collect((Collector<? super Object, ?, Set<UserBan>>)Collectors.toSet());
        set2.stream().filter(userBan -> !set.contains(userBan)).forEach(userBan -> api.banListService().removeUserBan(userBan.player(), client));
        set.stream().filter(userBan -> !set1.contains(userBan)).forEach(userBan -> {
            api.banListService().addUserBan(userBan.toBanEntry(), client);
            final ServerPlayer player = api.playerListService().getPlayer(userBan.player().id());
            if (player != null) {
                player.connection.disconnect(Component.translatable("multiplayer.disconnect.banned"));
            }
            return;
        });
        return get(api);
    }
    
    record UserBan(NameAndId player, String reason, String source, Optional<Instant> expires) {
        static UserBan from(final UserBanListEntry entry) {
            return new UserBan(Objects.requireNonNull(entry.getUser()), entry.getReason(), entry.getSource(), Optional.ofNullable(entry.getExpires()).map((Function<? super Date, ? extends Instant>)Date::toInstant));
        }
        
        UserBanListEntry toBanEntry() {
            return new UserBanListEntry(new NameAndId(this.player().id(), this.player().name()), null, this.source(), this.expires().map((Function<? super Instant, ? extends Date>)Date::from).orElse(null), this.reason());
        }
    }
    
    record UserBanDto(PlayerDto player, Optional<String> reason, Optional<String> source, Optional<Instant> expires) {
        public static final MapCodec<UserBanDto> CODEC;
        
        private static UserBanDto from(final UserBan user) {
            return new UserBanDto(PlayerDto.from(user.player()), Optional.ofNullable(user.reason()), Optional.of(user.source()), user.expires());
        }
        
        public static UserBanDto from(final UserBanListEntry entry) {
            return from(UserBan.from(entry));
        }
        
        private UserBan toUserBan(final NameAndId nameAndId) {
            return new UserBan(nameAndId, this.reason().orElse(null), this.source().orElse("Management server"), this.expires());
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(PlayerDto.CODEC.codec().fieldOf("player").forGetter(UserBanDto::player), Codec.STRING.optionalFieldOf("reason").forGetter(UserBanDto::reason), Codec.STRING.optionalFieldOf("source").forGetter(UserBanDto::source), ExtraCodecs.INSTANT_ISO8601.optionalFieldOf("expires").forGetter(UserBanDto::expires)).apply(instance, UserBanDto::new));
        }
    }
}
