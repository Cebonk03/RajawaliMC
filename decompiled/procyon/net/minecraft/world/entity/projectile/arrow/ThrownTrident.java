// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.arrow;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.item.Item;
import net.minecraft.util.Mth;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import java.util.List;
import java.util.Collection;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;

public class ThrownTrident extends AbstractArrow
{
    public static final EntityDataAccessor<Byte> ID_LOYALTY;
    public static final EntityDataAccessor<Boolean> ID_FOIL;
    private static final float WATER_INERTIA = 0.99f;
    private static final boolean DEFAULT_DEALT_DAMAGE = false;
    public boolean dealtDamage;
    public int clientSideReturnTridentTickCount;
    
    public ThrownTrident(final EntityType<? extends ThrownTrident> type, final Level level) {
        super(type, level);
        this.dealtDamage = false;
        this.setBaseDamage(8.0);
    }
    
    public ThrownTrident(final Level level, final LivingEntity shooter, final ItemStack pickupItemStack) {
        super(EntityType.TRIDENT, shooter, level, pickupItemStack, null);
        this.dealtDamage = false;
        this.setBaseDamage(8.0);
        super.entityData.set(ThrownTrident.ID_LOYALTY, this.getLoyaltyFromItem(pickupItemStack));
        super.entityData.set(ThrownTrident.ID_FOIL, pickupItemStack.hasFoil());
    }
    
