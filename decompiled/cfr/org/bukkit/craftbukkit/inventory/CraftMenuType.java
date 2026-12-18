/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Suppliers;
import io.papermc.paper.registry.HolderableBase;
import io.papermc.paper.world.flag.PaperFeatureDependent;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.inventory.util.CraftMenus;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class CraftMenuType<V extends @NonNull InventoryView, B extends InventoryViewBuilder<V>>
extends HolderableBase<net.minecraft.world.inventory.MenuType<?>>
implements MenuType.Typed<V, B>,
PaperFeatureDependent<net.minecraft.world.inventory.MenuType<?>> {
    private final Supplier<CraftMenus.MenuTypeData<V, B>> typeData = Suppliers.memoize(() -> CraftMenus.getMenuTypeData(this));
    private static transient /* synthetic */ String PQslUCqTOo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftMenuType(Holder<net.minecraft.world.inventory.MenuType<?>> holder) {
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
        return (B)((InventoryViewBuilder)this.typeData.get().viewBuilder().get());
    }

    @Override
    public MenuType.Typed<InventoryView, InventoryViewBuilder<InventoryView>> typed() {
        return this.typed((Class)InventoryView.class);
    }

    public <NV extends InventoryView, NB extends InventoryViewBuilder<NV>> MenuType.Typed<NV, NB> typed(Class<NV> clazz) {
        if (clazz.isAssignableFrom(this.typeData.get().viewClass())) {
            return this;
        }
        throw new IllegalArgumentException("Cannot type InventoryView " + String.valueOf(this) + " to InventoryView type " + clazz.getSimpleName());
    }

    @Override
    public Class<? extends InventoryView> getInventoryViewClass() {
        return this.typeData.get().viewClass();
    }

    public static MenuType minecraftToBukkit(net.minecraft.world.inventory.MenuType<?> minecraft) {
        return (MenuType)CraftRegistry.minecraftToBukkit(minecraft, Registries.MENU);
    }

    public static MenuType minecraftHolderToBukkit(Holder<net.minecraft.world.inventory.MenuType<?>> minecraft) {
        return (MenuType)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.MENU);
    }
}

