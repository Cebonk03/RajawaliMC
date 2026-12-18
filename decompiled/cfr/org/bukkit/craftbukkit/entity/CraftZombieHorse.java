/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.equine.ZombieHorse;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAbstractHorse;
import org.bukkit.entity.Horse;

public class CraftZombieHorse
extends CraftAbstractHorse
implements org.bukkit.entity.ZombieHorse {
    private static transient /* synthetic */ String CvXNPqHIpO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftZombieHorse(CraftServer server, ZombieHorse entity) {
        super(server, entity);
    }

    @Override
    public Horse.Variant getVariant() {
        return Horse.Variant.UNDEAD_HORSE;
    }
}

