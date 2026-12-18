// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import net.minecraft.server.level.ServerPlayer;
import java.util.BitSet;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import java.util.EnumSet;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class TemptGoal extends Goal
{
    private static final TargetingConditions TEMPT_TARGETING;
    private static final double DEFAULT_STOP_DISTANCE = 2.5;
    private final TargetingConditions targetingConditions;
    protected final Mob mob;
    protected final double speedModifier;
    private double px;
    private double py;
    private double pz;
    private double pRotX;
    private double pRotY;
    protected LivingEntity player;
    private int calmDown;
    private boolean isRunning;
    private final Predicate<ItemStack> items;
    private final boolean canScare;
    private final double stopDistance;
    private final int globalTemptationLookupIndex;
    
    public TemptGoal(final PathfinderMob mob, final double speedModifier, final Predicate<ItemStack> items, final boolean canScare) {
        this((Mob)mob, speedModifier, items, canScare, 2.5);
    }
    
    public TemptGoal(final PathfinderMob mob, final double speedModifier, final Predicate<ItemStack> items, final boolean canScare, final double stopDistance) {
        this((Mob)mob, speedModifier, items, canScare, stopDistance);
    }
    
    TemptGoal(final Mob mob, final double speedModifier, final Predicate<ItemStack> items, final boolean canScare, final double stopDistance) {
        this.globalTemptationLookupIndex = GlobalTemptationLookup.indexFor(items);
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.items = items;
        this.canScare = canScare;
        this.stopDistance = stopDistance;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        this.targetingConditions = ((this.globalTemptationLookupIndex >= 0) ? TemptGoal.TEMPT_TARGETING.copy() : TemptGoal.TEMPT_TARGETING.copy().selector((entity, level) -> this.shouldFollow(entity)));
    }
    
    @Override
    public boolean canUse() {
        if (this.calmDown > 0) {
            --this.calmDown;
            return false;
        }
        final TargetingConditions rangeTargetingConditions = this.targetingConditions.range(this.mob.getAttributeValue(Attributes.TEMPT_RANGE));
        if (this.globalTemptationLookupIndex != -1) {
            final ServerLevel level = Goal.getServerLevel(this.mob);
            final GlobalTemptationLookup lookup = level.getTemptGoalLookup();
            final BitSet lookupBitSet = lookup.getBitSet(this.globalTemptationLookupIndex);
            final ServerPlayer[] players = lookup.players();
            if (!lookup.isCalculated(this.globalTemptationLookupIndex)) {
                for (int i = 0; i < players.length; ++i) {
                    lookupBitSet.set(i, this.shouldFollow(players[i]));
                }
                lookup.setCalculated(this.globalTemptationLookupIndex);
            }
            double d = -1.0;
            ServerPlayer nearestPlayer = null;
            for (int j = lookupBitSet.nextSetBit(0); j >= 0; j = lookupBitSet.nextSetBit(j + 1)) {
                final ServerPlayer player = players[j];
                if (rangeTargetingConditions.test(level, this.mob, player)) {
                    final double d2 = player.distanceToSqr(this.mob.getX(), this.mob.getY(), this.mob.getZ());
                    if (d == -1.0 || d2 < d) {
                        d = d2;
                        nearestPlayer = player;
                    }
                }
            }
            this.player = nearestPlayer;
        }
        else {
            this.player = Goal.getServerLevel(this.mob).getNearestPlayer(rangeTargetingConditions, this.mob);
        }
        if (this.player != null) {
            final EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(this.mob, this.player, EntityTargetEvent.TargetReason.TEMPT);
            if (event.isCancelled()) {
                return false;
            }
            this.player = ((event.getTarget() == null) ? null : ((CraftLivingEntity)event.getTarget()).getHandle());
        }
        return this.player != null;
    }
    
    private boolean shouldFollow(final LivingEntity entity) {
        return this.items.test(entity.getMainHandItem()) || this.items.test(entity.getOffhandItem());
    }
    
    @Override
    public boolean canContinueToUse() {
        if (this.canScare()) {
            if (this.mob.distanceToSqr(this.player) < 36.0) {
                if (this.player.distanceToSqr(this.px, this.py, this.pz) > 0.010000000000000002) {
                    return false;
                }
                if (Math.abs(this.player.getXRot() - this.pRotX) > 5.0 || Math.abs(this.player.getYRot() - this.pRotY) > 5.0) {
                    return false;
                }
            }
            else {
                this.px = this.player.getX();
                this.py = this.player.getY();
                this.pz = this.player.getZ();
            }
            this.pRotX = this.player.getXRot();
            this.pRotY = this.player.getYRot();
        }
        return this.canUse();
    }
    
    protected boolean canScare() {
        return this.canScare;
    }
    
    @Override
    public void start() {
        this.px = this.player.getX();
        this.py = this.player.getY();
        this.pz = this.player.getZ();
        this.isRunning = true;
    }
    
    @Override
    public void stop() {
        this.player = null;
        this.stopNavigation();
        this.calmDown = Goal.reducedTickDelay(100);
        this.isRunning = false;
    }
    
    @Override
    public void tick() {
        this.mob.getLookControl().setLookAt(this.player, (float)(this.mob.getMaxHeadYRot() + 20), (float)this.mob.getMaxHeadXRot());
        if (this.mob.distanceToSqr(this.player) < this.stopDistance * this.stopDistance) {
            this.stopNavigation();
        }
        else {
            this.navigateTowards(this.player);
        }
    }
    
    protected void stopNavigation() {
        this.mob.getNavigation().stop();
    }
    
    protected void navigateTowards(final LivingEntity player) {
        this.mob.getNavigation().moveTo(player, this.speedModifier);
    }
    
    public boolean isRunning() {
        return this.isRunning;
    }
    
    static {
        TEMPT_TARGETING = TargetingConditions.forNonCombat().ignoreLineOfSight();
    }
    
    public static class ForNonPathfinders extends TemptGoal
    {
        public ForNonPathfinders(final Mob mob, final double speedModifier, final Predicate<ItemStack> items, final boolean canScare, final double stopDistance) {
            super(mob, speedModifier, items, canScare, stopDistance);
        }
        
        @Override
        protected void stopNavigation() {
            super.mob.getMoveControl().setWait();
        }
        
        @Override
        protected void navigateTowards(final LivingEntity player) {
            final Vec3 vec3 = player.getEyePosition().subtract(super.mob.position()).scale(super.mob.getRandom().nextDouble()).add(super.mob.position());
            super.mob.getMoveControl().setWantedPosition(vec3.x, vec3.y, vec3.z, super.speedModifier);
        }
    }
}
