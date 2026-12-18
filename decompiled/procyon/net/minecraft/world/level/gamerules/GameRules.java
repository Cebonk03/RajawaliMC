// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gamerules;

import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.SharedConstants;
import net.minecraft.core.Registry;
import java.util.function.ToIntFunction;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.level.ServerLevel;
import java.util.stream.Stream;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Predicate;
import java.util.Objects;
import com.mojang.serialization.Codec;
import net.minecraft.world.flag.FeatureFlagSet;

public class GameRules
{
    private static final boolean DISABLE_LIMITS;
    public static final GameRule<Boolean> ADVANCE_TIME;
    public static final GameRule<Boolean> ADVANCE_WEATHER;
    public static final GameRule<Boolean> ALLOW_ENTERING_NETHER_USING_PORTALS;
    public static final GameRule<Boolean> BLOCK_DROPS;
    public static final GameRule<Boolean> BLOCK_EXPLOSION_DROP_DECAY;
    public static final GameRule<Boolean> COMMAND_BLOCKS_WORK;
    public static final GameRule<Boolean> COMMAND_BLOCK_OUTPUT;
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
    public static final GameRule<Boolean> SPAWNER_BLOCKS_WORK;
    public static final GameRule<Boolean> SPAWN_MOBS;
    public static final GameRule<Boolean> SPAWN_MONSTERS;
    public static final GameRule<Boolean> SPAWN_PATROLS;
    public static final GameRule<Boolean> SPAWN_PHANTOMS;
    public static final GameRule<Boolean> SPAWN_WANDERING_TRADERS;
    public static final GameRule<Boolean> SPAWN_WARDENS;
    public static final GameRule<Boolean> SPECTATORS_GENERATE_CHUNKS;
    public static final GameRule<Boolean> SPREAD_VINES;
    public static final GameRule<Boolean> TNT_EXPLODES;
    public static final GameRule<Boolean> TNT_EXPLOSION_DROP_DECAY;
    public static final GameRule<Boolean> UNIVERSAL_ANGER;
    public static final GameRule<Boolean> WATER_SOURCE_CONVERSION;
    public final GameRuleMap rules;
    public boolean dirty;
    
    private static int limit(final int limit, final int unlimited) {
        return GameRules.DISABLE_LIMITS ? unlimited : limit;
    }
    
    public static Codec<GameRules> codec(final FeatureFlagSet enabledFeatures) {
        return GameRuleMap.CODEC.xmap(rules -> new GameRules(enabledFeatures, rules), gameRules -> gameRules.rules);
    }
    
    public GameRules(final FeatureFlagSet enabledFeatures, final GameRuleMap rules) {
        this(enabledFeatures);
        final GameRuleMap rules2 = this.rules;
        final GameRuleMap rules3 = this.rules;
        Objects.requireNonNull(rules3);
        rules2.setFromIf(rules, (Predicate<GameRule<?>>)rules3::has);
    }
    
    public GameRules(final FeatureFlagSet enabledFeatures) {
        this.dirty = true;
        this.rules = GameRuleMap.of(BuiltInRegistries.GAME_RULE.filterFeatures(enabledFeatures).listElements().map((Function<? super Holder.Reference<Object>, ? extends GameRule<?>>)Holder::value));
    }
    
    public Stream<GameRule<?>> availableRules() {
        return this.rules.keySet().stream();
    }
    
    public void updateRules(final ServerLevel serverLevel) {
        if (this.dirty) {
            serverLevel.isLocatorBarEnabled = (!UniverseConfig.disableLocatorBar && this.get(GameRules.LOCATOR_BAR));
            this.dirty = false;
        }
    }
    
    public <T> T get(final GameRule<T> rule) {
        final T object = this.rules.get(rule);
        if (object == null) {
            throw new IllegalArgumentException("Tried to access invalid game rule");
        }
        return object;
    }
    
    public <T> void set(final GameRule<T> rule, final T value, final ServerLevel level) {
        if (!this.rules.has(rule)) {
            throw new IllegalArgumentException("Tried to set invalid game rule");
        }
        this.rules.set(rule, value);
        if (level != null) {
            level.getServer().onGameRuleChanged(level, rule, value);
        }
    }
    
    public GameRules copy(final FeatureFlagSet enabledFeatures) {
        return new GameRules(enabledFeatures, this.rules);
    }
    
    public void setAll(final GameRules gameRules, final ServerLevel level) {
        this.setAll(gameRules.rules, level);
    }
    
    public void setAll(final GameRuleMap rules, final ServerLevel level) {
        rules.keySet().forEach(rule -> this.setFromOther(rules, (GameRule<Object>)rule, level));
    }
    
    private <T> void setFromOther(final GameRuleMap rules, final GameRule<T> rule, final ServerLevel level) {
        this.set(rule, (T)Objects.requireNonNull((T)rules.get((GameRule<T>)rule)), level);
    }
    
    public void visitGameRuleTypes(final GameRuleTypeVisitor visitor) {
        this.rules.keySet().forEach(gameRule -> {
            visitor.visit((GameRule<Object>)gameRule);
            gameRule.callVisitor(visitor);
        });
    }
    
