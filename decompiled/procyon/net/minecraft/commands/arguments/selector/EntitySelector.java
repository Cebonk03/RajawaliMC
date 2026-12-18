// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.selector;

import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.flag.FeatureFlagSet;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.EntityType;
import java.util.UUID;
import net.minecraft.world.phys.AABB;
import java.util.function.Function;
import net.minecraft.advancements.criterion.MinMaxBounds;
import java.util.function.Predicate;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.entity.Entity;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import java.util.function.BiConsumer;

public class EntitySelector
{
    public static final int INFINITE = Integer.MAX_VALUE;
    public static final BiConsumer<Vec3, List<? extends Entity>> ORDER_ARBITRARY;
    private static final EntityTypeTest<Entity, ?> ANY_TYPE;
    private final int maxResults;
    private final boolean includesEntities;
    private final boolean worldLimited;
    private final List<Predicate<Entity>> contextFreePredicates;
    private final MinMaxBounds.Doubles range;
    private final Function<Vec3, Vec3> position;
    private final AABB aabb;
    private final BiConsumer<Vec3, List<? extends Entity>> order;
    private final boolean currentEntity;
    private final String playerName;
    private final UUID entityUUID;
    private final EntityTypeTest<Entity, ?> type;
    private final boolean usesSelector;
    
    public EntitySelector(final int maxResults, final boolean includesEntities, final boolean worldLimited, final List<Predicate<Entity>> contextFreePredicates, final MinMaxBounds.Doubles range, final Function<Vec3, Vec3> position, final AABB aabb, final BiConsumer<Vec3, List<? extends Entity>> order, final boolean currentEntity, final String playerName, final UUID entityUUID, final EntityType<?> type, final boolean usesSelector) {
        this.maxResults = maxResults;
        this.includesEntities = includesEntities;
        this.worldLimited = worldLimited;
        this.contextFreePredicates = contextFreePredicates;
        this.range = range;
        this.position = position;
        this.aabb = aabb;
        this.order = order;
        this.currentEntity = currentEntity;
        this.playerName = playerName;
        this.entityUUID = entityUUID;
        this.type = ((type == null) ? EntitySelector.ANY_TYPE : type);
        this.usesSelector = usesSelector;
    }
    
    public int getMaxResults() {
        return this.maxResults;
    }
    
    public boolean includesEntities() {
        return this.includesEntities;
    }
    
    public boolean isSelfSelector() {
        return this.currentEntity;
    }
    
    public boolean isWorldLimited() {
        return this.worldLimited;
    }
    
    public boolean usesSelector() {
        return this.usesSelector;
    }
    
    private void checkPermissions(final CommandSourceStack source) throws CommandSyntaxException {
        if (!source.bypassSelectorPermissions && this.usesSelector && !source.hasPermission(Permissions.COMMANDS_ENTITY_SELECTORS, "minecraft.command.selector")) {
            throw EntityArgument.ERROR_SELECTORS_NOT_ALLOWED.create();
        }
    }
    
    public Entity findSingleEntity(final CommandSourceStack source) throws CommandSyntaxException {
        this.checkPermissions(source);
        final List<? extends Entity> list = this.findEntities(source);
        if (list.isEmpty()) {
            throw EntityArgument.NO_ENTITIES_FOUND.create();
        }
        if (list.size() > 1) {
            throw EntityArgument.ERROR_NOT_SINGLE_ENTITY.create();
        }
        return (Entity)list.get(0);
    }
    
    public List<? extends Entity> findEntities(final CommandSourceStack source) throws CommandSyntaxException {
        this.checkPermissions(source);
        if (!this.includesEntities) {
            return this.findPlayers(source);
        }
        if (this.playerName != null) {
            final ServerPlayer playerByName = source.getServer().getPlayerList().getPlayerByName(this.playerName);
            return (playerByName == null) ? List.of() : List.of(playerByName);
        }
        if (this.entityUUID != null) {
            final ServerLevel[] levelsArray = source.getServer().levelsArray;
            final int length = levelsArray.length;
            int i = 0;
            while (i < length) {
                final ServerLevel serverLevel = levelsArray[i];
                final Entity entity = serverLevel.getEntity(this.entityUUID);
                if (entity != null) {
                    if (entity.getType().isEnabled(source.enabledFeatures())) {
                        return List.of(entity);
                    }
                    break;
                }
                else {
                    ++i;
                }
            }
            return List.of();
        }
        final Vec3 vec3 = this.position.apply(source.getPosition());
        final AABB absoluteAabb = this.getAbsoluteAabb(vec3);
        if (this.currentEntity) {
            final Predicate<Entity> predicate = this.getPredicate(vec3, absoluteAabb, null);
            return (source.getEntity() != null && predicate.test(source.getEntity())) ? List.of(source.getEntity()) : List.of();
        }
        final Predicate<Entity> predicate = this.getPredicate(vec3, absoluteAabb, source.enabledFeatures());
        final List<Entity> list = new ObjectArrayList<Entity>();
        if (this.isWorldLimited()) {
            this.addEntities(list, source.getLevel(), absoluteAabb, predicate);
        }
        else {
            for (final ServerLevel serverLevel2 : source.getServer().levelsArray) {
                this.addEntities(list, serverLevel2, absoluteAabb, predicate);
            }
        }
        return this.sortAndLimit(vec3, (List<? extends Entity>)list);
    }
    
