// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.bukkit.event.entity.AreaEffectCloudApplyEvent;
import java.util.stream.Stream;
import java.util.Iterator;
import java.util.List;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffect;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import java.util.function.Predicate;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.ArrayList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.SynchedEntityData;
import com.google.common.collect.Maps;
import net.minecraft.world.level.Level;
import java.util.Map;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;

public class AreaEffectCloud extends Entity implements TraceableEntity
{
    private static final int TIME_BETWEEN_APPLICATIONS = 5;
    public static final EntityDataAccessor<Float> DATA_RADIUS;
    public static final EntityDataAccessor<Boolean> DATA_WAITING;
    public static final EntityDataAccessor<ParticleOptions> DATA_PARTICLE;
    private static final float MAX_RADIUS = 32.0f;
    private static final int DEFAULT_AGE = 0;
    private static final int DEFAULT_DURATION_ON_USE = 0;
    private static final float DEFAULT_RADIUS_ON_USE = 0.0f;
    private static final float DEFAULT_RADIUS_PER_TICK = 0.0f;
    private static final float DEFAULT_POTION_DURATION_SCALE = 1.0f;
    private static final float MINIMAL_RADIUS = 0.5f;
    private static final float DEFAULT_RADIUS = 3.0f;
    public static final float DEFAULT_WIDTH = 6.0f;
    public static final float HEIGHT = 0.5f;
    public static final int INFINITE_DURATION = -1;
    public static final int DEFAULT_LINGERING_DURATION = 600;
    private static final int DEFAULT_WAIT_TIME = 20;
    private static final int DEFAULT_REAPPLICATION_DELAY = 20;
    private static final ColorParticleOption DEFAULT_PARTICLE;
    private ParticleOptions customParticle;
    public PotionContents potionContents;
    private float potionDurationScale;
    private final Map<Entity, Integer> victims;
    private int duration;
    public int waitTime;
    public int reapplicationDelay;
    public int durationOnUse;
    public float radiusOnUse;
    public float radiusPerTick;
    public EntityReference<LivingEntity> owner;
    
    public AreaEffectCloud(final EntityType<? extends AreaEffectCloud> type, final Level level) {
        super(type, level);
        this.potionContents = PotionContents.EMPTY;
        this.potionDurationScale = 1.0f;
        this.victims = (Map<Entity, Integer>)Maps.newHashMap();
        this.duration = -1;
        this.waitTime = 20;
        this.reapplicationDelay = 20;
        this.durationOnUse = 0;
        this.radiusOnUse = 0.0f;
        this.radiusPerTick = 0.0f;
        super.noPhysics = true;
    }
    
    public AreaEffectCloud(final Level level, final double x, final double y, final double z) {
        this(EntityType.AREA_EFFECT_CLOUD, level);
        this.setPos(x, y, z);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(AreaEffectCloud.DATA_RADIUS, 3.0f);
        builder.define(AreaEffectCloud.DATA_WAITING, false);
        builder.define(AreaEffectCloud.DATA_PARTICLE, AreaEffectCloud.DEFAULT_PARTICLE);
    }
    
    public void setRadius(final float radius) {
        if (!this.level().isClientSide()) {
            this.getEntityData().set(AreaEffectCloud.DATA_RADIUS, Mth.clamp(radius, 0.0f, 32.0f));
        }
    }
    
    @Override
    public void refreshDimensions() {
        final double x = this.getX();
        final double y = this.getY();
        final double z = this.getZ();
        super.refreshDimensions();
        this.setPos(x, y, z);
    }
    
    public float getRadius() {
        return this.getEntityData().get(AreaEffectCloud.DATA_RADIUS);
    }
    
    public void setPotionContents(final PotionContents potionContents) {
        this.potionContents = potionContents;
        this.updateParticle();
    }
    
    public void setCustomParticle(final ParticleOptions customParticle) {
        this.customParticle = customParticle;
        this.updateParticle();
    }
    
    public void setPotionDurationScale(final float potionDurationScale) {
        this.potionDurationScale = potionDurationScale;
    }
    
    private void updateParticle() {
        if (this.customParticle != null) {
            super.entityData.set(AreaEffectCloud.DATA_PARTICLE, this.customParticle);
        }
        else {
            final int i = ARGB.opaque(this.potionContents.getColor());
            super.entityData.set(AreaEffectCloud.DATA_PARTICLE, ColorParticleOption.create(AreaEffectCloud.DEFAULT_PARTICLE.getType(), i));
        }
    }
    
    public void addEffect(final MobEffectInstance effectInstance) {
        this.setPotionContents(this.potionContents.withEffectAdded(effectInstance));
    }
    
    public ParticleOptions getParticle() {
        return this.getEntityData().get(AreaEffectCloud.DATA_PARTICLE);
    }
    
    protected void setWaiting(final boolean waiting) {
        this.getEntityData().set(AreaEffectCloud.DATA_WAITING, waiting);
    }
    
    public boolean isWaiting() {
        return this.getEntityData().get(AreaEffectCloud.DATA_WAITING);
    }
    
    public int getDuration() {
        return this.duration;
    }
    
