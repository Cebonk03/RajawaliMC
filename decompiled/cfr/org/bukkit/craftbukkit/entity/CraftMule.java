/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftChestedHorse;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Mule;

public class CraftMule
extends CraftChestedHorse
implements Mule {
    private static transient /* synthetic */ String lyxLKMrXbF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftMule(CraftServer server, net.minecraft.world.entity.animal.equine.Mule entity) {
        super(server, entity);
    }

    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.MULE;
    }
}

