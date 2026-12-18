// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.bossevents;

import com.mojang.logging.LogUtils;
import java.util.Iterator;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import java.util.Collection;
import net.minecraft.network.chat.Component;
import com.google.common.collect.Maps;
import net.minecraft.resources.Identifier;
import java.util.Map;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;

public class CustomBossEvents
{
    private static final Logger LOGGER;
    private static final Codec<Map<Identifier, CustomBossEvent.Packed>> EVENTS_CODEC;
    private final Map<Identifier, CustomBossEvent> events;
    
    public CustomBossEvents() {
        this.events = (Map<Identifier, CustomBossEvent>)Maps.newHashMap();
    }
    
    public CustomBossEvent get(final Identifier id) {
        return this.events.get(id);
    }
    
    public CustomBossEvent create(final Identifier id, final Component name) {
        final CustomBossEvent customBossEvent = new CustomBossEvent(id, name);
        this.events.put(id, customBossEvent);
        return customBossEvent;
    }
    
    public void remove(final CustomBossEvent bossbar) {
        this.events.remove(bossbar.getTextId());
    }
    
    public Collection<Identifier> getIds() {
        return this.events.keySet();
    }
    
    public Collection<CustomBossEvent> getEvents() {
        return this.events.values();
    }
    
    public CompoundTag save(final HolderLookup.Provider levelRegistry) {
        final Map<Identifier, CustomBossEvent.Packed> map = Util.mapValues(this.events, CustomBossEvent::pack);
        return CustomBossEvents.EVENTS_CODEC.encodeStart((DynamicOps<CompoundTag>)levelRegistry.createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), map).getOrThrow();
    }
    
    public void load(final CompoundTag tag, final HolderLookup.Provider levelRegistry) {
        final Map<Identifier, CustomBossEvent.Packed> map = CustomBossEvents.EVENTS_CODEC.parse(levelRegistry.createSerializationContext((DynamicOps<Object>)NbtOps.INSTANCE), tag).resultOrPartial(string -> CustomBossEvents.LOGGER.error("Failed to parse boss bar events: {}", string)).orElse(Map.of());
        map.forEach((identifier, packed) -> this.events.put(identifier, CustomBossEvent.load(identifier, packed)));
    }
    
    public void onPlayerConnect(final ServerPlayer player) {
        for (final CustomBossEvent customBossEvent : this.events.values()) {
            customBossEvent.onPlayerConnect(player);
        }
    }
    
    public void onPlayerDisconnect(final ServerPlayer player) {
        for (final CustomBossEvent customBossEvent : this.events.values()) {
            customBossEvent.onPlayerDisconnect(player);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        EVENTS_CODEC = Codec.unboundedMap(Identifier.CODEC, CustomBossEvent.Packed.CODEC);
    }
}
