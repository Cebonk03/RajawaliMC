package org.bukkit.craftbukkit.block;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.EnchantingTable;
import org.bukkit.craftbukkit.util.CraftChatMessage;

public class CraftEnchantingTable extends CraftBlockEntityState<EnchantingTableBlockEntity> implements EnchantingTable {
   public CraftEnchantingTable(World world, EnchantingTableBlockEntity blockEntity) {
      super(world, blockEntity);
   }

   protected CraftEnchantingTable(CraftEnchantingTable state, Location location) {
      super(state, location);
   }

   @Override
   public Component customName() {
      EnchantingTableBlockEntity enchantingTable = this.getSnapshot();
      return enchantingTable.hasCustomName() ? PaperAdventure.asAdventure(enchantingTable.getCustomName()) : null;
   }

   @Override
   public void customName(Component customName) {
      this.getSnapshot().setCustomName(customName != null ? PaperAdventure.asVanilla(customName) : null);
   }

   @Override
   public String getCustomName() {
      EnchantingTableBlockEntity enchant = this.getSnapshot();
      return enchant.hasCustomName() ? CraftChatMessage.fromComponent(enchant.getCustomName()) : null;
   }

   @Override
   public void setCustomName(String name) {
      this.getSnapshot().setCustomName(CraftChatMessage.fromStringOrNull(name));
   }

   public void applyTo(EnchantingTableBlockEntity blockEntity) {
      super.applyTo(blockEntity);
      if (!this.getSnapshot().hasCustomName()) {
         blockEntity.setCustomName(null);
      }
   }

   public CraftEnchantingTable copy() {
      return new CraftEnchantingTable(this, null);
   }

   public CraftEnchantingTable copy(Location location) {
      return new CraftEnchantingTable(this, location);
   }
}
