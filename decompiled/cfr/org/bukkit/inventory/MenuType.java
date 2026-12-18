/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import io.papermc.paper.world.flag.FeatureDependant;
import net.kyori.adventure.text.Component;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.HumanEntity;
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
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;
import org.bukkit.inventory.view.builder.MerchantInventoryViewBuilder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.Experimental
public interface MenuType
extends Keyed,
FeatureDependant {
    public static final Typed<InventoryView, InventoryViewBuilder<InventoryView>> GENERIC_9X1 = (Typed)MenuType.get("generic_9x1");
    public static final Typed<InventoryView, InventoryViewBuilder<InventoryView>> GENERIC_9X2 = (Typed)MenuType.get("generic_9x2");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> GENERIC_9X3 = (Typed)MenuType.get("generic_9x3");
    public static final Typed<InventoryView, InventoryViewBuilder<InventoryView>> GENERIC_9X4 = (Typed)MenuType.get("generic_9x4");
    public static final Typed<InventoryView, InventoryViewBuilder<InventoryView>> GENERIC_9X5 = (Typed)MenuType.get("generic_9x5");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> GENERIC_9X6 = (Typed)MenuType.get("generic_9x6");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> GENERIC_3X3 = (Typed)MenuType.get("generic_3x3");
    public static final Typed<CrafterView, LocationInventoryViewBuilder<CrafterView>> CRAFTER_3X3 = (Typed)MenuType.get("crafter_3x3");
    public static final Typed<AnvilView, LocationInventoryViewBuilder<AnvilView>> ANVIL = (Typed)MenuType.get("anvil");
    public static final Typed<BeaconView, LocationInventoryViewBuilder<BeaconView>> BEACON = (Typed)MenuType.get("beacon");
    public static final Typed<FurnaceView, LocationInventoryViewBuilder<FurnaceView>> BLAST_FURNACE = (Typed)MenuType.get("blast_furnace");
    public static final Typed<BrewingStandView, LocationInventoryViewBuilder<BrewingStandView>> BREWING_STAND = (Typed)MenuType.get("brewing_stand");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> CRAFTING = (Typed)MenuType.get("crafting");
    public static final Typed<EnchantmentView, LocationInventoryViewBuilder<EnchantmentView>> ENCHANTMENT = (Typed)MenuType.get("enchantment");
    public static final Typed<FurnaceView, LocationInventoryViewBuilder<FurnaceView>> FURNACE = (Typed)MenuType.get("furnace");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> GRINDSTONE = (Typed)MenuType.get("grindstone");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> HOPPER = (Typed)MenuType.get("hopper");
    public static final Typed<LecternView, LocationInventoryViewBuilder<LecternView>> LECTERN = (Typed)MenuType.get("lectern");
    public static final Typed<LoomView, LocationInventoryViewBuilder<LoomView>> LOOM = (Typed)MenuType.get("loom");
    public static final Typed<MerchantView, MerchantInventoryViewBuilder<MerchantView>> MERCHANT = (Typed)MenuType.get("merchant");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> SHULKER_BOX = (Typed)MenuType.get("shulker_box");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> SMITHING = (Typed)MenuType.get("smithing");
    public static final Typed<FurnaceView, LocationInventoryViewBuilder<FurnaceView>> SMOKER = (Typed)MenuType.get("smoker");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> CARTOGRAPHY_TABLE = (Typed)MenuType.get("cartography_table");
    public static final Typed<StonecutterView, LocationInventoryViewBuilder<StonecutterView>> STONECUTTER = (Typed)MenuType.get("stonecutter");

    public InventoryView create(HumanEntity var1, @Nullable Component var2);

    public Typed<InventoryView, InventoryViewBuilder<InventoryView>> typed();

    public <V extends InventoryView, B extends InventoryViewBuilder<V>> Typed<V, B> typed(Class<V> var1) throws IllegalArgumentException;

    public Class<? extends InventoryView> getInventoryViewClass();

    private static <T extends MenuType> T get(String key) {
        return (T)Registry.MENU.getOrThrow(NamespacedKey.minecraft(key));
    }

    public static interface Typed<V extends InventoryView, B extends InventoryViewBuilder<V>>
    extends MenuType {
        default public V create(HumanEntity player) {
            return this.create(player, (Component)null);
        }

        @Deprecated(since="1.21")
        public V create(HumanEntity var1, @Nullable String var2);

        public V create(HumanEntity var1, @Nullable Component var2);

        public B builder();
    }
}

