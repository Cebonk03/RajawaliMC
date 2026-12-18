/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Smoker;
import org.bukkit.craftbukkit.block.CraftFurnace;

public class CraftSmoker
extends CraftFurnace<SmokerBlockEntity>
implements Smoker {
    private static transient /* synthetic */ String CtcVIkwfqf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSmoker(World world, SmokerBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftSmoker(CraftSmoker state, Location location) {
        super(state, location);
    }

    @Override
    public CraftSmoker copy() {
        return new CraftSmoker(this, null);
    }

    @Override
    public CraftSmoker copy(Location location) {
        return new CraftSmoker(this, location);
    }
}