    private static GameRule<Boolean> registerBoolean(final String name, final GameRuleCategory category, final boolean defaultValue) {
        return register(name, category, GameRuleType.BOOL, BoolArgumentType.bool(), Codec.BOOL, defaultValue, FeatureFlagSet.of(), GameRuleTypeVisitor::visitBoolean, _boolean -> _boolean);
    }
    
    private static GameRule<Integer> registerInteger(final String name, final GameRuleCategory category, final int defaultValue, final int min) {
        return registerInteger(name, category, defaultValue, min, Integer.MAX_VALUE, FeatureFlagSet.of());
    }
    
    private static GameRule<Integer> registerInteger(final String name, final GameRuleCategory category, final int defaultValue, final int min, final int max) {
        return registerInteger(name, category, defaultValue, min, max, FeatureFlagSet.of());
    }
    
    private static GameRule<Integer> registerInteger(final String name, final GameRuleCategory category, final int defaultValue, final int min, final int max, final FeatureFlagSet requiredFeatures) {
        return register(name, category, GameRuleType.INT, IntegerArgumentType.integer(min, max), Codec.intRange(min, max), defaultValue, requiredFeatures, GameRuleTypeVisitor::visitInteger, integer -> integer);
    }
    
    private static <T> GameRule<T> register(final String name, final GameRuleCategory category, final GameRuleType type, final ArgumentType<T> argument, final Codec<T> valueCodec, final T defaultValue, final FeatureFlagSet requiredFeatures, final VisitorCaller<T> visitorCaller, final ToIntFunction<T> commandResultFunction) {
        return Registry.register(BuiltInRegistries.GAME_RULE, name, new GameRule<T>(category, type, argument, visitorCaller, valueCodec, commandResultFunction, defaultValue, requiredFeatures));
    }
    
    public static GameRule<?> bootstrap(final Registry<GameRule<?>> registry) {
        return GameRules.ADVANCE_TIME;
    }
    
    public <T> String getAsString(final GameRule<T> rule) {
        return rule.serialize(this.get(rule));
    }
    
