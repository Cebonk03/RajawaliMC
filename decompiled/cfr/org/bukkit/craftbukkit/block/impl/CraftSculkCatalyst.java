/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block.impl;

import io.papermc.paper.annotation.GeneratedClass;
import net.minecraft.world.level.block.SculkCatalystBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.bukkit.block.data.type.SculkCatalyst;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public class CraftSculkCatalyst
extends CraftBlockData
implements SculkCatalyst {
    private static final BooleanProperty PULSE = SculkCatalystBlock.PULSE;
    private static transient /* synthetic */ String BzbRaXdCJG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSculkCatalyst(BlockState state) {
        super(state);
    }

    @Override
    public boolean isBloom() {
        return this.get(PULSE);
    }

    @Override
    public void setBloom(boolean bloom) {
        this.set(PULSE, bloom);
    }
}

