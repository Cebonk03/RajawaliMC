// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.decoration;

import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LightLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.Explosion;
import org.bukkit.event.entity.EntityRemoveEvent;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.event.entity.EntityDeathEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.Event;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import java.util.Iterator;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import java.util.function.Predicate;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.core.Rotations;
import net.minecraft.world.entity.LivingEntity;

public class ArmorStand extends LivingEntity
{
    public static final int WOBBLE_TIME = 5;
    private static final boolean ENABLE_ARMS = true;
    public static final Rotations DEFAULT_HEAD_POSE;
    public static final Rotations DEFAULT_BODY_POSE;
    public static final Rotations DEFAULT_LEFT_ARM_POSE;
    public static final Rotations DEFAULT_RIGHT_ARM_POSE;
    public static final Rotations DEFAULT_LEFT_LEG_POSE;
    public static final Rotations DEFAULT_RIGHT_LEG_POSE;
    private static final EntityDimensions MARKER_DIMENSIONS;
    private static final EntityDimensions BABY_DIMENSIONS;
    private static final double FEET_OFFSET = 0.1;
    private static final double CHEST_OFFSET = 0.9;
    private static final double LEGS_OFFSET = 0.4;
    private static final double HEAD_OFFSET = 1.6;
    public static final int DISABLE_TAKING_OFFSET = 8;
    public static final int DISABLE_PUTTING_OFFSET = 16;
    public static final int CLIENT_FLAG_SMALL = 1;
    public static final int CLIENT_FLAG_SHOW_ARMS = 4;
    public static final int CLIENT_FLAG_NO_BASEPLATE = 8;
    public static final int CLIENT_FLAG_MARKER = 16;
    public static final EntityDataAccessor<Byte> DATA_CLIENT_FLAGS;
    public static final EntityDataAccessor<Rotations> DATA_HEAD_POSE;
    public static final EntityDataAccessor<Rotations> DATA_BODY_POSE;
    public static final EntityDataAccessor<Rotations> DATA_LEFT_ARM_POSE;
    public static final EntityDataAccessor<Rotations> DATA_RIGHT_ARM_POSE;
    public static final EntityDataAccessor<Rotations> DATA_LEFT_LEG_POSE;
    public static final EntityDataAccessor<Rotations> DATA_RIGHT_LEG_POSE;
    private static final Predicate<Entity> RIDABLE_MINECARTS;
    private static final boolean DEFAULT_INVISIBLE = false;
    private static final int DEFAULT_DISABLED_SLOTS = 0;
    private static final boolean DEFAULT_SMALL = false;
    private static final boolean DEFAULT_SHOW_ARMS = false;
    private static final boolean DEFAULT_NO_BASE_PLATE = false;
    private static final boolean DEFAULT_MARKER = false;
    private boolean invisible;
    public long lastHit;
    public int disabledSlots;
    public boolean canMove;
    public boolean canTick;
    public boolean canTickSetByAPI;
    public boolean noTickEquipmentDirty;
    
    public ArmorStand(final EntityType<? extends ArmorStand> type, final Level level) {
        super(type, level);
        this.invisible = false;
        this.disabledSlots = 0;
        this.canMove = true;
        this.canTick = true;
        this.canTickSetByAPI = false;
        this.noTickEquipmentDirty = false;
        if (level != null) {
            this.canTick = level.paperConfig().entities.armorStands.tick;
        }
    }
    
    public ArmorStand(final Level level, final double x, final double y, final double z) {
        this(EntityType.ARMOR_STAND, level);
        this.setPos(x, y, z);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return LivingEntity.createLivingAttributes().add(Attributes.STEP_HEIGHT, 0.0);
    }
    
    @Override
    public float getBukkitYaw() {
        return this.getYRot();
    }
    
    @Override
    public void refreshDimensions() {
        final double x = this.getX();
        final double y = this.getY();
        final double z = this.getZ();
        super.refreshDimensions();
        this.setPos(x, y, z);
    }
    
