// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import org.bukkit.event.entity.CreatureSpawnEvent;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerEntity;
import org.bukkit.entity.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.phys.HitResult;
import java.util.Objects;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.google.common.base.MoreObjects;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.projectiles.ProjectileSource;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.util.Mth;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.Entity;

public abstract class Projectile extends Entity implements TraceableEntity
{
    private static final boolean DEFAULT_LEFT_OWNER = false;
    private static final boolean DEFAULT_HAS_BEEN_SHOT = false;
    public EntityReference<Entity> owner;
    public boolean leftOwner;
    private boolean leftOwnerChecked;
    public boolean hasBeenShot;
    private Entity lastDeflectedBy;
    protected boolean hitCancelled;
    private static int loadedThisTick;
    private static int loadedTick;
    private int loadedLifetime;
    
    protected Projectile(final EntityType<? extends Projectile> type, final Level level) {
        super(type, level);
        this.leftOwner = false;
        this.hasBeenShot = false;
        this.hitCancelled = false;
        this.loadedLifetime = 0;
        super.hittableByProjectile = (type == null || type.isRedirectableProjectile || type == EntityType.SHULKER_BULLET);
    }
    
    @Override
    public void setPos(final double x, final double y, final double z) {
        final int currentTick = MinecraftServer.currentTick;
        if (Projectile.loadedTick != currentTick) {
            Projectile.loadedTick = currentTick;
            Projectile.loadedThisTick = 0;
        }
        final int previousX = Mth.floor(this.getX()) >> 4;
        final int previousZ = Mth.floor(this.getZ()) >> 4;
        final int newX = Mth.floor(x) >> 4;
        final int newZ = Mth.floor(z) >> 4;
        if (previousX != newX || previousZ != newZ) {
            final boolean isLoaded = ((ServerChunkCache)this.level().getChunkSource()).getChunkAtIfLoadedImmediately(newX, newZ) != null;
            if (!isLoaded) {
                if (Projectile.loadedThisTick > UniverseConfig.maxProjectileLoadsPerTick) {
                    if (++this.loadedLifetime > UniverseConfig.maxProjectileLoadsPerProjectile) {
                        this.discard();
                    }
                    return;
                }
                ++Projectile.loadedThisTick;
            }
        }
        super.setPos(x, y, z);
    }
    
    protected void setOwner(final EntityReference<Entity> owner) {
        this.owner = owner;
        this.refreshProjectileSource(false);
    }
    
    public void setOwner(final Entity owner) {
        this.setOwner(EntityReference.of(owner));
    }
    
    public void refreshProjectileSource(final boolean fillCache) {
        if (fillCache) {
            this.getOwner();
        }
        final Entity owner = this.getOwner();
        if (owner != null && super.projectileSource == null) {
            final CraftEntity bukkitEntity = owner.getBukkitEntity();
            if (bukkitEntity instanceof final ProjectileSource projSource) {
                super.projectileSource = projSource;
            }
        }
    }
    
    @Override
    public Entity getOwner() {
        return EntityReference.getEntity(this.owner, this.level());
    }
    
    public Entity getEffectSource() {
        return MoreObjects.firstNonNull(this.getOwner(), this);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        EntityReference.store(this.owner, output, "Owner");
        if (this.leftOwner) {
            output.putBoolean("LeftOwner", true);
        }
        output.putBoolean("HasBeenShot", this.hasBeenShot);
    }
    
    protected boolean ownedBy(final Entity entity) {
        return this.owner != null && this.owner.matches(entity);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.setOwner(EntityReference.read(input, "Owner"));
        if (this instanceof ThrownEnderpearl && this.level().paperConfig().fixes.disableUnloadedChunkEnderpearlExploit && this.level().paperConfig().misc.legacyEnderPearlBehavior) {
            this.owner = null;
        }
        this.leftOwner = input.getBooleanOr("LeftOwner", false);
        this.hasBeenShot = input.getBooleanOr("HasBeenShot", false);
    }
    
    @Override
    public void restoreFrom(final Entity entity) {
        super.restoreFrom(entity);
        if (entity instanceof final Projectile projectile) {
            this.owner = projectile.owner;
        }
    }
    
    @Override
    public void tick() {
        if (!this.hasBeenShot) {
            this.gameEvent(GameEvent.PROJECTILE_SHOOT, this.getOwner());
            this.hasBeenShot = true;
        }
        this.checkLeftOwner();
        super.tick();
        this.leftOwnerChecked = false;
    }
    
    protected void checkLeftOwner() {
        if (!this.leftOwner && !this.leftOwnerChecked) {
            this.leftOwner = this.isOutsideOwnerCollisionRange();
            this.leftOwnerChecked = true;
        }
    }
    
