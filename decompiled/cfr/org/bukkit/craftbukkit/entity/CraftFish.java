/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.entity;

import io.papermc.paper.entity.PaperBucketable;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftWaterMob;
import org.bukkit.entity.Fish;

public class CraftFish
extends CraftWaterMob
implements Fish,
PaperBucketable {
    private static transient /* synthetic */ String VJemcYBZnA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftFish(CraftServer server, AbstractFish entity) {
        super(server, entity);
    }

    @Override
    public AbstractFish getHandle() {
        return (AbstractFish)this.entity;
    }
}