    public ThrownTrident(final Level level, final double x, final double y, final double z, final ItemStack pickupItemStack) {
        super(EntityType.TRIDENT, x, y, z, level, pickupItemStack, pickupItemStack);
        this.dealtDamage = false;
        this.setBaseDamage(8.0);
        super.entityData.set(ThrownTrident.ID_LOYALTY, this.getLoyaltyFromItem(pickupItemStack));
        super.entityData.set(ThrownTrident.ID_FOIL, pickupItemStack.hasFoil());
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ThrownTrident.ID_LOYALTY, (Byte)0);
        builder.define(ThrownTrident.ID_FOIL, false);
    }
    
    @Override
    public void tick() {
        if (super.inGroundTime > 4) {
            this.dealtDamage = true;
        }
        final Entity owner = this.getOwner();
        final int i = super.entityData.get(ThrownTrident.ID_LOYALTY);
        if (i > 0 && (this.dealtDamage || this.isNoPhysics()) && owner != null) {
            if (!this.isAcceptibleReturnOwner()) {
                final Level level = this.level();
                if (level instanceof final ServerLevel serverLevel) {
                    if (super.pickup == Pickup.ALLOWED) {
                        this.spawnAtLocation(serverLevel, this.getPickupItem(), 0.1f);
                    }
                }
                this.discard(EntityRemoveEvent.Cause.DROP);
            }
            else {
                if (!(owner instanceof Player) && this.position().distanceTo(owner.getEyePosition()) < owner.getBbWidth() + 1.0) {
                    this.discard(EntityRemoveEvent.Cause.DESPAWN);
                    return;
                }
                this.setNoPhysics(true);
                final Vec3 vec3 = owner.getEyePosition().subtract(this.position());
                this.setPosRaw(this.getX(), this.getY() + vec3.y * 0.015 * i, this.getZ());
                final double d = 0.05 * i;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(vec3.normalize().scale(d)));
                if (this.clientSideReturnTridentTickCount == 0) {
                    this.playSound(SoundEvents.TRIDENT_RETURN, 10.0f, 1.0f);
                }
                ++this.clientSideReturnTridentTickCount;
            }
        }
        super.tick();
    }
    
    private boolean isAcceptibleReturnOwner() {
        final Entity owner = this.getOwner();
        return owner != null && owner.isAlive() && (!(owner instanceof ServerPlayer) || !owner.isSpectator());
    }
    
    public boolean isFoil() {
        return super.entityData.get(ThrownTrident.ID_FOIL);
    }
    
    public void setFoil(final boolean foil) {
        super.entityData.set(ThrownTrident.ID_FOIL, foil);
    }
    
    public int getLoyalty() {
        return super.entityData.get(ThrownTrident.ID_LOYALTY);
    }
    
    public void setLoyalty(final byte loyalty) {
        super.entityData.set(ThrownTrident.ID_LOYALTY, loyalty);
    }
    
    @Override
    protected EntityHitResult findHitEntity(final Vec3 startVec, final Vec3 endVec) {
        return this.dealtDamage ? null : super.findHitEntity(startVec, endVec);
    }
    
    @Override
    protected Collection<EntityHitResult> findHitEntities(final Vec3 startVec, final Vec3 endVec) {
        final EntityHitResult entityHitResult = this.findHitEntity(startVec, endVec);
        return (entityHitResult != null) ? List.of(entityHitResult) : List.of();
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        final Entity entity = result.getEntity();
        float f = (float)super.baseDamage;
        final Entity owner = this.getOwner();
        final DamageSource damageSource = this.damageSources().trident(this, (owner == null) ? this : owner);
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            f = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), entity, damageSource, f);
        }
        this.dealtDamage = true;
        if (entity.hurtOrSimulate(damageSource, f)) {
            if (entity.getType() == EntityType.ENDERMAN) {
                return;
            }
            final Level level2 = this.level();
            if (level2 instanceof final ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSourceOnBreak(serverLevel, entity, damageSource, this.getWeaponItem(), item -> this.kill(serverLevel));
            }
            if (entity instanceof final LivingEntity livingEntity) {
                this.doKnockback(livingEntity, damageSource);
                this.doPostHurtEffects(livingEntity);
            }
        }
        this.deflect(ProjectileDeflection.REVERSE, entity, super.owner, false);
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.02, 0.2, 0.02));
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0f, 1.0f);
    }
    
    @Override
    protected void hitBlockEnchantmentEffects(final ServerLevel level, final BlockHitResult hitResult, final ItemStack stack) {
        final Vec3 vec3 = hitResult.getBlockPos().clampLocationWithin(hitResult.getLocation());
        final Entity owner = this.getOwner();
        LivingEntity owner2;
        if (owner instanceof final LivingEntity livingEntity2) {
            final LivingEntity livingEntity = owner2 = livingEntity2;
        }
        else {
            owner2 = null;
        }
        EnchantmentHelper.onHitBlock(level, stack, owner2, this, null, vec3, level.getBlockState(hitResult.getBlockPos()), item -> this.kill(level));
    }
    
    @Override
    public ItemStack getWeaponItem() {
        return this.getPickupItemStackOrigin();
    }
    
    @Override
    protected boolean tryPickup(final Player player) {
        return super.tryPickup(player) || (this.isNoPhysics() && this.ownedBy(player) && player.getInventory().add(this.getPickupItem()));
    }
    
    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.TRIDENT);
    }
    
    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }
    
    @Override
    public void playerTouch(final Player entity) {
        if (this.ownedBy(entity) || this.getOwner() == null) {
            super.playerTouch(entity);
        }
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.dealtDamage = input.getBooleanOr("DealtDamage", false);
        super.entityData.set(ThrownTrident.ID_LOYALTY, this.getLoyaltyFromItem(this.getPickupItemStackOrigin()));
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("DealtDamage", this.dealtDamage);
    }
    
    private byte getLoyaltyFromItem(final ItemStack stack) {
        final Level level = this.level();
        byte b;
        if (level instanceof final ServerLevel serverLevel) {
            b = (byte)Mth.clamp(EnchantmentHelper.getTridentReturnToOwnerAcceleration(serverLevel, stack, this), 0, 127);
        }
        else {
            b = 0;
        }
        return b;
    }
    
    public void tickDespawn() {
        final int i = super.entityData.get(ThrownTrident.ID_LOYALTY);
        if (super.pickup != Pickup.ALLOWED || i <= 0) {
            super.tickDespawn();
        }
    }
    
    @Override
    protected float getWaterInertia() {
        return 0.99f;
    }
    
    @Override
    public boolean shouldRender(final double x, final double y, final double z) {
        return true;
    }
    
    static {
        ID_LOYALTY = SynchedEntityData.defineId(ThrownTrident.class, EntityDataSerializers.BYTE);
        ID_FOIL = SynchedEntityData.defineId(ThrownTrident.class, EntityDataSerializers.BOOLEAN);
    }
}
