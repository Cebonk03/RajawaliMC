// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import net.kyori.adventure.key.KeyPattern;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class GameRules
{
    public static final GameRule<Boolean> ADVANCE_TIME;
    public static final GameRule<Boolean> ADVANCE_WEATHER;
    public static final GameRule<Boolean> ALLOW_ENTERING_NETHER_USING_PORTALS;
    public static final GameRule<Boolean> BLOCK_DROPS;
    public static final GameRule<Boolean> BLOCK_EXPLOSION_DROP_DECAY;
    public static final GameRule<Boolean> COMMAND_BLOCK_OUTPUT;
    public static final GameRule<Boolean> COMMAND_BLOCKS_WORK;
    public static final GameRule<Boolean> DROWNING_DAMAGE;
    public static final GameRule<Boolean> ELYTRA_MOVEMENT_CHECK;
    public static final GameRule<Boolean> ENDER_PEARLS_VANISH_ON_DEATH;
    public static final GameRule<Boolean> ENTITY_DROPS;
    public static final GameRule<Boolean> FALL_DAMAGE;
    public static final GameRule<Boolean> FIRE_DAMAGE;
    public static final GameRule<Integer> FIRE_SPREAD_RADIUS_AROUND_PLAYER;
    public static final GameRule<Boolean> FORGIVE_DEAD_PLAYERS;
    public static final GameRule<Boolean> FREEZE_DAMAGE;
    public static final GameRule<Boolean> GLOBAL_SOUND_EVENTS;
    public static final GameRule<Boolean> IMMEDIATE_RESPAWN;
    public static final GameRule<Boolean> KEEP_INVENTORY;
    public static final GameRule<Boolean> LAVA_SOURCE_CONVERSION;
    public static final GameRule<Boolean> LIMITED_CRAFTING;
    public static final GameRule<Boolean> LOCATOR_BAR;
    public static final GameRule<Boolean> LOG_ADMIN_COMMANDS;
    public static final GameRule<Integer> MAX_BLOCK_MODIFICATIONS;
    public static final GameRule<Integer> MAX_COMMAND_FORKS;
    public static final GameRule<Integer> MAX_COMMAND_SEQUENCE_LENGTH;
    public static final GameRule<Integer> MAX_ENTITY_CRAMMING;
    @MinecraftExperimental(MinecraftExperimental.Requires.MINECART_IMPROVEMENTS)
    @ApiStatus.Experimental
    public static final GameRule<Integer> MAX_MINECART_SPEED;
    public static final GameRule<Integer> MAX_SNOW_ACCUMULATION_HEIGHT;
    public static final GameRule<Boolean> MOB_DROPS;
    public static final GameRule<Boolean> MOB_EXPLOSION_DROP_DECAY;
    public static final GameRule<Boolean> MOB_GRIEFING;
    public static final GameRule<Boolean> NATURAL_HEALTH_REGENERATION;
    public static final GameRule<Boolean> PLAYER_MOVEMENT_CHECK;
    public static final GameRule<Integer> PLAYERS_NETHER_PORTAL_CREATIVE_DELAY;
    public static final GameRule<Integer> PLAYERS_NETHER_PORTAL_DEFAULT_DELAY;
    public static final GameRule<Integer> PLAYERS_SLEEPING_PERCENTAGE;
    public static final GameRule<Boolean> PROJECTILES_CAN_BREAK_BLOCKS;
    public static final GameRule<Boolean> PVP;
    public static final GameRule<Boolean> RAIDS;
    public static final GameRule<Integer> RANDOM_TICK_SPEED;
    public static final GameRule<Boolean> REDUCED_DEBUG_INFO;
    public static final GameRule<Integer> RESPAWN_RADIUS;
    public static final GameRule<Boolean> SEND_COMMAND_FEEDBACK;
    public static final GameRule<Boolean> SHOW_ADVANCEMENT_MESSAGES;
    public static final GameRule<Boolean> SHOW_DEATH_MESSAGES;
    public static final GameRule<Boolean> SPAWN_MOBS;
    public static final GameRule<Boolean> SPAWN_MONSTERS;
    public static final GameRule<Boolean> SPAWN_PATROLS;
    public static final GameRule<Boolean> SPAWN_PHANTOMS;
    public static final GameRule<Boolean> SPAWN_WANDERING_TRADERS;
    public static final GameRule<Boolean> SPAWN_WARDENS;
    public static final GameRule<Boolean> SPAWNER_BLOCKS_WORK;
    public static final GameRule<Boolean> SPECTATORS_GENERATE_CHUNKS;
    public static final GameRule<Boolean> SPREAD_VINES;
    public static final GameRule<Boolean> TNT_EXPLODES;
    public static final GameRule<Boolean> TNT_EXPLOSION_DROP_DECAY;
    public static final GameRule<Boolean> UNIVERSAL_ANGER;
    public static final GameRule<Boolean> WATER_SOURCE_CONVERSION;
    
    private static <T> GameRule<T> getRule(@KeyPattern.Value final String key) {
        return (GameRule)Registry.GAME_RULE.getOrThrow(NamespacedKey.minecraft(key));
    }
    
    private GameRules() {
    }
    
    static {
        ADVANCE_TIME = getRule("advance_time");
        ADVANCE_WEATHER = getRule("advance_weather");
        ALLOW_ENTERING_NETHER_USING_PORTALS = getRule("allow_entering_nether_using_portals");
        BLOCK_DROPS = getRule("block_drops");
        BLOCK_EXPLOSION_DROP_DECAY = getRule("block_explosion_drop_decay");
        COMMAND_BLOCK_OUTPUT = getRule("command_block_output");
        COMMAND_BLOCKS_WORK = getRule("command_blocks_work");
        DROWNING_DAMAGE = getRule("drowning_damage");
        ELYTRA_MOVEMENT_CHECK = getRule("elytra_movement_check");
        ENDER_PEARLS_VANISH_ON_DEATH = getRule("ender_pearls_vanish_on_death");
        ENTITY_DROPS = getRule("entity_drops");
        FALL_DAMAGE = getRule("fall_damage");
        FIRE_DAMAGE = getRule("fire_damage");
        FIRE_SPREAD_RADIUS_AROUND_PLAYER = getRule("fire_spread_radius_around_player");
        FORGIVE_DEAD_PLAYERS = getRule("forgive_dead_players");
        FREEZE_DAMAGE = getRule("freeze_damage");
        GLOBAL_SOUND_EVENTS = getRule("global_sound_events");
        IMMEDIATE_RESPAWN = getRule("immediate_respawn");
        KEEP_INVENTORY = getRule("keep_inventory");
        LAVA_SOURCE_CONVERSION = getRule("lava_source_conversion");
        LIMITED_CRAFTING = getRule("limited_crafting");
        LOCATOR_BAR = getRule("locator_bar");
        LOG_ADMIN_COMMANDS = getRule("log_admin_commands");
        MAX_BLOCK_MODIFICATIONS = getRule("max_block_modifications");
        MAX_COMMAND_FORKS = getRule("max_command_forks");
        MAX_COMMAND_SEQUENCE_LENGTH = getRule("max_command_sequence_length");
        MAX_ENTITY_CRAMMING = getRule("max_entity_cramming");
        MAX_MINECART_SPEED = getRule("max_minecart_speed");
        MAX_SNOW_ACCUMULATION_HEIGHT = getRule("max_snow_accumulation_height");
        MOB_DROPS = getRule("mob_drops");
        MOB_EXPLOSION_DROP_DECAY = getRule("mob_explosion_drop_decay");
        MOB_GRIEFING = getRule("mob_griefing");
        NATURAL_HEALTH_REGENERATION = getRule("natural_health_regeneration");
        PLAYER_MOVEMENT_CHECK = getRule("player_movement_check");
        PLAYERS_NETHER_PORTAL_CREATIVE_DELAY = getRule("players_nether_portal_creative_delay");
        PLAYERS_NETHER_PORTAL_DEFAULT_DELAY = getRule("players_nether_portal_default_delay");
        PLAYERS_SLEEPING_PERCENTAGE = getRule("players_sleeping_percentage");
        PROJECTILES_CAN_BREAK_BLOCKS = getRule("projectiles_can_break_blocks");
        PVP = getRule("pvp");
        RAIDS = getRule("raids");
        RANDOM_TICK_SPEED = getRule("random_tick_speed");
        REDUCED_DEBUG_INFO = getRule("reduced_debug_info");
        RESPAWN_RADIUS = getRule("respawn_radius");
        SEND_COMMAND_FEEDBACK = getRule("send_command_feedback");
        SHOW_ADVANCEMENT_MESSAGES = getRule("show_advancement_messages");
        SHOW_DEATH_MESSAGES = getRule("show_death_messages");
        SPAWN_MOBS = getRule("spawn_mobs");
        SPAWN_MONSTERS = getRule("spawn_monsters");
        SPAWN_PATROLS = getRule("spawn_patrols");
        SPAWN_PHANTOMS = getRule("spawn_phantoms");
        SPAWN_WANDERING_TRADERS = getRule("spawn_wandering_traders");
        SPAWN_WARDENS = getRule("spawn_wardens");
        SPAWNER_BLOCKS_WORK = getRule("spawner_blocks_work");
        SPECTATORS_GENERATE_CHUNKS = getRule("spectators_generate_chunks");
        SPREAD_VINES = getRule("spread_vines");
        TNT_EXPLODES = getRule("tnt_explodes");
        TNT_EXPLOSION_DROP_DECAY = getRule("tnt_explosion_drop_decay");
        UNIVERSAL_ANGER = getRule("universal_anger");
        WATER_SOURCE_CONVERSION = getRule("water_source_conversion");
    }
}
