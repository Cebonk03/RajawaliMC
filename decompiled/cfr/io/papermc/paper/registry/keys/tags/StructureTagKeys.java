/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.generator.structure.Structure;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class StructureTagKeys {
    public static final TagKey<Structure> CATS_SPAWN_AS_BLACK = StructureTagKeys.create(Key.key("cats_spawn_as_black"));
    public static final TagKey<Structure> CATS_SPAWN_IN = StructureTagKeys.create(Key.key("cats_spawn_in"));
    public static final TagKey<Structure> DOLPHIN_LOCATED = StructureTagKeys.create(Key.key("dolphin_located"));
    public static final TagKey<Structure> EYE_OF_ENDER_LOCATED = StructureTagKeys.create(Key.key("eye_of_ender_located"));
    public static final TagKey<Structure> MINESHAFT = StructureTagKeys.create(Key.key("mineshaft"));
    public static final TagKey<Structure> OCEAN_RUIN = StructureTagKeys.create(Key.key("ocean_ruin"));
    public static final TagKey<Structure> ON_DESERT_VILLAGE_MAPS = StructureTagKeys.create(Key.key("on_desert_village_maps"));
    public static final TagKey<Structure> ON_JUNGLE_EXPLORER_MAPS = StructureTagKeys.create(Key.key("on_jungle_explorer_maps"));
    public static final TagKey<Structure> ON_OCEAN_EXPLORER_MAPS = StructureTagKeys.create(Key.key("on_ocean_explorer_maps"));
    public static final TagKey<Structure> ON_PLAINS_VILLAGE_MAPS = StructureTagKeys.create(Key.key("on_plains_village_maps"));
    public static final TagKey<Structure> ON_SAVANNA_VILLAGE_MAPS = StructureTagKeys.create(Key.key("on_savanna_village_maps"));
    public static final TagKey<Structure> ON_SNOWY_VILLAGE_MAPS = StructureTagKeys.create(Key.key("on_snowy_village_maps"));
    public static final TagKey<Structure> ON_SWAMP_EXPLORER_MAPS = StructureTagKeys.create(Key.key("on_swamp_explorer_maps"));
    public static final TagKey<Structure> ON_TAIGA_VILLAGE_MAPS = StructureTagKeys.create(Key.key("on_taiga_village_maps"));
    public static final TagKey<Structure> ON_TREASURE_MAPS = StructureTagKeys.create(Key.key("on_treasure_maps"));
    public static final TagKey<Structure> ON_TRIAL_CHAMBERS_MAPS = StructureTagKeys.create(Key.key("on_trial_chambers_maps"));
    public static final TagKey<Structure> ON_WOODLAND_EXPLORER_MAPS = StructureTagKeys.create(Key.key("on_woodland_explorer_maps"));
    public static final TagKey<Structure> RUINED_PORTAL = StructureTagKeys.create(Key.key("ruined_portal"));
    public static final TagKey<Structure> SHIPWRECK = StructureTagKeys.create(Key.key("shipwreck"));
    public static final TagKey<Structure> VILLAGE = StructureTagKeys.create(Key.key("village"));
    private static transient /* synthetic */ String UgYuLJacFW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructureTagKeys() {
    }

    public static TagKey<Structure> create(Key key) {
        return TagKey.create(RegistryKey.STRUCTURE, key);
    }
}

