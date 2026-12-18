// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.ArrayList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import org.bukkit.entity.HumanEntity;
import java.util.List;
import net.minecraft.world.ticks.ContainerSingleItem;
import net.minecraft.world.RandomizableContainer;

public class DecoratedPotBlockEntity extends BlockEntity implements RandomizableContainer, ContainerSingleItem.BlockContainerSingleItem
{
    public List<HumanEntity> transaction;
    private int maxStack;
    public static final String TAG_SHERDS = "sherds";
    public static final String TAG_ITEM = "item";
    public static final int EVENT_POT_WOBBLES = 1;
    public long wobbleStartedAtTick;
    public WobbleStyle lastWobbleStyle;
    public PotDecorations decorations;
    private ItemStack item;
    protected ResourceKey<LootTable> lootTable;
    protected long lootTableSeed;
    
    @Override
    public List<ItemStack> getContents() {
        return List.of(this.item);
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
    
    @Override
    public Location getLocation() {
        if (super.level == null) {
            return null;
        }
        return CraftLocation.toBukkit(super.worldPosition, super.level);
    }
    
    public DecoratedPotBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.DECORATED_POT, pos, blockState);
        this.transaction = new ArrayList<HumanEntity>();
        this.maxStack = 99;
        this.item = ItemStack.EMPTY;
        this.decorations = PotDecorations.EMPTY;
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!this.decorations.equals(PotDecorations.EMPTY)) {
            output.store("sherds", PotDecorations.CODEC, this.decorations);
        }
        if (!this.trySaveLootTable(output) && !this.item.isEmpty()) {
            output.store("item", ItemStack.CODEC, this.item);
        }
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.decorations = input.read("sherds", PotDecorations.CODEC).orElse(PotDecorations.EMPTY);
        if (!this.tryLoadLootTable(input)) {
            this.item = input.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        }
        else {
            this.item = ItemStack.EMPTY;
        }
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        final CompoundTag compoundTag = new CompoundTag();
        if (!this.decorations.equals(PotDecorations.EMPTY)) {
            compoundTag.store("sherds", PotDecorations.CODEC, this.decorations);
        }
        return compoundTag;
    }
    
    public Direction getDirection() {
        return this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
    }
    
    public PotDecorations getDecorations() {
        return this.decorations;
    }
    
    public static ItemStack createDecoratedPotItem(final PotDecorations decorations) {
        final ItemStack defaultInstance = Items.DECORATED_POT.getDefaultInstance();
        defaultInstance.set(DataComponents.POT_DECORATIONS, decorations);
        return defaultInstance;
    }
    
    @Override
    public ResourceKey<LootTable> getLootTable() {
        return this.lootTable;
    }
    
    @Override
    public void setLootTable(final ResourceKey<LootTable> lootTable) {
        this.lootTable = lootTable;
    }
    
    @Override
    public long getLootTableSeed() {
        return this.lootTableSeed;
    }
    
    @Override
    public void setLootTableSeed(final long seed) {
        this.lootTableSeed = seed;
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.POT_DECORATIONS, this.decorations);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(this.item)));
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        this.decorations = componentGetter.getOrDefault(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
        this.item = componentGetter.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("sherds");
        output.discard("item");
    }
    
    @Override
    public ItemStack getTheItem() {
        this.unpackLootTable(null);
        return this.item;
    }
    
    @Override
    public ItemStack splitTheItem(final int amount) {
        this.unpackLootTable(null);
        final ItemStack itemStack = this.item.split(amount);
        if (this.item.isEmpty()) {
            this.item = ItemStack.EMPTY;
        }
        return itemStack;
    }
    
    @Override
    public void setTheItem(final ItemStack item) {
        this.unpackLootTable(null);
        this.item = item;
    }
    
    @Override
    public BlockEntity getContainerBlockEntity() {
        return this;
    }
    
    public void wobble(final WobbleStyle style) {
        if (super.level != null && !super.level.isClientSide()) {
            super.level.blockEvent(this.getBlockPos(), this.getBlockState().getBlock(), 1, style.ordinal());
        }
    }
    
    @Override
    public boolean triggerEvent(final int id, final int type) {
        if (super.level != null && id == 1 && type >= 0 && type < WobbleStyle.values().length) {
            this.wobbleStartedAtTick = super.level.getGameTime();
            this.lastWobbleStyle = WobbleStyle.values()[type];
            return true;
        }
        return super.triggerEvent(id, type);
    }
    
    public enum WobbleStyle
    {
        POSITIVE(7), 
        NEGATIVE(10);
        
        public final int duration;
        
        private WobbleStyle(final int duration) {
            this.duration = duration;
        }
    }
}
