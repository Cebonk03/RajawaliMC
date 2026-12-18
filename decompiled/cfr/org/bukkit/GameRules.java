/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import net.kyori.adventure.key.KeyPattern;
import org.bukkit.GameRule;
import org.bukkit.MinecraftExperimental;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class GameRules {
    public static final GameRule<Boolean> ADVANCE_TIME = GameRules.getRule("advance_time");
    public static final GameRule<Boolean> ADVANCE_WEATHER = GameRules.getRule("advance_weather");
    public static final GameRule<Boolean> ALLOW_ENTERING_NETHER_USING_PORTALS = GameRules.getRule("allow_entering_nether_using_portals");
    public static final GameRule<Boolean> BLOCK_DROPS = GameRules.getRule("block_drops");
    public static final GameRule<Boolean> BLOCK_EXPLOSION_DROP_DECAY = GameRules.getRule("block_explosion_drop_decay");
    public static final GameRule<Boolean> COMMAND_BLOCK_OUTPUT = GameRules.getRule("command_block_output");
    public static final GameRule<Boolean> COMMAND_BLOCKS_WORK = GameRules.getRule("command_blocks_work");
    public static final GameRule<Boolean> DROWNING_DAMAGE = GameRules.getRule("drowning_damage");
    public static final GameRule<Boolean> ELYTRA_MOVEMENT_CHECK = GameRules.getRule("elytra_movement_check");
    public static final GameRule<Boolean> ENDER_PEARLS_VANISH_ON_DEATH = GameRules.getRule("ender_pearls_vanish_on_death");
    public static final GameRule<Boolean> ENTITY_DROPS = GameRules.getRule("entity_drops");
    public static final GameRule<Boolean> FALL_DAMAGE = GameRules.getRule("fall_damage");
    public static final GameRule<Boolean> FIRE_DAMAGE = GameRules.getRule("fire_damage");
    public static final GameRule<Integer> FIRE_SPREAD_RADIUS_AROUND_PLAYER = GameRules.getRule("fire_spread_radius_around_player");
    public static final GameRule<Boolean> FORGIVE_DEAD_PLAYERS = GameRules.getRule("forgive_dead_players");
    public static final GameRule<Boolean> FREEZE_DAMAGE = GameRules.getRule("freeze_damage");
    public static final GameRule<Boolean> GLOBAL_SOUND_EVENTS = GameRules.getRule("global_sound_events");
    public static final GameRule<Boolean> IMMEDIATE_RESPAWN = GameRules.getRule("immediate_respawn");
    public static final GameRule<Boolean> KEEP_INVENTORY = GameRules.getRule("keep_inventory");
    public static final GameRule<Boolean> LAVA_SOURCE_CONVERSION = GameRules.getRule("lava_source_conversion");
    public static final GameRule<Boolean> LIMITED_CRAFTING = GameRules.getRule("limited_crafting");
    public static final GameRule<Boolean> LOCATOR_BAR = GameRules.getRule("locator_bar");
    public static final GameRule<Boolean> LOG_ADMIN_COMMANDS = GameRules.getRule("log_admin_commands");
    public static final GameRule<Integer> MAX_BLOCK_MODIFICATIONS = GameRules.getRule("max_block_modifications");
    public static final GameRule<Integer> MAX_COMMAND_FORKS = GameRules.getRule("max_command_forks");
    public static final GameRule<Integer> MAX_COMMAND_SEQUENCE_LENGTH = GameRules.getRule("max_command_sequence_length");
    public static final GameRule<Integer> MAX_ENTITY_CRAMMING = GameRules.getRule("max_entity_cramming");
    @MinecraftExperimental(value=MinecraftExperimental.Requires.MINECART_IMPROVEMENTS)
    @ApiStatus.Experimental
    public static final GameRule<Integer> MAX_MINECART_SPEED = GameRules.getRule("max_minecart_speed");
    public static final GameRule<Integer> MAX_SNOW_ACCUMULATION_HEIGHT = GameRules.getRule("max_snow_accumulation_height");
    public static final GameRule<Boolean> MOB_DROPS = GameRules.getRule("mob_drops");
    public static final GameRule<Boolean> MOB_EXPLOSION_DROP_DECAY = GameRules.getRule("mob_explosion_drop_decay");
    public static final GameRule<Boolean> MOB_GRIEFING = GameRules.getRule("mob_griefing");
    public static final GameRule<Boolean> NATURAL_HEALTH_REGENERATION = GameRules.getRule("natural_health_regeneration");
    public static final GameRule<Boolean> PLAYER_MOVEMENT_CHECK = GameRules.getRule("player_movement_check");
    public static final GameRule<Integer> PLAYERS_NETHER_PORTAL_CREATIVE_DELAY = GameRules.getRule("players_nether_portal_creative_delay");
    public static final GameRule<Integer> PLAYERS_NETHER_PORTAL_DEFAULT_DELAY = GameRules.getRule("players_nether_portal_default_delay");
    public static final GameRule<Integer> PLAYERS_SLEEPING_PERCENTAGE = GameRules.getRule("players_sleeping_percentage");
    public static final GameRule<Boolean> PROJECTILES_CAN_BREAK_BLOCKS = GameRules.getRule("projectiles_can_break_blocks");
    public static final GameRule<Boolean> PVP = GameRules.getRule("pvp");
    public static final GameRule<Boolean> RAIDS = GameRules.getRule("raids");
    public static final GameRule<Integer> RANDOM_TICK_SPEED = GameRules.getRule("random_tick_speed");
    public static final GameRule<Boolean> REDUCED_DEBUG_INFO = GameRules.getRule("reduced_debug_info");
    public static final GameRule<Integer> RESPAWN_RADIUS = GameRules.getRule("respawn_radius");
    public static final GameRule<Boolean> SEND_COMMAND_FEEDBACK = GameRules.getRule("send_command_feedback");
    public static final GameRule<Boolean> SHOW_ADVANCEMENT_MESSAGES = GameRules.getRule("show_advancement_messages");
    public static final GameRule<Boolean> SHOW_DEATH_MESSAGES = GameRules.getRule("show_death_messages");
    public static final GameRule<Boolean> SPAWN_MOBS = GameRules.getRule("spawn_mobs");
    public static final GameRule<Boolean> SPAWN_MONSTERS = GameRules.getRule("spawn_monsters");
    public static final GameRule<Boolean> SPAWN_PATROLS = GameRules.getRule("spawn_patrols");
    public static final GameRule<Boolean> SPAWN_PHANTOMS = GameRules.getRule("spawn_phantoms");
    public static final GameRule<Boolean> SPAWN_WANDERING_TRADERS = GameRules.getRule("spawn_wandering_traders");
    public static final GameRule<Boolean> SPAWN_WARDENS = GameRules.getRule("spawn_wardens");
    public static final GameRule<Boolean> SPAWNER_BLOCKS_WORK = GameRules.getRule("spawner_blocks_work");
    public static final GameRule<Boolean> SPECTATORS_GENERATE_CHUNKS = GameRules.getRule("spectators_generate_chunks");
    public static final GameRule<Boolean> SPREAD_VINES = GameRules.getRule("spread_vines");
    public static final GameRule<Boolean> TNT_EXPLODES = GameRules.getRule("tnt_explodes");
    public static final GameRule<Boolean> TNT_EXPLOSION_DROP_DECAY = GameRules.getRule("tnt_explosion_drop_decay");
    public static final GameRule<Boolean> UNIVERSAL_ANGER = GameRules.getRule("universal_anger");
    public static final GameRule<Boolean> WATER_SOURCE_CONVERSION = GameRules.getRule("water_source_conversion");
    private static transient /* synthetic */ String PBlCRHLEFO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static <T> GameRule<T> getRule(@KeyPattern.Value String key) {
        return Registry.GAME_RULE.getOrThrow(NamespacedKey.minecraft(key));
    }

    private GameRules() {
    }
}

