// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.item;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.entity.Item;
import net.minecraft.world.entity.player.Player;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.Explosion;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import java.util.Objects;
import java.util.Iterator;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import java.util.List;
import com.universeprojects.util.collection.lists.SimpleEntityList;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MoverType;
import net.minecraft.tags.FluidTags;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.ItemTags;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.kyori.adventure.util.TriState;
import java.util.UUID;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.Entity;

public class ItemEntity extends Entity implements TraceableEntity
{
    public static final EntityDataAccessor<ItemStack> DATA_ITEM;
    private static final float FLOAT_HEIGHT = 0.1f;
    public static final float EYE_HEIGHT = 0.2125f;
    private static final int LIFETIME = 6000;
    private static final int INFINITE_PICKUP_DELAY = 32767;
    private static final int INFINITE_LIFETIME = -32768;
    private static final int DEFAULT_HEALTH = 5;
    private static final short DEFAULT_AGE = 0;
    private static final short DEFAULT_PICKUP_DELAY = 0;
    public int age;
    public int pickupDelay;
    public int health;
    public EntityReference<Entity> thrower;
    public UUID target;
    public float bobOffs;
    public boolean canMobPickup;
    private int despawnRate;
    public TriState frictionState;
    public final boolean artificial;
    
    public ItemEntity(final EntityType<? extends ItemEntity> type, final Level level) {
        super(type, level);
        this.age = 0;
        this.pickupDelay = 0;
        this.health = 5;
        this.bobOffs = super.random.nextFloat() * 3.1415927f * 2.0f;
        this.canMobPickup = true;
        this.despawnRate = -1;
        this.frictionState = TriState.NOT_SET;
        if (GlobalConfiguration.get().misc.sendFullPosForItemEntities) {
            this.setRequiresPrecisePosition(true);
        }
        this.setYRot(super.random.nextFloat() * 360.0f);
        this.artificial = false;
    }
    
    public ItemEntity(final Level world, final double x, final double y, final double z, final ItemStack stack, final boolean randomVelocity) {
        super(EntityType.ITEM, world);
        this.age = 0;
        this.pickupDelay = 0;
        this.health = 5;
        this.bobOffs = super.random.nextFloat() * 3.1415927f * 2.0f;
        this.canMobPickup = true;
        this.despawnRate = -1;
        this.frictionState = TriState.NOT_SET;
        if (GlobalConfiguration.get().misc.sendFullPosForItemEntities) {
            this.setRequiresPrecisePosition(true);
        }
        this.health = 5;
        this.artificial = true;
        this.setPos(x, y, z);
        this.setItem(stack);
        if (randomVelocity) {
            this.setYRot(super.random.nextFloat() * 360.0f);
            this.setDeltaMovement(super.random.nextDouble() * 0.2 - 0.1, 0.2, super.random.nextDouble() * 0.2 - 0.1);
        }
        else {
            this.bobOffs = 0.0f;
        }
    }
    
    public ItemEntity(final Level level, final double posX, final double posY, final double posZ, final ItemStack stack) {
        this(EntityType.ITEM, level);
        this.setPos(posX, posY, posZ);
        this.setDeltaMovement(super.random.nextDouble() * 0.2 - 0.1, 0.2, super.random.nextDouble() * 0.2 - 0.1);
        this.setItem(stack);
    }
    
    public ItemEntity(final Level level, final double posX, final double posY, final double posZ, final ItemStack stack, final double deltaX, final double deltaY, final double deltaZ) {
        this(EntityType.ITEM, level);
        this.setPos(posX, posY, posZ);
        this.setDeltaMovement(deltaX, deltaY, deltaZ);
        this.setItem(stack);
    }
    
    @Override
    public boolean dampensVibrations() {
        return this.getItem().is(ItemTags.DAMPENS_VIBRATIONS);
    }
    
    @Override
    public Entity getOwner() {
        return EntityReference.getEntity(this.thrower, this.level());
    }
    
