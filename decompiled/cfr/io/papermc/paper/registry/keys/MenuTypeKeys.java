/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.MenuType;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class MenuTypeKeys {
    public static final TypedKey<MenuType> ANVIL = MenuTypeKeys.create(Key.key("anvil"));
    public static final TypedKey<MenuType> BEACON = MenuTypeKeys.create(Key.key("beacon"));
    public static final TypedKey<MenuType> BLAST_FURNACE = MenuTypeKeys.create(Key.key("blast_furnace"));
    public static final TypedKey<MenuType> BREWING_STAND = MenuTypeKeys.create(Key.key("brewing_stand"));
    public static final TypedKey<MenuType> CARTOGRAPHY_TABLE = MenuTypeKeys.create(Key.key("cartography_table"));
    public static final TypedKey<MenuType> CRAFTER_3X3 = MenuTypeKeys.create(Key.key("crafter_3x3"));
    public static final TypedKey<MenuType> CRAFTING = MenuTypeKeys.create(Key.key("crafting"));
    public static final TypedKey<MenuType> ENCHANTMENT = MenuTypeKeys.create(Key.key("enchantment"));
    public static final TypedKey<MenuType> FURNACE = MenuTypeKeys.create(Key.key("furnace"));
    public static final TypedKey<MenuType> GENERIC_3X3 = MenuTypeKeys.create(Key.key("generic_3x3"));
    public static final TypedKey<MenuType> GENERIC_9X1 = MenuTypeKeys.create(Key.key("generic_9x1"));
    public static final TypedKey<MenuType> GENERIC_9X2 = MenuTypeKeys.create(Key.key("generic_9x2"));
    public static final TypedKey<MenuType> GENERIC_9X3 = MenuTypeKeys.create(Key.key("generic_9x3"));
    public static final TypedKey<MenuType> GENERIC_9X4 = MenuTypeKeys.create(Key.key("generic_9x4"));
    public static final TypedKey<MenuType> GENERIC_9X5 = MenuTypeKeys.create(Key.key("generic_9x5"));
    public static final TypedKey<MenuType> GENERIC_9X6 = MenuTypeKeys.create(Key.key("generic_9x6"));
    public static final TypedKey<MenuType> GRINDSTONE = MenuTypeKeys.create(Key.key("grindstone"));
    public static final TypedKey<MenuType> HOPPER = MenuTypeKeys.create(Key.key("hopper"));
    public static final TypedKey<MenuType> LECTERN = MenuTypeKeys.create(Key.key("lectern"));
    public static final TypedKey<MenuType> LOOM = MenuTypeKeys.create(Key.key("loom"));
    public static final TypedKey<MenuType> MERCHANT = MenuTypeKeys.create(Key.key("merchant"));
    public static final TypedKey<MenuType> SHULKER_BOX = MenuTypeKeys.create(Key.key("shulker_box"));
    public static final TypedKey<MenuType> SMITHING = MenuTypeKeys.create(Key.key("smithing"));
    public static final TypedKey<MenuType> SMOKER = MenuTypeKeys.create(Key.key("smoker"));
    public static final TypedKey<MenuType> STONECUTTER = MenuTypeKeys.create(Key.key("stonecutter"));
    private static transient /* synthetic */ String frxGxFJdDl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MenuTypeKeys() {
    }

    private static TypedKey<MenuType> create(Key key) {
        return TypedKey.create(RegistryKey.MENU, key);
    }
}

