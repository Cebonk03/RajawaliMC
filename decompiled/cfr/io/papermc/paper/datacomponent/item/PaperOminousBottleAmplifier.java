/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.OminousBottleAmplifier;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperOminousBottleAmplifier(net.minecraft.world.item.component.OminousBottleAmplifier impl) implements OminousBottleAmplifier,
Handleable<net.minecraft.world.item.component.OminousBottleAmplifier>
{
    private static transient /* synthetic */ String RCxaSWmRak = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.component.OminousBottleAmplifier getHandle() {
        return this.impl;
    }

    @Override
    public int amplifier() {
        return this.impl.value();
    }
}

