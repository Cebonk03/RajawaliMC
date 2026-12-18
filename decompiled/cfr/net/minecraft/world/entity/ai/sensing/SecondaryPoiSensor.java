/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.sensing;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.universeprojects.util.pos.PositionUtil;
import java.util.ArrayList;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class SecondaryPoiSensor
extends Sensor<Villager> {
    private static final int SCAN_RATE = 40;
    private static transient /* synthetic */ String mfIIgHXUAD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SecondaryPoiSensor() {
        super(40);
    }

    @Override
    protected void doTick(ServerLevel level, Villager entity) {
        Block secondaryPoi = entity.getVillagerData().profession().value().secondaryPoi();
        if (secondaryPoi == null) {
            entity.getBrain().eraseMemory(MemoryModuleType.SECONDARY_JOB_SITE);
            return;
        }
        ResourceKey<Level> resourceKey = level.dimension();
        BlockPos blockPos = entity.blockPosition();
        ArrayList<GlobalPos> list = null;
        int i = 4;
        for (BlockPos offset : PositionUtil.SECONDARY_POI_SENSOR_OFFSETS) {
            BlockPos blockPos1 = blockPos.offset(offset.getX(), offset.getY(), offset.getZ());
            if (secondaryPoi != level.getBlockState(blockPos1).getBlock()) continue;
            if (list == null) {
                list = Lists.newArrayList();
            }
            list.add(GlobalPos.of(resourceKey, blockPos1));
        }
        Brain<Villager> brain = entity.getBrain();
        if (list != null) {
            list.trimToSize();
            brain.setMemory(MemoryModuleType.SECONDARY_JOB_SITE, list);
        } else {
            brain.eraseMemory(MemoryModuleType.SECONDARY_JOB_SITE);
        }
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.SECONDARY_JOB_SITE);
    }
}