    private void addEntities(final List<Entity> entities, final ServerLevel level, final AABB box, final Predicate<Entity> predicate) {
        final int resultLimit = this.getResultLimit();
        if (entities.size() < resultLimit) {
            if (box != null) {
                level.getEntities(this.type, box, predicate, entities, resultLimit);
            }
            else {
                level.getEntities(this.type, predicate, entities, resultLimit);
            }
        }
    }
    
    private int getResultLimit() {
        return (this.order == EntitySelector.ORDER_ARBITRARY) ? this.maxResults : Integer.MAX_VALUE;
    }
    
    public ServerPlayer findSinglePlayer(final CommandSourceStack source) throws CommandSyntaxException {
        this.checkPermissions(source);
        final List<ServerPlayer> list = this.findPlayers(source);
        if (list.size() != 1) {
            throw EntityArgument.NO_PLAYERS_FOUND.create();
        }
        return list.get(0);
    }
    
    public List<ServerPlayer> findPlayers(final CommandSourceStack source) throws CommandSyntaxException {
        this.checkPermissions(source);
        if (this.playerName != null) {
            final ServerPlayer playerByName = source.getServer().getPlayerList().getPlayerByName(this.playerName);
            return (playerByName == null) ? List.of() : List.of(playerByName);
        }
        if (this.entityUUID != null) {
            final ServerPlayer playerByName = source.getServer().getPlayerList().getPlayer(this.entityUUID);
            return (playerByName == null) ? List.of() : List.of(playerByName);
        }
        final Vec3 vec3 = this.position.apply(source.getPosition());
        final AABB absoluteAabb = this.getAbsoluteAabb(vec3);
        final Predicate<Entity> predicate = this.getPredicate(vec3, absoluteAabb, null);
        if (this.currentEntity) {
            final Entity entity = source.getEntity();
            if (entity instanceof final ServerPlayer serverPlayer) {
                if (predicate.test(serverPlayer)) {
                    final Object o = List.of(serverPlayer);
                    return (List<ServerPlayer>)o;
                }
            }
            final Object o = List.of();
            return (List<ServerPlayer>)o;
        }
        final int resultLimit = this.getResultLimit();
        List<ServerPlayer> players;
        if (this.isWorldLimited()) {
            players = source.getLevel().getPlayers(predicate, resultLimit);
        }
        else {
            players = new ObjectArrayList<ServerPlayer>();
            for (final ServerPlayer serverPlayer2 : source.getServer().getPlayerList().getPlayers()) {
                if (predicate.test(serverPlayer2)) {
                    players.add(serverPlayer2);
                    if (players.size() >= resultLimit) {
                        return players;
                    }
                    continue;
                }
            }
        }
        return this.sortAndLimit(vec3, players);
    }
    
    private AABB getAbsoluteAabb(final Vec3 pos) {
        return (this.aabb != null) ? this.aabb.move(pos) : null;
    }
    
    private Predicate<Entity> getPredicate(final Vec3 pos, final AABB box, final FeatureFlagSet enabledFeatures) {
        final boolean flag = enabledFeatures != null;
        final boolean flag2 = box != null;
        final boolean flag3 = this.range != null;
        final int i = (flag + flag2 + flag3) ? 1 : 0;
        List<Predicate<Entity>> list;
        if (i == 0) {
            list = this.contextFreePredicates;
        }
        else {
            final List<Predicate<Entity>> list2 = new ObjectArrayList<Predicate<Entity>>(this.contextFreePredicates.size() + i);
            list2.addAll(this.contextFreePredicates);
            if (flag) {
                list2.add(entity -> entity.getType().isEnabled(enabledFeatures));
            }
            if (flag2) {
                list2.add(entity -> box.intersects(entity.getBoundingBox()));
            }
            if (flag3) {
                list2.add(entity -> this.range.matchesSqr(entity.distanceToSqr(pos)));
            }
            list = list2;
        }
        return Util.allOf((List<? extends Predicate<? super Entity>>)list);
    }
    
    private <T extends Entity> List<T> sortAndLimit(final Vec3 pos, final List<T> entities) {
        if (entities.size() > 1) {
            this.order.accept(pos, entities);
        }
        return entities.subList(0, Math.min(this.maxResults, entities.size()));
    }
    
    public static Component joinNames(final List<? extends Entity> names) {
        return ComponentUtils.formatList(names, Entity::getDisplayName);
    }
    
    static {
        ORDER_ARBITRARY = ((center, entityList) -> {});
        ANY_TYPE = new EntityTypeTest<Entity, Entity>() {
            @Override
            public Entity tryCast(final Entity entity) {
                return entity;
            }
            
            @Override
            public Class<? extends Entity> getBaseClass() {
                return Entity.class;
            }
        };
    }
}
