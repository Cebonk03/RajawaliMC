// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.cow;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.variant.SpawnContext;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.variant.VariantUtils;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Cow extends AbstractCow
{
    public static final EntityDataAccessor<Holder<CowVariant>> DATA_VARIANT_ID;
    
    public Cow(final EntityType<? extends Cow> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Cow.DATA_VARIANT_ID, VariantUtils.getDefaultOrAny(this.registryAccess(), CowVariants.TEMPERATE));
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        VariantUtils.writeVariant(output, this.getVariant());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        VariantUtils.readVariant(input, (ResourceKey<? extends Registry<Object>>)Registries.COW_VARIANT).ifPresent(this::setVariant);
    }
    
    @Override
    public Cow getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        final Cow cow = EntityType.COW.create(level, EntitySpawnReason.BREEDING);
        if (cow != null && partner instanceof Cow) {
            final Cow cow2 = (Cow)partner;
            cow.setVariant(super.random.nextBoolean() ? this.getVariant() : cow2.getVariant());
        }
        return cow;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        VariantUtils.selectVariantToSpawn(SpawnContext.create(level, this.blockPosition()), Registries.COW_VARIANT).ifPresent(this::setVariant);
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public void setVariant(final Holder<CowVariant> variant) {
        super.entityData.set(Cow.DATA_VARIANT_ID, variant);
    }
    
    public Holder<CowVariant> getVariant() {
        return super.entityData.get(Cow.DATA_VARIANT_ID);
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        return (component == DataComponents.COW_VARIANT) ? Entity.castComponentValue((DataComponentType<T>)component, this.getVariant()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.COW_VARIANT);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.COW_VARIANT) {
            this.setVariant(Entity.castComponentValue(DataComponents.COW_VARIANT, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    static {
        DATA_VARIANT_ID = SynchedEntityData.defineId(Cow.class, EntityDataSerializers.COW_VARIANT);
    }
}
