// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.inventory.InventoryView;
import net.minecraft.world.item.DyeColor;
import java.util.Collection;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.tags.TagKey;
import net.minecraft.core.HolderSet;
import java.util.function.Function;
import com.google.common.collect.ImmutableList;
import net.minecraft.tags.BannerPatternTags;
import java.util.Objects;
import io.papermc.paper.event.player.PlayerLoomPatternSelectEvent;
import org.bukkit.craftbukkit.block.banner.CraftPatternType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import org.bukkit.Location;
import org.bukkit.inventory.InventoryHolder;
import java.util.function.Supplier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.inventory.LoomInventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryLoom;
import org.bukkit.entity.Player;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.view.CraftLoomView;
import net.minecraft.world.Container;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.core.Holder;
import java.util.List;

public class LoomMenu extends AbstractContainerMenu
{
    private static final int PATTERN_NOT_SET = -1;
    private static final int INV_SLOT_START = 4;
    private static final int INV_SLOT_END = 31;
    private static final int USE_ROW_SLOT_START = 31;
    private static final int USE_ROW_SLOT_END = 40;
    private final ContainerLevelAccess access;
    final DataSlot selectedBannerPatternIndex;
    private List<Holder<BannerPattern>> selectablePatterns;
    Runnable slotUpdateListener;
    private final HolderGetter<BannerPattern> patternGetter;
    final Slot bannerSlot;
    final Slot dyeSlot;
    private final Slot patternSlot;
    private final Slot resultSlot;
    long lastSoundTime;
    private final Container inputContainer;
    private final Container outputContainer;
    @Nullable
    private CraftLoomView view;
    private final Player player;
    
