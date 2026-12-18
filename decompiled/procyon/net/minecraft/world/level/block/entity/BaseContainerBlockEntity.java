// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import java.util.List;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.LockCode;
import net.minecraft.world.Nameable;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Container;

public abstract class BaseContainerBlockEntity extends BlockEntity implements Container, MenuProvider, Nameable
{
    public LockCode lockKey;
    public Component name;
    
    protected BaseContainerBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState blockState) {
        super(type, pos, blockState);
        this.lockKey = LockCode.NO_LOCK;
    }
    
    @Override
    public boolean stillValid() {
        return !this.isRemoved();
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.lockKey = LockCode.fromTag(input);
        this.name = BlockEntity.parseCustomNameSafe(input, "CustomName");
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        this.lockKey.addToTag(output);
        output.storeNullable("CustomName", ComponentSerialization.CODEC, this.name);
    }
    
    @Override
    public Component getName() {
        return (this.name != null) ? this.name : this.getDefaultName();
    }
    
    @Override
    public Component getDisplayName() {
        return this.getName();
    }
    
    @Override
    public Component getCustomName() {
        return this.name;
    }
    
    protected abstract Component getDefaultName();
    
    public boolean canOpen(final Player player) {
        return CraftEventFactory.callBlockLockCheckEvent(this, this.lockKey, this.getDisplayName(), player);
    }
    
    public static void sendChestLockedNotifications(final Vec3 pos, final Player player, final Component displayName) {
        if (CraftEventFactory.sendChestLockedNotifications(pos)) {
            return;
        }
        final Level level = player.level();
        player.displayClientMessage(Component.translatable("container.isLocked", displayName), true);
        if (!level.isClientSide()) {
            level.playSound(null, pos.x(), pos.y(), pos.z(), SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }
    
    public boolean isLocked() {
        return !this.lockKey.equals(LockCode.NO_LOCK);
    }
    
    protected abstract NonNullList<ItemStack> getItems();
    
    protected abstract void setItems(final NonNullList<ItemStack> p0);
    
    @Override
    public boolean isEmpty() {
        final NonNullList<ItemStack> items = this.getItems();
        for (int itr = 0, len = items.size(); itr < len; ++itr) {
            if (!items.get(itr).isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public ItemStack getItem(final int slot) {
        return this.getItems().get(slot);
    }
    
    @Override
    public ItemStack removeItem(final int slot, final int amount) {
        final ItemStack itemStack = ContainerHelper.removeItem(this.getItems(), slot, amount);
        if (!itemStack.isEmpty()) {
            this.setChanged();
        }
        return itemStack;
    }
    
    @Override
    public ItemStack removeItemNoUpdate(final int slot) {
        return ContainerHelper.takeItem(this.getItems(), slot);
    }
    
    @Override
    public void setItem(final int slot, final ItemStack stack) {
        this.getItems().set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        this.setChanged();
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return Container.stillValidBlockEntity(this, player);
    }
    
    @Override
    public void clearContent() {
        this.getItems().clear();
    }
    
    @Override
    public AbstractContainerMenu createMenu(final int containerId, final Inventory playerInventory, final Player player) {
        if (this.canOpen(player)) {
            return this.createMenu(containerId, playerInventory);
        }
        sendChestLockedNotifications(this.getBlockPos().getCenter(), player, this.getDisplayName());
        return null;
    }
    
    protected abstract AbstractContainerMenu createMenu(final int p0, final Inventory p1);
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        this.name = componentGetter.get((DataComponentType<? extends Component>)DataComponents.CUSTOM_NAME);
        this.lockKey = componentGetter.getOrDefault(DataComponents.LOCK, LockCode.NO_LOCK);
        componentGetter.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.getItems());
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.name);
        if (this.isLocked()) {
            components.set(DataComponents.LOCK, this.lockKey);
        }
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard("CustomName");
        output.discard("lock");
        output.discard("Items");
    }
    
    @Override
    public Location getLocation() {
        if (super.level == null) {
            return null;
        }
        return CraftLocation.toBukkit(super.worldPosition, super.level);
    }
}
