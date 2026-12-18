// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.MinecraftExperimental;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.enchantments.Enchantment;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class EnchantmentTagKeys
{
    public static final TagKey<Enchantment> CURSE;
    public static final TagKey<Enchantment> DOUBLE_TRADE_PRICE;
    public static final TagKey<Enchantment> EXCLUSIVE_SET_ARMOR;
    public static final TagKey<Enchantment> EXCLUSIVE_SET_BOOTS;
    public static final TagKey<Enchantment> EXCLUSIVE_SET_BOW;
    public static final TagKey<Enchantment> EXCLUSIVE_SET_CROSSBOW;
    public static final TagKey<Enchantment> EXCLUSIVE_SET_DAMAGE;
    public static final TagKey<Enchantment> EXCLUSIVE_SET_MINING;
    public static final TagKey<Enchantment> EXCLUSIVE_SET_RIPTIDE;
    public static final TagKey<Enchantment> IN_ENCHANTING_TABLE;
    public static final TagKey<Enchantment> NON_TREASURE;
    public static final TagKey<Enchantment> ON_MOB_SPAWN_EQUIPMENT;
    public static final TagKey<Enchantment> ON_RANDOM_LOOT;
    public static final TagKey<Enchantment> ON_TRADED_EQUIPMENT;
    public static final TagKey<Enchantment> PREVENTS_BEE_SPAWNS_WHEN_MINING;
    public static final TagKey<Enchantment> PREVENTS_DECORATED_POT_SHATTERING;
    public static final TagKey<Enchantment> PREVENTS_ICE_MELTING;
    public static final TagKey<Enchantment> PREVENTS_INFESTED_SPAWNS;
    public static final TagKey<Enchantment> SMELTS_LOOT;
    public static final TagKey<Enchantment> TOOLTIP_ORDER;
    public static final TagKey<Enchantment> TRADEABLE;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_DESERT_COMMON;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_DESERT_SPECIAL;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_JUNGLE_COMMON;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_JUNGLE_SPECIAL;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_PLAINS_COMMON;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_PLAINS_SPECIAL;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SAVANNA_COMMON;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SAVANNA_SPECIAL;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SNOW_COMMON;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SNOW_SPECIAL;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SWAMP_COMMON;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_SWAMP_SPECIAL;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_TAIGA_COMMON;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.TRADE_REBALANCE)
    public static final TagKey<Enchantment> TRADES_TAIGA_SPECIAL;
    public static final TagKey<Enchantment> TREASURE;
    
    private EnchantmentTagKeys() {
    }
    
    public static TagKey<Enchantment> create(final Key key) {
        return TagKey.create(RegistryKey.ENCHANTMENT, key);
    }
    
    static {
        CURSE = create(Key.key("curse"));
        DOUBLE_TRADE_PRICE = create(Key.key("double_trade_price"));
        EXCLUSIVE_SET_ARMOR = create(Key.key("exclusive_set/armor"));
        EXCLUSIVE_SET_BOOTS = create(Key.key("exclusive_set/boots"));
        EXCLUSIVE_SET_BOW = create(Key.key("exclusive_set/bow"));
        EXCLUSIVE_SET_CROSSBOW = create(Key.key("exclusive_set/crossbow"));
        EXCLUSIVE_SET_DAMAGE = create(Key.key("exclusive_set/damage"));
        EXCLUSIVE_SET_MINING = create(Key.key("exclusive_set/mining"));
        EXCLUSIVE_SET_RIPTIDE = create(Key.key("exclusive_set/riptide"));
        IN_ENCHANTING_TABLE = create(Key.key("in_enchanting_table"));
        NON_TREASURE = create(Key.key("non_treasure"));
        ON_MOB_SPAWN_EQUIPMENT = create(Key.key("on_mob_spawn_equipment"));
        ON_RANDOM_LOOT = create(Key.key("on_random_loot"));
        ON_TRADED_EQUIPMENT = create(Key.key("on_traded_equipment"));
        PREVENTS_BEE_SPAWNS_WHEN_MINING = create(Key.key("prevents_bee_spawns_when_mining"));
        PREVENTS_DECORATED_POT_SHATTERING = create(Key.key("prevents_decorated_pot_shattering"));
        PREVENTS_ICE_MELTING = create(Key.key("prevents_ice_melting"));
        PREVENTS_INFESTED_SPAWNS = create(Key.key("prevents_infested_spawns"));
        SMELTS_LOOT = create(Key.key("smelts_loot"));
        TOOLTIP_ORDER = create(Key.key("tooltip_order"));
        TRADEABLE = create(Key.key("tradeable"));
        TRADES_DESERT_COMMON = create(Key.key("trades/desert_common"));
        TRADES_DESERT_SPECIAL = create(Key.key("trades/desert_special"));
        TRADES_JUNGLE_COMMON = create(Key.key("trades/jungle_common"));
        TRADES_JUNGLE_SPECIAL = create(Key.key("trades/jungle_special"));
        TRADES_PLAINS_COMMON = create(Key.key("trades/plains_common"));
        TRADES_PLAINS_SPECIAL = create(Key.key("trades/plains_special"));
        TRADES_SAVANNA_COMMON = create(Key.key("trades/savanna_common"));
        TRADES_SAVANNA_SPECIAL = create(Key.key("trades/savanna_special"));
        TRADES_SNOW_COMMON = create(Key.key("trades/snow_common"));
        TRADES_SNOW_SPECIAL = create(Key.key("trades/snow_special"));
        TRADES_SWAMP_COMMON = create(Key.key("trades/swamp_common"));
        TRADES_SWAMP_SPECIAL = create(Key.key("trades/swamp_special"));
        TRADES_TAIGA_COMMON = create(Key.key("trades/taiga_common"));
        TRADES_TAIGA_SPECIAL = create(Key.key("trades/taiga_special"));
        TREASURE = create(Key.key("treasure"));
    }
}
