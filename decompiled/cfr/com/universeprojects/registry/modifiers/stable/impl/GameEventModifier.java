/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.Registry;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public final class GameEventModifier
implements IRegistryModifier {
    private int initialGameEventCount;
    private static transient /* synthetic */ String NjvLIawHOt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void bootStrap() {
        DefaultedRegistry<GameEvent> gameEventRegistry = BuiltInRegistries.GAME_EVENT;
        IdMap holderIdMap = gameEventRegistry.asHolderIdMap();
        int len = gameEventRegistry.size();
        this.initialGameEventCount = 0;
        while (this.initialGameEventCount < len) {
            Holder gameEventHolder = holderIdMap.byIdOrThrow(this.initialGameEventCount);
            GameEvent gameEvent = (GameEvent)gameEventHolder.value();
            gameEvent.asBukkitEvent = Registry.GAME_EVENT.get(CraftNamespacedKey.fromMinecraft(gameEventRegistry.getResourceKey(gameEvent).orElseThrow().identifier()));
            ++this.initialGameEventCount;
        }
    }

    @Override
    public boolean reloadConditions() {
        return this.initialGameEventCount != BuiltInRegistries.GAME_EVENT.size();
    }
}

