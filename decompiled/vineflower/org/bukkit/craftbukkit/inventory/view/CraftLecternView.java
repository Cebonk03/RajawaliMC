package org.bukkit.craftbukkit.inventory.view;

import com.google.common.base.Preconditions;
import net.minecraft.world.inventory.LecternMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.LecternInventory;
import org.bukkit.inventory.view.LecternView;

public class CraftLecternView extends CraftInventoryView<LecternMenu, LecternInventory> implements LecternView {
   public CraftLecternView(HumanEntity player, LecternInventory viewing, LecternMenu container) {
      super(player, viewing, container);
   }

   @Override
   public int getPage() {
      return ((LecternMenu)super.container).getPage();
   }

   @Override
   public void setPage(int page) {
      Preconditions.checkArgument(page >= 0, "The minimum page is 0");
      ((LecternMenu)super.container).setData(0, page);
   }
}
