// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.tag;

import java.util.Collections;
import java.util.IdentityHashMap;
import net.minecraft.core.Holder;
import org.bukkit.Keyed;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Set;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.core.registries.Registries;
import org.jetbrains.annotations.NotNull;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.world.level.gameevent.GameEvent;

public class CraftGameEventTag extends CraftTag<GameEvent, org.bukkit.GameEvent>
{
    private static final Map<org.bukkit.GameEvent, ResourceKey<GameEvent>> KEY_CACHE;
    
    public CraftGameEventTag(final Registry<GameEvent> registry, final TagKey<GameEvent> tag) {
        super(registry, tag);
    }
    
    @Override
    public boolean isTagged(@NotNull final org.bukkit.GameEvent gameEvent) {
        return super.registry.getOrThrow(CraftGameEventTag.KEY_CACHE.computeIfAbsent(gameEvent, event -> ResourceKey.create((ResourceKey<? extends Registry<Object>>)Registries.GAME_EVENT, CraftNamespacedKey.toMinecraft(event.getKey())))).is(super.tag);
    }
    
    @NotNull
    @Override
    public Set<org.bukkit.GameEvent> getValues() {
        return this.getHandle().stream().map(nms -> Objects.requireNonNull(org.bukkit.Registry.GAME_EVENT.get(CraftNamespacedKey.fromMinecraft(BuiltInRegistries.GAME_EVENT.getKey(nms.value()))), () -> String.valueOf(nms) + " is not a recognized game event")).collect((Collector<? super Object, ?, Set<org.bukkit.GameEvent>>)Collectors.toUnmodifiableSet());
    }
    
    static {
        KEY_CACHE = Collections.synchronizedMap(new IdentityHashMap<org.bukkit.GameEvent, ResourceKey<GameEvent>>());
    }
}
