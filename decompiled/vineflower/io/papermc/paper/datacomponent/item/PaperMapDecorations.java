package io.papermc.paper.datacomponent.item;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import org.bukkit.craftbukkit.map.CraftMapCursor;
import org.bukkit.craftbukkit.util.Handleable;
import org.bukkit.map.MapCursor;
import org.jspecify.annotations.Nullable;

public record PaperMapDecorations(net.minecraft.world.item.component.MapDecorations impl)
   implements MapDecorations,
   Handleable<net.minecraft.world.item.component.MapDecorations> {
   public net.minecraft.world.item.component.MapDecorations getHandle() {
      return this.impl;
   }

   @Override
   public MapDecorations.@Nullable DecorationEntry decoration(String id) {
      net.minecraft.world.item.component.MapDecorations.Entry decoration = this.impl.decorations().get(id);
      return decoration == null ? null : new PaperMapDecorations.PaperDecorationEntry(decoration);
   }

   @Override
   public Map<String, MapDecorations.DecorationEntry> decorations() {
      if (this.impl.decorations().isEmpty()) {
         return Collections.emptyMap();
      }

      Set<Entry<String, net.minecraft.world.item.component.MapDecorations.Entry>> entries = this.impl.decorations().entrySet();
      Map<String, MapDecorations.DecorationEntry> decorations = new Object2ObjectOpenHashMap<>(entries.size());

      for (Entry<String, net.minecraft.world.item.component.MapDecorations.Entry> entry : entries) {
         decorations.put(entry.getKey(), new PaperMapDecorations.PaperDecorationEntry(entry.getValue()));
      }

      return Collections.unmodifiableMap(decorations);
   }

   static final class BuilderImpl implements MapDecorations.Builder {
      private final Map<String, net.minecraft.world.item.component.MapDecorations.Entry> entries = new Object2ObjectOpenHashMap<>();

      @Override
      public MapDecorations.Builder put(String id, MapDecorations.DecorationEntry entry) {
         this.entries
            .put(
               id,
               new net.minecraft.world.item.component.MapDecorations.Entry(
                  CraftMapCursor.CraftType.bukkitToMinecraftHolder(entry.type()), entry.x(), entry.z(), entry.rotation()
               )
            );
         return this;
      }

      @Override
      public MapDecorations.Builder putAll(Map<String, MapDecorations.DecorationEntry> entries) {
         entries.forEach(this::put);
         return this;
      }

      public MapDecorations build() {
         return this.entries.isEmpty()
            ? new PaperMapDecorations(net.minecraft.world.item.component.MapDecorations.EMPTY)
            : new PaperMapDecorations(new net.minecraft.world.item.component.MapDecorations(new Object2ObjectOpenHashMap<>(this.entries)));
      }
   }

   public record PaperDecorationEntry(net.minecraft.world.item.component.MapDecorations.Entry entry) implements MapDecorations.DecorationEntry {
      public static MapDecorations.DecorationEntry toApi(MapCursor.Type type, double x, double z, float rotation) {
         return new PaperMapDecorations.PaperDecorationEntry(
            new net.minecraft.world.item.component.MapDecorations.Entry(CraftMapCursor.CraftType.bukkitToMinecraftHolder(type), x, z, rotation)
         );
      }

      @Override
      public MapCursor.Type type() {
         return CraftMapCursor.CraftType.minecraftHolderToBukkit(this.entry.type());
      }

      @Override
      public double x() {
         return this.entry.x();
      }

      @Override
      public double z() {
         return this.entry.z();
      }

      @Override
      public float rotation() {
         return this.entry.rotation();
      }
   }
}
