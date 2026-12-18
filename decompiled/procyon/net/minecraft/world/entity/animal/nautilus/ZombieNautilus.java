// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.nautilus;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Profiler;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;

public class ZombieNautilus extends AbstractNautilus
{
    private static final EntityDataAccessor<Holder<ZombieNautilusVariant>> DATA_VARIANT_ID;
    
    public ZombieNautilus(final EntityType<? extends ZombieNautilus> type, final Level level) {
        super(type, level);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return AbstractNautilus.createAttributes().add(Attributes.MOVEMENT_SPEED, 1.100000023841858);
    }
    
    @Override
    public ZombieNautilus getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return null;
    }
    
    @Override
    protected EquipmentSlot sunProtectionSlot() {
        return EquipmentSlot.BODY;
    }
    
    @Override
    protected Brain.Provider<ZombieNautilus> brainProvider() {
        return ZombieNautilusAi.brainProvider();
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return ZombieNautilusAi.makeBrain(this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<ZombieNautilus> getBrain() {
        return (Brain<ZombieNautilus>)super.getBrain();
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        final ProfilerFiller profilerFiller = Profiler.get();
        profilerFiller.push("zombieNautilusBrain");
        this.getBrain().tick(level, this);
        profilerFiller.pop();
        profilerFiller.push("zombieNautilusActivityUpdate");
        ZombieNautilusAi.updateActivity(this);
        profilerFiller.pop();
        super.customServerAiStep(level);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isUnderWater() ? SoundEvents.ZOMBIE_NAUTILUS_AMBIENT : SoundEvents.ZOMBIE_NAUTILUS_AMBIENT_ON_LAND;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isUnderWater() ? SoundEvents.ZOMBIE_NAUTILUS_HURT : SoundEvents.ZOMBIE_NAUTILUS_HURT_ON_LAND;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.isUnderWater() ? SoundEvents.ZOMBIE_NAUTILUS_DEATH : SoundEvents.ZOMBIE_NAUTILUS_DEATH_ON_LAND;
    }
    
    @Override
    protected SoundEvent getDashSound() {
        return this.isUnderWater() ? SoundEvents.ZOMBIE_NAUTILUS_DASH : SoundEvents.ZOMBIE_NAUTILUS_DASH_ON_LAND;
    }
    
    @Override
    protected SoundEvent getDashReadySound() {
        return this.isUnderWater() ? SoundEvents.ZOMBIE_NAUTILUS_DASH_READY : SoundEvents.ZOMBIE_NAUTILUS_DASH_READY_ON_LAND;
    }
    
    @Override
    protected void playEatingSound() {
        this.makeSound(SoundEvents.ZOMBIE_NAUTILUS_EAT);
    }
    
    @Override
    public SoundEvent getSwimSound() {
        return SoundEvents.ZOMBIE_NAUTILUS_SWIM;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ZombieNautilus.DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(this.registryAccess(), ZombieNautilusVariants.TEMPERATE));
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, (ResourceKey<? extends Registry<Object>>)Registries.ZOMBIE_NAUTILUS_VARIANT).ifPresent(this::setVariant);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, this.getVariant());
    }
    
    public void setVariant(final Holder<ZombieNautilusVariant> variant) {
        super.entityData.set(ZombieNautilus.DATA_VARIANT_ID, variant);
    }
    
    public Holder<ZombieNautilusVariant> getVariant() {
        return super.entityData.get(ZombieNautilus.DATA_VARIANT_ID);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.ZOMBIE_NAUTILUS_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, new EitherHolder((Holder<Object>)this.getVariant())) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.ZOMBIE_NAUTILUS_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component != DataComponents.ZOMBIE_NAUTILUS_VARIANT) {
            return super.applyImplicitComponent(component, value);
        }
        final Optional<Holder<ZombieNautilusVariant>> optional = Entity.castComponentValue(DataComponents.ZOMBIE_NAUTILUS_VARIANT, value).unwrap(this.registryAccess());
        if (optional.isPresent()) {
            this.setVariant(optional.get());
            return true;
        }
        return false;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        VariantUtils.selectVariantToSpawn(SpawnContext.create(level, this.blockPosition()), Registries.ZOMBIE_NAUTILUS_VARIANT).ifPresent(this::setVariant);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public boolean canBeLeashed() {
        return !this.isAggravated() && !this.isMobControlled();
    }
    
    @Override
    public boolean isBaby() {
        return false;
    }
    
    static {
        DATA_VARIANT_ID = SynchedEntityData.defineId(ZombieNautilus.class, EntityDataSerializers.ZOMBIE_NAUTILUS_VARIANT);
    }
}
