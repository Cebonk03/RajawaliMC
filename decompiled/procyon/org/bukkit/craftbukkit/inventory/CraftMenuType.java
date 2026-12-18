// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.HumanEntity;
import com.google.common.base.Suppliers;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.inventory.util.CraftMenus;
import java.util.function.Supplier;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.world.flag.PaperFeatureDependent;
import net.minecraft.world.inventory.MenuType;
import io.papermc.paper.registry.HolderableBase;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.bukkit.inventory.InventoryView;

@NullMarked
public class CraftMenuType<V extends InventoryView, B extends InventoryViewBuilder<V>> extends HolderableBase<net.minecraft.world.inventory.MenuType<?>> implements MenuType.Typed<V, B>, PaperFeatureDependent<net.minecraft.world.inventory.MenuType<?>>
{
    private final Supplier<CraftMenus.MenuTypeData<V, B>> typeData;
    
    public CraftMenuType(final Holder<net.minecraft.world.inventory.MenuType<?>> holder) {
        super(holder);
        this.typeData = (Supplier<CraftMenus.MenuTypeData<V, B>>)Suppliers.memoize(() -> CraftMenus.getMenuTypeData(this));
    }
    
    @Override
    public V create(final HumanEntity player, final String title) {
        return this.builder().title((title != null) ? LegacyComponentSerializer.legacySection().deserialize(title) : null).build(player);
    }
    
    @Override
    public V create(final HumanEntity player, final Component title) {
        return this.builder().title(title).build(player);
    }
    
    @Override
    public B builder() {
        return (B)this.typeData.get().viewBuilder().get();
    }
    
    @Override
    public MenuType.Typed<InventoryView, InventoryViewBuilder<InventoryView>> typed() {
        return this.typed(InventoryView.class);
    }
    
    @Override
    public <NV extends InventoryView, NB extends InventoryViewBuilder<NV>> MenuType.Typed<NV, NB> typed(final Class<NV> clazz) {
        if (clazz.isAssignableFrom(this.typeData.get().viewClass())) {
            return (MenuType.Typed<NV, NB>)this;
        }
        throw new IllegalArgumentException("Cannot type InventoryView " + String.valueOf(this) + " to InventoryView type " + clazz.getSimpleName());
    }
    
    @Override
    public Class<? extends InventoryView> getInventoryViewClass() {
        return this.typeData.get().viewClass();
    }
    
    public static MenuType minecraftToBukkit(final net.minecraft.world.inventory.MenuType<?> minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, Registries.MENU);
    }
    
    public static MenuType minecraftHolderToBukkit(final Holder<net.minecraft.world.inventory.MenuType<?>> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.MENU);
    }
}
