// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.view.StonecutterView;
import org.bukkit.inventory.view.builder.MerchantInventoryViewBuilder;
import org.bukkit.inventory.view.MerchantView;
import org.bukkit.inventory.view.LoomView;
import org.bukkit.inventory.view.LecternView;
import org.bukkit.inventory.view.EnchantmentView;
import org.bukkit.inventory.view.BrewingStandView;
import org.bukkit.inventory.view.FurnaceView;
import org.bukkit.inventory.view.BeaconView;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.inventory.view.CrafterView;
import org.bukkit.inventory.view.builder.LocationInventoryViewBuilder;
import org.bukkit.inventory.view.builder.InventoryViewBuilder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.world.flag.FeatureDependant;
import org.bukkit.Keyed;

@NullMarked
@ApiStatus.Experimental
public interface MenuType extends Keyed, FeatureDependant
{
    public static final Typed<InventoryView, InventoryViewBuilder<InventoryView>> GENERIC_9X1 = get("generic_9x1");
    public static final Typed<InventoryView, InventoryViewBuilder<InventoryView>> GENERIC_9X2 = get("generic_9x2");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> GENERIC_9X3 = get("generic_9x3");
    public static final Typed<InventoryView, InventoryViewBuilder<InventoryView>> GENERIC_9X4 = get("generic_9x4");
    public static final Typed<InventoryView, InventoryViewBuilder<InventoryView>> GENERIC_9X5 = get("generic_9x5");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> GENERIC_9X6 = get("generic_9x6");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> GENERIC_3X3 = get("generic_3x3");
    public static final Typed<CrafterView, LocationInventoryViewBuilder<CrafterView>> CRAFTER_3X3 = get("crafter_3x3");
    public static final Typed<AnvilView, LocationInventoryViewBuilder<AnvilView>> ANVIL = get("anvil");
    public static final Typed<BeaconView, LocationInventoryViewBuilder<BeaconView>> BEACON = get("beacon");
    public static final Typed<FurnaceView, LocationInventoryViewBuilder<FurnaceView>> BLAST_FURNACE = get("blast_furnace");
    public static final Typed<BrewingStandView, LocationInventoryViewBuilder<BrewingStandView>> BREWING_STAND = get("brewing_stand");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> CRAFTING = get("crafting");
    public static final Typed<EnchantmentView, LocationInventoryViewBuilder<EnchantmentView>> ENCHANTMENT = get("enchantment");
    public static final Typed<FurnaceView, LocationInventoryViewBuilder<FurnaceView>> FURNACE = get("furnace");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> GRINDSTONE = get("grindstone");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> HOPPER = get("hopper");
    public static final Typed<LecternView, LocationInventoryViewBuilder<LecternView>> LECTERN = get("lectern");
    public static final Typed<LoomView, LocationInventoryViewBuilder<LoomView>> LOOM = get("loom");
    public static final Typed<MerchantView, MerchantInventoryViewBuilder<MerchantView>> MERCHANT = get("merchant");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> SHULKER_BOX = get("shulker_box");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> SMITHING = get("smithing");
    public static final Typed<FurnaceView, LocationInventoryViewBuilder<FurnaceView>> SMOKER = get("smoker");
    public static final Typed<InventoryView, LocationInventoryViewBuilder<InventoryView>> CARTOGRAPHY_TABLE = get("cartography_table");
    public static final Typed<StonecutterView, LocationInventoryViewBuilder<StonecutterView>> STONECUTTER = get("stonecutter");
    
    InventoryView create(final HumanEntity p0, final Component p1);
    
    Typed<InventoryView, InventoryViewBuilder<InventoryView>> typed();
    
     <V extends InventoryView, B extends InventoryViewBuilder<V>> Typed<V, B> typed(final Class<V> p0) throws IllegalArgumentException;
    
    Class<? extends InventoryView> getInventoryViewClass();
    
    default <T extends MenuType> T get(final String key) {
        return (T)Registry.MENU.getOrThrow(NamespacedKey.minecraft(key));
    }
    
    public interface Typed<V extends InventoryView, B extends InventoryViewBuilder<V>> extends MenuType
    {
        default V create(final HumanEntity player) {
            return this.create(player, (Component)null);
        }
        
        @Deprecated(since = "1.21")
        V create(final HumanEntity p0, final String p1);
        
        V create(final HumanEntity p0, final Component p1);
        
        B builder();
    }
}
