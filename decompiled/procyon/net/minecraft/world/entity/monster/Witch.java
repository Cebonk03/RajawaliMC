// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import com.destroystokyo.paper.event.entity.WitchThrowPotionEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.entity.Entity;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import com.destroystokyo.paper.event.entity.WitchConsumePotionEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableWitchTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestHealableRaiderTargetGoal;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.raid.Raider;

public class Witch extends Raider implements RangedAttackMob
{
    private static final Identifier SPEED_MODIFIER_DRINKING_ID;
    private static final AttributeModifier SPEED_MODIFIER_DRINKING;
    public static final EntityDataAccessor<Boolean> DATA_USING_ITEM;
    public int usingTime;
    private NearestHealableRaiderTargetGoal<Raider> healRaidersGoal;
    private NearestAttackableWitchTargetGoal<Player> attackPlayersGoal;
    
    public Witch(final EntityType<? extends Witch> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.healRaidersGoal = new NearestHealableRaiderTargetGoal<Raider>(this, Raider.class, true, (entity, level) -> this.hasActiveRaid() && entity.getType() != EntityType.WITCH);
        this.attackPlayersGoal = new NearestAttackableWitchTargetGoal<Player>(this, Player.class, 10, true, false, null);
        super.goalSelector.addGoal(1, new FloatGoal(this));
        super.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 60, 10.0f));
        super.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
        super.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[] { Raider.class }));
        super.targetSelector.addGoal(2, this.healRaidersGoal);
        super.targetSelector.addGoal(3, this.attackPlayersGoal);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Witch.DATA_USING_ITEM, false);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.WITCH_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.WITCH_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.WITCH_DEATH;
    }
    
    public void setUsingItem(final boolean usingItem) {
        this.getEntityData().set(Witch.DATA_USING_ITEM, usingItem);
    }
    
    public boolean isDrinkingPotion() {
        return this.getEntityData().get(Witch.DATA_USING_ITEM);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26.0).add(Attributes.MOVEMENT_SPEED, 0.25);
    }
    
    @Override
    public void aiStep() {
        if (!this.level().isClientSide() && this.isAlive()) {
            this.healRaidersGoal.decrementCooldown();
            if (this.healRaidersGoal.getCooldown() <= 0) {
                this.attackPlayersGoal.setCanAttack(true);
            }
            else {
                this.attackPlayersGoal.setCanAttack(false);
            }
            if (this.isDrinkingPotion()) {
                if (this.usingTime-- <= 0) {
                    this.setUsingItem(false);
                    final ItemStack mainHandItem = this.getMainHandItem();
                    this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                    PotionContents potionContents = mainHandItem.get((DataComponentType<? extends PotionContents>)DataComponents.POTION_CONTENTS);
                    if (mainHandItem.is(Items.POTION)) {
                        final WitchConsumePotionEvent event = new WitchConsumePotionEvent((org.bukkit.entity.Witch)this.getBukkitEntity(), CraftItemStack.asCraftMirror(mainHandItem));
                        potionContents = (event.callEvent() ? CraftItemStack.unwrap(event.getPotion()).get((DataComponentType<? extends PotionContents>)DataComponents.POTION_CONTENTS) : null);
                    }
                    if (mainHandItem.is(Items.POTION) && potionContents != null) {
                        potionContents.forEachEffect(effect -> this.addEffect(effect, EntityPotionEffectEvent.Cause.ATTACK), mainHandItem.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0f));
                    }
                    this.gameEvent(GameEvent.DRINK);
                    this.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(Witch.SPEED_MODIFIER_DRINKING.id());
                }
            }
            else {
                Holder<Potion> holder = null;
                if (super.random.nextFloat() < 0.15f && super.isEyeInWater && !this.hasEffect(MobEffects.WATER_BREATHING)) {
                    holder = Potions.WATER_BREATHING;
                }
                else if (super.random.nextFloat() < 0.15f && (this.isOnFire() || (this.getLastDamageSource() != null && this.getLastDamageSource().is(DamageTypeTags.IS_FIRE))) && !this.hasEffect(MobEffects.FIRE_RESISTANCE)) {
                    holder = Potions.FIRE_RESISTANCE;
                }
                else if (super.random.nextFloat() < 0.05f && this.getHealth() < this.getMaxHealth()) {
                    holder = Potions.HEALING;
                }
                else if (super.random.nextFloat() < 0.5f && this.getTarget() != null && !this.hasEffect(MobEffects.SPEED) && this.getTarget().distanceToSqr(this) > 121.0) {
                    holder = Potions.SWIFTNESS;
                }
                if (holder != null) {
                    this.setDrinkingPotion(PotionContents.createItemStack(Items.POTION, holder));
                }
            }
            if (super.random.nextFloat() < 7.5E-4f) {
                this.level().broadcastEntityEvent(this, (byte)15);
            }
        }
        super.aiStep();
    }
    
    public void setDrinkingPotion(ItemStack potion) {
        potion = CraftEventFactory.handleWitchReadyPotionEvent(this, potion);
        this.setItemSlot(EquipmentSlot.MAINHAND, potion);
        this.usingTime = this.getMainHandItem().getUseDuration(this);
        this.setUsingItem(true);
        if (!this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_DRINK, this.getSoundSource(), 1.0f, 0.8f + super.random.nextFloat() * 0.4f);
        }
        final AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
        attribute.removeModifier(Witch.SPEED_MODIFIER_DRINKING_ID);
        attribute.addTransientModifier(Witch.SPEED_MODIFIER_DRINKING);
    }
    
    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.WITCH_CELEBRATE;
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 15) {
            for (int i = 0; i < super.random.nextInt(35) + 10; ++i) {
                this.level().addParticle(ParticleTypes.WITCH, this.getX() + super.random.nextGaussian() * 0.12999999523162842, this.getBoundingBox().maxY + 0.5 + super.random.nextGaussian() * 0.12999999523162842, this.getZ() + super.random.nextGaussian() * 0.12999999523162842, 0.0, 0.0, 0.0);
            }
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    protected float getDamageAfterMagicAbsorb(final DamageSource damageSource, float damageAmount) {
        damageAmount = super.getDamageAfterMagicAbsorb(damageSource, damageAmount);
        if (damageSource.getEntity() == this) {
            damageAmount = 0.0f;
        }
        if (damageSource.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            damageAmount *= 0.15f;
        }
        return damageAmount;
    }
    
    @Override
    public void performRangedAttack(final LivingEntity target, final float distanceFactor) {
        if (!this.isDrinkingPotion()) {
            final Vec3 deltaMovement = target.getDeltaMovement();
            final double d = target.getX() + deltaMovement.x - this.getX();
            final double d2 = target.getEyeY() - 1.100000023841858 - this.getY();
            final double d3 = target.getZ() + deltaMovement.z - this.getZ();
            final double squareRoot = Math.sqrt(d * d + d3 * d3);
            Holder<Potion> holder = Potions.HARMING;
            if (target instanceof Raider) {
                if (target.getHealth() <= 4.0f) {
                    holder = Potions.HEALING;
                }
                else {
                    holder = Potions.REGENERATION;
                }
                this.setTarget(null);
            }
            else if (squareRoot >= 8.0 && !target.hasEffect(MobEffects.SLOWNESS)) {
                holder = Potions.SLOWNESS;
            }
            else if (target.getHealth() >= 8.0f && !target.hasEffect(MobEffects.POISON)) {
                holder = Potions.POISON;
            }
            else if (squareRoot <= 3.0 && !target.hasEffect(MobEffects.WEAKNESS) && super.random.nextFloat() < 0.25f) {
                holder = Potions.WEAKNESS;
            }
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                ItemStack itemStack = PotionContents.createItemStack(Items.SPLASH_POTION, holder);
                final WitchThrowPotionEvent event = new WitchThrowPotionEvent((org.bukkit.entity.Witch)this.getBukkitEntity(), (org.bukkit.entity.LivingEntity)target.getBukkitEntity(), CraftItemStack.asCraftMirror(itemStack));
                if (!event.callEvent()) {
                    return;
                }
                itemStack = CraftItemStack.asNMSCopy(event.getPotion());
                Projectile.spawnProjectileUsingShoot(ThrownSplashPotion::new, serverLevel, itemStack, this, d, d2 + squareRoot * 0.2, d3, 0.75f, 8.0f);
            }
            if (!this.isSilent()) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITCH_THROW, this.getSoundSource(), 1.0f, 0.8f + super.random.nextFloat() * 0.4f);
            }
        }
    }
    
    @Override
    public void applyRaidBuffs(final ServerLevel level, final int wave, final boolean flag) {
    }
    
    @Override
    public boolean canBeLeader() {
        return false;
    }
    
    static {
        SPEED_MODIFIER_DRINKING_ID = Identifier.withDefaultNamespace("drinking");
        SPEED_MODIFIER_DRINKING = new AttributeModifier(Witch.SPEED_MODIFIER_DRINKING_ID, -0.25, AttributeModifier.Operation.ADD_VALUE);
        DATA_USING_ITEM = SynchedEntityData.defineId(Witch.class, EntityDataSerializers.BOOLEAN);
    }
}
