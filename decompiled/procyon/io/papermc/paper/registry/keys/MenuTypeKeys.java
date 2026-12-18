// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.MenuType;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class MenuTypeKeys
{
    public static final TypedKey<MenuType> ANVIL;
    public static final TypedKey<MenuType> BEACON;
    public static final TypedKey<MenuType> BLAST_FURNACE;
    public static final TypedKey<MenuType> BREWING_STAND;
    public static final TypedKey<MenuType> CARTOGRAPHY_TABLE;
    public static final TypedKey<MenuType> CRAFTER_3X3;
    public static final TypedKey<MenuType> CRAFTING;
    public static final TypedKey<MenuType> ENCHANTMENT;
    public static final TypedKey<MenuType> FURNACE;
    public static final TypedKey<MenuType> GENERIC_3X3;
    public static final TypedKey<MenuType> GENERIC_9X1;
    public static final TypedKey<MenuType> GENERIC_9X2;
    public static final TypedKey<MenuType> GENERIC_9X3;
    public static final TypedKey<MenuType> GENERIC_9X4;
    public static final TypedKey<MenuType> GENERIC_9X5;
    public static final TypedKey<MenuType> GENERIC_9X6;
    public static final TypedKey<MenuType> GRINDSTONE;
    public static final TypedKey<MenuType> HOPPER;
    public static final TypedKey<MenuType> LECTERN;
    public static final TypedKey<MenuType> LOOM;
    public static final TypedKey<MenuType> MERCHANT;
    public static final TypedKey<MenuType> SHULKER_BOX;
    public static final TypedKey<MenuType> SMITHING;
    public static final TypedKey<MenuType> SMOKER;
    public static final TypedKey<MenuType> STONECUTTER;
    
    private MenuTypeKeys() {
    }
    
    private static TypedKey<MenuType> create(final Key key) {
        return TypedKey.create(RegistryKey.MENU, key);
    }
    
    static {
        ANVIL = create(Key.key("anvil"));
        BEACON = create(Key.key("beacon"));
        BLAST_FURNACE = create(Key.key("blast_furnace"));
        BREWING_STAND = create(Key.key("brewing_stand"));
        CARTOGRAPHY_TABLE = create(Key.key("cartography_table"));
        CRAFTER_3X3 = create(Key.key("crafter_3x3"));
        CRAFTING = create(Key.key("crafting"));
        ENCHANTMENT = create(Key.key("enchantment"));
        FURNACE = create(Key.key("furnace"));
        GENERIC_3X3 = create(Key.key("generic_3x3"));
        GENERIC_9X1 = create(Key.key("generic_9x1"));
        GENERIC_9X2 = create(Key.key("generic_9x2"));
        GENERIC_9X3 = create(Key.key("generic_9x3"));
        GENERIC_9X4 = create(Key.key("generic_9x4"));
        GENERIC_9X5 = create(Key.key("generic_9x5"));
        GENERIC_9X6 = create(Key.key("generic_9x6"));
        GRINDSTONE = create(Key.key("grindstone"));
        HOPPER = create(Key.key("hopper"));
        LECTERN = create(Key.key("lectern"));
        LOOM = create(Key.key("loom"));
        MERCHANT = create(Key.key("merchant"));
        SHULKER_BOX = create(Key.key("shulker_box"));
        SMITHING = create(Key.key("smithing"));
        SMOKER = create(Key.key("smoker"));
        STONECUTTER = create(Key.key("stonecutter"));
    }
}
