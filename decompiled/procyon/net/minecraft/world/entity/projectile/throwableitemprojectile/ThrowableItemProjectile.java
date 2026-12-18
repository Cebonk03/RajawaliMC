// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.throwableitemprojectile;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.ItemLike;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;

public abstract class ThrowableItemProjectile extends ThrowableProjectile implements ItemSupplier
{
    public static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK;
    
    public ThrowableItemProjectile(final EntityType<? extends ThrowableItemProjectile> type, final Level level) {
        super(type, level);
    }
    
    public ThrowableItemProjectile(final EntityType<? extends ThrowableItemProjectile> type, final double x, final double y, final double z, final Level level, final ItemStack item) {
        super(type, x, y, z, level);
        this.setItem(item);
    }
    
    public ThrowableItemProjectile(final EntityType<? extends ThrowableItemProjectile> type, final LivingEntity owner, final Level level, final ItemStack item) {
        this(type, owner.getX(), owner.getEyeY() - 0.10000000149011612, owner.getZ(), level, item);
        this.setOwner(owner);
    }
    
    public void setItem(final ItemStack stack) {
        this.getEntityData().set(ThrowableItemProjectile.DATA_ITEM_STACK, stack.copyWithCount(1));
    }
    
    public abstract Item getDefaultItem();
    
    @Override
    public ItemStack getItem() {
        return this.getEntityData().get(ThrowableItemProjectile.DATA_ITEM_STACK);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        builder.define(ThrowableItemProjectile.DATA_ITEM_STACK, new ItemStack(this.getDefaultItem()));
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Item", ItemStack.CODEC, this.getItem());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setItem(input.read("Item", ItemStack.CODEC).orElseGet(() -> new ItemStack(this.getDefaultItem())));
    }
    
    static {
        DATA_ITEM_STACK = SynchedEntityData.defineId(ThrowableItemProjectile.class, EntityDataSerializers.ITEM_STACK);
    }
}
