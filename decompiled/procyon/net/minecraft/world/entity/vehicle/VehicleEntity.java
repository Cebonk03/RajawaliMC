// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Explosion;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.entity.Vehicle;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;

public abstract class VehicleEntity extends Entity
{
    public static final EntityDataAccessor<Integer> DATA_ID_HURT;
    public static final EntityDataAccessor<Integer> DATA_ID_HURTDIR;
    public static final EntityDataAccessor<Float> DATA_ID_DAMAGE;
    
    public VehicleEntity(final EntityType<?> type, final Level level) {
        super(type, level);
    }
    
    @Override
    public boolean hurtClient(final DamageSource damageSource) {
        return true;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, float amount) {
        if (this.isRemoved()) {
            return true;
        }
        if (this.isInvulnerableToBase(damageSource)) {
            return false;
        }
        final Vehicle vehicle = (Vehicle)this.getBukkitEntity();
        final org.bukkit.entity.Entity attacker = (damageSource.getEntity() == null) ? null : damageSource.getEntity().getBukkitEntity();
        final VehicleDamageEvent event = new VehicleDamageEvent(vehicle, attacker, amount);
        if (!event.callEvent()) {
            return false;
        }
        amount = (float)event.getDamage();
        this.setHurtDir(-this.getHurtDir());
        this.setHurtTime(10);
        this.markHurt();
        this.setDamage(this.getDamage() + amount * 10.0f);
        this.gameEvent(GameEvent.ENTITY_DAMAGE, damageSource.getEntity());
        final Entity entity = damageSource.getEntity();
        boolean b = false;
        Label_0160: {
            if (entity instanceof final Player player) {
                if (player.getAbilities().instabuild) {
                    b = true;
                    break Label_0160;
                }
            }
            b = false;
        }
        final boolean flag = b;
        if ((flag || this.getDamage() <= 40.0f) && !this.shouldSourceDestroy(damageSource)) {
            if (flag) {
                final VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, attacker);
                if (!destroyEvent.callEvent()) {
                    this.setDamage(40.0f);
                    return true;
                }
                this.discard(EntityRemoveEvent.Cause.DEATH);
            }
        }
        else {
            final VehicleDestroyEvent destroyEvent = new VehicleDestroyEvent(vehicle, attacker);
            if (!destroyEvent.callEvent()) {
                this.setDamage(40.0f);
                return true;
            }
            this.destroy(level, damageSource);
        }
        return true;
    }
    
    protected boolean shouldSourceDestroy(final DamageSource damageSource) {
        return false;
    }
    
    @Override
    public boolean ignoreExplosion(final Explosion explosion) {
        return explosion.getIndirectSourceEntity() instanceof Mob && !explosion.level().getGameRules().get(GameRules.MOB_GRIEFING);
    }
    
    public void destroy(final ServerLevel level, final Item dropItem) {
        this.kill(level);
        if (level.getGameRules().get(GameRules.ENTITY_DROPS)) {
            final ItemStack itemStack = new ItemStack(dropItem);
            itemStack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
            this.spawnAtLocation(level, itemStack);
        }
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(VehicleEntity.DATA_ID_HURT, 0);
        builder.define(VehicleEntity.DATA_ID_HURTDIR, 1);
        builder.define(VehicleEntity.DATA_ID_DAMAGE, 0.0f);
    }
    
    public void setHurtTime(final int hurtTime) {
        super.entityData.set(VehicleEntity.DATA_ID_HURT, hurtTime);
    }
    
    public void setHurtDir(final int hurtDir) {
        super.entityData.set(VehicleEntity.DATA_ID_HURTDIR, hurtDir);
    }
    
    public void setDamage(final float damage) {
        super.entityData.set(VehicleEntity.DATA_ID_DAMAGE, damage);
    }
    
    public float getDamage() {
        return super.entityData.get(VehicleEntity.DATA_ID_DAMAGE);
    }
    
    public int getHurtTime() {
        return super.entityData.get(VehicleEntity.DATA_ID_HURT);
    }
    
    public int getHurtDir() {
        return super.entityData.get(VehicleEntity.DATA_ID_HURTDIR);
    }
    
    protected void destroy(final ServerLevel level, final DamageSource damageSource) {
        this.destroy(level, this.getDropItem());
    }
    
    @Override
    public int getDimensionChangingDelay() {
        return 10;
    }
    
    public abstract Item getDropItem();
    
    static {
        DATA_ID_HURT = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
        DATA_ID_HURTDIR = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
        DATA_ID_DAMAGE = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
    }
}
