// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.Mob;

public class CrossbowAttack<E extends Mob & CrossbowAttackMob, T extends LivingEntity> extends Behavior<E>
{
    private static final int TIMEOUT = 1200;
    private int attackDelay;
    private CrossbowState crossbowState;
    
    public CrossbowAttack() {
        super(ImmutableMap.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<PositionTracker>)MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), 1200);
        this.crossbowState = CrossbowState.UNCHARGED;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final E owner) {
        final LivingEntity attackTarget = getAttackTarget(owner);
        return owner.isHolding(Items.CROSSBOW) && BehaviorUtils.canSee(owner, attackTarget) && BehaviorUtils.isWithinAttackRange(owner, attackTarget, 0);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final E entity, final long gameTime) {
        return entity.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && this.checkExtraStartConditions(level, entity);
    }
    
    @Override
    protected void tick(final ServerLevel level, final E owner, final long gameTime) {
        final LivingEntity attackTarget = getAttackTarget(owner);
        this.lookAtTarget(owner, attackTarget);
        this.crossbowAttack(owner, attackTarget);
    }
    
    @Override
    protected void stop(final ServerLevel level, final E entity, final long gameTime) {
        if (entity.isUsingItem()) {
            entity.stopUsingItem();
        }
        if (entity.isHolding(Items.CROSSBOW)) {
            entity.setChargingCrossbow(false);
            entity.getUseItem().set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        }
    }
    
    private void crossbowAttack(final E shooter, final LivingEntity target) {
        if (this.crossbowState == CrossbowState.UNCHARGED) {
            shooter.startUsingItem(ProjectileUtil.getWeaponHoldingHand(shooter, Items.CROSSBOW));
            this.crossbowState = CrossbowState.CHARGING;
            shooter.setChargingCrossbow(true);
        }
        else if (this.crossbowState == CrossbowState.CHARGING) {
            if (!shooter.isUsingItem()) {
                this.crossbowState = CrossbowState.UNCHARGED;
            }
            final int ticksUsingItem = shooter.getTicksUsingItem();
            final ItemStack useItem = shooter.getUseItem();
            if (ticksUsingItem >= CrossbowItem.getChargeDuration(useItem, shooter)) {
                shooter.releaseUsingItem();
                this.crossbowState = CrossbowState.CHARGED;
                this.attackDelay = 20 + shooter.getRandom().nextInt(20);
                shooter.setChargingCrossbow(false);
            }
        }
        else if (this.crossbowState == CrossbowState.CHARGED) {
            --this.attackDelay;
            if (this.attackDelay == 0) {
                this.crossbowState = CrossbowState.READY_TO_ATTACK;
            }
        }
        else if (this.crossbowState == CrossbowState.READY_TO_ATTACK) {
            shooter.performRangedAttack(target, 1.0f);
            this.crossbowState = CrossbowState.UNCHARGED;
        }
    }
    
    private void lookAtTarget(final Mob shooter, final LivingEntity target) {
        shooter.getBrain().setMemory((MemoryModuleType<EntityTracker>)MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
    }
    
    private static LivingEntity getAttackTarget(final LivingEntity shooter) {
        return shooter.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
    }
    
    enum CrossbowState
    {
        UNCHARGED, 
        CHARGING, 
        CHARGED, 
        READY_TO_ATTACK;
    }
}
