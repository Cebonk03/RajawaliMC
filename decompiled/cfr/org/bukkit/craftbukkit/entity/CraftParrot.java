/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.parrot.Parrot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftTameableAnimal;
import org.bukkit.entity.Parrot;

public class CraftParrot
extends CraftTameableAnimal
implements Parrot {
    private static transient /* synthetic */ String pmVdnXSDzh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftParrot(CraftServer server, net.minecraft.world.entity.animal.parrot.Parrot parrot) {
        super(server, parrot);
    }

    @Override
    public net.minecraft.world.entity.animal.parrot.Parrot getHandle() {
        return (net.minecraft.world.entity.animal.parrot.Parrot)this.entity;
    }

    @Override
    public Parrot.Variant getVariant() {
        return Parrot.Variant.values()[this.getHandle().getVariant().ordinal()];
    }

    @Override
    public void setVariant(Parrot.Variant variant) {
        Preconditions.checkArgument(variant != null, "variant cannot be null");
        this.getHandle().setVariant(Parrot.Variant.byId(variant.ordinal()));
    }

    @Override
    public boolean isDancing() {
        return this.getHandle().isPartyParrot();
    }
}

