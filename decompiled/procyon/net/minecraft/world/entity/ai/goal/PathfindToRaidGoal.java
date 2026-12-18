// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import java.util.Collection;
import net.minecraft.world.entity.raid.Raids;
import com.google.common.collect.Sets;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import net.minecraft.world.entity.raid.Raider;

public class PathfindToRaidGoal<T extends Raider> extends Goal
{
    private static final int RECRUITMENT_SEARCH_TICK_DELAY = 20;
    private static final float SPEED_MODIFIER = 1.0f;
    private final T mob;
    private int recruitmentTick;
    
    public PathfindToRaidGoal(final T mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }
    
    @Override
    public boolean canUse() {
        return this.mob.getTarget() == null && !this.mob.hasControllingPassenger() && this.mob.hasActiveRaid() && !this.mob.getCurrentRaid().isOver() && !Goal.getServerLevel(this.mob.level()).isVillage(this.mob.blockPosition());
    }
    
    @Override
    public boolean canContinueToUse() {
        return this.mob.hasActiveRaid() && !this.mob.getCurrentRaid().isOver() && !Goal.getServerLevel(this.mob.level()).isVillage(this.mob.blockPosition());
    }
    
    @Override
    public void tick() {
        if (this.mob.hasActiveRaid()) {
            final Raid currentRaid = this.mob.getCurrentRaid();
            if (this.mob.tickCount > this.recruitmentTick) {
                this.recruitmentTick = this.mob.tickCount + 20;
                this.recruitNearby(currentRaid);
            }
            if (!this.mob.isPathFinding()) {
                final Vec3 posTowards = DefaultRandomPos.getPosTowards(this.mob, 15, 4, Vec3.atBottomCenterOf(currentRaid.getCenter()), 1.5707963705062866);
                if (posTowards != null) {
                    this.mob.getNavigation().moveTo(posTowards.x, posTowards.y, posTowards.z, 1.0);
                }
            }
        }
    }
    
    private void recruitNearby(final Raid raid) {
        if (raid.isActive()) {
            final ServerLevel serverLevel = Goal.getServerLevel(this.mob.level());
            final Set<Raider> set = (Set<Raider>)Sets.newHashSet();
            final List<Raider> entitiesOfClass = serverLevel.getEntitiesOfClass(Raider.class, this.mob.getBoundingBox().inflate(16.0), raider1 -> !raider1.hasActiveRaid() && Raids.canJoinRaid(raider1));
            set.addAll(entitiesOfClass);
            for (final Raider raider : set) {
                raid.joinRaid(serverLevel, raid.getGroupsSpawned(), raider, null, true);
            }
        }
    }
}
