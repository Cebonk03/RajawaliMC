/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.MapItemColor;
import org.bukkit.Color;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperMapItemColor(net.minecraft.world.item.component.MapItemColor impl) implements MapItemColor,
Handleable<net.minecraft.world.item.component.MapItemColor>
{
    private static transient /* synthetic */ String bpMpIExFsz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.MapItemColor getHandle() {
        return this.impl;
    }

    @Override
    public Color color() {
        return Color.fromRGB(this.impl.rgb() & 0xFFFFFF);
    }

    static final class BuilderImpl
    implements MapItemColor.Builder {
        private Color color = Color.fromRGB(net.minecraft.world.item.component.MapItemColor.DEFAULT.rgb());
        private static transient /* synthetic */ String NBTcNZeLHq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public MapItemColor.Builder color(Color color) {
            this.color = color;
            return this;
        }

        @Override
        public MapItemColor build() {
            return new PaperMapItemColor(new net.minecraft.world.item.component.MapItemColor(this.color.asRGB()));
        }
    }
}

