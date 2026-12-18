// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.core.Registry;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureElement;

public class MenuType<T extends AbstractContainerMenu> implements FeatureElement
{
    public static final MenuType<ChestMenu> GENERIC_9x1;
    public static final MenuType<ChestMenu> GENERIC_9x2;
    public static final MenuType<ChestMenu> GENERIC_9x3;
    public static final MenuType<ChestMenu> GENERIC_9x4;
    public static final MenuType<ChestMenu> GENERIC_9x5;
    public static final MenuType<ChestMenu> GENERIC_9x6;
    public static final MenuType<DispenserMenu> GENERIC_3x3;
    public static final MenuType<CrafterMenu> CRAFTER_3x3;
    public static final MenuType<AnvilMenu> ANVIL;
    public static final MenuType<BeaconMenu> BEACON;
    public static final MenuType<BlastFurnaceMenu> BLAST_FURNACE;
    public static final MenuType<BrewingStandMenu> BREWING_STAND;
    public static final MenuType<CraftingMenu> CRAFTING;
    public static final MenuType<EnchantmentMenu> ENCHANTMENT;
    public static final MenuType<FurnaceMenu> FURNACE;
    public static final MenuType<GrindstoneMenu> GRINDSTONE;
    public static final MenuType<HopperMenu> HOPPER;
    public static final MenuType<LecternMenu> LECTERN;
    public static final MenuType<LoomMenu> LOOM;
    public static final MenuType<MerchantMenu> MERCHANT;
    public static final MenuType<ShulkerBoxMenu> SHULKER_BOX;
    public static final MenuType<SmithingMenu> SMITHING;
    public static final MenuType<SmokerMenu> SMOKER;
    public static final MenuType<CartographyTableMenu> CARTOGRAPHY_TABLE;
    public static final MenuType<StonecutterMenu> STONECUTTER;
    private final FeatureFlagSet requiredFeatures;
    private final MenuSupplier<T> constructor;
    
    private static <T extends AbstractContainerMenu> MenuType<T> register(final String key, final MenuSupplier<T> factory) {
        return Registry.register(BuiltInRegistries.MENU, key, new MenuType<T>(factory, FeatureFlags.VANILLA_SET));
    }
    
    private static <T extends AbstractContainerMenu> MenuType<T> register(final String key, final MenuSupplier<T> factory, final FeatureFlag... requiredFeatures) {
        return Registry.register(BuiltInRegistries.MENU, key, new MenuType<T>(factory, FeatureFlags.REGISTRY.subset(requiredFeatures)));
    }
    
    private MenuType(final MenuSupplier<T> constructor, final FeatureFlagSet requiredFeatures) {
        this.constructor = constructor;
        this.requiredFeatures = requiredFeatures;
    }
    
    public T create(final int containerId, final Inventory playerInventory) {
        return this.constructor.create(containerId, playerInventory);
    }
    
    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.requiredFeatures;
    }
    
    static {
        GENERIC_9x1 = register("generic_9x1", ChestMenu::oneRow);
        GENERIC_9x2 = register("generic_9x2", ChestMenu::twoRows);
        GENERIC_9x3 = register("generic_9x3", ChestMenu::threeRows);
        GENERIC_9x4 = register("generic_9x4", ChestMenu::fourRows);
        GENERIC_9x5 = register("generic_9x5", ChestMenu::fiveRows);
        GENERIC_9x6 = register("generic_9x6", ChestMenu::sixRows);
        GENERIC_3x3 = register("generic_3x3", DispenserMenu::new);
        CRAFTER_3x3 = register("crafter_3x3", CrafterMenu::new);
        ANVIL = register("anvil", AnvilMenu::new);
        BEACON = register("beacon", BeaconMenu::new);
        BLAST_FURNACE = register("blast_furnace", BlastFurnaceMenu::new);
        BREWING_STAND = register("brewing_stand", BrewingStandMenu::new);
        CRAFTING = register("crafting", CraftingMenu::new);
        ENCHANTMENT = register("enchantment", EnchantmentMenu::new);
        FURNACE = register("furnace", FurnaceMenu::new);
        GRINDSTONE = register("grindstone", GrindstoneMenu::new);
        HOPPER = register("hopper", HopperMenu::new);
        LECTERN = register("lectern", LecternMenu::new);
        LOOM = register("loom", LoomMenu::new);
        MERCHANT = register("merchant", MerchantMenu::new);
        SHULKER_BOX = register("shulker_box", ShulkerBoxMenu::new);
        SMITHING = register("smithing", SmithingMenu::new);
        SMOKER = register("smoker", SmokerMenu::new);
        CARTOGRAPHY_TABLE = register("cartography_table", CartographyTableMenu::new);
        STONECUTTER = register("stonecutter", StonecutterMenu::new);
    }
    
    interface MenuSupplier<T extends AbstractContainerMenu>
    {
        T create(final int p0, final Inventory p1);
    }
}
