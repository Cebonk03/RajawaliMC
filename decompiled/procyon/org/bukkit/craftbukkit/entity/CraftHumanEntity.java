// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.level.block.state.StateHolder;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.bukkit.entity.Firework;
import net.minecraft.core.GlobalPos;
import java.util.function.Function;
import net.minecraft.world.entity.item.ItemEntity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.Item;
import java.util.function.Consumer;
import java.util.OptionalInt;
import org.bukkit.craftbukkit.block.CraftSign;
import org.bukkit.block.sign.Side;
import org.bukkit.block.Sign;
import java.util.Optional;
import java.util.Iterator;
import net.minecraft.world.item.crafting.RecipeManager;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import java.util.ArrayList;
import net.minecraft.world.item.crafting.RecipeHolder;
import com.google.common.collect.ImmutableSet;
import org.bukkit.NamespacedKey;
import java.util.Collection;
import net.kyori.adventure.key.Key;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemCooldowns;
import org.spigotmc.AsyncCatcher;
import org.bukkit.craftbukkit.inventory.CraftMerchantCustom;
import org.bukkit.inventory.Merchant;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.network.protocol.game.ClientboundMountScreenOpenPacket;
import net.minecraft.world.inventory.AbstractMountInventoryMenu;
import org.bukkit.craftbukkit.inventory.util.CraftMenus;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.inventory.InventoryMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.event.inventory.InventoryCloseEvent;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import org.bukkit.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.Material;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.inventory.MenuType;
import org.bukkit.inventory.InventoryHolder;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.bukkit.craftbukkit.inventory.CraftContainer;
import org.bukkit.craftbukkit.inventory.CraftInventorySaddledMount;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.MenuProvider;
import org.bukkit.craftbukkit.inventory.CraftInventoryLectern;
import org.bukkit.craftbukkit.inventory.CraftInventoryDoubleChest;
import org.bukkit.inventory.InventoryView;
import org.bukkit.permissions.PermissionAttachmentInfo;
import java.util.Set;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.Plugin;
import org.bukkit.permissions.Permission;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.BedBlock;
import com.google.common.base.Preconditions;
import org.bukkit.entity.FishHook;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Location;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.HumanoidArm;
import org.bukkit.inventory.MainHand;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.PlayerInventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.Container;
import org.bukkit.permissions.ServerOperator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.GameMode;
import org.bukkit.permissions.PermissibleBase;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftInventoryPlayer;
import org.bukkit.entity.HumanEntity;

public class CraftHumanEntity extends CraftLivingEntity implements HumanEntity
{
    private CraftInventoryPlayer inventory;
    private final CraftInventory enderChest;
    protected final PermissibleBase perm;
    private boolean op;
    private GameMode mode;
    
    public CraftHumanEntity(final CraftServer server, final Player entity) {
        super(server, entity);
        this.perm = new PermissibleBase(this);
        this.mode = server.getDefaultGameMode();
        this.inventory = new CraftInventoryPlayer(entity.getInventory());
        this.enderChest = new CraftInventory(entity.getEnderChestInventory());
    }
    
    @Override
    public Player getHandle() {
        return (Player)super.entity;
    }
    
