// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.MinecraftExperimental;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.GameRule;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class GameRuleKeys
{
    public static final TypedKey<GameRule<?>> ADVANCE_TIME;
    public static final TypedKey<GameRule<?>> ADVANCE_WEATHER;
    public static final TypedKey<GameRule<?>> ALLOW_ENTERING_NETHER_USING_PORTALS;
    public static final TypedKey<GameRule<?>> BLOCK_DROPS;
    public static final TypedKey<GameRule<?>> BLOCK_EXPLOSION_DROP_DECAY;
    public static final TypedKey<GameRule<?>> COMMAND_BLOCK_OUTPUT;
    public static final TypedKey<GameRule<?>> COMMAND_BLOCKS_WORK;
    public static final TypedKey<GameRule<?>> DROWNING_DAMAGE;
    public static final TypedKey<GameRule<?>> ELYTRA_MOVEMENT_CHECK;
    public static final TypedKey<GameRule<?>> ENDER_PEARLS_VANISH_ON_DEATH;
    public static final TypedKey<GameRule<?>> ENTITY_DROPS;
    public static final TypedKey<GameRule<?>> FALL_DAMAGE;
    public static final TypedKey<GameRule<?>> FIRE_DAMAGE;
    public static final TypedKey<GameRule<?>> FIRE_SPREAD_RADIUS_AROUND_PLAYER;
    public static final TypedKey<GameRule<?>> FORGIVE_DEAD_PLAYERS;
    public static final TypedKey<GameRule<?>> FREEZE_DAMAGE;
    public static final TypedKey<GameRule<?>> GLOBAL_SOUND_EVENTS;
    public static final TypedKey<GameRule<?>> IMMEDIATE_RESPAWN;
    public static final TypedKey<GameRule<?>> KEEP_INVENTORY;
    public static final TypedKey<GameRule<?>> LAVA_SOURCE_CONVERSION;
    public static final TypedKey<GameRule<?>> LIMITED_CRAFTING;
    public static final TypedKey<GameRule<?>> LOCATOR_BAR;
    public static final TypedKey<GameRule<?>> LOG_ADMIN_COMMANDS;
    public static final TypedKey<GameRule<?>> MAX_BLOCK_MODIFICATIONS;
    public static final TypedKey<GameRule<?>> MAX_COMMAND_FORKS;
    public static final TypedKey<GameRule<?>> MAX_COMMAND_SEQUENCE_LENGTH;
    public static final TypedKey<GameRule<?>> MAX_ENTITY_CRAMMING;
    @ApiStatus.Experimental
    @MinecraftExperimental(MinecraftExperimental.Requires.MINECART_IMPROVEMENTS)
    public static final TypedKey<GameRule<?>> MAX_MINECART_SPEED;
    public static final TypedKey<GameRule<?>> MAX_SNOW_ACCUMULATION_HEIGHT;
    public static final TypedKey<GameRule<?>> MOB_DROPS;
    public static final TypedKey<GameRule<?>> MOB_EXPLOSION_DROP_DECAY;
    public static final TypedKey<GameRule<?>> MOB_GRIEFING;
    public static final TypedKey<GameRule<?>> NATURAL_HEALTH_REGENERATION;
    public static final TypedKey<GameRule<?>> PLAYER_MOVEMENT_CHECK;
    public static final TypedKey<GameRule<?>> PLAYERS_NETHER_PORTAL_CREATIVE_DELAY;
    public static final TypedKey<GameRule<?>> PLAYERS_NETHER_PORTAL_DEFAULT_DELAY;
    public static final TypedKey<GameRule<?>> PLAYERS_SLEEPING_PERCENTAGE;
    public static final TypedKey<GameRule<?>> PROJECTILES_CAN_BREAK_BLOCKS;
    public static final TypedKey<GameRule<?>> PVP;
    public static final TypedKey<GameRule<?>> RAIDS;
    public static final TypedKey<GameRule<?>> RANDOM_TICK_SPEED;
    public static final TypedKey<GameRule<?>> REDUCED_DEBUG_INFO;
    public static final TypedKey<GameRule<?>> RESPAWN_RADIUS;
    public static final TypedKey<GameRule<?>> SEND_COMMAND_FEEDBACK;
    public static final TypedKey<GameRule<?>> SHOW_ADVANCEMENT_MESSAGES;
    public static final TypedKey<GameRule<?>> SHOW_DEATH_MESSAGES;
    public static final TypedKey<GameRule<?>> SPAWN_MOBS;
    public static final TypedKey<GameRule<?>> SPAWN_MONSTERS;
    public static final TypedKey<GameRule<?>> SPAWN_PATROLS;
    public static final TypedKey<GameRule<?>> SPAWN_PHANTOMS;
    public static final TypedKey<GameRule<?>> SPAWN_WANDERING_TRADERS;
    public static final TypedKey<GameRule<?>> SPAWN_WARDENS;
    public static final TypedKey<GameRule<?>> SPAWNER_BLOCKS_WORK;
    public static final TypedKey<GameRule<?>> SPECTATORS_GENERATE_CHUNKS;
    public static final TypedKey<GameRule<?>> SPREAD_VINES;
    public static final TypedKey<GameRule<?>> TNT_EXPLODES;
    public static final TypedKey<GameRule<?>> TNT_EXPLOSION_DROP_DECAY;
    public static final TypedKey<GameRule<?>> UNIVERSAL_ANGER;
    public static final TypedKey<GameRule<?>> WATER_SOURCE_CONVERSION;
    
    private GameRuleKeys() {
    }
    
    private static TypedKey<GameRule<?>> create(final Key key) {
        return TypedKey.create(RegistryKey.GAME_RULE, key);
    }
    
    static {
        ADVANCE_TIME = create(Key.key("advance_time"));
        ADVANCE_WEATHER = create(Key.key("advance_weather"));
        ALLOW_ENTERING_NETHER_USING_PORTALS = create(Key.key("allow_entering_nether_using_portals"));
        BLOCK_DROPS = create(Key.key("block_drops"));
        BLOCK_EXPLOSION_DROP_DECAY = create(Key.key("block_explosion_drop_decay"));
        COMMAND_BLOCK_OUTPUT = create(Key.key("command_block_output"));
        COMMAND_BLOCKS_WORK = create(Key.key("command_blocks_work"));
        DROWNING_DAMAGE = create(Key.key("drowning_damage"));
        ELYTRA_MOVEMENT_CHECK = create(Key.key("elytra_movement_check"));
        ENDER_PEARLS_VANISH_ON_DEATH = create(Key.key("ender_pearls_vanish_on_death"));
        ENTITY_DROPS = create(Key.key("entity_drops"));
        FALL_DAMAGE = create(Key.key("fall_damage"));
        FIRE_DAMAGE = create(Key.key("fire_damage"));
        FIRE_SPREAD_RADIUS_AROUND_PLAYER = create(Key.key("fire_spread_radius_around_player"));
        FORGIVE_DEAD_PLAYERS = create(Key.key("forgive_dead_players"));
        FREEZE_DAMAGE = create(Key.key("freeze_damage"));
        GLOBAL_SOUND_EVENTS = create(Key.key("global_sound_events"));
        IMMEDIATE_RESPAWN = create(Key.key("immediate_respawn"));
        KEEP_INVENTORY = create(Key.key("keep_inventory"));
        LAVA_SOURCE_CONVERSION = create(Key.key("lava_source_conversion"));
        LIMITED_CRAFTING = create(Key.key("limited_crafting"));
        LOCATOR_BAR = create(Key.key("locator_bar"));
        LOG_ADMIN_COMMANDS = create(Key.key("log_admin_commands"));
        MAX_BLOCK_MODIFICATIONS = create(Key.key("max_block_modifications"));
        MAX_COMMAND_FORKS = create(Key.key("max_command_forks"));
        MAX_COMMAND_SEQUENCE_LENGTH = create(Key.key("max_command_sequence_length"));
        MAX_ENTITY_CRAMMING = create(Key.key("max_entity_cramming"));
        MAX_MINECART_SPEED = create(Key.key("max_minecart_speed"));
        MAX_SNOW_ACCUMULATION_HEIGHT = create(Key.key("max_snow_accumulation_height"));
        MOB_DROPS = create(Key.key("mob_drops"));
        MOB_EXPLOSION_DROP_DECAY = create(Key.key("mob_explosion_drop_decay"));
        MOB_GRIEFING = create(Key.key("mob_griefing"));
        NATURAL_HEALTH_REGENERATION = create(Key.key("natural_health_regeneration"));
        PLAYER_MOVEMENT_CHECK = create(Key.key("player_movement_check"));
        PLAYERS_NETHER_PORTAL_CREATIVE_DELAY = create(Key.key("players_nether_portal_creative_delay"));
        PLAYERS_NETHER_PORTAL_DEFAULT_DELAY = create(Key.key("players_nether_portal_default_delay"));
        PLAYERS_SLEEPING_PERCENTAGE = create(Key.key("players_sleeping_percentage"));
        PROJECTILES_CAN_BREAK_BLOCKS = create(Key.key("projectiles_can_break_blocks"));
        PVP = create(Key.key("pvp"));
        RAIDS = create(Key.key("raids"));
        RANDOM_TICK_SPEED = create(Key.key("random_tick_speed"));
        REDUCED_DEBUG_INFO = create(Key.key("reduced_debug_info"));
        RESPAWN_RADIUS = create(Key.key("respawn_radius"));
        SEND_COMMAND_FEEDBACK = create(Key.key("send_command_feedback"));
        SHOW_ADVANCEMENT_MESSAGES = create(Key.key("show_advancement_messages"));
        SHOW_DEATH_MESSAGES = create(Key.key("show_death_messages"));
        SPAWN_MOBS = create(Key.key("spawn_mobs"));
        SPAWN_MONSTERS = create(Key.key("spawn_monsters"));
        SPAWN_PATROLS = create(Key.key("spawn_patrols"));
        SPAWN_PHANTOMS = create(Key.key("spawn_phantoms"));
        SPAWN_WANDERING_TRADERS = create(Key.key("spawn_wandering_traders"));
        SPAWN_WARDENS = create(Key.key("spawn_wardens"));
        SPAWNER_BLOCKS_WORK = create(Key.key("spawner_blocks_work"));
        SPECTATORS_GENERATE_CHUNKS = create(Key.key("spectators_generate_chunks"));
        SPREAD_VINES = create(Key.key("spread_vines"));
        TNT_EXPLODES = create(Key.key("tnt_explodes"));
        TNT_EXPLOSION_DROP_DECAY = create(Key.key("tnt_explosion_drop_decay"));
        UNIVERSAL_ANGER = create(Key.key("universal_anger"));
        WATER_SOURCE_CONVERSION = create(Key.key("water_source_conversion"));
    }
}
