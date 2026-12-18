// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.item.ItemEntity;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;

public class EyeOfEnder extends Entity implements ItemSupplier
{
    private static final float MIN_CAMERA_DISTANCE_SQUARED = 12.25f;
    private static final float TOO_FAR_SIGNAL_HEIGHT = 8.0f;
    private static final float TOO_FAR_DISTANCE = 12.0f;
    public static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK;
    public Vec3 target;
    public int life;
    public boolean surviveAfterDeath;
    
    public EyeOfEnder(final EntityType<? extends EyeOfEnder> type, final Level level) {
        super(type, level);
    }
    
    public EyeOfEnder(final Level level, final double x, final double y, final double z) {
        this(EntityType.EYE_OF_ENDER, level);
        this.setPos(x, y, z);
    }
    
    public void setItem(final ItemStack stack) {
        if (stack.isEmpty()) {
            this.getEntityData().set(EyeOfEnder.DATA_ITEM_STACK, this.getDefaultItem());
        }
        else {
            this.getEntityData().set(EyeOfEnder.DATA_ITEM_STACK, stack.copyWithCount(1));
        }
    }
    
    @Override
    public ItemStack getItem() {
        return this.getEntityData().get(EyeOfEnder.DATA_ITEM_STACK);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(EyeOfEnder.DATA_ITEM_STACK, this.getDefaultItem());
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        if (super.tickCount < 2 && distance < 12.25) {
            return false;
        }
        double d = this.getBoundingBox().getSize() * 4.0;
        if (Double.isNaN(d)) {
            d = 4.0;
        }
        d *= 64.0;
        return distance < d * d;
    }
    
    public void signalTo(final Vec3 pos) {
        this.signalTo(pos, true);
    }
    
    public void signalTo(final Vec3 pos, final boolean update) {
        final Vec3 vec3 = pos.subtract(this.position());
        final double d = vec3.horizontalDistance();
        if (d > 12.0) {
            this.target = this.position().add(vec3.x / d * 12.0, 8.0, vec3.z / d * 12.0);
        }
        else {
            this.target = pos;
        }
        if (update) {
            this.life = 0;
            this.surviveAfterDeath = (super.random.nextInt(5) > 0);
        }
    }
    
    @Override
    public void tick() {
        super.tick();
        final Vec3 vec3 = this.position().add(this.getDeltaMovement());
        if (!this.level().isClientSide() && this.target != null) {
            this.setDeltaMovement(updateDeltaMovement(this.getDeltaMovement(), vec3, this.target));
        }
        if (this.level().isClientSide()) {
            final Vec3 vec4 = vec3.subtract(this.getDeltaMovement().scale(0.25));
            this.spawnParticles(vec4, this.getDeltaMovement());
        }
        this.setPos(vec3);
        if (!this.level().isClientSide()) {
            ++this.life;
            if (this.life > 80 && !this.level().isClientSide()) {
                this.playSound(SoundEvents.ENDER_EYE_DEATH, 1.0f, 1.0f);
                this.discard(this.surviveAfterDeath ? EntityRemoveEvent.Cause.DROP : EntityRemoveEvent.Cause.DESPAWN);
                if (this.surviveAfterDeath) {
                    this.level().addFreshEntity(new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), this.getItem()));
                }
                else {
                    this.level().levelEvent(2003, this.blockPosition(), 0);
                }
            }
        }
    }
    
    private void spawnParticles(final Vec3 pos, final Vec3 deltaMovement) {
        if (this.isInWater()) {
            for (int i = 0; i < 4; ++i) {
                this.level().addParticle(ParticleTypes.BUBBLE, pos.x, pos.y, pos.z, deltaMovement.x, deltaMovement.y, deltaMovement.z);
            }
        }
        else {
            this.level().addParticle(ParticleTypes.PORTAL, pos.x + super.random.nextDouble() * 0.6 - 0.3, pos.y - 0.5, pos.z + super.random.nextDouble() * 0.6 - 0.3, deltaMovement.x, deltaMovement.y, deltaMovement.z);
        }
    }
    
    private static Vec3 updateDeltaMovement(final Vec3 deltaMovement, final Vec3 pos, final Vec3 target) {
        final Vec3 vec3 = new Vec3(target.x - pos.x, 0.0, target.z - pos.z);
        final double len = vec3.length();
        double d = Mth.lerp(0.0025, deltaMovement.horizontalDistance(), len);
        double d2 = deltaMovement.y;
        if (len < 1.0) {
            d *= 0.8;
            d2 *= 0.8;
        }
        final double d3 = (pos.y - deltaMovement.y < target.y) ? 1.0 : -1.0;
        return vec3.scale(d / len).add(0.0, d2 + (d3 - d2) * 0.015, 0.0);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.store("Item", ItemStack.CODEC, this.getItem());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setItem(input.read("Item", ItemStack.CODEC).orElse(this.getDefaultItem()));
    }
    
    private ItemStack getDefaultItem() {
        return new ItemStack(Items.ENDER_EYE);
    }
    
    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }
    
    @Override
    public boolean isAttackable() {
        return false;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return false;
    }
    
    static {
        DATA_ITEM_STACK = SynchedEntityData.defineId(EyeOfEnder.class, EntityDataSerializers.ITEM_STACK);
    }
}
