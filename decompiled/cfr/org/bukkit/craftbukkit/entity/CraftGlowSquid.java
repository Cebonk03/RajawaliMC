/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftSquid;

public class CraftGlowSquid
extends CraftSquid
implements org.bukkit.entity.GlowSquid {
    private static transient /* synthetic */ String ivLoUwCVpM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftGlowSquid(CraftServer server, GlowSquid entity) {
        super(server, entity);
    }

    @Override
    public GlowSquid getHandle() {
        return (GlowSquid)this.entity;
    }

    @Override
    public int getDarkTicksRemaining() {
        return this.getHandle().getDarkTicksRemaining();
    }

    @Override
    public void setDarkTicksRemaining(int darkTicksRemaining) {
        Preconditions.checkArgument(darkTicksRemaining >= 0, "darkTicksRemaining must be >= 0");
        this.getHandle().setDarkTicks(darkTicksRemaining);
    }
}

