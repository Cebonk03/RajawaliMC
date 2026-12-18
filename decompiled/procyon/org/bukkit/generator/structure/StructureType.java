// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.generator.structure;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Keyed;

public abstract class StructureType implements Keyed
{
    public static final StructureType BURIED_TREASURE;
    public static final StructureType DESERT_PYRAMID;
    public static final StructureType END_CITY;
    public static final StructureType FORTRESS;
    public static final StructureType IGLOO;
    public static final StructureType JIGSAW;
    public static final StructureType JUNGLE_TEMPLE;
    public static final StructureType MINESHAFT;
    public static final StructureType NETHER_FOSSIL;
    public static final StructureType OCEAN_MONUMENT;
    public static final StructureType OCEAN_RUIN;
    public static final StructureType RUINED_PORTAL;
    public static final StructureType SHIPWRECK;
    public static final StructureType STRONGHOLD;
    public static final StructureType SWAMP_HUT;
    public static final StructureType WOODLAND_MANSION;
    
    @NotNull
    private static StructureType getStructureType(@NotNull final String name) {
        return Registry.STRUCTURE_TYPE.getOrThrow(NamespacedKey.minecraft(name));
    }
    
    static {
        BURIED_TREASURE = getStructureType("buried_treasure");
        DESERT_PYRAMID = getStructureType("desert_pyramid");
        END_CITY = getStructureType("end_city");
        FORTRESS = getStructureType("fortress");
        IGLOO = getStructureType("igloo");
        JIGSAW = getStructureType("jigsaw");
        JUNGLE_TEMPLE = getStructureType("jungle_temple");
        MINESHAFT = getStructureType("mineshaft");
        NETHER_FOSSIL = getStructureType("nether_fossil");
        OCEAN_MONUMENT = getStructureType("ocean_monument");
        OCEAN_RUIN = getStructureType("ocean_ruin");
        RUINED_PORTAL = getStructureType("ruined_portal");
        SHIPWRECK = getStructureType("shipwreck");
        STRONGHOLD = getStructureType("stronghold");
        SWAMP_HUT = getStructureType("swamp_hut");
        WOODLAND_MANSION = getStructureType("woodland_mansion");
    }
}
