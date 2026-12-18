// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.equine;

import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.Objects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Horse extends AbstractHorse
{
    public static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT;
    private static final EntityDimensions BABY_DIMENSIONS;
    private static final int DEFAULT_VARIANT = 0;
    
    public Horse(final EntityType<? extends Horse> type, final Level level) {
        super(type, level);
        this.setPathfindingMalus(PathType.DANGER_OTHER, -1.0f);
        this.setPathfindingMalus(PathType.DAMAGE_OTHER, -1.0f);
    }
    
    @Override
    protected void randomizeAttributes(final RandomSource random) {
        final AttributeInstance attribute = this.getAttribute(Attributes.MAX_HEALTH);
        Objects.requireNonNull(random);
        attribute.setBaseValue(AbstractHorse.generateMaxHealth(random::nextInt));
        final AttributeInstance attribute2 = this.getAttribute(Attributes.MOVEMENT_SPEED);
        Objects.requireNonNull(random);
        attribute2.setBaseValue(AbstractHorse.generateSpeed(random::nextDouble));
        final AttributeInstance attribute3 = this.getAttribute(Attributes.JUMP_STRENGTH);
        Objects.requireNonNull(random);
        attribute3.setBaseValue(AbstractHorse.generateJumpStrength(random::nextDouble));
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Horse.DATA_ID_TYPE_VARIANT, 0);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Variant", this.getTypeVariant());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setTypeVariant(input.getIntOr("Variant", 0));
    }
    
    private void setTypeVariant(final int typeVariant) {
        super.entityData.set(Horse.DATA_ID_TYPE_VARIANT, typeVariant);
    }
    
    private int getTypeVariant() {
        return super.entityData.get(Horse.DATA_ID_TYPE_VARIANT);
    }
    
    public void setVariantAndMarkings(final Variant variant, final Markings marking) {
        this.setTypeVariant((variant.getId() & 0xFF) | (marking.getId() << 8 & 0xFF00));
    }
    
    public Variant getVariant() {
        return Variant.byId(this.getTypeVariant() & 0xFF);
    }
    
    private void setVariant(final Variant variant) {
        this.setTypeVariant((variant.getId() & 0xFF) | (this.getTypeVariant() & 0xFFFFFF00));
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.HORSE_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.HORSE_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.HORSE_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.HORSE_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    public Markings getMarkings() {
        return Markings.byId((this.getTypeVariant() & 0xFF00) >> 8);
    }
    
    @Override
    protected void playGallopSound(final SoundType soundType) {
        super.playGallopSound(soundType);
        if (super.random.nextInt(10) == 0) {
            this.playSound(SoundEvents.HORSE_BREATHE, soundType.getVolume() * 0.6f, soundType.getPitch());
        }
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.HORSE_AMBIENT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.HORSE_DEATH;
    }
    
    @Override
    protected SoundEvent getEatingSound() {
        return SoundEvents.HORSE_EAT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.HORSE_HURT;
    }
    
    @Override
    protected SoundEvent getAngrySound() {
        return SoundEvents.HORSE_ANGRY;
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final boolean flag = !this.isBaby() && this.isTamed() && player.isSecondaryUseActive();
        if (!this.isVehicle() && !flag) {
            final ItemStack itemInHand = player.getItemInHand(hand);
            if (!itemInHand.isEmpty()) {
                if (this.isFood(itemInHand)) {
                    return this.fedFood(player, itemInHand);
                }
                if (!this.isTamed()) {
                    this.makeMad();
                    return InteractionResult.SUCCESS;
                }
            }
            return super.mobInteract(player, hand);
        }
        return super.mobInteract(player, hand);
    }
    
    @Override
    public boolean canMate(final Animal otherAnimal) {
        return otherAnimal != this && (otherAnimal instanceof Donkey || otherAnimal instanceof Horse) && this.canParent() && ((AbstractHorse)otherAnimal).canParent();
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        if (partner instanceof Donkey) {
            final Mule mule = EntityType.MULE.create(level, EntitySpawnReason.BREEDING);
            if (mule != null) {
                this.setOffspringAttributes(partner, mule);
            }
            return mule;
        }
        final Horse horse = (Horse)partner;
        final Horse horse2 = EntityType.HORSE.create(level, EntitySpawnReason.BREEDING);
        if (horse2 != null) {
            final int randomInt = super.random.nextInt(9);
            Variant variant;
            if (randomInt < 4) {
                variant = this.getVariant();
            }
            else if (randomInt < 8) {
                variant = horse.getVariant();
            }
            else {
                variant = Util.getRandom(Variant.values(), super.random);
            }
            final int randomInt2 = super.random.nextInt(5);
            Markings markings;
            if (randomInt2 < 2) {
                markings = this.getMarkings();
            }
            else if (randomInt2 < 4) {
                markings = horse.getMarkings();
            }
            else {
                markings = Util.getRandom(Markings.values(), super.random);
            }
            horse2.setVariantAndMarkings(variant, markings);
            this.setOffspringAttributes(partner, horse2);
        }
        return horse2;
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return true;
    }
    
    @Override
    protected void hurtArmor(final DamageSource damageSource, final float damageAmount) {
        this.doHurtEquipment(damageSource, damageAmount, EquipmentSlot.BODY);
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        final RandomSource random = level.getRandom();
        Variant variant;
        if (spawnGroupData instanceof final HorseGroupData horseGroupData) {
            variant = horseGroupData.variant;
        }
        else {
            variant = Util.getRandom(Variant.values(), random);
            spawnGroupData = new HorseGroupData(variant);
        }
        this.setVariantAndMarkings(variant, Util.getRandom(Markings.values(), random));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? Horse.BABY_DIMENSIONS : super.getDefaultDimensions(pose);
    }
    
    static {
        DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(Horse.class, EntityDataSerializers.INT);
        BABY_DIMENSIONS = EntityType.HORSE.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, EntityType.HORSE.getHeight() + 0.125f, 0.0f)).scale(0.5f);
    }
    
    public static class HorseGroupData extends AgeableMobGroupData
    {
        public final Variant variant;
        
        public HorseGroupData(final Variant variant) {
            super(true);
            this.variant = variant;
        }
    }
}
