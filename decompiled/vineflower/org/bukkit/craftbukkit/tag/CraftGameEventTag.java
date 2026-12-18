package org.bukkit.craftbukkit.tag;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.jetbrains.annotations.NotNull;

public class CraftGameEventTag extends CraftTag<GameEvent, org.bukkit.GameEvent> {
   private static final Map<org.bukkit.GameEvent, ResourceKey<GameEvent>> KEY_CACHE = Collections.synchronizedMap(new IdentityHashMap<>());

   public CraftGameEventTag(Registry<GameEvent> registry, TagKey<GameEvent> tag) {
      super(registry, tag);
   }

   public boolean isTagged(@NotNull GameEvent gameEvent) {
      return super.registry
         .getOrThrow(KEY_CACHE.computeIfAbsent(gameEvent, event -> ResourceKey.create(Registries.GAME_EVENT, CraftNamespacedKey.toMinecraft(event.getKey()))))
         .is(super.tag);
   }

   @NotNull
   @Override
   public Set<GameEvent> getValues() {
      return this.getHandle()
         .stream()
         .map(
            nms -> Objects.requireNonNull(
               org.bukkit.Registry.GAME_EVENT.get(CraftNamespacedKey.fromMinecraft(BuiltInRegistries.GAME_EVENT.getKey(nms.value()))),
               () -> nms + " is not a recognized game event"
            )
         )
         .collect(Collectors.toUnmodifiableSet());
   }
}
