/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.generator.structure.Structure;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class StructureKeys {
    public static final TypedKey<Structure> ANCIENT_CITY = StructureKeys.create(Key.key("ancient_city"));
    public static final TypedKey<Structure> BASTION_REMNANT = StructureKeys.create(Key.key("bastion_remnant"));
    public static final TypedKey<Structure> BURIED_TREASURE = StructureKeys.create(Key.key("buried_treasure"));
    public static final TypedKey<Structure> DESERT_PYRAMID = StructureKeys.create(Key.key("desert_pyramid"));
    public static final TypedKey<Structure> END_CITY = StructureKeys.create(Key.key("end_city"));
    public static final TypedKey<Structure> FORTRESS = StructureKeys.create(Key.key("fortress"));
    public static final TypedKey<Structure> IGLOO = StructureKeys.create(Key.key("igloo"));
    public static final TypedKey<Structure> JUNGLE_PYRAMID = StructureKeys.create(Key.key("jungle_pyramid"));
    public static final TypedKey<Structure> MANSION = StructureKeys.create(Key.key("mansion"));
    public static final TypedKey<Structure> MINESHAFT = StructureKeys.create(Key.key("mineshaft"));
    public static final TypedKey<Structure> MINESHAFT_MESA = StructureKeys.create(Key.key("mineshaft_mesa"));
    public static final TypedKey<Structure> MONUMENT = StructureKeys.create(Key.key("monument"));
    public static final TypedKey<Structure> NETHER_FOSSIL = StructureKeys.create(Key.key("nether_fossil"));
    public static final TypedKey<Structure> OCEAN_RUIN_COLD = StructureKeys.create(Key.key("ocean_ruin_cold"));
    public static final TypedKey<Structure> OCEAN_RUIN_WARM = StructureKeys.create(Key.key("ocean_ruin_warm"));
    public static final TypedKey<Structure> PILLAGER_OUTPOST = StructureKeys.create(Key.key("pillager_outpost"));
    public static final TypedKey<Structure> RUINED_PORTAL = StructureKeys.create(Key.key("ruined_portal"));
    public static final TypedKey<Structure> RUINED_PORTAL_DESERT = StructureKeys.create(Key.key("ruined_portal_desert"));
    public static final TypedKey<Structure> RUINED_PORTAL_JUNGLE = StructureKeys.create(Key.key("ruined_portal_jungle"));
    public static final TypedKey<Structure> RUINED_PORTAL_MOUNTAIN = StructureKeys.create(Key.key("ruined_portal_mountain"));
    public static final TypedKey<Structure> RUINED_PORTAL_NETHER = StructureKeys.create(Key.key("ruined_portal_nether"));
    public static final TypedKey<Structure> RUINED_PORTAL_OCEAN = StructureKeys.create(Key.key("ruined_portal_ocean"));
    public static final TypedKey<Structure> RUINED_PORTAL_SWAMP = StructureKeys.create(Key.key("ruined_portal_swamp"));
    public static final TypedKey<Structure> SHIPWRECK = StructureKeys.create(Key.key("shipwreck"));
    public static final TypedKey<Structure> SHIPWRECK_BEACHED = StructureKeys.create(Key.key("shipwreck_beached"));
    public static final TypedKey<Structure> STRONGHOLD = StructureKeys.create(Key.key("stronghold"));
    public static final TypedKey<Structure> SWAMP_HUT = StructureKeys.create(Key.key("swamp_hut"));
    public static final TypedKey<Structure> TRAIL_RUINS = StructureKeys.create(Key.key("trail_ruins"));
    public static final TypedKey<Structure> TRIAL_CHAMBERS = StructureKeys.create(Key.key("trial_chambers"));
    public static final TypedKey<Structure> VILLAGE_DESERT = StructureKeys.create(Key.key("village_desert"));
    public static final TypedKey<Structure> VILLAGE_PLAINS = StructureKeys.create(Key.key("village_plains"));
    public static final TypedKey<Structure> VILLAGE_SAVANNA = StructureKeys.create(Key.key("village_savanna"));
    public static final TypedKey<Structure> VILLAGE_SNOWY = StructureKeys.create(Key.key("village_snowy"));
    public static final TypedKey<Structure> VILLAGE_TAIGA = StructureKeys.create(Key.key("village_taiga"));
    private static transient /* synthetic */ String AWWbhDcZjP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructureKeys() {
    }

    public static TypedKey<Structure> create(Key key) {
        return TypedKey.create(RegistryKey.STRUCTURE, key);
    }
}