    @Override
    public void restoreFrom(final Entity entity) {
        super.restoreFrom(entity);
        if (entity instanceof final ItemEntity itemEntity) {
            this.thrower = itemEntity.thrower;
        }
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(ItemEntity.DATA_ITEM, ItemStack.EMPTY);
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }
    
    @Override
    public void inactiveTick() {
        super.inactiveTick();
        if (this.pickupDelay > 0 && this.pickupDelay != 32767) {
            --this.pickupDelay;
        }
        if (this.age != -32768) {
            ++this.age;
        }
        if (this.age >= this.despawnRate) {
            if (CraftEventFactory.callItemDespawnEvent(this).isCancelled()) {
                this.age = 0;
                return;
            }
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
    }
    
    @Override
    public void tick() {
        if (this.getItem().isEmpty()) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        else {
            super.tick();
            if (this.pickupDelay > 0 && this.pickupDelay != 32767) {
                --this.pickupDelay;
            }
            super.xo = this.getX();
            super.yo = this.getY();
            super.zo = this.getZ();
            final Vec3 deltaMovement = this.getDeltaMovement();
            if (this.isInWater() && this.getFluidHeight(FluidTags.WATER) > 0.10000000149011612) {
                this.setUnderwaterMovement();
            }
            else if (this.isInLava() && this.getFluidHeight(FluidTags.LAVA) > 0.10000000149011612) {
                this.setUnderLavaMovement();
            }
            else {
                this.applyGravity();
            }
            super.noPhysics = !this.level().noCollision(this, this.getBoundingBox().deflate(1.0E-7));
            if (super.noPhysics) {
                this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ());
            }
            if (!this.onGround() || this.getDeltaMovement().horizontalDistanceSqr() > 9.999999747378752E-6 || (super.tickCount + this.getId()) % 4 == 0) {
                this.move(MoverType.SELF, this.getDeltaMovement());
                this.applyEffectsFromBlocks();
                float f = 0.98f;
                if (this.frictionState == TriState.FALSE) {
                    f = 1.0f;
                }
                else if (this.onGround()) {
                    f = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.98f;
                }
                this.setDeltaMovement(this.getDeltaMovement().multiply(f, 0.98, f));
                if (this.onGround()) {
                    final Vec3 deltaMovement2 = this.getDeltaMovement();
                    if (deltaMovement2.y < 0.0) {
                        this.setDeltaMovement(deltaMovement2.multiply(1.0, -0.5, 1.0));
                    }
                }
            }
            final boolean flag = Mth.floor(super.xo) != Mth.floor(this.getX()) || Mth.floor(super.yo) != Mth.floor(this.getY()) || Mth.floor(super.zo) != Mth.floor(this.getZ());
            final int i = flag ? 2 : 40;
            if (super.tickCount % i == 0) {
                this.mergeWithNeighbours();
            }
            if (this.age != -32768) {
                ++this.age;
            }
            super.needsSync |= this.updateInWaterStateAndDoFluidPushing();
            final double d = this.getDeltaMovement().subtract(deltaMovement).lengthSqr();
            if (d > 0.01) {
                super.needsSync = true;
            }
            if (this.age >= this.despawnRate) {
                if (CraftEventFactory.callItemDespawnEvent(this).isCancelled()) {
                    this.age = 0;
                    return;
                }
                this.discard(EntityRemoveEvent.Cause.DESPAWN);
            }
        }
    }
    
    @Override
    public Vec3 getScaledVector(final Vec3 source, final int scaleValue) {
        return (scaleValue <= 1) ? source : source.scale(scaleValue * 0.5);
    }
    
