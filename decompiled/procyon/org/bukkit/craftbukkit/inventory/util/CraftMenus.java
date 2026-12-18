// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.util;

import java.util.function.Supplier;
import org.bukkit.craftbukkit.inventory.view.builder.CraftStandardInventoryViewBuilder;
import org.bukkit.inventory.view.StonecutterView;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.bukkit.craftbukkit.inventory.view.builder.CraftMerchantInventoryViewBuilder;
import org.bukkit.inventory.view.MerchantView;
import org.bukkit.inventory.view.LoomView;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.bukkit.inventory.view.LecternView;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import org.bukkit.craftbukkit.inventory.view.builder.CraftEnchantmentInventoryViewBuilder;
import org.bukkit.inventory.view.EnchantmentView;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.bukkit.inventory.view.BrewingStandView;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import org.bukkit.inventory.view.FurnaceView;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.bukkit.inventory.view.BeaconView;
import org.bukkit.craftbukkit.inventory.view.builder.CraftAccessLocationInventoryViewBuilder;
import org.bukkit.inventory.view.AnvilView;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import org.bukkit.inventory.view.CrafterView;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.bukkit.craftbukkit.inventory.view.builder.CraftBlockEntityInventoryViewBuilder;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.craftbukkit.inventory.view.builder.CraftDoubleChestInventoryViewBuilder;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.craftbukkit.inventory.CraftMenuType;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.villager.Villager;
import org.bukkit.craftbukkit.inventory.CraftMerchant;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CraftMenus
{
    public static void openMerchantMenu(final ServerPlayer player, final MerchantMenu merchant) {
        final Merchant minecraftMerchant = ((CraftMerchant)merchant.getBukkitView().getMerchant()).getMerchant();
        int level = 1;
        if (minecraftMerchant instanceof final Villager villager) {
            level = villager.getVillagerData().level();
        }
        if (minecraftMerchant.getTradingPlayer() != null) {
            minecraftMerchant.getTradingPlayer().closeContainer();
        }
        minecraftMerchant.setTradingPlayer(player);
        player.connection.send(new ClientboundOpenScreenPacket(merchant.containerId, MenuType.MERCHANT, merchant.getTitle()));
        player.initMenu(player.containerMenu = merchant);
        final MerchantOffers offers = minecraftMerchant.getOffers();
        if (!offers.isEmpty()) {
            player.sendMerchantOffers(merchant.containerId, offers, level, minecraftMerchant.getVillagerXp(), minecraftMerchant.showProgressBar(), minecraftMerchant.canRestock());
        }
    }
    
    public static <V extends InventoryView, B extends InventoryViewBuilder<V>> MenuTypeData<V, B> getMenuTypeData(final CraftMenuType<?, ?> menuType) {
        final MenuType<?> handle = menuType.getHandle();
        if (menuType == org.bukkit.inventory.MenuType.GENERIC_9X6) {
            return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftDoubleChestInventoryViewBuilder(handle)));
        }
        if (menuType == org.bukkit.inventory.MenuType.GENERIC_9X3) {
            return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.CHEST, ChestBlockEntity::new, false)));
        }
        if (menuType == org.bukkit.inventory.MenuType.GENERIC_3X3) {
            return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.DISPENSER, DispenserBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.CRAFTER_3X3) {
            return asType(new MenuTypeData<Object, Object>(CrafterView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.CRAFTER, CrafterBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.ANVIL) {
            return asType(new MenuTypeData<Object, Object>(AnvilView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.ANVIL)));
        }
        if (menuType == org.bukkit.inventory.MenuType.BEACON) {
            return asType(new MenuTypeData<Object, Object>(BeaconView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.BEACON, BeaconBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.BLAST_FURNACE) {
            return asType(new MenuTypeData<Object, Object>(FurnaceView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.BLAST_FURNACE, BlastFurnaceBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.BREWING_STAND) {
            return asType(new MenuTypeData<Object, Object>(BrewingStandView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.BREWING_STAND, BrewingStandBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.CRAFTING) {
            return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.CRAFTING_TABLE)));
        }
        if (menuType == org.bukkit.inventory.MenuType.ENCHANTMENT) {
            return asType(new MenuTypeData<Object, Object>(EnchantmentView.class, () -> new CraftEnchantmentInventoryViewBuilder(handle)));
        }
        if (menuType == org.bukkit.inventory.MenuType.FURNACE) {
            return asType(new MenuTypeData<Object, Object>(FurnaceView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.FURNACE, FurnaceBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.GRINDSTONE) {
            return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.GRINDSTONE)));
        }
        if (menuType == org.bukkit.inventory.MenuType.HOPPER) {
            return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.HOPPER, HopperBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.LECTERN) {
            return asType(new MenuTypeData<Object, Object>(LecternView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.LECTERN, LecternBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.LOOM) {
            return asType(new MenuTypeData<Object, Object>(LoomView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.LOOM)));
        }
        if (menuType == org.bukkit.inventory.MenuType.MERCHANT) {
            return asType(new MenuTypeData<Object, Object>(MerchantView.class, () -> new CraftMerchantInventoryViewBuilder(handle)));
        }
        if (menuType == org.bukkit.inventory.MenuType.SHULKER_BOX) {
            return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.SHULKER_BOX, ShulkerBoxBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.SMITHING) {
            return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.SMITHING_TABLE)));
        }
        if (menuType == org.bukkit.inventory.MenuType.SMOKER) {
            return asType(new MenuTypeData<Object, Object>(FurnaceView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.SMOKER, SmokerBlockEntity::new)));
        }
        if (menuType == org.bukkit.inventory.MenuType.CARTOGRAPHY_TABLE) {
            return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.CARTOGRAPHY_TABLE)));
        }
        if (menuType == org.bukkit.inventory.MenuType.STONECUTTER) {
            return asType(new MenuTypeData<Object, Object>(StonecutterView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.STONECUTTER)));
        }
        return asType(new MenuTypeData<Object, Object>(InventoryView.class, () -> new CraftStandardInventoryViewBuilder(handle)));
    }
    
    private static <V extends InventoryView, B extends InventoryViewBuilder<V>> MenuTypeData<V, B> asType(final MenuTypeData<?, ?> data) {
        return (MenuTypeData<V, B>)data;
    }
    
    record MenuTypeData<V extends InventoryView, B extends InventoryViewBuilder<V>>(Class<V> viewClass, Supplier<B> viewBuilder) {}
}
