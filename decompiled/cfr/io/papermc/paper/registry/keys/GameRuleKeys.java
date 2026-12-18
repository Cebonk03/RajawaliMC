/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.GameRule;
import org.bukkit.MinecraftExperimental;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class GameRuleKeys {
    public static final TypedKey<GameRule<?>> ADVANCE_TIME = GameRuleKeys.create(Key.key("advance_time"));
    public static final TypedKey<GameRule<?>> ADVANCE_WEATHER = GameRuleKeys.create(Key.key("advance_weather"));
    public static final TypedKey<GameRule<?>> ALLOW_ENTERING_NETHER_USING_PORTALS = GameRuleKeys.create(Key.key("allow_entering_nether_using_portals"));
    public static final TypedKey<GameRule<?>> BLOCK_DROPS = GameRuleKeys.create(Key.key("block_drops"));
    public static final TypedKey<GameRule<?>> BLOCK_EXPLOSION_DROP_DECAY = GameRuleKeys.create(Key.key("block_explosion_drop_decay"));
    public static final TypedKey<GameRule<?>> COMMAND_BLOCK_OUTPUT = GameRuleKeys.create(Key.key("command_block_output"));
    public static final TypedKey<GameRule<?>> COMMAND_BLOCKS_WORK = GameRuleKeys.create(Key.key("command_blocks_work"));
    public static final TypedKey<GameRule<?>> DROWNING_DAMAGE = GameRuleKeys.create(Key.key("drowning_damage"));
    public static final TypedKey<GameRule<?>> ELYTRA_MOVEMENT_CHECK = GameRuleKeys.create(Key.key("elytra_movement_check"));
    public static final TypedKey<GameRule<?>> ENDER_PEARLS_VANISH_ON_DEATH = GameRuleKeys.create(Key.key("ender_pearls_vanish_on_death"));
    public static final TypedKey<GameRule<?>> ENTITY_DROPS = GameRuleKeys.create(Key.key("entity_drops"));
    public static final TypedKey<GameRule<?>> FALL_DAMAGE = GameRuleKeys.create(Key.key("fall_damage"));
    public static final TypedKey<GameRule<?>> FIRE_DAMAGE = GameRuleKeys.create(Key.key("fire_damage"));
    public static final TypedKey<GameRule<?>> FIRE_SPREAD_RADIUS_AROUND_PLAYER = GameRuleKeys.create(Key.key("fire_spread_radius_around_player"));
    public static final TypedKey<GameRule<?>> FORGIVE_DEAD_PLAYERS = GameRuleKeys.create(Key.key("forgive_dead_players"));
    public static final TypedKey<GameRule<?>> FREEZE_DAMAGE = GameRuleKeys.create(Key.key("freeze_damage"));
    public static final TypedKey<GameRule<?>> GLOBAL_SOUND_EVENTS = GameRuleKeys.create(Key.key("global_sound_events"));
    public static final TypedKey<GameRule<?>> IMMEDIATE_RESPAWN = GameRuleKeys.create(Key.key("immediate_respawn"));
    public static final TypedKey<GameRule<?>> KEEP_INVENTORY = GameRuleKeys.create(Key.key("keep_inventory"));
    public static final TypedKey<GameRule<?>> LAVA_SOURCE_CONVERSION = GameRuleKeys.create(Key.key("lava_source_conversion"));
    public static final TypedKey<GameRule<?>> LIMITED_CRAFTING = GameRuleKeys.create(Key.key("limited_crafting"));
    public static final TypedKey<GameRule<?>> LOCATOR_BAR = GameRuleKeys.create(Key.key("locator_bar"));
    public static final TypedKey<GameRule<?>> LOG_ADMIN_COMMANDS = GameRuleKeys.create(Key.key("log_admin_commands"));
    public static final TypedKey<GameRule<?>> MAX_BLOCK_MODIFICATIONS = GameRuleKeys.create(Key.key("max_block_modifications"));
    public static final TypedKey<GameRule<?>> MAX_COMMAND_FORKS = GameRuleKeys.create(Key.key("max_command_forks"));
    public static final TypedKey<GameRule<?>> MAX_COMMAND_SEQUENCE_LENGTH = GameRuleKeys.create(Key.key("max_command_sequence_length"));
    public static final TypedKey<GameRule<?>> MAX_ENTITY_CRAMMING = GameRuleKeys.create(Key.key("max_entity_cramming"));
    @ApiStatus.Experimental
    @MinecraftExperimental(value=MinecraftExperimental.Requires.MINECART_IMPROVEMENTS)
    public static final TypedKey<GameRule<?>> MAX_MINECART_SPEED = GameRuleKeys.create(Key.key("max_minecart_speed"));
    public static final TypedKey<GameRule<?>> MAX_SNOW_ACCUMULATION_HEIGHT = GameRuleKeys.create(Key.key("max_snow_accumulation_height"));
    public static final TypedKey<GameRule<?>> MOB_DROPS = GameRuleKeys.create(Key.key("mob_drops"));
    public static final TypedKey<GameRule<?>> MOB_EXPLOSION_DROP_DECAY = GameRuleKeys.create(Key.key("mob_explosion_drop_decay"));
    public static final TypedKey<GameRule<?>> MOB_GRIEFING = GameRuleKeys.create(Key.key("mob_griefing"));
    public static final TypedKey<GameRule<?>> NATURAL_HEALTH_REGENERATION = GameRuleKeys.create(Key.key("natural_health_regeneration"));
    public static final TypedKey<GameRule<?>> PLAYER_MOVEMENT_CHECK = GameRuleKeys.create(Key.key("player_movement_check"));
    public static final TypedKey<GameRule<?>> PLAYERS_NETHER_PORTAL_CREATIVE_DELAY = GameRuleKeys.create(Key.key("players_nether_portal_creative_delay"));
    public static final TypedKey<GameRule<?>> PLAYERS_NETHER_PORTAL_DEFAULT_DELAY = GameRuleKeys.create(Key.key("players_nether_portal_default_delay"));
    public static final TypedKey<GameRule<?>> PLAYERS_SLEEPING_PERCENTAGE = GameRuleKeys.create(Key.key("players_sleeping_percentage"));
    public static final TypedKey<GameRule<?>> PROJECTILES_CAN_BREAK_BLOCKS = GameRuleKeys.create(Key.key("projectiles_can_break_blocks"));
    public static final TypedKey<GameRule<?>> PVP = GameRuleKeys.create(Key.key("pvp"));
    public static final TypedKey<GameRule<?>> RAIDS = GameRuleKeys.create(Key.key("raids"));
    public static final TypedKey<GameRule<?>> RANDOM_TICK_SPEED = GameRuleKeys.create(Key.key("random_tick_speed"));
    public static final TypedKey<GameRule<?>> REDUCED_DEBUG_INFO = GameRuleKeys.create(Key.key("reduced_debug_info"));
    public static final TypedKey<GameRule<?>> RESPAWN_RADIUS = GameRuleKeys.create(Key.key("respawn_radius"));
    public static final TypedKey<GameRule<?>> SEND_COMMAND_FEEDBACK = GameRuleKeys.create(Key.key("send_command_feedback"));
    public static final TypedKey<GameRule<?>> SHOW_ADVANCEMENT_MESSAGES = GameRuleKeys.create(Key.key("show_advancement_messages"));
    public static final TypedKey<GameRule<?>> SHOW_DEATH_MESSAGES = GameRuleKeys.create(Key.key("show_death_messages"));
    public static final TypedKey<GameRule<?>> SPAWN_MOBS = GameRuleKeys.create(Key.key("spawn_mobs"));
    public static final TypedKey<GameRule<?>> SPAWN_MONSTERS = GameRuleKeys.create(Key.key("spawn_monsters"));
    public static final TypedKey<GameRule<?>> SPAWN_PATROLS = GameRuleKeys.create(Key.key("spawn_patrols"));
    public static final TypedKey<GameRule<?>> SPAWN_PHANTOMS = GameRuleKeys.create(Key.key("spawn_phantoms"));
    public static final TypedKey<GameRule<?>> SPAWN_WANDERING_TRADERS = GameRuleKeys.create(Key.key("spawn_wandering_traders"));
    public static final TypedKey<GameRule<?>> SPAWN_WARDENS = GameRuleKeys.create(Key.key("spawn_wardens"));
    public static final TypedKey<GameRule<?>> SPAWNER_BLOCKS_WORK = GameRuleKeys.create(Key.key("spawner_blocks_work"));
    public static final TypedKey<GameRule<?>> SPECTATORS_GENERATE_CHUNKS = GameRuleKeys.create(Key.key("spectators_generate_chunks"));
    public static final TypedKey<GameRule<?>> SPREAD_VINES = GameRuleKeys.create(Key.key("spread_vines"));
    public static final TypedKey<GameRule<?>> TNT_EXPLODES = GameRuleKeys.create(Key.key("tnt_explodes"));
    public static final TypedKey<GameRule<?>> TNT_EXPLOSION_DROP_DECAY = GameRuleKeys.create(Key.key("tnt_explosion_drop_decay"));
    public static final TypedKey<GameRule<?>> UNIVERSAL_ANGER = GameRuleKeys.create(Key.key("universal_anger"));
    public static final TypedKey<GameRule<?>> WATER_SOURCE_CONVERSION = GameRuleKeys.create(Key.key("water_source_conversion"));
    private static transient /* synthetic */ String oXmkeqVBqX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GameRuleKeys() {
    }

    private static TypedKey<GameRule<?>> create(Key key) {
        return TypedKey.create(RegistryKey.GAME_RULE, key);
    }
}