    public void setDuration(final int duration) {
        this.duration = duration;
    }
    
    @Override
    public void inactiveTick() {
        super.inactiveTick();
        if (super.tickCount >= this.waitTime + this.duration) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            this.serverTick(serverLevel);
        }
        else {
            this.clientTick();
        }
    }
    
    private void clientTick() {
        final boolean isWaiting = this.isWaiting();
        final float radius = this.getRadius();
        if (!isWaiting || !super.random.nextBoolean()) {
            final ParticleOptions particle = this.getParticle();
            int i;
            float f;
            if (isWaiting) {
                i = 2;
                f = 0.2f;
            }
            else {
                i = Mth.ceil(3.1415927f * radius * radius);
                f = radius;
            }
            for (int i2 = 0; i2 < i; ++i2) {
                final float f2 = super.random.nextFloat() * 6.2831855f;
                final float f3 = Mth.sqrt(super.random.nextFloat()) * f;
                final double d = this.getX() + Mth.cos(f2) * f3;
                final double y = this.getY();
                final double d2 = this.getZ() + Mth.sin(f2) * f3;
                if (particle.getType() == ParticleTypes.ENTITY_EFFECT) {
                    if (isWaiting && super.random.nextBoolean()) {
                        this.level().addAlwaysVisibleParticle(AreaEffectCloud.DEFAULT_PARTICLE, d, y, d2, 0.0, 0.0, 0.0);
                    }
                    else {
                        this.level().addAlwaysVisibleParticle(particle, d, y, d2, 0.0, 0.0, 0.0);
                    }
                }
                else if (isWaiting) {
                    this.level().addAlwaysVisibleParticle(particle, d, y, d2, 0.0, 0.0, 0.0);
                }
                else {
                    this.level().addAlwaysVisibleParticle(particle, d, y, d2, (0.5 - super.random.nextDouble()) * 0.15, 0.009999999776482582, (0.5 - super.random.nextDouble()) * 0.15);
                }
            }
        }
    }
    
    private void serverTick(final ServerLevel level) {
        if (this.duration != -1 && super.tickCount - this.waitTime >= this.duration) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        else {
            final boolean isWaiting = this.isWaiting();
            final boolean flag = super.tickCount < this.waitTime;
            if (isWaiting != flag) {
                this.setWaiting(flag);
            }
            if (!flag) {
                float radius = this.getRadius();
                if (this.radiusPerTick != 0.0f) {
                    radius += this.radiusPerTick;
                    if (radius < 0.5f) {
                        this.discard(EntityRemoveEvent.Cause.DESPAWN);
                        return;
                    }
                    this.setRadius(radius);
                }
                if (super.tickCount % 5 == 0) {
                    this.victims.entrySet().removeIf(victim -> super.tickCount >= victim.getValue());
                    if (!this.potionContents.hasEffects()) {
                        this.victims.clear();
                    }
                    else {
                        final List<MobEffectInstance> list = new ArrayList<MobEffectInstance>();
                        final PotionContents potionContents = this.potionContents;
                        final List<MobEffectInstance> obj = list;
                        Objects.requireNonNull(obj);
                        potionContents.forEachEffect((Consumer<MobEffectInstance>)obj::add, this.potionDurationScale);
                        final List<LivingEntity> entitiesOfClass = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox());
                        if (!entitiesOfClass.isEmpty()) {
                            final List<org.bukkit.entity.LivingEntity> entities = new ArrayList<org.bukkit.entity.LivingEntity>();
                            for (final LivingEntity livingEntity : entitiesOfClass) {
                                if (!this.victims.containsKey(livingEntity) && livingEntity.isAffectedByPotions()) {
                                    final Stream<Object> stream = list.stream();
                                    final LivingEntity obj2 = livingEntity;
                                    Objects.requireNonNull(obj2);
                                    if (stream.noneMatch((Predicate<? super Object>)obj2::canBeAffected)) {
                                        continue;
                                    }
                                    final double d = livingEntity.getX() - this.getX();
                                    final double d2 = livingEntity.getZ() - this.getZ();
                                    final double d3 = d * d + d2 * d2;
                                    if (d3 > radius * radius) {
                                        continue;
                                    }
                                    entities.add((org.bukkit.entity.LivingEntity)livingEntity.getBukkitEntity());
                                }
                            }
                            final AreaEffectCloudApplyEvent event = CraftEventFactory.callAreaEffectCloudApplyEvent(this, entities);
                            if (!event.isCancelled()) {
                                for (final org.bukkit.entity.LivingEntity entity : event.getAffectedEntities()) {
                                    if (entity instanceof final CraftLivingEntity craftLivingEntity) {
                                        final LivingEntity livingEntity2 = craftLivingEntity.getHandle();
                                        this.victims.put(livingEntity2, super.tickCount + this.reapplicationDelay);
                                        for (final MobEffectInstance mobEffectInstance : list) {
                                            if (mobEffectInstance.getEffect().value().isInstantenous()) {
                                                mobEffectInstance.getEffect().value().applyInstantenousEffect(level, this, this.getOwner(), livingEntity2, mobEffectInstance.getAmplifier(), 0.5);
                                            }
                                            else {
                                                livingEntity2.addEffect(new MobEffectInstance(mobEffectInstance), this, EntityPotionEffectEvent.Cause.AREA_EFFECT_CLOUD);
                                            }
                                        }
                                        if (this.radiusOnUse != 0.0f) {
                                            radius += this.radiusOnUse;
                                            if (radius < 0.5f) {
                                                this.discard(EntityRemoveEvent.Cause.DESPAWN);
                                                return;
                                            }
                                            this.setRadius(radius);
                                        }
                                        if (this.durationOnUse == 0 || this.duration == -1) {
                                            continue;
                                        }
                                        this.duration += this.durationOnUse;
                                        if (this.duration <= 0) {
                                            this.discard(EntityRemoveEvent.Cause.DESPAWN);
                                            return;
                                        }
                                        continue;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public float getRadiusOnUse() {
        return this.radiusOnUse;
    }
    
    public void setRadiusOnUse(final float radiusOnUse) {
        this.radiusOnUse = radiusOnUse;
    }
    
    public float getRadiusPerTick() {
        return this.radiusPerTick;
    }
    
    public void setRadiusPerTick(final float radiusPerTick) {
        this.radiusPerTick = radiusPerTick;
    }
    
    public int getDurationOnUse() {
        return this.durationOnUse;
    }
    
    public void setDurationOnUse(final int durationOnUse) {
        this.durationOnUse = durationOnUse;
    }
    
    public int getWaitTime() {
        return this.waitTime;
    }
    
    public void setWaitTime(final int waitTime) {
        this.waitTime = waitTime;
    }
    
    public void setOwner(final LivingEntity owner) {
        this.owner = EntityReference.of(owner);
    }
    
    @Override
    public LivingEntity getOwner() {
        return EntityReference.getLivingEntity(this.owner, this.level());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.tickCount = input.getIntOr("Age", 0);
        this.duration = input.getIntOr("Duration", -1);
        this.waitTime = input.getIntOr("WaitTime", 20);
        this.reapplicationDelay = input.getIntOr("ReapplicationDelay", 20);
        this.durationOnUse = input.getIntOr("DurationOnUse", 0);
        this.radiusOnUse = input.getFloatOr("RadiusOnUse", 0.0f);
        this.radiusPerTick = input.getFloatOr("RadiusPerTick", 0.0f);
        this.setRadius(input.getFloatOr("Radius", 3.0f));
        this.owner = EntityReference.read(input, "Owner");
        this.setCustomParticle(input.read("custom_particle", ParticleTypes.CODEC).orElse(null));
        this.setPotionContents(input.read("potion_contents", PotionContents.CODEC).orElse(PotionContents.EMPTY));
        this.potionDurationScale = input.getFloatOr("potion_duration_scale", 1.0f);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putInt("Age", super.tickCount);
        output.putInt("Duration", this.duration);
        output.putInt("WaitTime", this.waitTime);
        output.putInt("ReapplicationDelay", this.reapplicationDelay);
        output.putInt("DurationOnUse", this.durationOnUse);
        output.putFloat("RadiusOnUse", this.radiusOnUse);
        output.putFloat("RadiusPerTick", this.radiusPerTick);
        output.putFloat("Radius", this.getRadius());
        output.storeNullable("custom_particle", ParticleTypes.CODEC, this.customParticle);
        EntityReference.store(this.owner, output, "Owner");
        if (!this.potionContents.equals(PotionContents.EMPTY)) {
            output.store("potion_contents", PotionContents.CODEC, this.potionContents);
        }
        if (this.potionDurationScale != 1.0f) {
            output.putFloat("potion_duration_scale", this.potionDurationScale);
        }
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (AreaEffectCloud.DATA_RADIUS.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }
    
    @Override
    public EntityDimensions getDimensions(final Pose pose) {
        return EntityDimensions.scalable(this.getRadius() * 2.0f, 0.5f);
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return false;
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        if (component == DataComponents.POTION_CONTENTS) {
            return Entity.castComponentValue((DataComponentType<T>)component, this.potionContents);
        }
        return (component == DataComponents.POTION_DURATION_SCALE) ? Entity.castComponentValue((DataComponentType<T>)component, this.potionDurationScale) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.POTION_CONTENTS);
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.POTION_DURATION_SCALE);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.POTION_CONTENTS) {
            this.setPotionContents(Entity.castComponentValue(DataComponents.POTION_CONTENTS, value));
            return true;
        }
        if (component == DataComponents.POTION_DURATION_SCALE) {
            this.setPotionDurationScale(Entity.castComponentValue(DataComponents.POTION_DURATION_SCALE, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    static {
        DATA_RADIUS = SynchedEntityData.defineId(AreaEffectCloud.class, EntityDataSerializers.FLOAT);
        DATA_WAITING = SynchedEntityData.defineId(AreaEffectCloud.class, EntityDataSerializers.BOOLEAN);
        DATA_PARTICLE = SynchedEntityData.defineId(AreaEffectCloud.class, EntityDataSerializers.PARTICLE);
        DEFAULT_PARTICLE = ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, -1);
    }
}
