/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.decoration.GlowItemFrame;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftItemFrame;

public class CraftGlowItemFrame
extends CraftItemFrame
implements org.bukkit.entity.GlowItemFrame {
    private static transient /* synthetic */ String sGbUdnPhQc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftGlowItemFrame(CraftServer server, GlowItemFrame entity) {
        super(server, entity);
    }

    @Override
    public GlowItemFrame getHandle() {
        return (GlowItemFrame)this.entity;
    }
}

