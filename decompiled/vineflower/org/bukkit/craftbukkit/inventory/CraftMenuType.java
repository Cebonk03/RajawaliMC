package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Suppliers;
import io.papermc.paper.registry.HolderableBase;
import io.papermc.paper.world.flag.PaperFeatureDependent;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.inventory.util.CraftMenus;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class CraftMenuType<V extends InventoryView, B extends InventoryViewBuilder<V>>
   extends HolderableBase<MenuType<?>>
   implements org.bukkit.inventory.MenuType.Typed<V, B>,
   PaperFeatureDependent<MenuType<?>> {
   private final Supplier<CraftMenus.MenuTypeData<V, B>> typeData = Suppliers.memoize(() -> CraftMenus.getMenuTypeData(this));

   public CraftMenuType(Holder<MenuType<?>> holder) {
      super(holder);
   }

   @Override
   public V create(HumanEntity player, @Nullable String title) {
      return this.builder().title(title != null ? LegacyComponentSerializer.legacySection().deserialize(title) : null).build(player);
   }

   @Override
   public V create(HumanEntity player, @Nullable Component title) {
      return this.builder().title(title).build(player);
   }

   @Override
   public B builder() {
      return this.typeData.get().viewBuilder().get();
   }

   @Override
   public org.bukkit.inventory.MenuType.Typed<InventoryView, InventoryViewBuilder<InventoryView>> typed() {
      return this.typed(InventoryView.class);
   }

   @Override
   public <NV extends InventoryView, NB extends InventoryViewBuilder<NV>> org.bukkit.inventory.MenuType.Typed<NV, NB> typed(Class<NV> clazz) {
      if (clazz.isAssignableFrom(this.typeData.get().viewClass())) {
         return this;
      } else {
         throw new IllegalArgumentException("Cannot type InventoryView " + this + " to InventoryView type " + clazz.getSimpleName());
      }
   }

   @Override
   public Class<? extends InventoryView> getInventoryViewClass() {
      return this.typeData.get().viewClass();
   }

   public static org.bukkit.inventory.MenuType minecraftToBukkit(MenuType<?> minecraft) {
      return CraftRegistry.minecraftToBukkit(minecraft, Registries.MENU);
   }

   public static org.bukkit.inventory.MenuType minecraftHolderToBukkit(Holder<MenuType<?>> minecraft) {
      return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.MENU);
   }
}
