// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.level.Level;
import org.bukkit.inventory.EnchantingInventory;
import org.bukkit.entity.HumanEntity;
import org.bukkit.craftbukkit.inventory.CraftInventoryEnchanting;
import net.minecraft.world.level.block.Blocks;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ItemLike;
import java.util.Map;
import org.bukkit.inventory.InventoryView;
import org.bukkit.event.enchantment.EnchantItemEvent;
import java.util.HashMap;
import net.minecraft.util.Util;
import java.util.List;
import java.util.Iterator;
import net.minecraft.core.IdMap;
import org.bukkit.event.Event;
import org.bukkit.inventory.view.EnchantmentView;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import net.minecraft.core.Holder;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import org.bukkit.Location;
import org.bukkit.inventory.InventoryHolder;
import java.util.function.Supplier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import org.bukkit.entity.Player;
import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.view.CraftEnchantmentView;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.resources.Identifier;

public class EnchantmentMenu extends AbstractContainerMenu
{
    static final Identifier EMPTY_SLOT_LAPIS_LAZULI;
    private final Container enchantSlots;
    private final ContainerLevelAccess access;
    private final RandomSource random;
    private final DataSlot enchantmentSeed;
    public final int[] costs;
    public final int[] enchantClue;
    public final int[] levelClue;
    @Nullable
    private CraftEnchantmentView view;
    private final Player player;
    
    public EnchantmentMenu(final int containerId, final Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }
    
