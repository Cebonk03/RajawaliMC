/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractArrow;

public class CraftSpectralArrow
extends CraftAbstractArrow
implements org.bukkit.entity.SpectralArrow {
    private static transient /* synthetic */ String RcfLiUpYKW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSpectralArrow(CraftServer server, SpectralArrow entity) {
        super(server, entity);
    }

    @Override
    public SpectralArrow getHandle() {
        return (SpectralArrow)this.entity;
    }

    @Override
    public int getGlowingTicks() {
        return this.getHandle().duration;
    }

    @Override
    public void setGlowingTicks(int duration) {
        this.getHandle().duration = duration;
    }
}

