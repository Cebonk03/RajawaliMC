package org.bukkit.craftbukkit.inventory.util;

import java.util.function.Supplier;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import org.bukkit.craftbukkit.inventory.CraftMenuType;
import org.bukkit.craftbukkit.inventory.CraftMerchant;
import org.bukkit.craftbukkit.inventory.view.builder.CraftAccessLocationInventoryViewBuilder;
import org.bukkit.craftbukkit.inventory.view.builder.CraftBlockEntityInventoryViewBuilder;
import org.bukkit.craftbukkit.inventory.view.builder.CraftDoubleChestInventoryViewBuilder;
import org.bukkit.craftbukkit.inventory.view.builder.CraftEnchantmentInventoryViewBuilder;
import org.bukkit.craftbukkit.inventory.view.builder.CraftMerchantInventoryViewBuilder;
import org.bukkit.craftbukkit.inventory.view.builder.CraftStandardInventoryViewBuilder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.inventory.view.BeaconView;
import org.bukkit.inventory.view.BrewingStandView;
import org.bukkit.inventory.view.CrafterView;
import org.bukkit.inventory.view.EnchantmentView;
import org.bukkit.inventory.view.FurnaceView;
import org.bukkit.inventory.view.LecternView;
import org.bukkit.inventory.view.LoomView;
import org.bukkit.inventory.view.MerchantView;
import org.bukkit.inventory.view.StonecutterView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CraftMenus {
   public static void openMerchantMenu(ServerPlayer player, MerchantMenu merchant) {
      Merchant minecraftMerchant = ((CraftMerchant)merchant.getBukkitView().getMerchant()).getMerchant();
      int level = 1;
      if (minecraftMerchant instanceof Villager villager) {
         level = villager.getVillagerData().level();
      }

      if (minecraftMerchant.getTradingPlayer() != null) {
         minecraftMerchant.getTradingPlayer().closeContainer();
      }

      minecraftMerchant.setTradingPlayer(player);
      player.connection.send(new ClientboundOpenScreenPacket(merchant.containerId, MenuType.MERCHANT, merchant.getTitle()));
      player.containerMenu = merchant;
      player.initMenu(merchant);
      MerchantOffers offers = minecraftMerchant.getOffers();
      if (!offers.isEmpty()) {
         player.sendMerchantOffers(
            merchant.containerId, offers, level, minecraftMerchant.getVillagerXp(), minecraftMerchant.showProgressBar(), minecraftMerchant.canRestock()
         );
      }
   }

   public static <V extends InventoryView, B extends InventoryViewBuilder<V>> CraftMenus.MenuTypeData<V, B> getMenuTypeData(CraftMenuType<?, ?> menuType) {
      MenuType<?> handle = menuType.getHandle();
      if (menuType == org.bukkit.inventory.MenuType.GENERIC_9X6) {
         return asType(new CraftMenus.MenuTypeData<>(InventoryView.class, () -> new CraftDoubleChestInventoryViewBuilder(handle)));
      } else if (menuType == org.bukkit.inventory.MenuType.GENERIC_9X3) {
         return asType(
            new CraftMenus.MenuTypeData<>(
               InventoryView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.CHEST, ChestBlockEntity::new, false)
            )
         );
      } else if (menuType == org.bukkit.inventory.MenuType.GENERIC_3X3) {
         return asType(
            new CraftMenus.MenuTypeData<>(
               InventoryView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.DISPENSER, DispenserBlockEntity::new)
            )
         );
      } else if (menuType == org.bukkit.inventory.MenuType.CRAFTER_3X3) {
         return asType(
            new CraftMenus.MenuTypeData<>(CrafterView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.CRAFTER, CrafterBlockEntity::new))
         );
      } else if (menuType == org.bukkit.inventory.MenuType.ANVIL) {
         return asType(new CraftMenus.MenuTypeData<>(AnvilView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.ANVIL)));
      } else if (menuType == org.bukkit.inventory.MenuType.BEACON) {
         return asType(
            new CraftMenus.MenuTypeData<>(BeaconView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.BEACON, BeaconBlockEntity::new))
         );
      } else if (menuType == org.bukkit.inventory.MenuType.BLAST_FURNACE) {
         return asType(
            new CraftMenus.MenuTypeData<>(
               FurnaceView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.BLAST_FURNACE, BlastFurnaceBlockEntity::new)
            )
         );
      } else if (menuType == org.bukkit.inventory.MenuType.BREWING_STAND) {
         return asType(
            new CraftMenus.MenuTypeData<>(
               BrewingStandView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.BREWING_STAND, BrewingStandBlockEntity::new)
            )
         );
      } else if (menuType == org.bukkit.inventory.MenuType.CRAFTING) {
         return asType(new CraftMenus.MenuTypeData<>(InventoryView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.CRAFTING_TABLE)));
      } else if (menuType == org.bukkit.inventory.MenuType.ENCHANTMENT) {
         return asType(new CraftMenus.MenuTypeData<>(EnchantmentView.class, () -> new CraftEnchantmentInventoryViewBuilder(handle)));
      } else if (menuType == org.bukkit.inventory.MenuType.FURNACE) {
         return asType(
            new CraftMenus.MenuTypeData<>(FurnaceView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.FURNACE, FurnaceBlockEntity::new))
         );
      } else if (menuType == org.bukkit.inventory.MenuType.GRINDSTONE) {
         return asType(new CraftMenus.MenuTypeData<>(InventoryView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.GRINDSTONE)));
      } else if (menuType == org.bukkit.inventory.MenuType.HOPPER) {
         return asType(
            new CraftMenus.MenuTypeData<>(InventoryView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.HOPPER, HopperBlockEntity::new))
         );
      } else if (menuType == org.bukkit.inventory.MenuType.LECTERN) {
         return asType(
            new CraftMenus.MenuTypeData<>(LecternView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.LECTERN, LecternBlockEntity::new))
         );
      } else if (menuType == org.bukkit.inventory.MenuType.LOOM) {
         return asType(new CraftMenus.MenuTypeData<>(LoomView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.LOOM)));
      } else if (menuType == org.bukkit.inventory.MenuType.MERCHANT) {
         return asType(new CraftMenus.MenuTypeData<>(MerchantView.class, () -> new CraftMerchantInventoryViewBuilder(handle)));
      } else if (menuType == org.bukkit.inventory.MenuType.SHULKER_BOX) {
         return asType(
            new CraftMenus.MenuTypeData<>(
               InventoryView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.SHULKER_BOX, ShulkerBoxBlockEntity::new)
            )
         );
      } else if (menuType == org.bukkit.inventory.MenuType.SMITHING) {
         return asType(new CraftMenus.MenuTypeData<>(InventoryView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.SMITHING_TABLE)));
      } else if (menuType == org.bukkit.inventory.MenuType.SMOKER) {
         return asType(
            new CraftMenus.MenuTypeData<>(FurnaceView.class, () -> new CraftBlockEntityInventoryViewBuilder(handle, Blocks.SMOKER, SmokerBlockEntity::new))
         );
      } else if (menuType == org.bukkit.inventory.MenuType.CARTOGRAPHY_TABLE) {
         return asType(new CraftMenus.MenuTypeData<>(InventoryView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.CARTOGRAPHY_TABLE)));
      } else {
         return menuType == org.bukkit.inventory.MenuType.STONECUTTER
            ? asType(new CraftMenus.MenuTypeData<>(StonecutterView.class, () -> new CraftAccessLocationInventoryViewBuilder(handle, Blocks.STONECUTTER)))
            : asType(new CraftMenus.MenuTypeData<>(InventoryView.class, () -> new CraftStandardInventoryViewBuilder(handle)));
      }
   }

   private static <V extends InventoryView, B extends InventoryViewBuilder<V>> CraftMenus.MenuTypeData<V, B> asType(CraftMenus.MenuTypeData<?, ?> data) {
      return (CraftMenus.MenuTypeData<V, B>)data;
   }

   public record MenuTypeData<V extends InventoryView, B extends InventoryViewBuilder<V>>(Class<V> viewClass, Supplier<B> viewBuilder) {
   }
}
