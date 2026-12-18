// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import net.minecraft.server.players.StoredUserEntry;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Set;
import java.util.Iterator;
import net.minecraft.server.players.UserWhiteListEntry;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.Util;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import java.util.List;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;

public class AllowlistService
{
    public static List<PlayerDto> get(final MinecraftApi api) {
        return api.allowListService().getEntries().stream().filter(userWhiteListEntry -> userWhiteListEntry.getUser() != null).map(userWhiteListEntry -> PlayerDto.from(userWhiteListEntry.getUser())).toList();
    }
    
    public static List<PlayerDto> add(final MinecraftApi api, final List<PlayerDto> players, final ClientInfo client) {
        final List<CompletableFuture<Optional<NameAndId>>> list = players.stream().map(playerDto -> api.playerListService().getUser(playerDto.id(), playerDto.name())).toList();
        for (final Optional<NameAndId> optional : Util.sequence((List<? extends CompletableFuture<Object>>)list).join()) {
            optional.ifPresent(nameAndId -> api.allowListService().add(new UserWhiteListEntry(nameAndId), client));
        }
        return get(api);
    }
    
    public static List<PlayerDto> clear(final MinecraftApi api, final ClientInfo client) {
        api.allowListService().clear(client);
        return get(api);
    }
    
    public static List<PlayerDto> remove(final MinecraftApi api, final List<PlayerDto> players, final ClientInfo client) {
        final List<CompletableFuture<Optional<NameAndId>>> list = players.stream().map(playerDto -> api.playerListService().getUser(playerDto.id(), playerDto.name())).toList();
        for (final Optional<NameAndId> optional : Util.sequence((List<? extends CompletableFuture<Object>>)list).join()) {
            optional.ifPresent(nameAndId -> api.allowListService().remove(nameAndId, client));
        }
        api.allowListService().kickUnlistedPlayers(client);
        return get(api);
    }
    
    public static List<PlayerDto> set(final MinecraftApi api, final List<PlayerDto> players, final ClientInfo client) {
        final List<CompletableFuture<Optional<NameAndId>>> list = players.stream().map(playerDto -> api.playerListService().getUser(playerDto.id(), playerDto.name())).toList();
        final Set<NameAndId> set = Util.sequence((List<? extends CompletableFuture<Object>>)list).join().stream().flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).collect((Collector<? super Object, ?, Set<NameAndId>>)Collectors.toSet());
        final Set<NameAndId> set2 = api.allowListService().getEntries().stream().map((Function<? super UserWhiteListEntry, ?>)StoredUserEntry::getUser).collect((Collector<? super Object, ?, Set<NameAndId>>)Collectors.toSet());
        set2.stream().filter(nameAndId -> !set.contains(nameAndId)).forEach(nameAndId -> api.allowListService().remove(nameAndId, client));
        set.stream().filter(nameAndId -> !set1.contains(nameAndId)).forEach(nameAndId -> api.allowListService().add(new UserWhiteListEntry(nameAndId), client));
        api.allowListService().kickUnlistedPlayers(client);
        return get(api);
    }
}