    public void setHandle(final Player entity) {
        super.setHandle(entity);
        this.inventory = new CraftInventoryPlayer(entity.getInventory());
    }
    
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "{name=" + this.getName() + ", uuid=" + String.valueOf(this.getUniqueId());
    }
    
    @Override
    public PlayerInventory getInventory() {
        return this.inventory;
    }
    
    @Override
    public EntityEquipment getEquipment() {
        return this.inventory;
    }
    
    @Override
    public Inventory getEnderChest() {
        return this.enderChest;
    }
    
    @Override
    public MainHand getMainHand() {
        return (this.getHandle().getMainArm() == HumanoidArm.LEFT) ? MainHand.LEFT : MainHand.RIGHT;
    }
    
    @Override
    public ItemStack getItemInHand() {
        return this.getInventory().getItemInMainHand();
    }
    
    @Override
    public void setItemInHand(final ItemStack item) {
        this.getInventory().setItemInMainHand(item);
    }
    
    @Override
    public ItemStack getItemOnCursor() {
        return CraftItemStack.asCraftMirror(this.getHandle().containerMenu.getCarried());
    }
    
    @Override
    public void setItemOnCursor(final ItemStack item) {
        final net.minecraft.world.item.ItemStack stack = CraftItemStack.asNMSCopy(item);
        this.getHandle().containerMenu.setCarried(stack);
        if (this instanceof CraftPlayer) {
            this.getHandle().containerMenu.broadcastCarriedItem();
        }
    }
    
    @Override
    public void setHurtDirection(final float hurtDirection) {
        this.getHandle().hurtDir = hurtDirection;
    }
    
    @Override
    public boolean isDeeplySleeping() {
        return this.getHandle().isSleepingLongEnough();
    }
    
    @Override
    public int getSleepTicks() {
        return this.getHandle().sleepCounter;
    }
    
    @Override
    public Location getPotentialRespawnLocation() {
        final ServerPlayer.RespawnConfig respawnConfig = ((ServerPlayer)this.getHandle()).getRespawnConfig();
        if (respawnConfig == null) {
            return null;
        }
        final ServerLevel level = super.server.getServer().getLevel(respawnConfig.respawnData().dimension());
        if (level == null) {
            return null;
        }
        return CraftLocation.toBukkit(respawnConfig.respawnData().pos(), level, respawnConfig.respawnData().yaw(), respawnConfig.respawnData().pitch());
    }
    
    @Override
    public FishHook getFishHook() {
        if (this.getHandle().fishing == null) {
            return null;
        }
        return (FishHook)this.getHandle().fishing.getBukkitEntity();
    }
    
    @Override
    public boolean sleep(final Location location, final boolean force) {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(location.getWorld() != null, (Object)"Location needs to be in a world");
        Preconditions.checkArgument(location.getWorld().equals(this.getWorld()), (Object)"Cannot sleep across worlds");
        final BlockPos pos = CraftLocation.toBlockPosition(location);
        BlockState state = this.getHandle().level().getBlockState(pos);
        if (!(state.getBlock() instanceof BedBlock)) {
            return false;
        }
        if (this.getHandle().startSleepInBed(pos, force).left().isPresent()) {
            return false;
        }
        state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BedBlock.OCCUPIED, true);
        this.getHandle().level().setBlock(pos, state, 4);
        return true;
    }
    
    @Override
    public void wakeup(final boolean setSpawnLocation) {
        Preconditions.checkState(this.isSleeping(), (Object)"Cannot wakeup if not sleeping");
        this.getHandle().stopSleepInBed(true, setSpawnLocation);
    }
    
    @Override
    public void startRiptideAttack(final int duration, final float damage, final ItemStack attackItem) {
        Preconditions.checkArgument(duration > 0, (Object)"Duration must be greater than 0");
        Preconditions.checkArgument(damage >= 0.0f, (Object)"Damage must not be negative");
        this.getHandle().startAutoSpinAttack(duration, damage, CraftItemStack.asNMSCopy(attackItem));
    }
    
    @Override
    public Location getBedLocation() {
        Preconditions.checkState(this.isSleeping(), (Object)"Not sleeping");
        final BlockPos bed = this.getHandle().getSleepingPos().get();
        return CraftLocation.toBukkit(bed, this.getWorld());
    }
    
    @Override
    public String getName() {
        return this.getHandle().getScoreboardName();
    }
    
    @Override
    public boolean isOp() {
        return this.op;
    }
    
    @Override
    public boolean isPermissionSet(final String name) {
        return this.perm.isPermissionSet(name);
    }
    
    @Override
    public boolean isPermissionSet(final Permission perm) {
        return this.perm.isPermissionSet(perm);
    }
    
    @Override
    public boolean hasPermission(final String name) {
        return this.perm.hasPermission(name);
    }
    
    @Override
    public boolean hasPermission(final Permission perm) {
        return this.perm.hasPermission(perm);
    }
    
    @Override
    public PermissionAttachment addAttachment(final Plugin plugin, final String name, final boolean value) {
        return this.perm.addAttachment(plugin, name, value);
    }
    
    @Override
    public PermissionAttachment addAttachment(final Plugin plugin) {
        return this.perm.addAttachment(plugin);
    }
    
    @Override
    public PermissionAttachment addAttachment(final Plugin plugin, final String name, final boolean value, final int ticks) {
        return this.perm.addAttachment(plugin, name, value, ticks);
    }
    
    @Override
    public PermissionAttachment addAttachment(final Plugin plugin, final int ticks) {
        return this.perm.addAttachment(plugin, ticks);
    }
    
    @Override
    public void removeAttachment(final PermissionAttachment attachment) {
        this.perm.removeAttachment(attachment);
    }
    
    @Override
    public void recalculatePermissions() {
        this.perm.recalculatePermissions();
    }
    
    @Override
    public void setOp(final boolean value) {
        this.op = value;
        this.perm.recalculatePermissions();
    }
    
    @Override
    public Set<PermissionAttachmentInfo> getEffectivePermissions() {
        return this.perm.getEffectivePermissions();
    }
    
    @Override
    public GameMode getGameMode() {
        return this.mode;
    }
    
    @Override
    public void setGameMode(final GameMode mode) {
        Preconditions.checkArgument(mode != null, (Object)"GameMode cannot be null");
        this.mode = mode;
    }
    
    @Override
    public InventoryView getOpenInventory() {
        return this.getHandle().containerMenu.getBukkitView();
    }
    
    @Override
    public InventoryView openInventory(final Inventory inventory) {
        if (!(this.getHandle() instanceof ServerPlayer)) {
            return null;
        }
        final ServerPlayer player = (ServerPlayer)this.getHandle();
        final AbstractContainerMenu formerContainer = this.getHandle().containerMenu;
        MenuProvider menuProvider = null;
        if (inventory instanceof final CraftInventoryDoubleChest craftInventoryDoubleChest) {
            menuProvider = craftInventoryDoubleChest.provider;
        }
        else if (inventory instanceof final CraftInventoryLectern craftInventoryLectern) {
            menuProvider = craftInventoryLectern.provider;
        }
        else if (inventory instanceof final CraftInventory craft) {
            if (craft.getInventory() instanceof final MenuProvider menuProvider2) {
                menuProvider = menuProvider2;
            }
        }
        if (menuProvider != null && menuProvider instanceof BlockEntity) {
            final BlockEntity blockEntity = (BlockEntity)menuProvider;
            if (!blockEntity.hasLevel()) {
                blockEntity.setLevel(this.getHandle().level());
            }
        }
        Label_0294: {
            if (menuProvider != null) {
                this.getHandle().openMenu(menuProvider);
            }
            else {
                if (inventory instanceof final CraftInventorySaddledMount craft2) {
                    final InventoryHolder owner = craft2.getInventory().getOwner();
                    if (owner instanceof final CraftAbstractHorse horse) {
                        this.getHandle().openHorseInventory(horse.getHandle(), craft2.getInventory());
                        break Label_0294;
                    }
                }
                if (inventory instanceof final CraftInventorySaddledMount craft3) {
                    final InventoryHolder owner2 = craft3.getInventory().getOwner();
                    if (owner2 instanceof final CraftAbstractNautilus nautilus) {
                        this.getHandle().openNautilusInventory(nautilus.getHandle(), craft3.getInventory());
                        break Label_0294;
                    }
                }
                final MenuType<?> container = CraftContainer.getNotchInventoryType(inventory);
                openCustomInventory(inventory, player, container);
            }
        }
        if (this.getHandle().containerMenu == formerContainer) {
            return null;
        }
        this.getHandle().containerMenu.checkReachable = false;
        return this.getHandle().containerMenu.getBukkitView();
    }
    
    private static void openCustomInventory(final Inventory inventory, final ServerPlayer player, final MenuType<?> windowType) {
        if (player.connection == null) {
            return;
        }
        Preconditions.checkArgument(windowType != null, (Object)"Unknown windowType");
        AbstractContainerMenu container = new CraftContainer(inventory, player, player.nextContainerCounter());
        final Pair<Component, AbstractContainerMenu> result = CraftEventFactory.callInventoryOpenEventWithTitle(player, container);
        container = result.getSecond();
        if (container == null) {
            return;
        }
        Component adventure$title = container.getBukkitView().title();
        if (adventure$title == null) {
            adventure$title = LegacyComponentSerializer.legacySection().deserialize(container.getBukkitView().getTitle());
        }
        if (result.getFirst() != null) {
            adventure$title = result.getFirst();
        }
        if (!player.isImmobile()) {
            player.connection.send(new ClientboundOpenScreenPacket(container.containerId, windowType, PaperAdventure.asVanilla(adventure$title)));
        }
        player.initMenu(player.containerMenu = container);
    }
    
    @Override
    public InventoryView openWorkbench(Location location, final boolean force) {
        if (location == null) {
            location = this.getLocation();
        }
        if (!force) {
            final Block block = location.getBlock();
            if (block.getType() != Material.CRAFTING_TABLE) {
                return null;
            }
        }
        this.getHandle().openMenu(Blocks.CRAFTING_TABLE.defaultBlockState().getMenuProvider(this.getHandle().level(), CraftLocation.toBlockPosition(location)));
        if (force) {
            this.getHandle().containerMenu.checkReachable = false;
        }
        return this.getHandle().containerMenu.getBukkitView();
    }
    
    @Override
    public InventoryView openEnchanting(Location location, final boolean force) {
        if (location == null) {
            location = this.getLocation();
        }
        if (!force) {
            final Block block = location.getBlock();
            if (block.getType() != Material.ENCHANTING_TABLE) {
                return null;
            }
        }
        final BlockPos pos = CraftLocation.toBlockPosition(location);
        MenuProvider menuProvider = Blocks.ENCHANTING_TABLE.defaultBlockState().getMenuProvider(this.getHandle().level(), pos);
        if (menuProvider == null) {
            if (!force) {
                return null;
            }
            menuProvider = new SimpleMenuProvider((syncId, inventory, player) -> new EnchantmentMenu(syncId, inventory, ContainerLevelAccess.create(this.getHandle().level(), pos)), net.minecraft.network.chat.Component.translatable("container.enchant"));
        }
        this.getHandle().openMenu(menuProvider);
        if (force) {
            this.getHandle().containerMenu.checkReachable = false;
        }
        return this.getHandle().containerMenu.getBukkitView();
    }
    
    @Override
    public void openInventory(final InventoryView inventory) {
        Preconditions.checkArgument(this.equals(inventory.getPlayer()), (Object)"InventoryView must belong to the opening player");
        if (!(this.getHandle() instanceof ServerPlayer)) {
            return;
        }
        if (((ServerPlayer)this.getHandle()).connection == null) {
            return;
        }
        if (this.getHandle().containerMenu != this.getHandle().inventoryMenu) {
            ((ServerPlayer)this.getHandle()).connection.handleContainerClose(new ServerboundContainerClosePacket(this.getHandle().containerMenu.containerId), InventoryCloseEvent.Reason.OPEN_NEW);
        }
        final ServerPlayer player = (ServerPlayer)this.getHandle();
        AbstractContainerMenu container;
        if (inventory instanceof final CraftInventoryView craftInventoryView) {
            container = craftInventoryView.getHandle();
            Preconditions.checkArgument(!(container instanceof InventoryMenu), (Object)"Can not open player's InventoryView");
        }
        else {
            container = new CraftContainer(inventory, this.getHandle(), player.nextContainerCounter());
        }
        final Pair<Component, AbstractContainerMenu> result = CraftEventFactory.callInventoryOpenEventWithTitle(player, container);
        container = result.getSecond();
        if (container == null) {
            return;
        }
        final MenuType<?> windowType = CraftContainer.getNotchInventoryType(inventory.getTopInventory());
        if (windowType == MenuType.MERCHANT) {
            CraftMenus.openMerchantMenu(player, (MerchantMenu)container);
            return;
        }
        Component adventure$title = inventory.title();
        if (adventure$title == null) {
            adventure$title = LegacyComponentSerializer.legacySection().deserialize(inventory.getTitle());
        }
        if (result.getFirst() != null) {
            adventure$title = result.getFirst();
        }
        if (!player.isImmobile()) {
            if (container instanceof final AbstractMountInventoryMenu mountMenu) {
                player.connection.send(new ClientboundMountScreenOpenPacket(mountMenu.containerId, getMountInventoryColumns(mountMenu), mountMenu.mount.getId()));
            }
            else {
                player.connection.send(new ClientboundOpenScreenPacket(container.containerId, windowType, PaperAdventure.asVanilla(adventure$title)));
            }
        }
        player.initMenu(player.containerMenu = container);
    }
    
    private static int getMountInventoryColumns(final AbstractMountInventoryMenu mountMenu) {
        final net.minecraft.world.entity.LivingEntity mount = mountMenu.mount;
        if (mount instanceof final AbstractHorse horse) {
            return horse.getInventoryColumns();
        }
        final net.minecraft.world.entity.LivingEntity mount2 = mountMenu.mount;
        if (mount2 instanceof final AbstractNautilus nautilus) {
            return nautilus.getInventoryColumns();
        }
        throw new UnsupportedOperationException("Cannot get inventory columns for " + mountMenu.mount.getType().getDescriptionId());
    }
    
    @Override
    public InventoryView openMerchant(final Merchant merchant, final boolean force) {
        Preconditions.checkNotNull(merchant, (Object)"merchant cannot be null");
        if (!force && merchant.isTrading()) {
            return null;
        }
        if (merchant.isTrading()) {
            merchant.getTrader().closeInventory();
        }
        int level = 1;
        net.minecraft.world.item.trading.Merchant mcMerchant;
        net.minecraft.network.chat.Component name;
        if (merchant instanceof final CraftAbstractVillager craftAbstractVillager) {
            mcMerchant = craftAbstractVillager.getHandle();
            name = ((CraftAbstractVillager)merchant).getHandle().getDisplayName();
            if (merchant instanceof final CraftVillager craftVillager) {
                level = craftVillager.getHandle().getVillagerData().level();
            }
        }
        else {
            if (!(merchant instanceof CraftMerchantCustom)) {
                throw new IllegalArgumentException("Can't open merchant " + merchant.toString());
            }
            mcMerchant = ((CraftMerchantCustom)merchant).getMerchant();
            name = ((CraftMerchantCustom)merchant).getMerchant().getScoreboardDisplayName();
        }
        mcMerchant.setTradingPlayer(this.getHandle());
        mcMerchant.openTradingScreen(this.getHandle(), name, level);
        return this.getHandle().containerMenu.getBukkitView();
    }
    
    @Override
    public InventoryView openAnvil(final Location location, final boolean force) {
        return this.openInventory(location, force, Material.ANVIL);
    }
    
    @Override
    public InventoryView openCartographyTable(final Location location, final boolean force) {
        return this.openInventory(location, force, Material.CARTOGRAPHY_TABLE);
    }
    
    @Override
    public InventoryView openGrindstone(final Location location, final boolean force) {
        return this.openInventory(location, force, Material.GRINDSTONE);
    }
    
    @Override
    public InventoryView openLoom(final Location location, final boolean force) {
        return this.openInventory(location, force, Material.LOOM);
    }
    
    @Override
    public InventoryView openSmithingTable(final Location location, final boolean force) {
        return this.openInventory(location, force, Material.SMITHING_TABLE);
    }
    
    @Override
    public InventoryView openStonecutter(final Location location, final boolean force) {
        return this.openInventory(location, force, Material.STONECUTTER);
    }
    
    private InventoryView openInventory(Location location, final boolean force, final Material material) {
        AsyncCatcher.catchOp("open" + String.valueOf(material));
        if (location == null) {
            location = this.getLocation();
        }
        if (!force) {
            final Block block = location.getBlock();
            if (block.getType() != material) {
                return null;
            }
        }
        net.minecraft.world.level.block.Block block2;
        if (material == Material.ANVIL) {
            block2 = Blocks.ANVIL;
        }
        else if (material == Material.CARTOGRAPHY_TABLE) {
            block2 = Blocks.CARTOGRAPHY_TABLE;
        }
        else if (material == Material.GRINDSTONE) {
            block2 = Blocks.GRINDSTONE;
        }
        else if (material == Material.LOOM) {
            block2 = Blocks.LOOM;
        }
        else if (material == Material.SMITHING_TABLE) {
            block2 = Blocks.SMITHING_TABLE;
        }
        else {
            if (material != Material.STONECUTTER) {
                throw new IllegalArgumentException("Unsupported inventory type: " + String.valueOf(material));
            }
            block2 = Blocks.STONECUTTER;
        }
        this.getHandle().openMenu(block2.getMenuProvider(null, this.getHandle().level(), new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ())));
        this.getHandle().containerMenu.checkReachable = !force;
        return this.getHandle().containerMenu.getBukkitView();
    }
    
    @Override
    public void closeInventory(final InventoryCloseEvent.Reason reason) {
        this.getHandle().closeContainer(reason);
    }
    
    @Override
    public boolean isBlocking() {
        return this.getHandle().isBlocking();
    }
    
    @Override
    public boolean isHandRaised() {
        return this.getHandle().isUsingItem();
    }
    
    @Override
    public boolean setWindowProperty(final InventoryView.Property prop, final int value) {
        return false;
    }
    
    @Override
    public int getEnchantmentSeed() {
        return this.getHandle().enchantmentSeed;
    }
    
    @Override
    public void setEnchantmentSeed(final int i) {
        this.getHandle().enchantmentSeed = i;
    }
    
    @Override
    public int getExpToLevel() {
        return this.getHandle().getXpNeededForNextLevel();
    }
    
    @Override
    public float getAttackCooldown() {
        return this.getHandle().getAttackStrengthScale(0.5f);
    }
    
    @Override
    public boolean hasCooldown(final Material material) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        Preconditions.checkArgument(material.isItem(), "Material %s is not an item", material);
        return this.hasCooldown(new ItemStack(material));
    }
    
    @Override
    public int getCooldown(final Material material) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        Preconditions.checkArgument(material.isItem(), "Material %s is not an item", material);
        return this.getCooldown(new ItemStack(material));
    }
    
    @Override
    public boolean hasCooldown(final ItemStack item) {
        Preconditions.checkArgument(item != null, (Object)"Item cannot be null");
        return this.getHandle().getCooldowns().isOnCooldown(CraftItemStack.asNMSCopy(item));
    }
    
    @Override
    public int getCooldown(final ItemStack item) {
        Preconditions.checkArgument(item != null, (Object)"Item cannot be null");
        final Identifier group = this.getHandle().getCooldowns().getCooldownGroup(CraftItemStack.asNMSCopy(item));
        if (group == null) {
            return 0;
        }
        final ItemCooldowns.CooldownInstance cooldown = this.getHandle().getCooldowns().cooldowns.get(group);
        return (cooldown == null) ? 0 : Math.max(0, cooldown.endTime() - this.getHandle().getCooldowns().tickCount);
    }
    
    @Override
    public void setCooldown(final ItemStack item, final int ticks) {
        Preconditions.checkArgument(item != null, (Object)"Item cannot be null");
        Preconditions.checkArgument(ticks >= 0, (Object)"Cannot have negative cooldown");
        this.getHandle().getCooldowns().addCooldown(CraftItemStack.asNMSCopy(item), ticks);
    }
    
    @Override
    public int getCooldown(final Key key) {
        Preconditions.checkArgument(key != null, (Object)"Key cannot be null");
        final ItemCooldowns.CooldownInstance cooldown = this.getHandle().getCooldowns().cooldowns.get(PaperAdventure.asVanilla(key));
        return (cooldown == null) ? 0 : Math.max(0, cooldown.endTime() - this.getHandle().getCooldowns().tickCount);
    }
    
    @Override
    public void setCooldown(final Key key, final int ticks) {
        Preconditions.checkArgument(key != null, (Object)"Key cannot be null");
        Preconditions.checkArgument(ticks >= 0, (Object)"Cannot have negative cooldown");
        this.getHandle().getCooldowns().addCooldown(PaperAdventure.asVanilla(key), ticks);
    }
    
    @Override
    public Entity releaseLeftShoulderEntity() {
        return null;
    }
    
    @Override
    public Entity releaseRightShoulderEntity() {
        return null;
    }
    
    @Override
    public int discoverRecipes(final Collection<NamespacedKey> recipes) {
        return this.getHandle().awardRecipes(this.bukkitKeysToMinecraftRecipes(recipes));
    }
    
    @Override
    public int undiscoverRecipes(final Collection<NamespacedKey> recipes) {
        return this.getHandle().resetRecipes(this.bukkitKeysToMinecraftRecipes(recipes));
    }
    
    @Override
    public boolean hasDiscoveredRecipe(final NamespacedKey recipe) {
        return false;
    }
    
    @Override
    public Set<NamespacedKey> getDiscoveredRecipes() {
        return (Set<NamespacedKey>)ImmutableSet.of();
    }
    
    private Collection<RecipeHolder<?>> bukkitKeysToMinecraftRecipes(final Collection<NamespacedKey> recipeKeys) {
        final Collection<RecipeHolder<?>> recipes = new ArrayList<RecipeHolder<?>>();
        final RecipeManager manager = this.getHandle().level().getServer().getRecipeManager();
        for (final NamespacedKey recipeKey : recipeKeys) {
            final Optional<? extends RecipeHolder<?>> recipe = manager.byKey(CraftRecipe.toMinecraft(recipeKey));
            if (recipe.isEmpty()) {
                continue;
            }
            recipes.add((RecipeHolder)recipe.get());
        }
        return recipes;
    }
    
    @Override
    public Entity getShoulderEntityLeft() {
        return null;
    }
    
    @Override
    public void setShoulderEntityLeft(final Entity entity) {
        if (entity != null) {
            Preconditions.checkArgument(((CraftEntity)entity).getHandle().getType().canSerialize(), "Cannot set entity of type %s as a shoulder entity", entity.getType().getKey());
        }
        throw new UnsupportedOperationException();
    }
    
    @Override
    public Entity getShoulderEntityRight() {
        return null;
    }
    
    @Override
    public void setShoulderEntityRight(final Entity entity) {
        if (entity != null) {
            Preconditions.checkArgument(((CraftEntity)entity).getHandle().getType().canSerialize(), "Cannot set entity of type %s as a shoulder entity", entity.getType().getKey());
        }
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void openSign(final Sign sign, final Side side) {
        CraftSign.openSign(sign, (org.bukkit.entity.Player)this, side);
    }
    
    @Override
    public boolean dropItem(final boolean dropAll) {
        final Player handle = this.getHandle();
        if (!(handle instanceof ServerPlayer)) {
            return false;
        }
        final ServerPlayer player = (ServerPlayer)handle;
        final boolean success = player.drop(dropAll);
        if (!success) {
            return false;
        }
        final net.minecraft.world.entity.player.Inventory inv = player.getInventory();
        final OptionalInt optionalSlot = player.containerMenu.findSlot(inv, inv.getSelectedSlot());
        optionalSlot.ifPresent(slot -> player.containerSynchronizer.sendSlotChange(player.containerMenu, slot, inv.getSelectedItem()));
        return true;
    }
    
    @Nullable
    @Override
    public Item dropItem(final int slot, final int amount, final boolean throwRandomly, @Nullable final Consumer<Item> entityOperation) {
        Preconditions.checkArgument(slot >= 0 && slot < this.inventory.getSize(), "Slot %s is not a valid inventory slot.", slot);
        return this.internalDropItemFromInventory(this.inventory.getItem(slot), amount, throwRandomly, entityOperation);
    }
    
    @Nullable
    @Override
    public Item dropItem(@NotNull final EquipmentSlot slot, final int amount, final boolean throwRandomly, @Nullable final Consumer<Item> entityOperation) {
        return this.internalDropItemFromInventory(this.inventory.getItem(slot), amount, throwRandomly, entityOperation);
    }
    
    @Nullable
    private Item internalDropItemFromInventory(final ItemStack originalItemStack, final int amount, final boolean throwRandomly, @Nullable final Consumer<Item> entityOperation) {
        if (originalItemStack == null || originalItemStack.isEmpty() || amount <= 0) {
            return null;
        }
        final net.minecraft.world.item.ItemStack nmsItemStack = CraftItemStack.unwrap(originalItemStack);
        final net.minecraft.world.item.ItemStack dropContent = nmsItemStack.split(amount);
        final ItemEntity droppedEntity = this.getHandle().drop(dropContent, throwRandomly, true, true, entityOperation);
        return (droppedEntity == null) ? null : ((Item)droppedEntity.getBukkitEntity());
    }
    
    @Nullable
    @Override
    public Item dropItem(final ItemStack itemStack, final boolean throwRandomly, @Nullable final Consumer<Item> entityOperation) {
        Preconditions.checkArgument(itemStack != null, (Object)"Cannot drop a null itemstack");
        if (itemStack.isEmpty()) {
            return null;
        }
        final net.minecraft.world.item.ItemStack nmsItemStack = CraftItemStack.asNMSCopy(itemStack);
        final ItemEntity droppedEntity = this.getHandle().drop(nmsItemStack, throwRandomly, true, false, entityOperation);
        return (droppedEntity == null) ? null : ((Item)droppedEntity.getBukkitEntity());
    }
    
    @Override
    public float getExhaustion() {
        return this.getHandle().getFoodData().exhaustionLevel;
    }
    
    @Override
    public void setExhaustion(final float value) {
        this.getHandle().getFoodData().exhaustionLevel = value;
    }
    
    @Override
    public float getSaturation() {
        return this.getHandle().getFoodData().saturationLevel;
    }
    
    @Override
    public void setSaturation(final float value) {
        this.getHandle().getFoodData().saturationLevel = value;
    }
    
    @Override
    public int getFoodLevel() {
        return this.getHandle().getFoodData().foodLevel;
    }
    
    @Override
    public void setFoodLevel(final int value) {
        this.getHandle().getFoodData().foodLevel = value;
    }
    
    @Override
    public int getSaturatedRegenRate() {
        return this.getHandle().getFoodData().saturatedRegenRate;
    }
    
    @Override
    public void setSaturatedRegenRate(final int i) {
        this.getHandle().getFoodData().saturatedRegenRate = i;
    }
    
    @Override
    public int getUnsaturatedRegenRate() {
        return this.getHandle().getFoodData().unsaturatedRegenRate;
    }
    
    @Override
    public void setUnsaturatedRegenRate(final int i) {
        this.getHandle().getFoodData().unsaturatedRegenRate = i;
    }
    
    @Override
    public int getStarvationRate() {
        return this.getHandle().getFoodData().starvationRate;
    }
    
    @Override
    public void setStarvationRate(final int i) {
        this.getHandle().getFoodData().starvationRate = i;
    }
    
    @Override
    public Location getLastDeathLocation() {
        return this.getHandle().getLastDeathLocation().map((Function<? super GlobalPos, ? extends Location>)CraftLocation::fromGlobalPos).orElse(null);
    }
    
    @Override
    public void setLastDeathLocation(final Location location) {
        this.getHandle().setLastDeathLocation(Optional.ofNullable(location).map((Function<? super Location, ? extends GlobalPos>)CraftLocation::toGlobalPos));
    }
    
    @Override
    public Firework fireworkBoost(final ItemStack fireworkItemStack) {
        Preconditions.checkArgument(fireworkItemStack != null, (Object)"fireworkItemStack must not be null");
        Preconditions.checkArgument(fireworkItemStack.getType() == Material.FIREWORK_ROCKET, "fireworkItemStack must be of type %s", Material.FIREWORK_ROCKET);
        final FireworkRocketEntity fireworks = new FireworkRocketEntity(this.getHandle().level(), CraftItemStack.asNMSCopy(fireworkItemStack), this.getHandle());
        final boolean success = this.getHandle().level().addFreshEntity(fireworks, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return success ? ((Firework)fireworks.getBukkitEntity()) : null;
    }
    
    @Override
    public boolean canUseEquipmentSlot(final EquipmentSlot slot) {
        final net.minecraft.world.entity.EquipmentSlot equipmentSlot = CraftEquipmentSlot.getNMS(slot);
        return (equipmentSlot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR || equipmentSlot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HAND) && super.canUseEquipmentSlot(slot);
    }
    
    @Override
    public Entity copy() {
        throw new UnsupportedOperationException("Cannot copy human entities");
    }
    
    @Override
    public Entity copy(final Location location) {
        throw new UnsupportedOperationException("Cannot copy human entities");
    }
}
