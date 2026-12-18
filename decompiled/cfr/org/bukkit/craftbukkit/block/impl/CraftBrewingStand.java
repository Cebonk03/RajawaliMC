/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import com.google.common.collect.ImmutableSet;
import io.papermc.paper.annotation.GeneratedClass;
import java.util.Set;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.bukkit.block.data.type.BrewingStand;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftBrewingStand
extends CraftBlockData
implements BrewingStand {
    private static final BooleanProperty[] HAS_BOTTLE = BrewingStandBlock.HAS_BOTTLE;
    private static transient /* synthetic */ String dbVfIRpkIe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBrewingStand(BlockState state) {
        super(state);
    }

    @Override
    public boolean hasBottle(int index) {
        return this.get(HAS_BOTTLE[index]);
    }

    @Override
    public void setBottle(int index, boolean bottle) {
        this.set(HAS_BOTTLE[index], bottle);
    }

    @Override
    public Set<Integer> getBottles() {
        ImmutableSet.Builder bottles = ImmutableSet.builder();
        int len = HAS_BOTTLE.length;
        for (int index = 0; index < len; ++index) {
            if (!this.get(HAS_BOTTLE[index]).booleanValue()) continue;
            bottles.add((Object)index);
        }
        return bottles.build();
    }

    @Override
    public int getMaximumBottles() {
        return HAS_BOTTLE.length;
    }
}

