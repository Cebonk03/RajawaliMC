/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.MapDecorations;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.item.component.MapDecorations;
import org.bukkit.craftbukkit.map.CraftMapCursor;
import org.bukkit.craftbukkit.util.Handleable;
import org.bukkit.map.MapCursor;
import org.jspecify.annotations.Nullable;

public record PaperMapDecorations(net.minecraft.world.item.component.MapDecorations impl) implements MapDecorations,
Handleable<net.minecraft.world.item.component.MapDecorations>
{
    private static transient /* synthetic */ String VBLERpCQed = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.MapDecorations getHandle() {
        return this.impl;
    }

    @Override
    public @Nullable MapDecorations.DecorationEntry decoration(String id) {
        MapDecorations.Entry decoration = this.impl.decorations().get(id);
        if (decoration == null) {
            return null;
        }
        return new PaperDecorationEntry(decoration);
    }

    @Override
    public Map<String, MapDecorations.DecorationEntry> decorations() {
        if (this.impl.decorations().isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Map.Entry<String, MapDecorations.Entry>> entries = this.impl.decorations().entrySet();
        Object2ObjectOpenHashMap<String, PaperDecorationEntry> decorations = new Object2ObjectOpenHashMap<String, PaperDecorationEntry>(entries.size());
        for (Map.Entry<String, MapDecorations.Entry> entry : entries) {
            decorations.put(entry.getKey(), new PaperDecorationEntry(entry.getValue()));
        }
        return Collections.unmodifiableMap(decorations);
    }

    public record PaperDecorationEntry(MapDecorations.Entry entry) implements MapDecorations.DecorationEntry
    {
        private static transient /* synthetic */ String sKaMlrCkxq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static MapDecorations.DecorationEntry toApi(MapCursor.Type type, double x, double z, float rotation) {
            return new PaperDecorationEntry(new MapDecorations.Entry(CraftMapCursor.CraftType.bukkitToMinecraftHolder(type), x, z, rotation));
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

    static final class BuilderImpl
    implements MapDecorations.Builder {
        private final Map<String, MapDecorations.Entry> entries = new Object2ObjectOpenHashMap<String, MapDecorations.Entry>();
        private static transient /* synthetic */ String CVRWoqUeFz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public MapDecorations.Builder put(String id, MapDecorations.DecorationEntry entry) {
            this.entries.put(id, new MapDecorations.Entry(CraftMapCursor.CraftType.bukkitToMinecraftHolder(entry.type()), entry.x(), entry.z(), entry.rotation()));
            return this;
        }

        @Override
        public MapDecorations.Builder putAll(Map<String, MapDecorations.DecorationEntry> entries) {
            entries.forEach(this::put);
            return this;
        }

        @Override
        public MapDecorations build() {
            if (this.entries.isEmpty()) {
                return new PaperMapDecorations(net.minecraft.world.item.component.MapDecorations.EMPTY);
            }
            return new PaperMapDecorations(new net.minecraft.world.item.component.MapDecorations(new Object2ObjectOpenHashMap<String, MapDecorations.Entry>(this.entries)));
        }
    }
}

