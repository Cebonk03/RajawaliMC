// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.skeleton;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class WitherSkeleton extends AbstractSkeleton
{
    public WitherSkeleton(final EntityType<? extends WitherSkeleton> type, final Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.LAVA, 8.0f);
    }
    
    @Override
    protected void registerGoals() {
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, AbstractPiglin.class, true));
        super.registerGoals();
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }
    
    @Override
    SoundEvent getStepSound() {
        return SoundEvents.WITHER_SKELETON_STEP;
    }
    
    @Override
    public TagKey<Item> getPreferredWeaponType() {
        return null;
    }
    
    @Override
    public boolean canHoldItem(final ItemStack stack) {
        return !stack.is(ItemTags.WITHER_SKELETON_DISLIKED_WEAPONS) && super.canHoldItem(stack);
    }
    
    @Override
    protected void populateDefaultEquipmentSlots(final RandomSource random, final DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
    }
    
    @Override
    protected void populateDefaultEquipmentEnchantments(final ServerLevelAccessor level, final RandomSource random, final DifficultyInstance difficulty) {
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        final SpawnGroupData spawnGroupData2 = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4.0);
        this.reassessWeaponGoal();
        return spawnGroupData2;
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        if (!super.doHurtTarget(level, target)) {
            return false;
        }
        if (target instanceof final LivingEntity livingEntity) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 200), this, EntityPotionEffectEvent.Cause.ATTACK);
        }
        return true;
    }
    
    @Override
    protected AbstractArrow getArrow(final ItemStack arrow, final float velocity, final ItemStack weapon) {
        final AbstractArrow abstractArrow = super.getArrow(arrow, velocity, weapon);
        abstractArrow.igniteForSeconds(100.0f);
        return abstractArrow;
    }
    
    @Override
    public boolean canBeAffected(final MobEffectInstance effectInstance) {
        return (!effectInstance.is(MobEffects.WITHER) || !this.level().paperConfig().entities.mobEffects.immuneToWitherEffect.witherSkeleton) && super.canBeAffected(effectInstance);
    }
}
