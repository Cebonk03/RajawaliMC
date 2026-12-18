// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.bukkit.inventory.PlayerInventory;
import java.util.function.Supplier;
import java.util.Objects;
import org.bukkit.block.BlockState;
import com.google.common.base.Preconditions;
import io.papermc.paper.block.LockableTileState;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.event.Event;
import org.bukkit.inventory.ItemStack;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.block.BlockEvent;

@NullMarked
public class BlockLockCheckEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private Component lockedMessage;
    private Sound lockedSound;
    private ItemStack itemStack;
    private Result result;
    
    @ApiStatus.Internal
    public BlockLockCheckEvent(final Block block, final Player player, final Component lockedMessage, final Sound lockedSound) {
        super(block);
        this.result = Result.DEFAULT;
        this.player = player;
        this.lockedMessage = lockedMessage;
        this.lockedSound = lockedSound;
    }
    
    public LockableTileState getBlockState() {
        final BlockState blockState = this.getBlock().getState();
        Preconditions.checkState(blockState instanceof LockableTileState, (Object)"Block state of lock-checked block is no longer a lockable tile state!");
        return (LockableTileState)blockState;
    }
    
    public Player getPlayer() {
        return this.player;
    }
    
    public ItemStack getKeyItem() {
        final ItemStack itemStack = this.itemStack;
        final PlayerInventory inventory = this.player.getInventory();
        Objects.requireNonNull(inventory);
        return Objects.requireNonNullElseGet(itemStack, inventory::getItemInMainHand);
    }
    
    public void setKeyItem(final ItemStack stack) {
        Preconditions.checkArgument(stack != null, (Object)"stack cannot be null");
        this.itemStack = stack;
    }
    
    public void resetKeyItem() {
        this.itemStack = null;
    }
    
    public boolean isUsingCustomKeyItemStack() {
        return this.itemStack != null;
    }
    
    public Result getResult() {
        return this.result;
    }
    
    public void setResult(final Result result) {
        this.result = result;
    }
    
    public void denyWithMessageAndSound(final Component lockedMessage, final Sound lockedSound) {
        this.result = Result.DENY;
        this.lockedMessage = lockedMessage;
        this.lockedSound = lockedSound;
    }
    
    public Component getLockedMessage() {
        return this.lockedMessage;
    }
    
    public void setLockedMessage(final Component lockedMessage) {
        this.lockedMessage = lockedMessage;
    }
    
    public Sound getLockedSound() {
        return this.lockedSound;
    }
    
    public void setLockedSound(final Sound lockedSound) {
        this.lockedSound = lockedSound;
    }
    
    @Override
    public HandlerList getHandlers() {
        return BlockLockCheckEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return BlockLockCheckEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
