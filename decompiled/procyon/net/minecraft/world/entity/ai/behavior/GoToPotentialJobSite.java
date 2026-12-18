// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import java.util.Optional;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.core.SectionPos;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public class GoToPotentialJobSite extends Behavior<Villager>
{
    private static final int TICKS_UNTIL_TIMEOUT = 1200;
    final float speedModifier;
    
    public GoToPotentialJobSite(final float speedModifier) {
        super(ImmutableMap.of(MemoryModuleType.POTENTIAL_JOB_SITE, MemoryStatus.VALUE_PRESENT), 1200);
        this.speedModifier = speedModifier;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Villager owner) {
        return owner.getBrain().getActiveNonCoreActivity().map(activity -> activity == Activity.IDLE || activity == Activity.WORK || activity == Activity.PLAY).orElse(true);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        return entity.getBrain().hasMemoryValue(MemoryModuleType.POTENTIAL_JOB_SITE);
    }
    
    @Override
    protected void tick(final ServerLevel level, final Villager owner, final long gameTime) {
        BehaviorUtils.setWalkAndLookTargetMemories(owner, owner.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).get().pos(), this.speedModifier, 1);
    }
    
    @Override
    protected void stop(final ServerLevel level, final Villager entity, final long gameTime) {
        final Optional<GlobalPos> memory = entity.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
        memory.ifPresent(globalPos -> {
            final BlockPos blockPos = globalPos.pos();
            final ServerLevel level2 = level.getServer().getLevel(globalPos.dimension());
            if (level2 != null) {
                if (UniverseConfig.enableParallelWorldTicking) {
                    level2.moonrise$getChunkTaskScheduler().scheduleChunkTask(SectionPos.blockToSectionCoord(blockPos.getX()), SectionPos.blockToSectionCoord(blockPos.getZ()), () -> {
                        final PoiManager poiManager2 = level1.getPoiManager();
                        if (poiManager2.exists(blockPos, holder -> true)) {
                            poiManager2.release(blockPos);
                        }
                        level.debugSynchronizers().updatePoi(blockPos);
                    }, Priority.BLOCKING);
                }
                else {
                    final PoiManager poiManager = level2.getPoiManager();
                    if (poiManager.exists(blockPos, holder -> true)) {
                        poiManager.release(blockPos);
                    }
                    level.debugSynchronizers().updatePoi(blockPos);
                }
            }
            return;
        });
        entity.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
    }
}