    private boolean hasPhysics() {
        return !this.isMarker() && !this.isNoGravity();
    }
    
    @Override
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && this.hasPhysics();
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ArmorStand.DATA_CLIENT_FLAGS, (Byte)0);
        builder.define(ArmorStand.DATA_HEAD_POSE, ArmorStand.DEFAULT_HEAD_POSE);
        builder.define(ArmorStand.DATA_BODY_POSE, ArmorStand.DEFAULT_BODY_POSE);
        builder.define(ArmorStand.DATA_LEFT_ARM_POSE, ArmorStand.DEFAULT_LEFT_ARM_POSE);
        builder.define(ArmorStand.DATA_RIGHT_ARM_POSE, ArmorStand.DEFAULT_RIGHT_ARM_POSE);
        builder.define(ArmorStand.DATA_LEFT_LEG_POSE, ArmorStand.DEFAULT_LEFT_LEG_POSE);
        builder.define(ArmorStand.DATA_RIGHT_LEG_POSE, ArmorStand.DEFAULT_RIGHT_LEG_POSE);
    }
    
    @Override
    public boolean canUseSlot(final EquipmentSlot slot) {
        return slot != EquipmentSlot.BODY && slot != EquipmentSlot.SADDLE && !this.isDisabled(slot);
    }
    
    @Override
    public void setItemSlot(final EquipmentSlot slot, final ItemStack stack, final boolean silent) {
        super.setItemSlot(slot, stack, silent);
        this.noTickEquipmentDirty = true;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Invisible", this.isInvisible());
        output.putBoolean("Small", this.isSmall());
        output.putBoolean("ShowArms", this.showArms());
        output.putInt("DisabledSlots", this.disabledSlots);
        output.putBoolean("NoBasePlate", !this.showBasePlate());
        if (this.isMarker()) {
            output.putBoolean("Marker", this.isMarker());
        }
        output.store("Pose", ArmorStandPose.CODEC, this.getArmorStandPose());
        if (this.canTickSetByAPI) {
            output.putBoolean("Paper.CanTickOverride", this.canTick);
        }
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setInvisible(input.getBooleanOr("Invisible", false));
        this.setSmall(input.getBooleanOr("Small", false));
        this.setShowArms(input.getBooleanOr("ShowArms", false));
        this.disabledSlots = input.getIntOr("DisabledSlots", 0);
        this.setNoBasePlate(input.getBooleanOr("NoBasePlate", false));
        this.setMarker(input.getBooleanOr("Marker", false));
        super.noPhysics = !this.hasPhysics();
        input.read("Pose", ArmorStandPose.CODEC).ifPresent(this::setArmorStandPose);
        if (input.getInt("Paper.CanTickOverride").isPresent()) {
            this.canTick = input.getBooleanOr("Paper.CanTickOverride", true);
            this.canTickSetByAPI = true;
        }
    }
    
    @Override
    public boolean isCollidable(final boolean ignoreClimbing) {
        return false;
    }
    
    @Override
    protected void doPush(final Entity entity) {
    }
    
    @Override
    protected void pushEntities() {
        if (!this.level().paperConfig().entities.armorStands.doCollisionEntityLookups) {
            return;
        }
        for (final Entity entity : this.level().getEntitiesOfClass(AbstractMinecart.class, this.getBoundingBox(), (Predicate<? super AbstractMinecart>)ArmorStand.RIDABLE_MINECARTS)) {
            if (this.distanceToSqr(entity) <= 0.2) {
                entity.push(this);
            }
        }
    }
    
    @Override
    public InteractionResult interactAt(final Player player, final Vec3 vec, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (this.isMarker() || itemInHand.is(Items.NAME_TAG)) {
            return InteractionResult.PASS;
        }
        if (player.isSpectator()) {
            return InteractionResult.SUCCESS;
        }
        if (player.level().isClientSide()) {
            return InteractionResult.SUCCESS_SERVER;
        }
        final EquipmentSlot equipmentSlotForItem = this.getEquipmentSlotForItem(itemInHand);
        if (itemInHand.isEmpty()) {
            final EquipmentSlot clickedSlot = this.getClickedSlot(vec);
            final EquipmentSlot equipmentSlot = this.isDisabled(clickedSlot) ? equipmentSlotForItem : clickedSlot;
            if (this.hasItemInSlot(equipmentSlot) && this.swapItem(player, equipmentSlot, itemInHand, hand)) {
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        else {
            if (this.isDisabled(equipmentSlotForItem)) {
                return InteractionResult.FAIL;
            }
            if (equipmentSlotForItem.getType() == EquipmentSlot.Type.HAND && !this.showArms()) {
                return InteractionResult.FAIL;
            }
            if (this.swapItem(player, equipmentSlotForItem, itemInHand, hand)) {
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        return InteractionResult.PASS;
    }
    
    private EquipmentSlot getClickedSlot(final Vec3 vector) {
        EquipmentSlot equipmentSlot = EquipmentSlot.MAINHAND;
        final boolean isSmall = this.isSmall();
        final double d = vector.y / (this.getScale() * this.getAgeScale());
        final EquipmentSlot equipmentSlot2 = EquipmentSlot.FEET;
        if (d >= 0.1 && d < 0.1 + (isSmall ? 0.8 : 0.45) && this.hasItemInSlot(equipmentSlot2)) {
            equipmentSlot = EquipmentSlot.FEET;
        }
        else if (d >= 0.9 + (isSmall ? 0.3 : 0.0) && d < 0.9 + (isSmall ? 1.0 : 0.7) && this.hasItemInSlot(EquipmentSlot.CHEST)) {
            equipmentSlot = EquipmentSlot.CHEST;
        }
        else if (d >= 0.4 && d < 0.4 + (isSmall ? 1.0 : 0.8) && this.hasItemInSlot(EquipmentSlot.LEGS)) {
            equipmentSlot = EquipmentSlot.LEGS;
        }
        else if (d >= 1.6 && this.hasItemInSlot(EquipmentSlot.HEAD)) {
            equipmentSlot = EquipmentSlot.HEAD;
        }
        else if (!this.hasItemInSlot(EquipmentSlot.MAINHAND) && this.hasItemInSlot(EquipmentSlot.OFFHAND)) {
            equipmentSlot = EquipmentSlot.OFFHAND;
        }
        return equipmentSlot;
    }
    
    public boolean isDisabled(final EquipmentSlot slot) {
        return (this.disabledSlots & 1 << slot.getFilterBit(0)) != 0x0 || (slot.getType() == EquipmentSlot.Type.HAND && !this.showArms());
    }
    
    private boolean swapItem(final Player player, final EquipmentSlot slot, final ItemStack stack, final InteractionHand hand) {
        final ItemStack itemBySlot = this.getItemBySlot(slot);
        if (!itemBySlot.isEmpty() && (this.disabledSlots & 1 << slot.getFilterBit(8)) != 0x0) {
            return false;
        }
        if (itemBySlot.isEmpty() && (this.disabledSlots & 1 << slot.getFilterBit(16)) != 0x0) {
            return false;
        }
        final org.bukkit.inventory.ItemStack armorStandItem = CraftItemStack.asCraftMirror(itemBySlot);
        final org.bukkit.inventory.ItemStack playerHeldItem = CraftItemStack.asCraftMirror(stack);
        final org.bukkit.entity.Player player2 = (org.bukkit.entity.Player)player.getBukkitEntity();
        final org.bukkit.entity.ArmorStand self = (org.bukkit.entity.ArmorStand)this.getBukkitEntity();
        final org.bukkit.inventory.EquipmentSlot slot2 = CraftEquipmentSlot.getSlot(slot);
        final org.bukkit.inventory.EquipmentSlot hand2 = CraftEquipmentSlot.getHand(hand);
        final PlayerArmorStandManipulateEvent armorStandManipulateEvent = new PlayerArmorStandManipulateEvent(player2, self, playerHeldItem, armorStandItem, slot2, hand2);
        this.level().getCraftServer().getPluginManager().callEvent(armorStandManipulateEvent);
        if (armorStandManipulateEvent.isCancelled()) {
            return true;
        }
        if (player.hasInfiniteMaterials() && itemBySlot.isEmpty() && !stack.isEmpty()) {
            this.setItemSlot(slot, stack.copyWithCount(1));
            return true;
        }
        if (stack.isEmpty() || stack.getCount() <= 1) {
            this.setItemSlot(slot, stack);
            player.setItemInHand(hand, itemBySlot);
            return true;
        }
        if (!itemBySlot.isEmpty()) {
            return false;
        }
        this.setItemSlot(slot, stack.split(1));
        return true;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isRemoved()) {
            return false;
        }
        if (!level.getGameRules().get(GameRules.MOB_GRIEFING) && damageSource.getEntity() instanceof Mob) {
            return false;
        }
        if (damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount)) {
                return false;
            }
            this.kill(level, damageSource);
            return false;
        }
        else {
            if (this.isInvulnerableTo(level, damageSource) || this.isMarker()) {
                return false;
            }
            if (damageSource.is(DamageTypeTags.IS_EXPLOSION)) {
                if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, true, this.invisible)) {
                    return false;
                }
                final EntityDeathEvent event = this.brokenByAnything(level, damageSource);
                if (!event.isCancelled()) {
                    this.kill(level, damageSource, false);
                }
                return false;
            }
            else if (damageSource.is(DamageTypeTags.IGNITES_ARMOR_STANDS)) {
                if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, true, this.invisible)) {
                    return false;
                }
                if (this.isOnFire()) {
                    this.causeDamage(level, damageSource, 0.15f);
                }
                else {
                    this.igniteForSeconds(5.0f);
                }
                return false;
            }
            else if (damageSource.is(DamageTypeTags.BURNS_ARMOR_STANDS) && this.getHealth() > 0.5f) {
                if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, true, this.invisible)) {
                    return false;
                }
                this.causeDamage(level, damageSource, 4.0f);
                return false;
            }
            else {
                if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, true, this.invisible)) {
                    return false;
                }
                final boolean isCanBreakArmorStand = damageSource.is(DamageTypeTags.CAN_BREAK_ARMOR_STAND);
                final boolean isAlwaysKillsArmorStands = damageSource.is(DamageTypeTags.ALWAYS_KILLS_ARMOR_STANDS);
                if (!isCanBreakArmorStand && !isAlwaysKillsArmorStands) {
                    return false;
                }
                final Entity entity = damageSource.getEntity();
                if (entity instanceof final Player player) {
                    if (!player.getAbilities().mayBuild) {
                        return false;
                    }
                }
                if (damageSource.isCreativePlayer()) {
                    this.playBrokenSound();
                    this.showBreakingParticles();
                    this.kill(level, damageSource);
                    return true;
                }
                final long gameTime = level.getGameTime();
                if (gameTime - this.lastHit > 5L && !isAlwaysKillsArmorStands) {
                    level.broadcastEntityEvent(this, (byte)32);
                    this.gameEvent(GameEvent.ENTITY_DAMAGE, damageSource.getEntity());
                    this.lastHit = gameTime;
                }
                else {
                    final EntityDeathEvent event2 = this.brokenByPlayer(level, damageSource);
                    this.showBreakingParticles();
                    if (!event2.isCancelled()) {
                        this.kill(level, damageSource, false);
                    }
                }
                return true;
            }
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 32) {
            if (this.level().isClientSide()) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ARMOR_STAND_HIT, this.getSoundSource(), 0.3f, 1.0f, false);
                this.lastHit = this.level().getGameTime();
            }
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double d = this.getBoundingBox().getSize() * 4.0;
        if (Double.isNaN(d) || d == 0.0) {
            d = 4.0;
        }
        d *= 64.0;
        return distance < d * d;
    }
    
    private void showBreakingParticles() {
        if (this.level() instanceof final ServerLevel serverLevel) {
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_PLANKS.defaultBlockState()), this.getX(), this.getY(0.6666666666666666), this.getZ(), 10, this.getBbWidth() / 4.0f, this.getBbHeight() / 4.0f, this.getBbWidth() / 4.0f, 0.05);
        }
    }
    
    private void causeDamage(final ServerLevel level, final DamageSource damageSource, final float damageAmount) {
        float health = this.getHealth();
        health -= damageAmount;
        if (health <= 0.5f) {
            final EntityDeathEvent event = this.brokenByAnything(level, damageSource);
            if (!event.isCancelled()) {
                this.kill(level, damageSource, false);
            }
        }
        else {
            this.setHealth(health);
            this.gameEvent(GameEvent.ENTITY_DAMAGE, damageSource.getEntity());
        }
    }
    
    private EntityDeathEvent brokenByPlayer(final ServerLevel level, final DamageSource damageSource) {
        final ItemStack itemStack = new ItemStack(Items.ARMOR_STAND);
        itemStack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
        super.drops.add(new DefaultDrop(itemStack, stack -> Block.popResource(this.level(), this.blockPosition(), stack)));
        return this.brokenByAnything(level, damageSource);
    }
    
    private EntityDeathEvent brokenByAnything(final ServerLevel level, final DamageSource damageSource) {
        this.playBrokenSound();
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            final ItemStack itemStack = super.equipment.get(equipmentSlot);
            if (!itemStack.isEmpty()) {
                super.drops.add(new DefaultDrop(itemStack, stack -> Block.popResource(this.level(), this.blockPosition().above(), stack)));
            }
        }
        final EntityDeathEvent event = this.dropAllDeathLoot(level, damageSource);
        if (!event.isCancelled()) {
            for (final EquipmentSlot equipmentSlot2 : EquipmentSlot.VALUES) {
                super.equipment.set(equipmentSlot2, ItemStack.EMPTY);
            }
        }
        return event;
    }
    
    private void playBrokenSound() {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ARMOR_STAND_BREAK, this.getSoundSource(), 1.0f, 1.0f);
    }
    
    @Override
    protected void tickHeadTurn(final float yBodyRot) {
        super.yBodyRotO = super.yRotO;
        super.yBodyRot = this.getYRot();
    }
    
    @Override
    public void travel(final Vec3 travelVector) {
        if (this.hasPhysics()) {
            super.travel(travelVector);
        }
    }
    
    @Override
    public void setYBodyRot(final float offset) {
        super.yRotO = offset;
        super.yBodyRotO = offset;
        super.yHeadRot = offset;
        super.yHeadRotO = offset;
    }
    
    @Override
    public void setYHeadRot(final float rotation) {
        super.yRotO = rotation;
        super.yBodyRotO = rotation;
        super.yHeadRot = rotation;
        super.yHeadRotO = rotation;
    }
    
    @Override
    protected void updateInvisibilityStatus() {
        this.setInvisible(this.invisible);
    }
    
    @Override
    public void setInvisible(final boolean invisible) {
        super.setInvisible(this.invisible = invisible);
    }
    
    @Override
    public boolean isBaby() {
        return this.isSmall();
    }
    
    @Override
    public void tick() {
        if (!this.canTick) {
            if (this.noTickEquipmentDirty) {
                this.detectEquipmentUpdates();
                this.noTickEquipmentDirty = false;
            }
            return;
        }
        super.tick();
    }
    
    @Override
    public void kill(final ServerLevel level) {
        this.kill(level, null);
    }
    
    public void kill(final ServerLevel level, final DamageSource damageSource) {
        this.kill(level, damageSource, true);
    }
    
    public void kill(final ServerLevel level, final DamageSource damageSource, final boolean callEvent) {
        if (callEvent) {
            final EntityDeathEvent event = CraftEventFactory.callEntityDeathEvent(this, (damageSource == null) ? this.damageSources().genericKill() : damageSource, super.drops);
            if (event.isCancelled()) {
                return;
            }
        }
        this.remove(RemovalReason.KILLED, EntityRemoveEvent.Cause.DEATH);
        this.gameEvent(GameEvent.ENTITY_DIE);
    }
    
    @Override
    public boolean ignoreExplosion(final Explosion explosion) {
        return !explosion.shouldAffectBlocklikeEntities() || this.isInvisible();
    }
    
    @Override
    public PushReaction getPistonPushReaction() {
        return this.isMarker() ? PushReaction.IGNORE : super.getPistonPushReaction();
    }
    
    @Override
    public boolean isIgnoringBlockTriggers() {
        return this.isMarker();
    }
    
    public void setSmall(final boolean small) {
        super.entityData.set(ArmorStand.DATA_CLIENT_FLAGS, this.setBit(super.entityData.get(ArmorStand.DATA_CLIENT_FLAGS), 1, small));
    }
    
    public boolean isSmall() {
        return (super.entityData.get(ArmorStand.DATA_CLIENT_FLAGS) & 0x1) != 0x0;
    }
    
    public void setShowArms(final boolean showArms) {
        super.entityData.set(ArmorStand.DATA_CLIENT_FLAGS, this.setBit(super.entityData.get(ArmorStand.DATA_CLIENT_FLAGS), 4, showArms));
    }
    
    public boolean showArms() {
        return (super.entityData.get(ArmorStand.DATA_CLIENT_FLAGS) & 0x4) != 0x0;
    }
    
    public void setNoBasePlate(final boolean noBasePlate) {
        super.entityData.set(ArmorStand.DATA_CLIENT_FLAGS, this.setBit(super.entityData.get(ArmorStand.DATA_CLIENT_FLAGS), 8, noBasePlate));
    }
    
    public boolean showBasePlate() {
        return (super.entityData.get(ArmorStand.DATA_CLIENT_FLAGS) & 0x8) == 0x0;
    }
    
    public void setMarker(final boolean marker) {
        super.entityData.set(ArmorStand.DATA_CLIENT_FLAGS, this.setBit(super.entityData.get(ArmorStand.DATA_CLIENT_FLAGS), 16, marker));
    }
    
    public boolean isMarker() {
        return (super.entityData.get(ArmorStand.DATA_CLIENT_FLAGS) & 0x10) != 0x0;
    }
    
    private byte setBit(byte oldBit, final int offset, final boolean value) {
        if (value) {
            oldBit |= (byte)offset;
        }
        else {
            oldBit &= (byte)~offset;
        }
        return oldBit;
    }
    
    public void setHeadPose(final Rotations headPose) {
        super.entityData.set(ArmorStand.DATA_HEAD_POSE, headPose);
    }
    
    public void setBodyPose(final Rotations bodyPose) {
        super.entityData.set(ArmorStand.DATA_BODY_POSE, bodyPose);
    }
    
    public void setLeftArmPose(final Rotations leftArmPose) {
        super.entityData.set(ArmorStand.DATA_LEFT_ARM_POSE, leftArmPose);
    }
    
    public void setRightArmPose(final Rotations rightArmPose) {
        super.entityData.set(ArmorStand.DATA_RIGHT_ARM_POSE, rightArmPose);
    }
    
    public void setLeftLegPose(final Rotations leftLegPose) {
        super.entityData.set(ArmorStand.DATA_LEFT_LEG_POSE, leftLegPose);
    }
    
    public void setRightLegPose(final Rotations rightLegPose) {
        super.entityData.set(ArmorStand.DATA_RIGHT_LEG_POSE, rightLegPose);
    }
    
    public Rotations getHeadPose() {
        return super.entityData.get(ArmorStand.DATA_HEAD_POSE);
    }
    
    public Rotations getBodyPose() {
        return super.entityData.get(ArmorStand.DATA_BODY_POSE);
    }
    
    public Rotations getLeftArmPose() {
        return super.entityData.get(ArmorStand.DATA_LEFT_ARM_POSE);
    }
    
    public Rotations getRightArmPose() {
        return super.entityData.get(ArmorStand.DATA_RIGHT_ARM_POSE);
    }
    
    public Rotations getLeftLegPose() {
        return super.entityData.get(ArmorStand.DATA_LEFT_LEG_POSE);
    }
    
    public Rotations getRightLegPose() {
        return super.entityData.get(ArmorStand.DATA_RIGHT_LEG_POSE);
    }
    
    @Override
    public boolean isPickable() {
        return super.isPickable() && !this.isMarker();
    }
    
    @Override
    public boolean skipAttackInteraction(final Entity entity) {
        if (entity instanceof final Player player) {
            if (!this.level().mayInteract(player, this.blockPosition())) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }
    
    @Override
    public Fallsounds getFallSounds() {
        return new Fallsounds(SoundEvents.ARMOR_STAND_FALL, SoundEvents.ARMOR_STAND_FALL);
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ARMOR_STAND_HIT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ARMOR_STAND_BREAK;
    }
    
    @Override
    public void thunderHit(final ServerLevel level, final LightningBolt lightning) {
    }
    
    @Override
    public boolean isAffectedByPotions() {
        return false;
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (ArmorStand.DATA_CLIENT_FLAGS.equals(key)) {
            this.refreshDimensions();
            super.blocksBuilding = !this.isMarker();
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    public boolean attackable() {
        return false;
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.getDimensionsMarker(this.isMarker());
    }
    
    private EntityDimensions getDimensionsMarker(final boolean isMarker) {
        if (isMarker) {
            return ArmorStand.MARKER_DIMENSIONS;
        }
        return this.isBaby() ? ArmorStand.BABY_DIMENSIONS : this.getType().getDimensions();
    }
    
    @Override
    public Vec3 getLightProbePosition(final float partialTick) {
        if (this.isMarker()) {
            final AABB aabb = this.getDimensionsMarker(false).makeBoundingBox(this.position());
            BlockPos blockPos = this.blockPosition();
            int i = Integer.MIN_VALUE;
            for (final BlockPos blockPos2 : BlockPos.betweenClosed(BlockPos.containing(aabb.minX, aabb.minY, aabb.minZ), BlockPos.containing(aabb.maxX, aabb.maxY, aabb.maxZ))) {
                final int max = Math.max(this.level().getBrightness(LightLayer.BLOCK, blockPos2), this.level().getBrightness(LightLayer.SKY, blockPos2));
                if (max == 15) {
                    return Vec3.atCenterOf(blockPos2);
                }
                if (max <= i) {
                    continue;
                }
                i = max;
                blockPos = blockPos2.immutable();
            }
            return Vec3.atCenterOf(blockPos);
        }
        return super.getLightProbePosition(partialTick);
    }
    
    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.ARMOR_STAND);
    }
    
    @Override
    public boolean canBeSeenByAnyone() {
        return !this.isInvisible() && !this.isMarker();
    }
    
    public void setArmorStandPose(final ArmorStandPose armorStandPose) {
        this.setHeadPose(armorStandPose.head());
        this.setBodyPose(armorStandPose.body());
        this.setLeftArmPose(armorStandPose.leftArm());
        this.setRightArmPose(armorStandPose.rightArm());
        this.setLeftLegPose(armorStandPose.leftLeg());
        this.setRightLegPose(armorStandPose.rightLeg());
    }
    
    public ArmorStandPose getArmorStandPose() {
        return new ArmorStandPose(this.getHeadPose(), this.getBodyPose(), this.getLeftArmPose(), this.getRightArmPose(), this.getLeftLegPose(), this.getRightLegPose());
    }
    
    @Override
    public void move(final MoverType type, final Vec3 movement) {
        if (this.canMove) {
            super.move(type, movement);
        }
    }
    
    static {
        DEFAULT_HEAD_POSE = new Rotations(0.0f, 0.0f, 0.0f);
        DEFAULT_BODY_POSE = new Rotations(0.0f, 0.0f, 0.0f);
        DEFAULT_LEFT_ARM_POSE = new Rotations(-10.0f, 0.0f, -10.0f);
        DEFAULT_RIGHT_ARM_POSE = new Rotations(-15.0f, 0.0f, 10.0f);
        DEFAULT_LEFT_LEG_POSE = new Rotations(-1.0f, 0.0f, -1.0f);
        DEFAULT_RIGHT_LEG_POSE = new Rotations(1.0f, 0.0f, 1.0f);
        MARKER_DIMENSIONS = EntityDimensions.fixed(0.0f, 0.0f);
        BABY_DIMENSIONS = EntityType.ARMOR_STAND.getDimensions().scale(0.5f).withEyeHeight(0.9875f);
        DATA_CLIENT_FLAGS = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.BYTE);
        DATA_HEAD_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
        DATA_BODY_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
        DATA_LEFT_ARM_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
        DATA_RIGHT_ARM_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
        DATA_LEFT_LEG_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
        DATA_RIGHT_LEG_POSE = SynchedEntityData.defineId(ArmorStand.class, EntityDataSerializers.ROTATIONS);
        RIDABLE_MINECARTS = (entity -> {
            final boolean b;
            if (entity instanceof final AbstractMinecart abstractMinecart) {
                if (abstractMinecart.isRideable()) {
                    return b;
                }
            }
            return b;
        });
    }
    
    record ArmorStandPose(Rotations head, Rotations body, Rotations leftArm, Rotations rightArm, Rotations leftLeg, Rotations rightLeg) {
        public static final ArmorStandPose DEFAULT;
        public static final Codec<ArmorStandPose> CODEC;
        
        static {
            DEFAULT = new ArmorStandPose(ArmorStand.DEFAULT_HEAD_POSE, ArmorStand.DEFAULT_BODY_POSE, ArmorStand.DEFAULT_LEFT_ARM_POSE, ArmorStand.DEFAULT_RIGHT_ARM_POSE, ArmorStand.DEFAULT_LEFT_LEG_POSE, ArmorStand.DEFAULT_RIGHT_LEG_POSE);
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Rotations.CODEC.optionalFieldOf("Head", ArmorStand.DEFAULT_HEAD_POSE).forGetter(ArmorStandPose::head), Rotations.CODEC.optionalFieldOf("Body", ArmorStand.DEFAULT_BODY_POSE).forGetter(ArmorStandPose::body), Rotations.CODEC.optionalFieldOf("LeftArm", ArmorStand.DEFAULT_LEFT_ARM_POSE).forGetter(ArmorStandPose::leftArm), Rotations.CODEC.optionalFieldOf("RightArm", ArmorStand.DEFAULT_RIGHT_ARM_POSE).forGetter(ArmorStandPose::rightArm), Rotations.CODEC.optionalFieldOf("LeftLeg", ArmorStand.DEFAULT_LEFT_LEG_POSE).forGetter(ArmorStandPose::leftLeg), Rotations.CODEC.optionalFieldOf("RightLeg", ArmorStand.DEFAULT_RIGHT_LEG_POSE).forGetter(ArmorStandPose::rightLeg)).apply(instance, ArmorStandPose::new));
        }
    }
}
