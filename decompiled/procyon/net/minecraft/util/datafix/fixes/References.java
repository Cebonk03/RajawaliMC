// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;

public class References
{
    public static final DSL.TypeReference LEVEL;
    public static final DSL.TypeReference LIGHTWEIGHT_LEVEL;
    public static final DSL.TypeReference PLAYER;
    public static final DSL.TypeReference CHUNK;
    public static final DSL.TypeReference HOTBAR;
    public static final DSL.TypeReference OPTIONS;
    public static final DSL.TypeReference STRUCTURE;
    public static final DSL.TypeReference STATS;
    public static final DSL.TypeReference SAVED_DATA_COMMAND_STORAGE;
    public static final DSL.TypeReference SAVED_DATA_TICKETS;
    public static final DSL.TypeReference SAVED_DATA_MAP_DATA;
    public static final DSL.TypeReference SAVED_DATA_MAP_INDEX;
    public static final DSL.TypeReference SAVED_DATA_RAIDS;
    public static final DSL.TypeReference SAVED_DATA_RANDOM_SEQUENCES;
    public static final DSL.TypeReference SAVED_DATA_SCOREBOARD;
    public static final DSL.TypeReference SAVED_DATA_STOPWATCHES;
    public static final DSL.TypeReference SAVED_DATA_STRUCTURE_FEATURE_INDICES;
    public static final DSL.TypeReference SAVED_DATA_WORLD_BORDER;
    public static final DSL.TypeReference ADVANCEMENTS;
    public static final DSL.TypeReference POI_CHUNK;
    public static final DSL.TypeReference ENTITY_CHUNK;
    public static final DSL.TypeReference DEBUG_PROFILE;
    public static final DSL.TypeReference BLOCK_ENTITY;
    public static final DSL.TypeReference ITEM_STACK;
    public static final DSL.TypeReference BLOCK_STATE;
    public static final DSL.TypeReference FLAT_BLOCK_STATE;
    public static final DSL.TypeReference DATA_COMPONENTS;
    public static final DSL.TypeReference VILLAGER_TRADE;
    public static final DSL.TypeReference PARTICLE;
    public static final DSL.TypeReference TEXT_COMPONENT;
    public static final DSL.TypeReference ENTITY_EQUIPMENT;
    public static final DSL.TypeReference ENTITY_NAME;
    public static final DSL.TypeReference ENTITY_TREE;
    public static final DSL.TypeReference ENTITY;
    public static final DSL.TypeReference BLOCK_NAME;
    public static final DSL.TypeReference ITEM_NAME;
    public static final DSL.TypeReference GAME_EVENT_NAME;
    public static final DSL.TypeReference UNTAGGED_SPAWNER;
    public static final DSL.TypeReference STRUCTURE_FEATURE;
    public static final DSL.TypeReference OBJECTIVE;
    public static final DSL.TypeReference TEAM;
    public static final DSL.TypeReference RECIPE;
    public static final DSL.TypeReference BIOME;
    public static final DSL.TypeReference MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST;
    public static final DSL.TypeReference WORLD_GEN_SETTINGS;
    
    public static DSL.TypeReference reference(final String name) {
        return new DSL.TypeReference() {
            @Override
            public String typeName() {
                return name;
            }
            
            @Override
            public String toString() {
                return "@" + name;
            }
        };
    }
    
    static {
        LEVEL = reference("level");
        LIGHTWEIGHT_LEVEL = reference("lightweight_level");
        PLAYER = reference("player");
        CHUNK = reference("chunk");
        HOTBAR = reference("hotbar");
        OPTIONS = reference("options");
        STRUCTURE = reference("structure");
        STATS = reference("stats");
        SAVED_DATA_COMMAND_STORAGE = reference("saved_data/command_storage");
        SAVED_DATA_TICKETS = reference("saved_data/tickets");
        SAVED_DATA_MAP_DATA = reference("saved_data/map_data");
        SAVED_DATA_MAP_INDEX = reference("saved_data/idcounts");
        SAVED_DATA_RAIDS = reference("saved_data/raids");
        SAVED_DATA_RANDOM_SEQUENCES = reference("saved_data/random_sequences");
        SAVED_DATA_SCOREBOARD = reference("saved_data/scoreboard");
        SAVED_DATA_STOPWATCHES = reference("saved_data/stopwatches");
        SAVED_DATA_STRUCTURE_FEATURE_INDICES = reference("saved_data/structure_feature_indices");
        SAVED_DATA_WORLD_BORDER = reference("saved_data/world_border");
        ADVANCEMENTS = reference("advancements");
        POI_CHUNK = reference("poi_chunk");
        ENTITY_CHUNK = reference("entity_chunk");
        DEBUG_PROFILE = reference("debug_profile");
        BLOCK_ENTITY = reference("block_entity");
        ITEM_STACK = reference("item_stack");
        BLOCK_STATE = reference("block_state");
        FLAT_BLOCK_STATE = reference("flat_block_state");
        DATA_COMPONENTS = reference("data_components");
        VILLAGER_TRADE = reference("villager_trade");
        PARTICLE = reference("particle");
        TEXT_COMPONENT = reference("text_component");
        ENTITY_EQUIPMENT = reference("entity_equipment");
        ENTITY_NAME = reference("entity_name");
        ENTITY_TREE = reference("entity_tree");
        ENTITY = reference("entity");
        BLOCK_NAME = reference("block_name");
        ITEM_NAME = reference("item_name");
        GAME_EVENT_NAME = reference("game_event_name");
        UNTAGGED_SPAWNER = reference("untagged_spawner");
        STRUCTURE_FEATURE = reference("structure_feature");
        OBJECTIVE = reference("objective");
        TEAM = reference("team");
        RECIPE = reference("recipe");
        BIOME = reference("biome");
        MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST = reference("multi_noise_biome_source_parameter_list");
        WORLD_GEN_SETTINGS = reference("world_gen_settings");
    }
}