    @Override
    public CraftLoomView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryLoom inventory = new CraftInventoryLoom(this.inputContainer, this.outputContainer);
        return this.view = new CraftLoomView(this.player, inventory, this);
    }
    
    public LoomMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }
    
    public LoomMenu(final int containerId, final Inventory playerInventory, final ContainerLevelAccess access) {
        super(MenuType.LOOM, containerId);
        this.selectedBannerPatternIndex = DataSlot.standalone();
        this.selectablePatterns = List.of();
        this.slotUpdateListener = (() -> {});
        this.view = null;
        this.access = access;
        this.inputContainer = new SimpleContainer(this.createBlockHolder(access), 3) {
            @Override
            public void setChanged() {
                super.setChanged();
                LoomMenu.this.slotsChanged(this);
                LoomMenu.this.slotUpdateListener.run();
            }
        };
        this.outputContainer = new SimpleContainer(this.createBlockHolder(access), 1) {
            @Override
            public void setChanged() {
                super.setChanged();
                LoomMenu.this.slotUpdateListener.run();
            }
            
            @Override
            public Location getLocation() {
                return access.getLocation();
            }
        };
        this.bannerSlot = this.addSlot(new Slot(this, this.inputContainer, 0, 13, 26) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return stack.getItem() instanceof BannerItem;
            }
        });
        this.dyeSlot = this.addSlot(new Slot(this, this.inputContainer, 1, 33, 26) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return stack.getItem() instanceof DyeItem;
            }
        });
        this.patternSlot = this.addSlot(new Slot(this, this.inputContainer, 2, 23, 45) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return stack.has(DataComponents.PROVIDES_BANNER_PATTERNS);
            }
        });
        this.resultSlot = this.addSlot(new Slot(this.outputContainer, 0, 143, 57) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return false;
            }
            
            @Override
            public void onTake(final net.minecraft.world.entity.player.Player player, final ItemStack stack) {
                LoomMenu.this.bannerSlot.remove(1);
                LoomMenu.this.dyeSlot.remove(1);
                if (!LoomMenu.this.bannerSlot.hasItem() || !LoomMenu.this.dyeSlot.hasItem()) {
                    LoomMenu.this.selectedBannerPatternIndex.set(-1);
                }
                access.execute((level, pos) -> {
                    final long gameTime = level.getGameTime();
                    if (LoomMenu.this.lastSoundTime != gameTime) {
                        level.playSound(null, pos, SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.BLOCKS, 1.0f, 1.0f);
                        LoomMenu.this.lastSoundTime = gameTime;
                    }
                    return;
                });
                super.onTake(player, stack);
            }
        });
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.addDataSlot(this.selectedBannerPatternIndex);
        this.patternGetter = (HolderGetter<BannerPattern>)playerInventory.player.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BANNER_PATTERN);
        this.player = (Player)playerInventory.player.getBukkitEntity();
    }
    
    @Override
    public boolean stillValid(final net.minecraft.world.entity.player.Player player) {
        return !super.checkReachable || AbstractContainerMenu.stillValid(this.access, player, Blocks.LOOM);
    }
    
    @Override
    public boolean clickMenuButton(final net.minecraft.world.entity.player.Player player, final int id) {
        if (id < 0 || id >= this.selectablePatterns.size()) {
            return false;
        }
        int selectablePatternIndex = id;
        final PlayerLoomPatternSelectEvent event = new PlayerLoomPatternSelectEvent((Player)player.getBukkitEntity(), ((CraftInventoryView<T, LoomInventory>)this.getBukkitView()).getTopInventory(), CraftPatternType.minecraftHolderToBukkit(this.selectablePatterns.get(selectablePatternIndex)));
        if (!event.callEvent()) {
            player.containerMenu.sendAllDataToRemote();
            return false;
        }
        final Holder<BannerPattern> eventPattern = CraftPatternType.bukkitToMinecraftHolder(event.getPatternType());
        Holder<BannerPattern> selectedPattern = null;
        for (int i = 0; i < this.selectablePatterns.size(); ++i) {
            final Holder<BannerPattern> holder = this.selectablePatterns.get(i);
            if (eventPattern.equals(holder)) {
                selectablePatternIndex = i;
                selectedPattern = holder;
                break;
            }
        }
        if (selectedPattern == null) {
            selectedPattern = eventPattern;
            selectablePatternIndex = -1;
        }
        player.containerMenu.sendAllDataToRemote();
        this.selectedBannerPatternIndex.set(selectablePatternIndex);
        this.setupResultSlot(Objects.requireNonNull(selectedPattern, "selectedPattern was null, this is unexpected"));
        return true;
    }
    
    private List<Holder<BannerPattern>> getSelectablePatterns(final ItemStack stack) {
        if (stack.isEmpty()) {
            return this.patternGetter.get(BannerPatternTags.NO_ITEM_REQUIRED).map((Function<? super HolderSet.Named<BannerPattern>, ? extends List<Holder<BannerPattern>>>)ImmutableList::copyOf).orElse((List<Holder<BannerPattern>>)ImmutableList.of());
        }
        final TagKey<BannerPattern> tagKey = stack.get((DataComponentType<? extends TagKey<BannerPattern>>)DataComponents.PROVIDES_BANNER_PATTERNS);
        return (List<Holder<BannerPattern>>)((tagKey != null) ? this.patternGetter.get(tagKey).map((Function<? super HolderSet.Named<BannerPattern>, ? extends ImmutableList<Object>>)ImmutableList::copyOf).orElse(ImmutableList.of()) : List.of());
    }
    
    private boolean isValidPatternIndex(final int index) {
        return index >= 0 && index < this.selectablePatterns.size();
    }
    
    @Override
    public void slotsChanged(final Container inventory) {
        final ItemStack item = this.bannerSlot.getItem();
        final ItemStack item2 = this.dyeSlot.getItem();
        final ItemStack item3 = this.patternSlot.getItem();
        if (!item.isEmpty() && !item2.isEmpty()) {
            final int i = this.selectedBannerPatternIndex.get();
            final boolean isValidPatternIndex = this.isValidPatternIndex(i);
            final List<Holder<BannerPattern>> list = this.selectablePatterns;
            this.selectablePatterns = this.getSelectablePatterns(item3);
            Holder<BannerPattern> holder;
            if (this.selectablePatterns.size() == 1) {
                this.selectedBannerPatternIndex.set(0);
                holder = this.selectablePatterns.get(0);
            }
            else if (!isValidPatternIndex) {
                this.selectedBannerPatternIndex.set(-1);
                holder = null;
            }
            else {
                final Holder<BannerPattern> holder2 = list.get(i);
                final int index = this.selectablePatterns.indexOf(holder2);
                if (index != -1) {
                    holder = holder2;
                    this.selectedBannerPatternIndex.set(index);
                }
                else {
                    holder = null;
                    this.selectedBannerPatternIndex.set(-1);
                }
            }
            if (holder != null) {
                final BannerPatternLayers bannerPatternLayers = item.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
                final boolean flag = bannerPatternLayers.layers().size() >= 6;
                if (flag) {
                    this.selectedBannerPatternIndex.set(-1);
                    this.resultSlot.set(ItemStack.EMPTY);
                }
                else {
                    this.setupResultSlot(holder);
                }
            }
            else {
                this.resultSlot.set(ItemStack.EMPTY);
            }
            CraftEventFactory.callPrepareResultEvent(this, 3);
        }
        else {
            this.resultSlot.set(ItemStack.EMPTY);
            this.selectablePatterns = List.of();
            this.selectedBannerPatternIndex.set(-1);
        }
    }
    
    public List<Holder<BannerPattern>> getSelectablePatterns() {
        return this.selectablePatterns;
    }
    
    public int getSelectedBannerPatternIndex() {
        return this.selectedBannerPatternIndex.get();
    }
    
    public void registerUpdateListener(final Runnable listener) {
        this.slotUpdateListener = listener;
    }
    
    @Override
    public ItemStack quickMoveStack(final net.minecraft.world.entity.player.Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex == this.resultSlot.index) {
                if (!this.moveItemStackTo(item, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(item, itemStack);
            }
            else if (slotIndex != this.dyeSlot.index && slotIndex != this.bannerSlot.index && slotIndex != this.patternSlot.index) {
                if (item.getItem() instanceof BannerItem) {
                    if (!this.moveItemStackTo(item, this.bannerSlot.index, this.bannerSlot.index + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (item.getItem() instanceof DyeItem) {
                    if (!this.moveItemStackTo(item, this.dyeSlot.index, this.dyeSlot.index + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (item.has(DataComponents.PROVIDES_BANNER_PATTERNS)) {
                    if (!this.moveItemStackTo(item, this.patternSlot.index, this.patternSlot.index + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotIndex >= 4 && slotIndex < 31) {
                    if (!this.moveItemStackTo(item, 31, 40, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (slotIndex >= 31 && slotIndex < 40 && !this.moveItemStackTo(item, 4, 31, false)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (!this.moveItemStackTo(item, 4, 40, false)) {
                return ItemStack.EMPTY;
            }
            if (item.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            else {
                slot.setChanged();
            }
            if (item.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, item);
        }
        return itemStack;
    }
    
    @Override
    public void removed(final net.minecraft.world.entity.player.Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputContainer));
    }
    
    private void setupResultSlot(final Holder<BannerPattern> pattern) {
        final ItemStack item = this.bannerSlot.getItem();
        final ItemStack item2 = this.dyeSlot.getItem();
        ItemStack itemStack = ItemStack.EMPTY;
        if (!item.isEmpty() && !item2.isEmpty()) {
            itemStack = item.copyWithCount(1);
            final DyeColor dyeColor = ((DyeItem)item2.getItem()).getDyeColor();
            itemStack.update(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY, bannerPatternLayers -> {
                if (bannerPatternLayers.layers().size() > 20) {
                    bannerPatternLayers = new BannerPatternLayers(List.copyOf((Collection<? extends BannerPatternLayers.Layer>)bannerPatternLayers.layers().subList(0, 20)));
                }
                return new BannerPatternLayers.Builder().addAll(bannerPatternLayers).add(pattern, dyeColor).build();
            });
        }
        if (!ItemStack.matches(itemStack, this.resultSlot.getItem())) {
            this.resultSlot.set(itemStack);
        }
    }
    
    public Slot getBannerSlot() {
        return this.bannerSlot;
    }
    
    public Slot getDyeSlot() {
        return this.dyeSlot;
    }
    
    public Slot getPatternSlot() {
        return this.patternSlot;
    }
    
    public Slot getResultSlot() {
        return this.resultSlot;
    }
}
