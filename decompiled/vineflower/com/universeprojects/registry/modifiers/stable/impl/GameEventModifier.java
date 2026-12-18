package com.universeprojects.registry.modifiers.stable.impl;

import com.universeprojects.registry.modifiers.IRegistryModifier;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public final class GameEventModifier implements IRegistryModifier {
   private int initialGameEventCount;

   @Override
   public void bootStrap() {
      Registry<GameEvent> gameEventRegistry = BuiltInRegistries.GAME_EVENT;
      IdMap<Holder<GameEvent>> holderIdMap = gameEventRegistry.asHolderIdMap();
      int len = gameEventRegistry.size();

      for (this.initialGameEventCount = 0; this.initialGameEventCount < len; this.initialGameEventCount++) {
         Holder<GameEvent> gameEventHolder = holderIdMap.byIdOrThrow(this.initialGameEventCount);
         GameEvent gameEvent = gameEventHolder.value();
         gameEvent.asBukkitEvent = org.bukkit.Registry.GAME_EVENT
            .get(CraftNamespacedKey.fromMinecraft(gameEventRegistry.getResourceKey(gameEvent).orElseThrow().identifier()));
      }
   }

   @Override
   public boolean reloadConditions() {
      return this.initialGameEventCount != BuiltInRegistries.GAME_EVENT.size();
   }
}
