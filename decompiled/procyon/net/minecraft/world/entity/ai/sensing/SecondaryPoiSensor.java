// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.LivingEntity;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.world.entity.ai.Brain;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import java.util.List;
import net.minecraft.core.GlobalPos;
import com.google.common.collect.Lists;
import com.universeprojects.util.pos.PositionUtil;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;

public class SecondaryPoiSensor extends Sensor<Villager>
{
    private static final int SCAN_RATE = 40;
    
    public SecondaryPoiSensor() {
        super(40);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final Villager entity) {
        final Block secondaryPoi = entity.getVillagerData().profession().value().secondaryPoi();
        if (secondaryPoi == null) {
            entity.getBrain().eraseMemory(MemoryModuleType.SECONDARY_JOB_SITE);
            return;
        }
        final ResourceKey<Level> resourceKey = level.dimension();
        final BlockPos blockPos = entity.blockPosition();
        ArrayList<GlobalPos> list = null;
        final int i = 4;
        for (final BlockPos offset : PositionUtil.SECONDARY_POI_SENSOR_OFFSETS) {
            final BlockPos blockPos2 = blockPos.offset(offset.getX(), offset.getY(), offset.getZ());
            if (secondaryPoi == level.getBlockState(blockPos2).getBlock()) {
                if (list == null) {
                    list = Lists.newArrayList();
                }
                list.add(GlobalPos.of(resourceKey, blockPos2));
            }
        }
        final Brain<?> brain = entity.getBrain();
        if (list != null) {
            list.trimToSize();
            brain.setMemory(MemoryModuleType.SECONDARY_JOB_SITE, list);
        }
        else {
            brain.eraseMemory(MemoryModuleType.SECONDARY_JOB_SITE);
        }
    }
    
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.SECONDARY_JOB_SITE);
    }
}
