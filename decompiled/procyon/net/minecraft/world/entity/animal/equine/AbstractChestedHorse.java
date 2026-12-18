// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.equine;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.SlotAccess;
import java.util.Iterator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.level.storage.ValueOutput;
import org.bukkit.event.entity.EntityDeathEvent;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import java.util.Objects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.network.syncher.EntityDataAccessor;

public abstract class AbstractChestedHorse extends AbstractHorse
{
    public static final EntityDataAccessor<Boolean> DATA_ID_CHEST;
    private static final boolean DEFAULT_HAS_CHEST = false;
    private final EntityDimensions babyDimensions;
    
    protected AbstractChestedHorse(final EntityType<? extends AbstractChestedHorse> type, final Level level) {
        super(type, level);
        super.canGallop = false;
        this.babyDimensions = type.getDimensions().withAttachments(EntityAttachments.builder().attach(EntityAttachment.PASSENGER, 0.0f, type.getHeight() - 0.15625f, 0.0f)).scale(0.5f);
    }
    
    @Override
    protected void randomizeAttributes(final RandomSource random) {
        final AttributeInstance attribute = this.getAttribute(Attributes.MAX_HEALTH);
        Objects.requireNonNull(random);
        attribute.setBaseValue(AbstractHorse.generateMaxHealth(random::nextInt));
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(AbstractChestedHorse.DATA_ID_CHEST, false);
    }
    
    public static AttributeSupplier.Builder createBaseChestedHorseAttributes() {
        return AbstractHorse.createBaseHorseAttributes().add(Attributes.MOVEMENT_SPEED, 0.17499999701976776).add(Attributes.JUMP_STRENGTH, 0.5);
    }
    
    public boolean hasChest() {
        return super.entityData.get(AbstractChestedHorse.DATA_ID_CHEST);
    }
    
    public void setChest(final boolean chested) {
        super.entityData.set(AbstractChestedHorse.DATA_ID_CHEST, chested);
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        return this.isBaby() ? this.babyDimensions : super.getDefaultDimensions(pose);
    }
    
    @Override
    protected void dropEquipment(final ServerLevel level) {
        super.dropEquipment(level);
        if (this.hasChest()) {
            this.spawnAtLocation(level, Blocks.CHEST);
        }
    }
    
    @Override
    protected void postDeathDropItems(final EntityDeathEvent event) {
        if (this.hasChest() && !event.isCancelled()) {
            this.setChest(false);
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("ChestedHorse", this.hasChest());
        if (this.hasChest()) {
            final ValueOutput.TypedOutputList<ItemStackWithSlot> typedOutputList = output.list("Items", ItemStackWithSlot.CODEC);
            for (int i = 0; i < super.inventory.getContainerSize(); ++i) {
                final ItemStack item = super.inventory.getItem(i);
                if (!item.isEmpty()) {
                    typedOutputList.add(new ItemStackWithSlot(i, item));
                }
            }
        }
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setChest(input.getBooleanOr("ChestedHorse", false));
        this.createInventory();
        if (this.hasChest()) {
            for (final ItemStackWithSlot itemStackWithSlot : input.listOrEmpty("Items", ItemStackWithSlot.CODEC)) {
                if (itemStackWithSlot.isValidInContainer(super.inventory.getContainerSize())) {
                    super.inventory.setItem(itemStackWithSlot.slot(), itemStackWithSlot.stack());
                }
            }
        }
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        return (slot == 499) ? new SlotAccess() {
            @Override
            public ItemStack get() {
                return AbstractChestedHorse.this.hasChest() ? new ItemStack(Items.CHEST) : ItemStack.EMPTY;
            }
            
            @Override
            public boolean set(final ItemStack carried) {
                if (carried.isEmpty()) {
                    if (AbstractChestedHorse.this.hasChest()) {
                        AbstractChestedHorse.this.setChest(false);
                        AbstractChestedHorse.this.createInventory();
                    }
                    return true;
                }
                if (carried.is(Items.CHEST)) {
                    if (!AbstractChestedHorse.this.hasChest()) {
                        AbstractChestedHorse.this.setChest(true);
                        AbstractChestedHorse.this.createInventory();
                    }
                    return true;
                }
                return false;
            }
        } : super.getSlot(slot);
    }
    
    @Override
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final boolean flag = !this.isBaby() && this.isTamed() && player.isSecondaryUseActive();
        if (!this.isVehicle() && !flag) {
            final ItemStack itemInHand = player.getItemInHand(hand);
            if (!itemInHand.isEmpty()) {
                if (this.isFood(itemInHand)) {
                    return this.fedFood(player, itemInHand);
                }
                if (!this.isTamed()) {
                    this.makeMad();
                    return InteractionResult.SUCCESS;
                }
                if (!this.hasChest() && itemInHand.is(Items.CHEST)) {
                    this.equipChest(player, itemInHand);
                    return InteractionResult.SUCCESS;
                }
            }
            return super.mobInteract(player, hand);
        }
        return super.mobInteract(player, hand);
    }
    
    private void equipChest(final Player player, final ItemStack chestStack) {
        this.setChest(true);
        this.playChestEquipsSound();
        chestStack.consume(1, player);
        this.createInventory();
    }
    
    @Override
    public Vec3[] getQuadLeashOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.04, 0.41, 0.18, 0.73);
    }
    
    protected void playChestEquipsSound() {
        this.playSound(SoundEvents.DONKEY_CHEST, 1.0f, (super.random.nextFloat() - super.random.nextFloat()) * 0.2f + 1.0f);
    }
    
    @Override
    public int getInventoryColumns() {
        return this.hasChest() ? 5 : 0;
    }
    
    static {
        DATA_ID_CHEST = SynchedEntityData.defineId(AbstractChestedHorse.class, EntityDataSerializers.BOOLEAN);
    }
}
