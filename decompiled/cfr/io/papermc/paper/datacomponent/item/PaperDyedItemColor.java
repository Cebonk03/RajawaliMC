/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.DyedItemColor;
import org.bukkit.Color;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperDyedItemColor(net.minecraft.world.item.component.DyedItemColor impl) implements DyedItemColor,
Handleable<net.minecraft.world.item.component.DyedItemColor>
{
    private static transient /* synthetic */ String ogbLEEHQJr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.DyedItemColor getHandle() {
        return this.impl;
    }

    @Override
    public Color color() {
        return Color.fromRGB(this.impl.rgb() & 0xFFFFFF);
    }

    static final class BuilderImpl
    implements DyedItemColor.Builder {
        private Color color = Color.WHITE;
        private static transient /* synthetic */ String kBFwQUHyAL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl() {
        }

        @Override
        public DyedItemColor.Builder color(Color color) {
            this.color = color;
            return this;
        }

        @Override
        public DyedItemColor build() {
            return new PaperDyedItemColor(new net.minecraft.world.item.component.DyedItemColor(this.color.asRGB()));
        }
    }
}