    @Override
    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return this.getOnPos(0.999999f);
    }
    
    private void setUnderwaterMovement() {
        this.setFluidMovement(0.9900000095367432);
    }
    
    private void setUnderLavaMovement() {
        this.setFluidMovement(0.949999988079071);
    }
    
    private void setFluidMovement(final double multiplier) {
        final Vec3 deltaMovement = this.getDeltaMovement();
        this.setDeltaMovement(deltaMovement.x * multiplier, deltaMovement.y + ((deltaMovement.y < 0.05999999865889549) ? 5.0E-4f : 0.0f), deltaMovement.z * multiplier);
    }
    
    private void mergeWithNeighbours() {
        if (this.isMergable()) {
            final double radius = this.level().spigotConfig.itemMerge;
            SimpleEntityList<ItemEntity> items;
            if (UniverseConfig.maxItemMergeAttemptsPerTick != -1) {
                this.level().moonrise$getEntityLookup().getEntities((Class<? extends Entity>)ItemEntity.class, (Entity)null, this.getBoundingBox().inflate(radius, this.level().paperConfig().entities.behavior.onlyMergeItemsHorizontally ? 0.0 : (radius - 0.5), radius), (List<? super Entity>)(items = new SimpleEntityList<ItemEntity>()), neighbour -> neighbour != this && neighbour.isMergable(), UniverseConfig.maxItemMergeAttemptsPerTick);
            }
            else {
                items = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(radius, this.level().paperConfig().entities.behavior.onlyMergeItemsHorizontally ? 0.0 : (radius - 0.5), radius), neighbour -> neighbour != this && neighbour.isMergable());
            }
            for (final ItemEntity itemEntity : items) {
                if (this.level().paperConfig().fixes.fixItemsMergingThroughWalls && this.level().clipDirect(this.position(), itemEntity.position(), CollisionContext.of(this)) == HitResult.Type.BLOCK) {
                    continue;
                }
                this.tryToMerge(itemEntity);
                if (this.isRemoved()) {
                    break;
                }
            }
        }
    }
    
    private boolean isMergable() {
        final ItemStack item;
        return this.isAlive() && this.pickupDelay != 32767 && this.age != -32768 && this.age < this.despawnRate && (item = this.getItem()).getCount() < item.getMaxStackSize();
    }
    
    private void tryToMerge(final ItemEntity itemEntity) {
        if (this.artificial ^ itemEntity.artificial) {
            return;
        }
        final ItemStack item = this.getItem();
        final ItemStack item2 = itemEntity.getItem();
        if (Objects.equals(this.target, itemEntity.target) && areMergable(item, item2)) {
            if (item2.getCount() < item.getCount()) {
                merge(this, item, itemEntity, item2);
            }
            else {
                merge(itemEntity, item2, this, item);
            }
        }
    }
    
    public static boolean areMergable(final ItemStack destinationStack, final ItemStack originStack) {
        return originStack.getCount() + destinationStack.getCount() <= originStack.getMaxStackSize() && ItemStack.isSameItemSameComponents(destinationStack, originStack);
    }
    
    public static ItemStack merge(final ItemStack destinationStack, final ItemStack originStack, final int amount) {
        final int min = Math.min(Math.min(destinationStack.getMaxStackSize(), amount) - destinationStack.getCount(), originStack.getCount());
        final ItemStack itemStack = destinationStack.copyWithCount(destinationStack.getCount() + min);
        originStack.shrink(min);
        return itemStack;
    }
    
    private static void merge(final ItemEntity destinationEntity, final ItemStack destinationStack, final ItemStack originStack) {
        final ItemStack itemStack = merge(destinationStack, originStack, 64);
        destinationEntity.setItem(itemStack);
    }
    
    private static void merge(final ItemEntity destinationEntity, final ItemStack destinationStack, final ItemEntity originEntity, final ItemStack originStack) {
        if (!CraftEventFactory.callItemMergeEvent(originEntity, destinationEntity)) {
            return;
        }
        merge(destinationEntity, destinationStack, originStack);
        destinationEntity.pickupDelay = Math.max(destinationEntity.pickupDelay, originEntity.pickupDelay);
        destinationEntity.age = Math.min(destinationEntity.age, originEntity.age);
        if (originStack.isEmpty()) {
            originEntity.discard(EntityRemoveEvent.Cause.MERGE);
        }
    }
    
    @Override
    public boolean fireImmune() {
        return !this.getItem().canBeHurtBy(this.damageSources().inFire()) || super.fireImmune();
    }
    
    @Override
    protected boolean shouldPlayLavaHurtSound() {
        return this.health <= 0 || super.tickCount % 10 == 0;
    }
    
    @Override
    public final boolean hurtClient(final DamageSource damageSource) {
        return !this.isInvulnerableToBase(damageSource) && this.getItem().canBeHurtBy(damageSource);
    }
    
    @Override
    public final boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableToBase(damageSource)) {
            return false;
        }
        if (!level.getGameRules().get(GameRules.MOB_GRIEFING) && damageSource.getEntity() instanceof Mob) {
            return false;
        }
        if (!this.getItem().canBeHurtBy(damageSource)) {
            return false;
        }
        if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount)) {
            return false;
        }
        this.markHurt();
        this.health -= (int)amount;
        this.gameEvent(GameEvent.ENTITY_DAMAGE, damageSource.getEntity());
        if (this.health <= 0) {
            this.getItem().onDestroyed(this);
            this.discard(EntityRemoveEvent.Cause.DEATH);
        }
        return true;
    }
    
    @Override
    public boolean ignoreExplosion(final Explosion explosion) {
        return !explosion.shouldAffectBlocklikeEntities() || super.ignoreExplosion(explosion);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.putShort("Health", (short)this.health);
        output.putShort("Age", (short)this.age);
        output.putShort("PickupDelay", (short)this.pickupDelay);
        EntityReference.store(this.thrower, output, "Thrower");
        output.storeNullable("Owner", UUIDUtil.CODEC, this.target);
        if (!this.getItem().isEmpty()) {
            output.store("Item", ItemStack.CODEC, this.getItem());
        }
        if (this.frictionState != TriState.NOT_SET) {
            output.putString("Paper.FrictionState", this.frictionState.toString());
        }
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        this.health = input.getShortOr("Health", (short)5);
        this.age = input.getShortOr("Age", (short)0);
        this.pickupDelay = input.getShortOr("PickupDelay", (short)0);
        this.target = input.read("Owner", UUIDUtil.CODEC).orElse(null);
        this.thrower = EntityReference.read(input, "Thrower");
        this.setItem(input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY));
        input.getString("Paper.FrictionState").ifPresent(frictionState -> {
            try {
                this.frictionState = TriState.valueOf(frictionState);
            }
            catch (final Exception ignored) {
                LogUtils.getLogger().error("Unknown friction state {} for {}", frictionState, this);
            }
            return;
        });
        if (this.getItem().isEmpty()) {
            this.discard(null);
        }
    }
    
    @Override
    public void playerTouch(final Player entity) {
        ItemStack item = this.getItem();
        final net.minecraft.world.item.Item item2 = item.getItem();
        final int count = item.getCount();
        final int canHold = entity.getInventory().canHold(item);
        final int remaining = count - canHold;
        boolean flyAtPlayer = false;
        if (this.pickupDelay <= 0) {
            final PlayerAttemptPickupItemEvent attemptEvent = new PlayerAttemptPickupItemEvent((org.bukkit.entity.Player)entity.getBukkitEntity(), (Item)this.getBukkitEntity(), remaining);
            this.level().getCraftServer().getPluginManager().callEvent(attemptEvent);
            flyAtPlayer = attemptEvent.getFlyAtPlayer();
            if (attemptEvent.isCancelled()) {
                if (flyAtPlayer) {
                    entity.take(this, count);
                }
                return;
            }
        }
        if (this.pickupDelay <= 0 && canHold > 0) {
            item.setCount(canHold);
            final PlayerPickupItemEvent playerEvent = new PlayerPickupItemEvent((org.bukkit.entity.Player)entity.getBukkitEntity(), (Item)this.getBukkitEntity(), remaining);
            playerEvent.setCancelled(!playerEvent.getPlayer().getCanPickupItems());
            this.level().getCraftServer().getPluginManager().callEvent(playerEvent);
            flyAtPlayer = playerEvent.getFlyAtPlayer();
            if (playerEvent.isCancelled()) {
                item.setCount(count);
                if (flyAtPlayer) {
                    entity.take(this, count);
                }
                return;
            }
            final EntityPickupItemEvent entityEvent = new EntityPickupItemEvent(entity.getBukkitEntity(), (Item)this.getBukkitEntity(), remaining);
            entityEvent.setCancelled(!entityEvent.getEntity().getCanPickupItems());
            this.level().getCraftServer().getPluginManager().callEvent(entityEvent);
            if (entityEvent.isCancelled()) {
                item.setCount(count);
                return;
            }
            final ItemStack current = this.getItem();
            if (!item.equals(current)) {
                item = current;
            }
            else {
                item.setCount(canHold + remaining);
            }
            this.pickupDelay = 0;
        }
        else if (this.pickupDelay == 0) {
            this.pickupDelay = -1;
        }
        if (this.pickupDelay == 0 && (this.target == null || this.target.equals(entity.getUUID())) && entity.getInventory().add(item)) {
            if (flyAtPlayer) {
                entity.take(this, count);
            }
            if (item.isEmpty()) {
                this.discard(EntityRemoveEvent.Cause.PICKUP);
                item.setCount(count);
            }
            entity.awardStat(Stats.ITEM_PICKED_UP.get(item2), count);
            entity.onItemPickup(this);
        }
    }
    
    @Override
    public Component getName() {
        final Component customName = this.getCustomName();
        return (customName != null) ? customName : this.getItem().getItemName();
    }
    
    @Override
    public boolean isAttackable() {
        return false;
    }
    
    @Override
    public Entity teleport(final TeleportTransition teleportTransition) {
        final Entity entity = super.teleport(teleportTransition);
        if (entity instanceof final ItemEntity itemEntity) {
            itemEntity.mergeWithNeighbours();
        }
        return entity;
    }
    
    public ItemStack getItem() {
        return this.getEntityData().get(ItemEntity.DATA_ITEM);
    }
    
    public void setItem(final ItemStack stack) {
        this.getEntityData().set(ItemEntity.DATA_ITEM, stack);
        this.despawnRate = (this.level().paperConfig().entities.spawning.altItemDespawnRate.enabled ? this.level().paperConfig().entities.spawning.altItemDespawnRate.items.getOrDefault(stack.getItem(), this.level().spigotConfig.itemDespawnRate) : this.level().spigotConfig.itemDespawnRate);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (ItemEntity.DATA_ITEM.equals(key)) {
            this.getItem().setEntityRepresentation(this);
        }
    }
    
    public void setTarget(final UUID target) {
        this.target = target;
    }
    
    public void setThrower(final Entity thrower) {
        this.thrower = EntityReference.of(thrower);
    }
    
    public int getAge() {
        return this.age;
    }
    
    public void setDefaultPickUpDelay() {
        this.pickupDelay = 10;
    }
    
    public void setNoPickUpDelay() {
        this.pickupDelay = 0;
    }
    
    public void setNeverPickUp() {
        this.pickupDelay = 32767;
    }
    
    public void setPickUpDelay(final int pickupDelay) {
        this.pickupDelay = pickupDelay;
    }
    
    public boolean hasPickUpDelay() {
        return this.pickupDelay > 0;
    }
    
    public void setUnlimitedLifetime() {
        this.age = -32768;
    }
    
    public void setExtendedLifetime() {
        this.age = -6000;
    }
    
    public void makeFakeItem() {
        this.setNeverPickUp();
        this.age = this.despawnRate - 1;
    }
    
    public static float getSpin(final float age, final float bobOffset) {
        return age / 20.0f + bobOffset;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.AMBIENT;
    }
    
    @Override
    public float getVisualRotationYInDegrees() {
        return 180.0f - getSpin(this.getAge() + 0.5f, this.bobOffs) / 6.2831855f * 360.0f;
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        return (slot == 0) ? SlotAccess.of(this::getItem, this::setItem) : super.getSlot(slot);
    }
    
    @Override
    public void updateFluidOnEyes() {
    }
    
    @Override
    public boolean isEyeInFluid(final TagKey<Fluid> fluidTag) {
        return false;
    }
    
    static {
        DATA_ITEM = SynchedEntityData.defineId(ItemEntity.class, EntityDataSerializers.ITEM_STACK);
    }
}
