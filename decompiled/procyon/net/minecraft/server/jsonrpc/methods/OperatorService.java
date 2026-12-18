// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import com.mojang.serialization.MapCodec;
import net.minecraft.server.permissions.PermissionLevel;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Set;
import java.util.Iterator;
import net.minecraft.server.players.NameAndId;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.util.Util;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.players.ServerOpListEntry;
import java.util.function.Function;
import java.util.List;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;

public class OperatorService
{
    public static List<OperatorDto> get(final MinecraftApi api) {
        return api.operatorListService().getEntries().stream().filter(serverOpListEntry -> serverOpListEntry.getUser() != null).map((Function<? super ServerOpListEntry, ? extends OperatorDto>)OperatorDto::from).toList();
    }
    
    public static List<OperatorDto> clear(final MinecraftApi api, final ClientInfo client) {
        api.operatorListService().clear(client);
        return get(api);
    }
    
    public static List<OperatorDto> remove(final MinecraftApi api, final List<PlayerDto> players, final ClientInfo client) {
        final List<CompletableFuture<Optional<NameAndId>>> list = players.stream().map(playerDto -> api.playerListService().getUser(playerDto.id(), playerDto.name())).toList();
        for (final Optional<NameAndId> optional : Util.sequence((List<? extends CompletableFuture<Object>>)list).join()) {
            optional.ifPresent(nameAndId -> api.operatorListService().deop(nameAndId, client));
        }
        return get(api);
    }
    
    public static List<OperatorDto> add(final MinecraftApi api, final List<OperatorDto> operators, final ClientInfo client) {
        final List<CompletableFuture<Optional<Op>>> list = operators.stream().map(operatorDto -> api.playerListService().getUser(operatorDto.player().id(), operatorDto.player().name()).thenApply(optional1 -> optional1.map(nameAndId -> new Op(nameAndId, operatorDto.permissionLevel(), operatorDto.bypassesPlayerLimit())))).toList();
        for (final Optional<Op> optional : Util.sequence((List<? extends CompletableFuture<Object>>)list).join()) {
            optional.ifPresent(op -> api.operatorListService().op(op.user(), op.permissionLevel(), op.bypassesPlayerLimit(), client));
        }
        return get(api);
    }
    
    public static List<OperatorDto> set(final MinecraftApi api, final List<OperatorDto> operators, final ClientInfo client) {
        final List<CompletableFuture<Optional<Op>>> list = operators.stream().map(operatorDto -> api.playerListService().getUser(operatorDto.player().id(), operatorDto.player().name()).thenApply(optional -> optional.map(nameAndId -> new Op(nameAndId, operatorDto.permissionLevel(), operatorDto.bypassesPlayerLimit())))).toList();
        final Set<Op> set = Util.sequence((List<? extends CompletableFuture<Object>>)list).join().stream().flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).collect((Collector<? super Object, ?, Set<Op>>)Collectors.toSet());
        final Set<Op> set2 = api.operatorListService().getEntries().stream().filter(serverOpListEntry -> serverOpListEntry.getUser() != null).map(serverOpListEntry -> new Op(serverOpListEntry.getUser(), Optional.of(serverOpListEntry.permissions().level()), Optional.of(serverOpListEntry.getBypassesPlayerLimit()))).collect((Collector<? super Object, ?, Set<Op>>)Collectors.toSet());
        set2.stream().filter(op -> !set.contains(op)).forEach(op -> api.operatorListService().deop(op.user(), client));
        set.stream().filter(op -> !set1.contains(op)).forEach(op -> api.operatorListService().op(op.user(), op.permissionLevel(), op.bypassesPlayerLimit(), client));
        return get(api);
    }
    
    record Op(NameAndId user, Optional<PermissionLevel> permissionLevel, Optional<Boolean> bypassesPlayerLimit) {}
    
    record OperatorDto(PlayerDto player, Optional<PermissionLevel> permissionLevel, Optional<Boolean> bypassesPlayerLimit) {
        public static final MapCodec<OperatorDto> CODEC;
        
        public static OperatorDto from(final ServerOpListEntry entry) {
            return new OperatorDto(PlayerDto.from(Objects.requireNonNull(entry.getUser())), Optional.of(entry.permissions().level()), Optional.of(entry.getBypassesPlayerLimit()));
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(PlayerDto.CODEC.codec().fieldOf("player").forGetter(OperatorDto::player), PermissionLevel.INT_CODEC.optionalFieldOf("permissionLevel").forGetter(OperatorDto::permissionLevel), Codec.BOOL.optionalFieldOf("bypassesPlayerLimit").forGetter(OperatorDto::bypassesPlayerLimit)).apply(instance, OperatorDto::new));
        }
    }
}
