/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import io.papermc.paper.entity.PaperSchoolableFish;
import net.minecraft.world.entity.animal.fish.Salmon;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Salmon;

public class CraftSalmon
extends PaperSchoolableFish
implements Salmon {
    private static transient /* synthetic */ String ZnMnKgTiVn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSalmon(CraftServer server, net.minecraft.world.entity.animal.fish.Salmon entity) {
        super(server, entity);
    }

    @Override
    public net.minecraft.world.entity.animal.fish.Salmon getHandle() {
        return (net.minecraft.world.entity.animal.fish.Salmon)this.entity;
    }

    @Override
    public Salmon.Variant getVariant() {
        return Salmon.Variant.values()[this.getHandle().getVariant().ordinal()];
    }

    @Override
    public void setVariant(Salmon.Variant variant) {
        Preconditions.checkArgument(variant != null, "variant cannot be null");
        this.getHandle().setVariant(Salmon.Variant.values()[variant.ordinal()]);
    }
}

