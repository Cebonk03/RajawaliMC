/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.MinecraftExperimental;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class EnchantmentTagKeys {
    public static final TagKey<Enchantment> CURSE = EnchantmentTagKeys.create(Key.key("curse"));
    public static final TagKey<Enchantment> DOUBLE_TRADE_PRICE = EnchantmentTagKeys.create(Key.key("double_trade_price"));
    public static final TagKey<Enchantment> EXCLUSIVE_SET_ARMOR = EnchantmentTagKeys.create(Key.key("exclusive_set/armor"));
    public static final TagKey<Enchantment> EXCLUSIVE_SET_BOOTS = EnchantmentTagKeys.create(Key.key("exclusive_set/boots"));
    public static final TagKey<Enchantment> EXCLUSIVE_SET_BOW = EnchantmentTagKeys.create(Key.key("exclusive_set/bow"));
    public static final TagKey<Enchantment> EXCLUSIVE_SET_CROSSBOW = EnchantmentTagKeys.create(Key.key("exclusive_set/crossbow"));
    public static final TagKey<Enchantment> EXCLUSIVE_SET_DAMAGE = EnchantmentTagKeys.create(Key.key("exclusive_set/damage"));
    public static final TagKey<Enchantment> EXCLUSIVE_SET_MINING = EnchantmentTagKeys.create(Key.key("exclusive_set/mining"));
    public static final TagKey<Enchantment> EXCLUSIVE_SET_RIPTIDE = EnchantmentTagKeys.create(Key.key("exclusive_set/riptide"));
    public static final TagKey<Enchantment> IN_ENCHANTING_TABLE = EnchantmentTagKeys.create(Key.key("in_enchanting_table"));
    public static final TagKey<Enchantment> NON_TREASURE = EnchantmentTagKeys.create(Key.key("non_treasure"));
    public static final TagKey<Enchantment> ON_MOB_SPAWN_EQUIPMENT = EnchantmentTagKeys.create(Key.key("on_mob_spawn_equipment"));
    public static final TagKey<Enchantment> ON_RANDOM_LOOT = EnchantmentTagKeys.create(Key.key("on_random_loot"));
    public static final TagKey<Enchantment> ON_TRADED_EQUIPMENT = EnchantmentTagKeys.create(Key.key("on_traded_equipment"));
    public static final TagKey<Enchantment> PREVENTS_BEE_SPAWNS_WHEN_MINING = EnchantmentTagKeys.create(Key.key("prevents_bee_spawns_when_mining"));
    public static final TagKey<Enchantment> PREVENTS_DECORATED_POT_SHATTERING = EnchantmentTagKeys.create(Key.key("prevents_decorated_pot_shattering"));
    public static final TagKey<Enchantment> PREVENTS_ICE_MELTING = EnchantmentTagKeys.create(Key.key("prevents_ice_melting"));
    public static final TagKey<Enchantment> PREVENTS_INFESTED_SPAWNS = EnchantmentTagKeys.create(Key.key("prevents_infested_spawns"));
    public static final TagKey<Enchantment> SMELTS_LOOT = EnchantmentTagKeys.create(Key.key("smelts_loot"));
    public static final TagKey<Enchantment> TOOLTIP_ORDER = EnchantmentTagKeys.create(Key.key("tooltip_order"));
    public static final TagKey<Enchantment> TRADEABLE = EnchantmentTagKeys.create(Key.key("tradeable"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_DESERT_COMMON = EnchantmentTagKeys.create(Key.key("trades/desert_common"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_DESERT_SPECIAL = EnchantmentTagKeys.create(Key.key("trades/desert_special"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_JUNGLE_COMMON = EnchantmentTagKeys.create(Key.key("trades/jungle_common"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_JUNGLE_SPECIAL = EnchantmentTagKeys.create(Key.key("trades/jungle_special"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_PLAINS_COMMON = EnchantmentTagKeys.create(Key.key("trades/plains_common"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_PLAINS_SPECIAL = EnchantmentTagKeys.create(Key.key("trades/plains_special"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SAVANNA_COMMON = EnchantmentTagKeys.create(Key.key("trades/savanna_common"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SAVANNA_SPECIAL = EnchantmentTagKeys.create(Key.key("trades/savanna_special"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SNOW_COMMON = EnchantmentTagKeys.create(Key.key("trades/snow_common"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SNOW_SPECIAL = EnchantmentTagKeys.create(Key.key("trades/snow_special"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SWAMP_COMMON = EnchantmentTagKeys.create(Key.key("trades/swamp_common"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SWAMP_SPECIAL = EnchantmentTagKeys.create(Key.key("trades/swamp_special"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_TAIGA_COMMON = EnchantmentTagKeys.create(Key.key("trades/taiga_common"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_TAIGA_SPECIAL = EnchantmentTagKeys.create(Key.key("trades/taiga_special"));
    public static final TagKey<Enchantment> TREASURE = EnchantmentTagKeys.create(Key.key("treasure"));
    private static transient /* synthetic */ String xFNpyaZQED = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantmentTagKeys() {
    }

    public static TagKey<Enchantment> create(Key key) {
        return TagKey.create(RegistryKey.ENCHANTMENT, key);
    }
}

