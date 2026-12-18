/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftChestedHorse;
import org.bukkit.entity.Donkey;
import org.bukkit.entity.Horse;

public class CraftDonkey
extends CraftChestedHorse
implements Donkey {
    private static transient /* synthetic */ String pMPNhLbVef = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftDonkey(CraftServer server, net.minecraft.world.entity.animal.equine.Donkey entity) {
        super(server, entity);
    }

    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.DONKEY;
    }
}

