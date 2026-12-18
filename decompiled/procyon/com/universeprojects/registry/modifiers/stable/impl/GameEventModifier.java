// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.registry.modifiers.stable.impl;

import net.minecraft.core.IdMap;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Registry;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import com.universeprojects.registry.modifiers.IRegistryModifier;

public final class GameEventModifier implements IRegistryModifier
{
    private int initialGameEventCount;
    
    @Override
    public void bootStrap() {
        final net.minecraft.core.Registry<GameEvent> gameEventRegistry = BuiltInRegistries.GAME_EVENT;
        final IdMap<Holder<GameEvent>> holderIdMap = gameEventRegistry.asHolderIdMap();
        final int len = gameEventRegistry.size();
        this.initialGameEventCount = 0;
        while (this.initialGameEventCount < len) {
            final Holder<GameEvent> gameEventHolder = holderIdMap.byIdOrThrow(this.initialGameEventCount);
            final GameEvent gameEvent = gameEventHolder.value();
            gameEvent.asBukkitEvent = Registry.GAME_EVENT.get(CraftNamespacedKey.fromMinecraft(gameEventRegistry.getResourceKey(gameEvent).orElseThrow().identifier()));
            ++this.initialGameEventCount;
        }
    }
    
    @Override
    public boolean reloadConditions() {
        return this.initialGameEventCount != BuiltInRegistries.GAME_EVENT.size();
    }
}
