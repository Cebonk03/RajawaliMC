package io.papermc.paper.datacomponent.item;

import io.papermc.paper.potion.SuspiciousEffectEntry;
import io.papermc.paper.util.MCUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.List;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.craftbukkit.util.Handleable;
import org.jetbrains.annotations.Unmodifiable;

public record PaperSuspiciousStewEffects(net.minecraft.world.item.component.SuspiciousStewEffects impl)
   implements SuspiciousStewEffects,
   Handleable<net.minecraft.world.item.component.SuspiciousStewEffects> {
   public net.minecraft.world.item.component.SuspiciousStewEffects getHandle() {
      return this.impl;
   }

   @Override
   public @Unmodifiable List<SuspiciousEffectEntry> effects() {
      return MCUtil.transformUnmodifiable(
         this.impl.effects(), entry -> SuspiciousEffectEntry.create(CraftPotionEffectType.minecraftHolderToBukkit(entry.effect()), entry.duration())
      );
   }

   static final class BuilderImpl implements SuspiciousStewEffects.Builder {
      private final List<net.minecraft.world.item.component.SuspiciousStewEffects.Entry> effects = new ObjectArrayList<>();

      @Override
      public SuspiciousStewEffects.Builder add(SuspiciousEffectEntry entry) {
         this.effects
            .add(
               new net.minecraft.world.item.component.SuspiciousStewEffects.Entry(
                  CraftPotionEffectType.bukkitToMinecraftHolder(entry.effect()), entry.duration()
               )
            );
         return this;
      }

      @Override
      public SuspiciousStewEffects.Builder addAll(Collection<SuspiciousEffectEntry> entries) {
         entries.forEach(this::add);
         return this;
      }

      public SuspiciousStewEffects build() {
         return this.effects.isEmpty()
            ? new PaperSuspiciousStewEffects(net.minecraft.world.item.component.SuspiciousStewEffects.EMPTY)
            : new PaperSuspiciousStewEffects(new net.minecraft.world.item.component.SuspiciousStewEffects(new ObjectArrayList<>(this.effects)));
      }
   }
}
