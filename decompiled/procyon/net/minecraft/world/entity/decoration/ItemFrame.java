// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.decoration;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import io.papermc.paper.event.player.PlayerItemFrameChangeEvent;
import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import java.util.Objects;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;

public class ItemFrame extends HangingEntity
{
    public static final EntityDataAccessor<ItemStack> DATA_ITEM;
    public static final EntityDataAccessor<Integer> DATA_ROTATION;
    public static final int NUM_ROTATIONS = 8;
    private static final float DEPTH = 0.0625f;
    private static final float WIDTH = 0.75f;
    private static final float HEIGHT = 0.75f;
    private static final byte DEFAULT_ROTATION = 0;
    private static final float DEFAULT_DROP_CHANCE = 1.0f;
    private static final boolean DEFAULT_INVISIBLE = false;
    private static final boolean DEFAULT_FIXED = false;
    public float dropChance;
    public boolean fixed;
    public MapId cachedMapId;
    
    public ItemFrame(final EntityType<? extends ItemFrame> type, final Level level) {
        super(type, level);
        this.dropChance = 1.0f;
        this.setInvisible(this.fixed = false);
    }
    
    public ItemFrame(final Level level, final BlockPos pos, final Direction facingDirection) {
        this(EntityType.ITEM_FRAME, level, pos, facingDirection);
    }
    