    static {
        DISABLE_LIMITS = Boolean.getBoolean("paper.disableGameRuleLimits");
        ADVANCE_TIME = registerBoolean("advance_time", GameRuleCategory.UPDATES, !SharedConstants.DEBUG_WORLD_RECREATE);
        ADVANCE_WEATHER = registerBoolean("advance_weather", GameRuleCategory.UPDATES, !SharedConstants.DEBUG_WORLD_RECREATE);
        ALLOW_ENTERING_NETHER_USING_PORTALS = registerBoolean("allow_entering_nether_using_portals", GameRuleCategory.MISC, true);
        BLOCK_DROPS = registerBoolean("block_drops", GameRuleCategory.DROPS, true);
        BLOCK_EXPLOSION_DROP_DECAY = registerBoolean("block_explosion_drop_decay", GameRuleCategory.DROPS, true);
        COMMAND_BLOCKS_WORK = registerBoolean("command_blocks_work", GameRuleCategory.MISC, true);
        COMMAND_BLOCK_OUTPUT = registerBoolean("command_block_output", GameRuleCategory.CHAT, true);
        DROWNING_DAMAGE = registerBoolean("drowning_damage", GameRuleCategory.PLAYER, true);
        ELYTRA_MOVEMENT_CHECK = registerBoolean("elytra_movement_check", GameRuleCategory.PLAYER, true);
        ENDER_PEARLS_VANISH_ON_DEATH = registerBoolean("ender_pearls_vanish_on_death", GameRuleCategory.PLAYER, true);
        ENTITY_DROPS = registerBoolean("entity_drops", GameRuleCategory.DROPS, true);
        FALL_DAMAGE = registerBoolean("fall_damage", GameRuleCategory.PLAYER, true);
        FIRE_DAMAGE = registerBoolean("fire_damage", GameRuleCategory.PLAYER, true);
        FIRE_SPREAD_RADIUS_AROUND_PLAYER = registerInteger("fire_spread_radius_around_player", GameRuleCategory.UPDATES, 128, -1);
        FORGIVE_DEAD_PLAYERS = registerBoolean("forgive_dead_players", GameRuleCategory.MOBS, true);
        FREEZE_DAMAGE = registerBoolean("freeze_damage", GameRuleCategory.PLAYER, true);
        GLOBAL_SOUND_EVENTS = registerBoolean("global_sound_events", GameRuleCategory.MISC, true);
        IMMEDIATE_RESPAWN = registerBoolean("immediate_respawn", GameRuleCategory.PLAYER, false);
        KEEP_INVENTORY = registerBoolean("keep_inventory", GameRuleCategory.PLAYER, false);
        LAVA_SOURCE_CONVERSION = registerBoolean("lava_source_conversion", GameRuleCategory.UPDATES, false);
        LIMITED_CRAFTING = registerBoolean("limited_crafting", GameRuleCategory.PLAYER, false);
        LOCATOR_BAR = registerBoolean("locator_bar", GameRuleCategory.PLAYER, true);
        LOG_ADMIN_COMMANDS = registerBoolean("log_admin_commands", GameRuleCategory.CHAT, true);
        MAX_BLOCK_MODIFICATIONS = registerInteger("max_block_modifications", GameRuleCategory.MISC, 32768, 1);
        MAX_COMMAND_FORKS = registerInteger("max_command_forks", GameRuleCategory.MISC, 65536, 0);
        MAX_COMMAND_SEQUENCE_LENGTH = registerInteger("max_command_sequence_length", GameRuleCategory.MISC, 65536, 0);
        MAX_ENTITY_CRAMMING = registerInteger("max_entity_cramming", GameRuleCategory.MOBS, 24, 0);
        MAX_MINECART_SPEED = registerInteger("max_minecart_speed", GameRuleCategory.MISC, 8, 1, 1000, FeatureFlagSet.of(FeatureFlags.MINECART_IMPROVEMENTS));
        MAX_SNOW_ACCUMULATION_HEIGHT = registerInteger("max_snow_accumulation_height", GameRuleCategory.UPDATES, 1, 0, 8);
        MOB_DROPS = registerBoolean("mob_drops", GameRuleCategory.DROPS, true);
        MOB_EXPLOSION_DROP_DECAY = registerBoolean("mob_explosion_drop_decay", GameRuleCategory.DROPS, true);
        MOB_GRIEFING = registerBoolean("mob_griefing", GameRuleCategory.MOBS, true);
        NATURAL_HEALTH_REGENERATION = registerBoolean("natural_health_regeneration", GameRuleCategory.PLAYER, true);
        PLAYER_MOVEMENT_CHECK = registerBoolean("player_movement_check", GameRuleCategory.PLAYER, true);
        PLAYERS_NETHER_PORTAL_CREATIVE_DELAY = registerInteger("players_nether_portal_creative_delay", GameRuleCategory.PLAYER, 0, 0);
        PLAYERS_NETHER_PORTAL_DEFAULT_DELAY = registerInteger("players_nether_portal_default_delay", GameRuleCategory.PLAYER, 80, 0);
        PLAYERS_SLEEPING_PERCENTAGE = registerInteger("players_sleeping_percentage", GameRuleCategory.PLAYER, 100, 0);
        PROJECTILES_CAN_BREAK_BLOCKS = registerBoolean("projectiles_can_break_blocks", GameRuleCategory.DROPS, true);
        PVP = registerBoolean("pvp", GameRuleCategory.PLAYER, true);
        RAIDS = registerBoolean("raids", GameRuleCategory.MOBS, true);
        RANDOM_TICK_SPEED = registerInteger("random_tick_speed", GameRuleCategory.UPDATES, 3, 0);
        REDUCED_DEBUG_INFO = registerBoolean("reduced_debug_info", GameRuleCategory.MISC, false);
        RESPAWN_RADIUS = registerInteger("respawn_radius", GameRuleCategory.PLAYER, 10, 0);
        SEND_COMMAND_FEEDBACK = registerBoolean("send_command_feedback", GameRuleCategory.CHAT, true);
        SHOW_ADVANCEMENT_MESSAGES = registerBoolean("show_advancement_messages", GameRuleCategory.CHAT, true);
        SHOW_DEATH_MESSAGES = registerBoolean("show_death_messages", GameRuleCategory.CHAT, true);
        SPAWNER_BLOCKS_WORK = registerBoolean("spawner_blocks_work", GameRuleCategory.MISC, true);
        SPAWN_MOBS = registerBoolean("spawn_mobs", GameRuleCategory.SPAWNING, true);
        SPAWN_MONSTERS = registerBoolean("spawn_monsters", GameRuleCategory.SPAWNING, true);
        SPAWN_PATROLS = registerBoolean("spawn_patrols", GameRuleCategory.SPAWNING, true);
        SPAWN_PHANTOMS = registerBoolean("spawn_phantoms", GameRuleCategory.SPAWNING, true);
        SPAWN_WANDERING_TRADERS = registerBoolean("spawn_wandering_traders", GameRuleCategory.SPAWNING, true);
        SPAWN_WARDENS = registerBoolean("spawn_wardens", GameRuleCategory.SPAWNING, true);
        SPECTATORS_GENERATE_CHUNKS = registerBoolean("spectators_generate_chunks", GameRuleCategory.PLAYER, true);
        SPREAD_VINES = registerBoolean("spread_vines", GameRuleCategory.UPDATES, true);
        TNT_EXPLODES = registerBoolean("tnt_explodes", GameRuleCategory.MISC, true);
        TNT_EXPLOSION_DROP_DECAY = registerBoolean("tnt_explosion_drop_decay", GameRuleCategory.DROPS, false);
        UNIVERSAL_ANGER = registerBoolean("universal_anger", GameRuleCategory.MOBS, false);
        WATER_SOURCE_CONVERSION = registerBoolean("water_source_conversion", GameRuleCategory.UPDATES, true);
    }
    
    public interface VisitorCaller<T>
    {
        void call(final GameRuleTypeVisitor p0, final GameRule<T> p1);
    }
}
