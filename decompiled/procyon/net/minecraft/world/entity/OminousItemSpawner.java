// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.Position;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;

public class OminousItemSpawner extends Entity
{
    private static final int SPAWN_ITEM_DELAY_MIN = 60;
    private static final int SPAWN_ITEM_DELAY_MAX = 120;
    private static final String TAG_SPAWN_ITEM_AFTER_TICKS = "spawn_item_after_ticks";
    private static final String TAG_ITEM = "item";
    public static final EntityDataAccessor<ItemStack> DATA_ITEM;
    public static final int TICKS_BEFORE_ABOUT_TO_SPAWN_SOUND = 36;
    public long spawnItemAfterTicks;
    
    public OminousItemSpawner(final EntityType<? extends OminousItemSpawner> type, final Level level) {
        super(type, level);
        super.noPhysics = true;
    }
    
    public static OminousItemSpawner create(final Level level, final ItemStack item) {
        final OminousItemSpawner ominousItemSpawner = new OminousItemSpawner(EntityType.OMINOUS_ITEM_SPAWNER, level);
        ominousItemSpawner.spawnItemAfterTicks = level.random.nextIntBetweenInclusive(60, 120);
        ominousItemSpawner.setItem(item);
        return ominousItemSpawner;
    }
    
    @Override
    public void tick() {
        super.tick();
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            this.tickServer(serverLevel);
        }
        else {
            this.tickClient();
        }
    }
    
    private void tickServer(final ServerLevel level) {
        if (super.tickCount == this.spawnItemAfterTicks - 36L) {
            level.playSound(null, this.blockPosition(), SoundEvents.TRIAL_SPAWNER_ABOUT_TO_SPAWN_ITEM, SoundSource.NEUTRAL);
        }
        if (super.tickCount >= this.spawnItemAfterTicks) {
            this.spawnItem();
            this.kill(level);
        }
    }
    
    private void tickClient() {
        if (this.level().getGameTime() % 5L == 0L) {
            this.addParticles();
        }
    }
    
    private void spawnItem() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final ItemStack item = this.getItem();
            if (!item.isEmpty()) {
                final Item item2 = item.getItem();
                Entity entity;
                if (item2 instanceof final ProjectileItem projectileItem) {
                    entity = this.spawnProjectile(serverLevel, projectileItem, item);
                }
                else {
                    entity = new ItemEntity(serverLevel, this.getX(), this.getY(), this.getZ(), item);
                    serverLevel.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.OMINOUS_ITEM_SPAWNER);
                }
                serverLevel.levelEvent(3021, this.blockPosition(), 1);
                serverLevel.gameEvent(entity, GameEvent.ENTITY_PLACE, this.position());
                this.setItem(ItemStack.EMPTY);
            }
        }
    }
    
    private Entity spawnProjectile(final ServerLevel level, final ProjectileItem projectileItem, final ItemStack stack) {
        final ProjectileItem.DispenseConfig dispenseConfig = projectileItem.createDispenseConfig();
        dispenseConfig.overrideDispenseEvent().ifPresent(i -> level.levelEvent(i, this.blockPosition(), 0));
        final Direction direction = Direction.DOWN;
        final Projectile projectile = Projectile.spawnProjectileUsingShootDelayed(projectileItem.asProjectile(level, this.position(), stack, direction), level, stack, direction.getStepX(), direction.getStepY(), direction.getStepZ(), dispenseConfig.power(), dispenseConfig.uncertainty()).spawn(CreatureSpawnEvent.SpawnReason.OMINOUS_ITEM_SPAWNER);
        projectile.setOwner(this);
        return projectile;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(OminousItemSpawner.DATA_ITEM, ItemStack.EMPTY);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setItem(input.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY));
        this.spawnItemAfterTicks = input.getLongOr("spawn_item_after_ticks", 0L);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        if (!this.getItem().isEmpty()) {
            output.store("item", ItemStack.CODEC, this.getItem());
        }
        output.putLong("spawn_item_after_ticks", this.spawnItemAfterTicks);
    }
    
    @Override
    protected boolean canAddPassenger(final Entity passenger) {
        return false;
    }
    
    @Override
    protected boolean couldAcceptPassenger() {
        return false;
    }
    
    @Override
    protected void addPassenger(final Entity passenger) {
        throw new IllegalStateException("Should never addPassenger without checking couldAcceptPassenger()");
    }
    
    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }
    
    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }
    
    public void addParticles() {
        final Vec3 vec3 = this.position();
        for (int randomInt = super.random.nextIntBetweenInclusive(1, 3), i = 0; i < randomInt; ++i) {
            final double d = 0.4;
            final Vec3 vec4 = new Vec3(this.getX() + 0.4 * (super.random.nextGaussian() - super.random.nextGaussian()), this.getY() + 0.4 * (super.random.nextGaussian() - super.random.nextGaussian()), this.getZ() + 0.4 * (super.random.nextGaussian() - super.random.nextGaussian()));
            final Vec3 vec5 = vec3.vectorTo(vec4);
            this.level().addParticle(ParticleTypes.OMINOUS_SPAWNING, vec3.x(), vec3.y(), vec3.z(), vec5.x(), vec5.y(), vec5.z());
        }
    }
    
    public ItemStack getItem() {
        return this.getEntityData().get(OminousItemSpawner.DATA_ITEM);
    }
    
    public void setItem(final ItemStack item) {
        this.getEntityData().set(OminousItemSpawner.DATA_ITEM, item);
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return false;
    }
    
    static {
        DATA_ITEM = SynchedEntityData.defineId(OminousItemSpawner.class, EntityDataSerializers.ITEM_STACK);
    }
}
