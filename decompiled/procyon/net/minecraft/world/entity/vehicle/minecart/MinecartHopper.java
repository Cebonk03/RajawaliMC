// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.vehicle.minecart;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import java.util.Iterator;
import net.minecraft.world.Container;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.Hopper;

public class MinecartHopper extends AbstractMinecartContainer implements Hopper
{
    private static final boolean DEFAULT_ENABLED = true;
    private boolean enabled;
    private boolean consumedItemThisFrame;
    
    public MinecartHopper(final EntityType<? extends MinecartHopper> type, final Level level) {
        super(type, level);
        this.enabled = true;
        this.consumedItemThisFrame = false;
    }
    
    @Override
    public BlockState getDefaultDisplayBlockState() {
        return Blocks.HOPPER.defaultBlockState();
    }
    
    @Override
    public int getDefaultDisplayOffset() {
        return 1;
    }
    
    @Override
    public int getContainerSize() {
        return 5;
    }
    
    @Override
    public void activateMinecart(final ServerLevel level, final int x, final int y, final int z, final boolean receivingPower) {
        final boolean flag = !receivingPower;
        if (flag != this.isEnabled()) {
            this.setEnabled(flag);
        }
        this.immunize();
    }
    
    public boolean isEnabled() {
        return this.enabled;
    }
    
    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }
    
    @Override
    public double getLevelX() {
        return this.getX();
    }
    
    @Override
    public double getLevelY() {
        return this.getY() + 0.5;
    }
    
    @Override
    public double getLevelZ() {
        return this.getZ();
    }
    
    @Override
    public boolean isGridAligned() {
        return false;
    }
    
    @Override
    public void tick() {
        this.consumedItemThisFrame = false;
        super.tick();
        this.tryConsumeItems();
    }
    
    @Override
    protected double makeStepAlongTrack(final BlockPos pos, final RailShape railShape, final double speed) {
        final double d = super.makeStepAlongTrack(pos, railShape, speed);
        this.tryConsumeItems();
        return d;
    }
    
    private void tryConsumeItems() {
        if (!this.level().isClientSide() && this.isAlive() && this.isEnabled() && !this.consumedItemThisFrame && this.suckInItems()) {
            this.consumedItemThisFrame = true;
            this.setChanged();
        }
    }
    
    public boolean suckInItems() {
        if (HopperBlockEntity.suckInItems(this.level(), this)) {
            this.immunize();
            return true;
        }
        for (final ItemEntity itemEntity : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(0.25, 0.0, 0.25), (Predicate<? super ItemEntity>)EntitySelector.ENTITY_STILL_ALIVE)) {
            if (HopperBlockEntity.addItem(this, itemEntity)) {
                this.immunize();
                return true;
            }
        }
        return false;
    }
    
    @Override
    public Item getDropItem() {
        return Items.HOPPER_MINECART;
    }
    
    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Items.HOPPER_MINECART);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("Enabled", this.enabled);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.enabled = input.getBooleanOr("Enabled", true);
    }
    
    public AbstractContainerMenu createMenu(final int id, final Inventory playerInventory) {
        return new HopperMenu(id, playerInventory, this);
    }
    
    public void immunize() {
        super.activatedImmunityTick = Math.max(super.activatedImmunityTick, MinecraftServer.currentTick + 20);
    }
}