    private boolean isOutsideOwnerCollisionRange() {
        final Entity owner = this.getOwner();
        if (owner != null) {
            final AABB aabb = this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0);
            return owner.getRootVehicle().getSelfAndPassengers().filter(EntitySelector.CAN_BE_PICKED).noneMatch(entity -> aabb.intersects(entity.getBoundingBox()));
        }
        return true;
    }
    
    public Vec3 getMovementToShoot(final double x, final double y, final double z, final float velocity, float inaccuracy) {
        if (UniverseConfig.alwaysAccurateProjectiles) {
            inaccuracy = 0.0f;
        }
        return new Vec3(x, y, z).normalize().add(super.random.triangle(0.0, 0.0172275 * inaccuracy), super.random.triangle(0.0, 0.0172275 * inaccuracy), super.random.triangle(0.0, 0.0172275 * inaccuracy)).scale(velocity);
    }
    
    public void shoot(final double x, final double y, final double z, final float velocity, final float inaccuracy) {
        final Vec3 movementToShoot = this.getMovementToShoot(x, y, z, velocity, inaccuracy);
        this.setDeltaMovement(movementToShoot);
        super.needsSync = true;
        final double d = movementToShoot.horizontalDistance();
        this.setYRot((float)(Mth.atan2(movementToShoot.x, movementToShoot.z) * 180.0 / 3.1415927410125732));
        this.setXRot((float)(Mth.atan2(movementToShoot.y, d) * 180.0 / 3.1415927410125732));
        super.yRotO = this.getYRot();
        super.xRotO = this.getXRot();
    }
    
    public void shootFromRotation(final Entity shooter, final float x, final float y, final float z, final float velocity, final float inaccuracy) {
        final float f = -Mth.sin(y * 0.017453292f) * Mth.cos(x * 0.017453292f);
        final float f2 = -Mth.sin((x + z) * 0.017453292f);
        final float f3 = Mth.cos(y * 0.017453292f) * Mth.cos(x * 0.017453292f);
        this.shoot(f, f2, f3, velocity, inaccuracy);
        Vec3 knownMovement = shooter.getKnownMovement();
        if (Double.isNaN(knownMovement.x) || Double.isNaN(knownMovement.y) || Double.isNaN(knownMovement.z)) {
            knownMovement = new Vec3(0.0, 0.0, 0.0);
        }
        if (!shooter.level().paperConfig().misc.disableRelativeProjectileVelocity) {
            this.setDeltaMovement(this.getDeltaMovement().add(knownMovement.x, shooter.onGround() ? 0.0 : knownMovement.y, knownMovement.z));
        }
    }
    
    @Override
    public void onAboveBubbleColumn(final boolean downwards, final BlockPos pos) {
        final double d = downwards ? -0.03 : 0.1;
        this.setDeltaMovement(this.getDeltaMovement().add(0.0, d, 0.0));
        Entity.sendBubbleColumnParticles(this.level(), pos);
    }
    
    @Override
    public void onInsideBubbleColumn(final boolean downwards) {
        final double d = downwards ? -0.03 : 0.06;
        this.setDeltaMovement(this.getDeltaMovement().add(0.0, d, 0.0));
        this.resetFallDistance();
    }
    
    public static <T extends Projectile> T spawnProjectileFromRotation(final ProjectileFactory<T> factory, final ServerLevel level, final ItemStack spawnedFrom, final LivingEntity owner, final float z, final float velocity, final float inaccuracy) {
        return spawnProjectileFromRotationDelayed(factory, level, spawnedFrom, owner, z, velocity, inaccuracy).spawn();
    }
    
    public static <T extends Projectile> Delayed<T> spawnProjectileFromRotationDelayed(final ProjectileFactory<T> factory, final ServerLevel level, final ItemStack spawnedFrom, final LivingEntity owner, final float z, final float velocity, final float inaccuracy) {
        return spawnProjectileDelayed(factory.create(level, owner, spawnedFrom), level, spawnedFrom, projectile -> projectile.shootFromRotation(owner, owner.getXRot(), owner.getYRot(), z, velocity, inaccuracy));
    }
    
    public static <T extends Projectile> T spawnProjectileUsingShoot(final ProjectileFactory<T> factory, final ServerLevel level, final ItemStack spawnedFrom, final LivingEntity owner, final double x, final double y, final double z, final float velocity, final float inaccuracy) {
        return spawnProjectile(factory.create(level, owner, spawnedFrom), level, spawnedFrom, projectile -> projectile.shoot(x, y, z, velocity, inaccuracy));
    }
    
    public static <T extends Projectile> T spawnProjectileUsingShoot(final T projectile, final ServerLevel level, final ItemStack spawnedFrom, final double x, final double y, final double z, final float velocity, final float inaccuracy) {
        return spawnProjectileUsingShootDelayed(projectile, level, spawnedFrom, x, y, z, velocity, inaccuracy).spawn();
    }
    
    public static <T extends Projectile> Delayed<T> spawnProjectileUsingShootDelayed(final T projectile, final ServerLevel level, final ItemStack spawnedFrom, final double x, final double y, final double z, final float velocity, final float inaccuracy) {
        return spawnProjectileDelayed(projectile, level, spawnedFrom, projectile1 -> projectile.shoot(x, y, z, velocity, inaccuracy));
    }
    
    public static <T extends Projectile> T spawnProjectile(final T projectile, final ServerLevel level, final ItemStack spawnedFrom) {
        return spawnProjectile(projectile, level, spawnedFrom, projectile1 -> {});
    }
    
    public static <T extends Projectile> T spawnProjectile(final T projectile, final ServerLevel level, final ItemStack stack, final Consumer<T> adapter) {
        return spawnProjectileDelayed(projectile, level, stack, adapter).spawn();
    }
    
    public static <T extends Projectile> Delayed<T> spawnProjectileDelayed(final T projectile, final ServerLevel level, final ItemStack stack, final Consumer<T> adapter) {
        adapter.accept(projectile);
        return new Delayed<T>(projectile, level, stack);
    }
    
    public void applyOnProjectileSpawned(final ServerLevel level, final ItemStack spawnedFrom) {
        EnchantmentHelper.onProjectileSpawned(level, spawnedFrom, this, item -> {});
        if (this instanceof final AbstractArrow abstractArrow) {
            final ItemStack weaponItem = abstractArrow.getWeaponItem();
            if (weaponItem != null && !weaponItem.isEmpty() && !spawnedFrom.getItem().equals(weaponItem.getItem())) {
                final ItemStack firedFromWeapon = weaponItem;
                final AbstractArrow obj = abstractArrow;
                Objects.requireNonNull(obj);
                EnchantmentHelper.onProjectileSpawned(level, firedFromWeapon, this, obj::onItemBreak);
            }
        }
    }
    
    public ProjectileDeflection preHitTargetOrDeflectSelf(final HitResult hitResult) {
        final ProjectileHitEvent event = CraftEventFactory.callProjectileHitEvent(this, hitResult);
        this.hitCancelled = (event != null && event.isCancelled());
        if (hitResult.getType() == HitResult.Type.BLOCK || !this.hitCancelled) {
            return this.hitTargetOrDeflectSelf(hitResult);
        }
        return ProjectileDeflection.NONE;
    }
    
    protected ProjectileDeflection hitTargetOrDeflectSelf(final HitResult hitResult) {
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            final EntityHitResult entityHitResult = (EntityHitResult)hitResult;
            final Entity entity = entityHitResult.getEntity();
            final ProjectileDeflection projectileDeflection = entity.deflection(this);
            if (projectileDeflection != ProjectileDeflection.NONE) {
                if (entity != this.lastDeflectedBy && this.deflect(projectileDeflection, entity, this.owner, false)) {
                    this.lastDeflectedBy = entity;
                }
                return projectileDeflection;
            }
        }
        else if (this.shouldBounceOnWorldBorder() && hitResult instanceof BlockHitResult) {
            final BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            if (blockHitResult.isWorldBorderHit()) {
                final ProjectileDeflection projectileDeflection2 = ProjectileDeflection.REVERSE;
                if (this.deflect(projectileDeflection2, null, this.owner, false)) {
                    this.setDeltaMovement(this.getDeltaMovement().scale(0.2));
                    return projectileDeflection2;
                }
            }
        }
        this.onHit(hitResult);
        return ProjectileDeflection.NONE;
    }
    
    protected boolean shouldBounceOnWorldBorder() {
        return false;
    }
    
    public boolean deflect(final ProjectileDeflection deflection, final Entity entity, final EntityReference<Entity> owner, final boolean deflectedByPlayer) {
        deflection.deflect(this, entity, super.random);
        if (!this.level().isClientSide()) {
            this.setOwner(owner);
            this.onDeflection(deflectedByPlayer);
        }
        return true;
    }
    
    protected void onDeflection(final boolean deflectedByPlayer) {
    }
    
    protected void onItemBreak(final Item item) {
    }
    
    protected void onHit(final HitResult result) {
        final HitResult.Type type = result.getType();
        if (type == HitResult.Type.ENTITY) {
            final EntityHitResult entityHitResult = (EntityHitResult)result;
            final Entity entity = entityHitResult.getEntity();
            if (entity.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE) && entity instanceof Projectile) {
                final Projectile projectile = (Projectile)entity;
                projectile.deflect(ProjectileDeflection.AIM_DEFLECT, this.getOwner(), this.owner, true);
            }
            this.onHitEntity(entityHitResult);
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, result.getLocation(), GameEvent.Context.of(this, null));
        }
        else if (type == HitResult.Type.BLOCK) {
            final BlockHitResult blockHitResult = (BlockHitResult)result;
            this.onHitBlock(blockHitResult);
            final BlockPos blockPos = blockHitResult.getBlockPos();
            this.level().gameEvent(GameEvent.PROJECTILE_LAND, blockPos, GameEvent.Context.of(this, this.level().getBlockState(blockPos)));
        }
    }
    
    protected void onHitEntity(final EntityHitResult result) {
    }
    
    protected void onHitBlock(final BlockHitResult result) {
        if (this.hitCancelled) {
            return;
        }
        final BlockState blockState = this.level().getBlockState(result.getBlockPos());
        blockState.onProjectileHit(this.level(), blockState, result, this);
    }
    
    public boolean canHitEntityPublic(final Entity target) {
        return this.canHitEntity(target);
    }
    
    protected boolean canHitEntity(final Entity target) {
        if (!target.canBeHitByProjectile()) {
            return false;
        }
        final Entity owner = this.getOwner();
        if (owner instanceof ServerPlayer) {
            final org.bukkit.entity.Entity collided = target.getBukkitEntity();
            final Player shooter = (Player)owner.getBukkitEntity();
            if (!shooter.canSee(collided)) {
                return false;
            }
        }
        return owner == null || this.leftOwner || !owner.isPassengerOfSameVehicle(target);
    }
    
    protected void updateRotation() {
        final Vec3 deltaMovement = this.getDeltaMovement();
        final double d = deltaMovement.horizontalDistance();
        this.setXRot(lerpRotation(super.xRotO, (float)(Mth.atan2(deltaMovement.y, d) * 180.0 / 3.1415927410125732)));
        this.setYRot(lerpRotation(super.yRotO, (float)(Mth.atan2(deltaMovement.x, deltaMovement.z) * 180.0 / 3.1415927410125732)));
    }
    
    protected static float lerpRotation(float currentRotation, final float targetRotation) {
        currentRotation += Math.round((targetRotation - currentRotation) / 360.0f) * 360.0f;
        return Mth.lerp(0.2f, currentRotation, targetRotation);
    }
    
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity entity) {
        final Entity owner = this.getOwner();
        return new ClientboundAddEntityPacket(this, entity, (owner == null) ? 0 : owner.getId());
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        final Entity entity = this.level().getEntity(packet.getData());
        if (entity != null) {
            this.setOwner(entity);
        }
    }
    
    @Override
    public boolean mayInteract(final ServerLevel level, final BlockPos pos) {
        final Entity owner = this.getOwner();
        return (owner instanceof net.minecraft.world.entity.player.Player) ? owner.mayInteract(level, pos) : (owner == null || level.getGameRules().get(GameRules.MOB_GRIEFING));
    }
    
    public boolean mayBreak(final ServerLevel level) {
        return this.getType().is(EntityTypeTags.IMPACT_PROJECTILES) && level.getGameRules().get(GameRules.PROJECTILES_CAN_BREAK_BLOCKS);
    }
    
    @Override
    public boolean isPickable() {
        return this.getType().isRedirectableProjectile;
    }
    
    @Override
    public float getPickRadius() {
        return this.isPickable() ? 1.0f : 0.0f;
    }
    
    public DoubleDoubleImmutablePair calculateHorizontalHurtKnockbackDirection(final LivingEntity entity, final DamageSource damageSource) {
        final double d = this.getDeltaMovement().x;
        final double d2 = this.getDeltaMovement().z;
        return DoubleDoubleImmutablePair.of(d, d2);
    }
    
    @Override
    public int getDimensionChangingDelay() {
        return 2;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (!this.isInvulnerableToBase(damageSource)) {
            this.markHurt();
        }
        return false;
    }
    
    static {
        Projectile.loadedThisTick = 0;
    }
    
    record Delayed<T extends Projectile>(T projectile, ServerLevel world, ItemStack projectileStack) {
        public boolean attemptSpawn() {
            if (!this.world.addFreshEntity(this.projectile)) {
                return false;
            }
            this.projectile.applyOnProjectileSpawned(this.world, this.projectileStack);
            return true;
        }
        
        public T spawn() {
            this.attemptSpawn();
            return this.projectile();
        }
        
        public boolean attemptSpawn(final CreatureSpawnEvent.SpawnReason reason) {
            if (!this.world.addFreshEntity(this.projectile, reason)) {
                return false;
            }
            this.projectile.applyOnProjectileSpawned(this.world, this.projectileStack);
            return true;
        }
        
        public T spawn(final CreatureSpawnEvent.SpawnReason reason) {
            this.attemptSpawn(reason);
            return this.projectile();
        }
    }
    
    @FunctionalInterface
    public interface ProjectileFactory<T extends Projectile>
    {
        T create(final ServerLevel p0, final LivingEntity p1, final ItemStack p2);
    }
}
