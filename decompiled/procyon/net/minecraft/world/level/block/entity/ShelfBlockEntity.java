// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueInput;
import java.util.ArrayList;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import javax.annotation.Nullable;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import org.slf4j.Logger;
import net.minecraft.world.entity.ItemOwner;

public class ShelfBlockEntity extends BlockEntity implements ItemOwner, ListBackedContainer
{
    public static final int MAX_ITEMS = 3;
    private static final Logger LOGGER;
    private static final String ALIGN_ITEMS_TO_BOTTOM_TAG = "align_items_to_bottom";
    private final NonNullList<ItemStack> items;
    private boolean alignItemsToBottom;
    public List<HumanEntity> transaction;
    private int maxStack;
    
    @Override
    public boolean stillValid() {
        return !this.isRemoved();
    }
    
    @Override
    public List<ItemStack> getContents() {
        return this.items;
    }
    
    @Override
    public void onOpen(final CraftHumanEntity player) {
        this.transaction.add(player);
    }
    
    @Override
    public void onClose(final CraftHumanEntity player) {
        this.transaction.remove(player);
    }
    
    @Override
    public List<HumanEntity> getViewers() {
        return this.transaction;
    }
    
    @Override
    public int getMaxStackSize() {
        return this.maxStack;
    }
    
    @Override
    public void setMaxStackSize(final int size) {
        this.maxStack = size;
    }
    
    @Nullable
    @Override
    public Location getLocation() {
        if (super.level == null) {
            return null;
        }
        return CraftLocation.toBukkit(super.worldPosition, super.level);
    }
    
    public ShelfBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.SHELF, pos, blockState);
        this.items = new InternalBackedNonNullList(3);
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
        this.alignItemsToBottom = input.getBooleanOr("align_items_to_bottom", false);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items, true);
        output.putBoolean("align_items_to_bottom", this.alignItemsToBottom);
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        CompoundTag var4;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), ShelfBlockEntity.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, registries);
            ContainerHelper.saveAllItems(tagValueOutput, this.items, true);
            tagValueOutput.putBoolean("align_items_to_bottom", this.alignItemsToBottom);
            var4 = tagValueOutput.buildResult();
        }
        return var4;
    }
    
    @Override
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }
    
    @Override
    public boolean stillValid(final Player player) {
        return Container.stillValidBlockEntity(this, player);
    }
    
    public ItemStack swapItemNoUpdate(final int slot, final ItemStack stack) {
        final ItemStack itemStack = this.removeItemNoUpdate(slot);
        this.setItemNoUpdate(slot, stack);
        return itemStack;
    }
    
    public void setChanged(final Holder.Reference<GameEvent> gameEvent) {
        super.setChanged();
        if (super.level != null) {
            if (gameEvent != null) {
                super.level.gameEvent(gameEvent, super.worldPosition, GameEvent.Context.of(this.getBlockState()));
            }
            this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        }
    }
    
    @Override
    public void setChanged() {
        this.setChanged(GameEvent.BLOCK_ACTIVATE);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        componentGetter.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.items);
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.items));
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard("Items");
    }
    
    @Override
    public Level level() {
        return super.level;
    }
    
    @Override
    public Vec3 position() {
        return this.getBlockPos().getCenter();
    }
    
    @Override
    public float getVisualRotationYInDegrees() {
        return this.getBlockState().getValue(ShelfBlock.FACING).getOpposite().toYRot();
    }
    
    public boolean getAlignItemsToBottom() {
        return this.alignItemsToBottom;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