    public EnchantmentMenu(final int containerId, final Inventory playerInventory, final ContainerLevelAccess access) {
        super(MenuType.ENCHANTMENT, containerId);
        this.random = RandomSource.create();
        this.enchantmentSeed = DataSlot.standalone();
        this.costs = new int[3];
        this.enchantClue = new int[] { -1, -1, -1 };
        this.levelClue = new int[] { -1, -1, -1 };
        this.view = null;
        this.enchantSlots = new SimpleContainer(this.createBlockHolder(access), 2) {
            @Override
            public void setChanged() {
                super.setChanged();
                EnchantmentMenu.this.slotsChanged(this);
            }
            
            @Override
            public Location getLocation() {
                return access.getLocation();
            }
        };
        this.access = access;
        this.addSlot(new Slot(this, this.enchantSlots, 0, 15, 47) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        this.addSlot(new Slot(this, this.enchantSlots, 1, 35, 47) {
            @Override
            public boolean mayPlace(final ItemStack stack) {
                return stack.is(Items.LAPIS_LAZULI);
            }
            
            @Override
            public Identifier getNoItemIcon() {
                return EnchantmentMenu.EMPTY_SLOT_LAPIS_LAZULI;
            }
        });
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.addDataSlot(DataSlot.shared(this.costs, 0));
        this.addDataSlot(DataSlot.shared(this.costs, 1));
        this.addDataSlot(DataSlot.shared(this.costs, 2));
        this.addDataSlot(this.enchantmentSeed).set(playerInventory.player.getEnchantmentSeed());
        this.addDataSlot(DataSlot.shared(this.enchantClue, 0));
        this.addDataSlot(DataSlot.shared(this.enchantClue, 1));
        this.addDataSlot(DataSlot.shared(this.enchantClue, 2));
        this.addDataSlot(DataSlot.shared(this.levelClue, 0));
        this.addDataSlot(DataSlot.shared(this.levelClue, 1));
        this.addDataSlot(DataSlot.shared(this.levelClue, 2));
        this.player = (Player)playerInventory.player.getBukkitEntity();
    }
    
    @Override
    public void slotsChanged(final Container inventory) {
        if (inventory == this.enchantSlots) {
            final ItemStack item = inventory.getItem(0);
            if (!item.isEmpty()) {
                this.access.execute((level, pos) -> {
                    final IdMap<Holder<Enchantment>> holderIdMap = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT).asHolderIdMap();
                    int i2 = 0;
                    EnchantingTableBlock.BOOKSHELF_OFFSETS.iterator();
                    final Iterator iterator;
                    while (iterator.hasNext()) {
                        final BlockPos blockPos = iterator.next();
                        if (EnchantingTableBlock.isValidBookShelf(level, pos, blockPos)) {
                            ++i2;
                        }
                    }
                    this.random.setSeed(this.enchantmentSeed.get());
                    for (int i3 = 0; i3 < 3; ++i3) {
                        this.costs[i3] = EnchantmentHelper.getEnchantmentCost(this.random, i3, i2, item);
                        this.enchantClue[i3] = -1;
                        this.levelClue[i3] = -1;
                        if (this.costs[i3] < i3 + 1) {
                            this.costs[i3] = 0;
                        }
                    }
                    for (int i2x = 0; i2x < 3; ++i2x) {
                        if (this.costs[i2x] > 0) {
                            final List<EnchantmentInstance> enchantmentList = this.getEnchantmentList(level.registryAccess(), item, i2x, this.costs[i2x]);
                            if (!enchantmentList.isEmpty()) {
                                final EnchantmentInstance enchantmentInstance = (EnchantmentInstance)enchantmentList.get(this.random.nextInt(enchantmentList.size()));
                                this.enchantClue[i2x] = holderIdMap.getId(enchantmentInstance.enchantment());
                                this.levelClue[i2x] = enchantmentInstance.level();
                            }
                        }
                    }
                    final CraftItemStack craftItemStack = CraftItemStack.asCraftMirror(item);
                    final EnchantmentOffer[] offers = new EnchantmentOffer[3];
                    for (int j = 0; j < 3; ++j) {
                        final org.bukkit.enchantments.Enchantment enchantment = (this.enchantClue[j] >= 0) ? CraftEnchantment.minecraftHolderToBukkit(holderIdMap.byId(this.enchantClue[j])) : null;
                        Object o2 = null;
                        if (enchantment != null) {
                            new(org.bukkit.enchantments.EnchantmentOffer.class)();
                            new EnchantmentOffer(enchantment, this.levelClue[j], this.costs[j]);
                        }
                        else {
                            o2 = null;
                        }
                        final Object o3;
                        final int n;
                        o3[n] = o2;
                    }
                    final PrepareItemEnchantEvent event = new PrepareItemEnchantEvent(this.player, this.getBukkitView(), this.access.getLocation().getBlock(), craftItemStack, offers, i2);
                    event.setCancelled(!item.isEnchantable());
                    level.getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        for (int k = 0; k < 3; ++k) {
                            this.costs[k] = 0;
                            this.enchantClue[k] = -1;
                            this.levelClue[k] = -1;
                        }
                    }
                    else {
                        for (int l = 0; l < 3; ++l) {
                            final EnchantmentOffer offer = event.getOffers()[l];
                            if (offer != null) {
                                this.costs[l] = offer.getCost();
                                this.enchantClue[l] = holderIdMap.getId(CraftEnchantment.bukkitToMinecraftHolder(offer.getEnchantment()));
                                this.levelClue[l] = offer.getEnchantmentLevel();
                            }
                            else {
                                if (this.enchantClue[l] != -1) {
                                    this.costs[l] = 0;
                                }
                                this.enchantClue[l] = -1;
                                this.levelClue[l] = -1;
                            }
                        }
                        this.broadcastChanges();
                    }
                });
            }
            else {
                for (int i = 0; i < 3; ++i) {
                    this.costs[i] = 0;
                    this.enchantClue[i] = -1;
                    this.levelClue[i] = -1;
                }
            }
        }
    }
    
    @Override
    public boolean clickMenuButton(final net.minecraft.world.entity.player.Player player, final int id) {
        if (id < 0 || id >= this.costs.length) {
            Util.logAndPauseIfInIde(player.getPlainTextName() + " pressed invalid button id: " + id);
            return false;
        }
        final ItemStack item = this.enchantSlots.getItem(0);
        final ItemStack item2 = this.enchantSlots.getItem(1);
        final int i = id + 1;
        if ((item2.isEmpty() || item2.getCount() < i) && !player.hasInfiniteMaterials()) {
            return false;
        }
        if (this.costs[id] <= 0 || item.isEmpty() || ((player.experienceLevel < i || player.experienceLevel < this.costs[id]) && !player.hasInfiniteMaterials())) {
            return false;
        }
        this.access.execute((level, pos) -> {
            final ItemStack itemStack = item;
            final List<EnchantmentInstance> enchantmentList = this.getEnchantmentList(level.registryAccess(), item, id, this.costs[id]);
            final IdMap<Holder<Enchantment>> registry = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT).asHolderIdMap();
            final HashMap<org.bukkit.enchantments.Enchantment, Integer> enchants = new HashMap<org.bukkit.enchantments.Enchantment, Integer>();
            enchantmentList.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final EnchantmentInstance instance = iterator.next();
                enchants.put(CraftEnchantment.minecraftHolderToBukkit(instance.enchantment()), instance.level());
            }
            final CraftItemStack craftItemStack = CraftItemStack.asCraftMirror(itemStack);
            final Holder<Enchantment> holder = registry.byId(this.enchantClue[id]);
            if (holder == null) {
                return;
            }
            else {
                final org.bukkit.enchantments.Enchantment hintedEnchantment = CraftEnchantment.minecraftHolderToBukkit(holder);
                final int hintedEnchantmentLevel = this.levelClue[id];
                final EnchantItemEvent event = new EnchantItemEvent((Player)player.getBukkitEntity(), this.getBukkitView(), this.access.getLocation().getBlock(), craftItemStack, this.costs[id], enchants, hintedEnchantment, hintedEnchantmentLevel, id);
                level.getCraftServer().getPluginManager().callEvent(event);
                final int itemLevel = event.getExpLevelCost();
                if (event.isCancelled() || (itemLevel > player.experienceLevel && !player.getAbilities().instabuild) || event.getEnchantsToAdd().isEmpty()) {
                    return;
                }
                else {
                    ItemStack itemStack2 = CraftItemStack.getOrCloneOnMutation(craftItemStack, event.getItem());
                    if (itemStack2 != item) {
                        this.enchantSlots.setItem(0, itemStack2);
                    }
                    if (itemStack2.is(Items.BOOK)) {
                        itemStack2 = itemStack2.transmuteCopy(Items.ENCHANTED_BOOK);
                        this.enchantSlots.setItem(0, itemStack2);
                    }
                    event.getEnchantsToAdd().entrySet().iterator();
                    final Iterator iterator2;
                    while (iterator2.hasNext()) {
                        final Map.Entry<org.bukkit.enchantments.Enchantment, Integer> entry = iterator2.next();
                        final Holder<Enchantment> enchant = CraftEnchantment.bukkitToMinecraftHolder(entry.getKey());
                        if (enchant == null) {
                            continue;
                        }
                        else {
                            itemStack2.enchant(enchant, entry.getValue());
                        }
                    }
                    player.onEnchantmentPerformed(item, i);
                    item1.consume(i, player);
                    if (item1.isEmpty()) {
                        this.enchantSlots.setItem(1, ItemStack.EMPTY);
                    }
                    player.awardStat(Stats.ENCHANT_ITEM);
                    if (player instanceof final ServerPlayer serverPlayer) {
                        CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, itemStack2, i);
                    }
                    this.enchantSlots.setChanged();
                    this.enchantmentSeed.set(player.getEnchantmentSeed());
                    this.slotsChanged(this.enchantSlots);
                    level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0f, level.random.nextFloat() * 0.1f + 0.9f);
                    return;
                }
            }
        });
        return true;
    }
    
    private List<EnchantmentInstance> getEnchantmentList(final RegistryAccess registryAccess, final ItemStack stack, final int slot, final int cost) {
        this.random.setSeed(this.enchantmentSeed.get() + slot);
        final Optional<HolderSet.Named<Enchantment>> optional = registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE);
        if (optional.isEmpty()) {
            return List.of();
        }
        final List<EnchantmentInstance> list = EnchantmentHelper.selectEnchantment(this.random, stack, cost, optional.get().stream());
        if (stack.is(Items.BOOK) && list.size() > 1) {
            list.remove(this.random.nextInt(list.size()));
        }
        return list;
    }
    
    public int getGoldCount() {
        final ItemStack item = this.enchantSlots.getItem(1);
        return item.isEmpty() ? 0 : item.getCount();
    }
    
    public void setEnchantmentSeed(final int seed) {
        this.enchantmentSeed.set(seed);
    }
    
    public int getEnchantmentSeed() {
        return this.enchantmentSeed.get();
    }
    
    @Override
    public void removed(final net.minecraft.world.entity.player.Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.enchantSlots));
    }
    
    @Override
    public boolean stillValid(final net.minecraft.world.entity.player.Player player) {
        return !super.checkReachable || AbstractContainerMenu.stillValid(this.access, player, Blocks.ENCHANTING_TABLE);
    }
    
    @Override
    public ItemStack quickMoveStack(final net.minecraft.world.entity.player.Player player, final int slotIndex) {
        ItemStack itemStack = ItemStack.EMPTY;
        final Slot slot = super.slots.get(slotIndex);
        if (slot != null && slot.hasItem()) {
            final ItemStack item = slot.getItem();
            itemStack = item.copy();
            if (slotIndex == 0) {
                if (!this.moveItemStackTo(item, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (slotIndex == 1) {
                if (!this.moveItemStackTo(item, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            }
            else if (item.is(Items.LAPIS_LAZULI)) {
                if (!this.moveItemStackTo(item, 1, 2, true)) {
                    return ItemStack.EMPTY;
                }
            }
            else {
                if (super.slots.get(0).hasItem() || !super.slots.get(0).mayPlace(item)) {
                    return ItemStack.EMPTY;
                }
                final ItemStack itemStack2 = item.copyWithCount(1);
                item.shrink(1);
                super.slots.get(0).setByPlayer(itemStack2);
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
    public CraftEnchantmentView getBukkitView() {
        if (this.view != null) {
            return this.view;
        }
        final CraftInventoryEnchanting inventory = new CraftInventoryEnchanting(this.enchantSlots);
        return this.view = new CraftEnchantmentView(this.player, inventory, this);
    }
    
    static {
        EMPTY_SLOT_LAPIS_LAZULI = Identifier.withDefaultNamespace("container/slot/lapis_lazuli");
    }
}
