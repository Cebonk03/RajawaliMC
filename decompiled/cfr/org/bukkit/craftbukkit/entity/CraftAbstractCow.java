/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.cow.AbstractCow;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftAnimals;
import org.jspecify.annotations.NullMarked;

@NullMarked
public abstract class CraftAbstractCow
extends CraftAnimals
implements org.bukkit.entity.AbstractCow {
    public CraftAbstractCow(CraftServer server, AbstractCow entity) {
        super(server, entity);
    }

    @Override
    public AbstractCow getHandle() {
        return (AbstractCow)this.entity;
    }
}