    public ItemFrame(final EntityType<? extends ItemFrame> type, final Level level, final BlockPos pos, final Direction direction) {
        super(type, level, pos);
        this.dropChance = 1.0f;
        this.fixed = false;
        this.setDirection(direction);
        this.setInvisible(false);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ItemFrame.DATA_ITEM, ItemStack.EMPTY);
        builder.define(ItemFrame.DATA_ROTATION, 0);
    }
    
    @Override
    public void setDirection(final Direction facingDirection) {
        Objects.requireNonNull(facingDirection);
        super.setDirectionRaw(facingDirection);
        if (facingDirection.getAxis().isHorizontal()) {
            this.setXRot(0.0f);
            this.setYRot((float)(facingDirection.get2DDataValue() * 90));
        }
        else {
            this.setXRot((float)(-90 * facingDirection.getAxisDirection().getStep()));
            this.setYRot(0.0f);
        }
        super.xRotO = this.getXRot();
        super.yRotO = this.getYRot();
        this.recalculateBoundingBox();
    }
    
    @Override
    protected final void recalculateBoundingBox() {
        super.recalculateBoundingBox();
        this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
    }
    
    @Override
    protected AABB calculateBoundingBox(final BlockPos pos, final Direction direction) {
        return this.createBoundingBox(pos, direction, this.hasFramedMap());
    }
    
    @Override
    protected AABB getPopBox() {
        return this.createBoundingBox(super.pos, this.getDirection(), false);
    }
    
    private AABB createBoundingBox(final BlockPos pos, final Direction direction, final boolean hasFramedMap) {
        return createBoundingBoxStatic(pos, direction, hasFramedMap);
    }
    
    public static AABB createBoundingBoxStatic(final BlockPos pos, final Direction direction, final boolean hasFramedMap) {
        final float f = 0.46875f;
        final Vec3 vec3 = Vec3.atCenterOf(pos).relative(direction, -0.46875);
        final float f2 = hasFramedMap ? 1.0f : 0.75f;
        final float f3 = hasFramedMap ? 1.0f : 0.75f;
        final Direction.Axis axis = direction.getAxis();
        final double d = (axis == Direction.Axis.X) ? 0.0625 : f2;
        final double d2 = (axis == Direction.Axis.Y) ? 0.0625 : f3;
        final double d3 = (axis == Direction.Axis.Z) ? 0.0625 : f2;
        return AABB.ofSize(vec3, d, d2, d3);
    }
    
    @Override
    public boolean survives() {
        if (this.fixed) {
            return true;
        }
        if (this.hasLevelCollision(this.getPopBox())) {
            return false;
        }
        final BlockState blockState = this.level().getBlockState(super.pos.relative(this.getDirection().getOpposite()));
        return (blockState.isSolid() || (this.getDirection().getAxis().isHorizontal() && DiodeBlock.isDiode(blockState))) && this.canCoexist(true);
    }
    
    @Override
    public void move(final MoverType type, final Vec3 movement) {
        if (!this.fixed) {
            super.move(type, movement);
        }
    }
    
    @Override
    public void push(final double x, final double y, final double z, final Entity pushingEntity) {
        if (!this.fixed) {
            super.push(x, y, z, pushingEntity);
        }
    }
    
    @Override
    public void kill(final ServerLevel level) {
        this.removeFramedMap(this.getItem());
        super.kill(level);
    }
    
    private boolean shouldDamageDropItem(final DamageSource damageSource) {
        return !damageSource.is(DamageTypeTags.IS_EXPLOSION) && !this.getItem().isEmpty();
    }
    
    private static boolean canHurtWhenFixed(final DamageSource damageSource) {
        return damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || damageSource.isCreativePlayer();
    }
    
    @Override
    public boolean hurtClient(final DamageSource damageSource) {
        return (!this.fixed || canHurtWhenFixed(damageSource)) && !this.isInvulnerableToBase(damageSource);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.fixed) {
            return canHurtWhenFixed(damageSource) && super.hurtServer(level, damageSource, amount);
        }
        if (this.isInvulnerableToBase(damageSource)) {
            return false;
        }
        if (!this.shouldDamageDropItem(damageSource)) {
            return super.hurtServer(level, damageSource, amount);
        }
        if (CraftEventFactory.handleNonLivingEntityDamageEvent(this, damageSource, amount, false) || this.isRemoved()) {
            return true;
        }
        final Entity entity = damageSource.getEntity();
        if (entity instanceof final Player player) {
            final PlayerItemFrameChangeEvent event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player)player.getBukkitEntity(), (org.bukkit.entity.ItemFrame)this.getBukkitEntity(), this.getItem().asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.REMOVE);
            if (!event.callEvent()) {
                return true;
            }
            this.setItem(ItemStack.fromBukkitCopy(event.getItemStack()), false);
        }
        this.dropItem(level, damageSource.getEntity(), false);
        this.gameEvent(GameEvent.BLOCK_CHANGE, damageSource.getEntity());
        this.playSound(this.getRemoveItemSound(), 1.0f, 1.0f);
        return true;
    }
    
    public SoundEvent getRemoveItemSound() {
        return SoundEvents.ITEM_FRAME_REMOVE_ITEM;
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double d = 16.0;
        d *= 64.0 * getViewScale();
        return distance < d * d;
    }
    
    @Override
    public void dropItem(final ServerLevel level, final Entity entity) {
        this.playSound(this.getBreakSound(), 1.0f, 1.0f);
        this.dropItem(level, entity, true);
        this.gameEvent(GameEvent.BLOCK_CHANGE, entity);
    }
    
    public SoundEvent getBreakSound() {
        return SoundEvents.ITEM_FRAME_BREAK;
    }
    
    @Override
    public void playPlacementSound() {
        this.playSound(this.getPlaceSound(), 1.0f, 1.0f);
    }
    
    public SoundEvent getPlaceSound() {
        return SoundEvents.ITEM_FRAME_PLACE;
    }
    
    private void dropItem(final ServerLevel level, final Entity entity, final boolean dropItem) {
        if (!this.fixed) {
            ItemStack item = this.getItem();
            this.setItem(ItemStack.EMPTY);
            if (!level.getGameRules().get(GameRules.ENTITY_DROPS)) {
                if (entity == null) {
                    this.removeFramedMap(item);
                }
            }
            else {
                if (entity instanceof final Player player) {
                    if (player.hasInfiniteMaterials()) {
                        this.removeFramedMap(item);
                        return;
                    }
                }
                if (dropItem) {
                    this.spawnAtLocation(level, this.getFrameItemStack());
                }
                if (!item.isEmpty()) {
                    item = item.copy();
                    this.removeFramedMap(item);
                    if (super.random.nextFloat() < this.dropChance) {
                        this.spawnAtLocation(level, item);
                    }
                }
            }
        }
    }
    
    private void removeFramedMap(final ItemStack stack) {
        final MapId framedMapId = this.getFramedMapId(stack);
        if (framedMapId != null) {
            final MapItemSavedData savedData = MapItem.getSavedData(framedMapId, this.level());
            if (savedData != null) {
                synchronized (savedData) {
                    savedData.removedFromFrame(super.pos, this.getId());
                }
            }
        }
        stack.setEntityRepresentation(null);
    }
    
    public ItemStack getItem() {
        return this.getEntityData().get(ItemFrame.DATA_ITEM);
    }
    
    @Override
    public ItemEntity spawnAtLocation(final ServerLevel serverLevel, final ItemStack stack) {
        return this.spawnAtLocation(serverLevel, stack, (this.getDirection() == Direction.DOWN) ? -0.6f : 0.0f);
    }
    
    public MapId getFramedMapId(final ItemStack stack) {
        return stack.get((DataComponentType<? extends MapId>)DataComponents.MAP_ID);
    }
    
    public boolean hasFramedMap() {
        return this.getItem().has(DataComponents.MAP_ID);
    }
    
    public void setItem(final ItemStack stack) {
        this.setItem(stack, true);
    }
    
    public void setItem(final ItemStack stack, final boolean updateNeighbours) {
        this.setItem(stack, updateNeighbours, true);
    }
    
    public void setItem(ItemStack stack, final boolean updateNeighbours, final boolean playSound) {
        if (!stack.isEmpty()) {
            stack = stack.copyWithCount(1);
        }
        this.onItemChanged(stack);
        this.getEntityData().set(ItemFrame.DATA_ITEM, stack);
        if (!stack.isEmpty() && updateNeighbours && playSound) {
            this.playSound(this.getAddItemSound(), 1.0f, 1.0f);
        }
        if (updateNeighbours && super.pos != null) {
            this.level().updateNeighbourForOutputSignal(super.pos, Blocks.AIR);
        }
    }
    
    public SoundEvent getAddItemSound() {
        return SoundEvents.ITEM_FRAME_ADD_ITEM;
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        return (slot == 0) ? SlotAccess.of(this::getItem, this::setItem) : super.getSlot(slot);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(ItemFrame.DATA_ITEM)) {
            this.onItemChanged(this.getItem());
        }
    }
    
    private void onItemChanged(final ItemStack item) {
        this.cachedMapId = item.getComponents().get((DataComponentType<? extends MapId>)DataComponents.MAP_ID);
        if (!item.isEmpty() && item.getFrame() != this) {
            item.setEntityRepresentation(this);
        }
        this.recalculateBoundingBox();
    }
    
    public int getRotation() {
        return this.getEntityData().get(ItemFrame.DATA_ROTATION);
    }
    
    public void setRotation(final int rotation) {
        this.setRotation(rotation, true);
    }
    
    private void setRotation(final int rotation, final boolean updateNeighbours) {
        this.getEntityData().set(ItemFrame.DATA_ROTATION, rotation % 8);
        if (updateNeighbours && super.pos != null) {
            this.level().updateNeighbourForOutputSignal(super.pos, Blocks.AIR);
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        final ItemStack item = this.getItem();
        if (!item.isEmpty()) {
            output.store("Item", ItemStack.CODEC, item);
        }
        output.putByte("ItemRotation", (byte)this.getRotation());
        output.putFloat("ItemDropChance", this.dropChance);
        output.store("Facing", Direction.LEGACY_ID_CODEC, this.getDirection());
        output.putBoolean("Invisible", this.isInvisible());
        output.putBoolean("Fixed", this.fixed);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        final ItemStack itemStack = input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        final ItemStack item = this.getItem();
        if (!item.isEmpty() && !ItemStack.matches(itemStack, item)) {
            this.removeFramedMap(item);
        }
        this.setItem(itemStack, false);
        this.setRotation(input.getByteOr("ItemRotation", (byte)0), false);
        this.dropChance = input.getFloatOr("ItemDropChance", 1.0f);
        this.setDirection(input.read("Facing", Direction.LEGACY_ID_CODEC).orElse(Direction.DOWN));
        this.setInvisible(input.getBooleanOr("Invisible", false));
        this.fixed = input.getBooleanOr("Fixed", false);
    }
    
    @Override
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        final boolean flag = !this.getItem().isEmpty();
        final boolean flag2 = !itemInHand.isEmpty();
        if (this.fixed) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide()) {
            return (!flag && !flag2) ? InteractionResult.PASS : InteractionResult.SUCCESS;
        }
        if (!flag) {
            if (!flag2 || this.isRemoved()) {
                return InteractionResult.PASS;
            }
            final MapItemSavedData savedData = MapItem.getSavedData(itemInHand, this.level());
            if (savedData != null && savedData.isTrackedCountOverLimit(256)) {
                return InteractionResult.FAIL;
            }
            final PlayerItemFrameChangeEvent event = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player)player.getBukkitEntity(), (org.bukkit.entity.ItemFrame)this.getBukkitEntity(), itemInHand.asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.PLACE);
            if (!event.callEvent()) {
                return InteractionResult.FAIL;
            }
            this.setItem(ItemStack.fromBukkitCopy(event.getItemStack()));
            this.gameEvent(GameEvent.BLOCK_CHANGE, player);
            itemInHand.consume(1, player);
            return InteractionResult.SUCCESS;
        }
        else {
            final PlayerItemFrameChangeEvent event2 = new PlayerItemFrameChangeEvent((org.bukkit.entity.Player)player.getBukkitEntity(), (org.bukkit.entity.ItemFrame)this.getBukkitEntity(), this.getItem().asBukkitCopy(), PlayerItemFrameChangeEvent.ItemFrameChangeAction.ROTATE);
            if (!event2.callEvent()) {
                return InteractionResult.FAIL;
            }
            this.setItem(ItemStack.fromBukkitCopy(event2.getItemStack()), false, false);
            this.playSound(this.getRotateItemSound(), 1.0f, 1.0f);
            this.setRotation(this.getRotation() + 1);
            this.gameEvent(GameEvent.BLOCK_CHANGE, player);
            return InteractionResult.SUCCESS;
        }
    }
    
    public SoundEvent getRotateItemSound() {
        return SoundEvents.ITEM_FRAME_ROTATE_ITEM;
    }
    
    public int getAnalogOutput() {
        return this.getItem().isEmpty() ? 0 : (this.getRotation() % 8 + 1);
    }
    
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, this.getDirection().get3DDataValue(), this.getPos());
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.setDirection(Direction.from3DDataValue(packet.getData()));
    }
    
    @Override
    public ItemStack getPickResult() {
        final ItemStack item = this.getItem();
        return item.isEmpty() ? this.getFrameItemStack() : item.copy();
    }
    
    protected ItemStack getFrameItemStack() {
        return new ItemStack(Items.ITEM_FRAME);
    }
    
    @Override
    public float getVisualRotationYInDegrees() {
        final Direction direction = this.getDirection();
        final int i = direction.getAxis().isVertical() ? (90 * direction.getAxisDirection().getStep()) : 0;
        return (float)Mth.wrapDegrees(180 + direction.get2DDataValue() * 90 + this.getRotation() * 45 + i);
    }
    
    static {
        DATA_ITEM = SynchedEntityData.defineId(ItemFrame.class, EntityDataSerializers.ITEM_STACK);
        DATA_ROTATION = SynchedEntityData.defineId(ItemFrame.class, EntityDataSerializers.INT);
    }
}
