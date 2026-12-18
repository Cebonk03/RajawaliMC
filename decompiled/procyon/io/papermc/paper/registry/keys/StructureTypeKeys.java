// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.generator.structure.StructureType;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class StructureTypeKeys
{
    public static final TypedKey<StructureType> BURIED_TREASURE;
    public static final TypedKey<StructureType> DESERT_PYRAMID;
    public static final TypedKey<StructureType> END_CITY;
    public static final TypedKey<StructureType> FORTRESS;
    public static final TypedKey<StructureType> IGLOO;
    public static final TypedKey<StructureType> JIGSAW;
    public static final TypedKey<StructureType> JUNGLE_TEMPLE;
    public static final TypedKey<StructureType> MINESHAFT;
    public static final TypedKey<StructureType> NETHER_FOSSIL;
    public static final TypedKey<StructureType> OCEAN_MONUMENT;
    public static final TypedKey<StructureType> OCEAN_RUIN;
    public static final TypedKey<StructureType> RUINED_PORTAL;
    public static final TypedKey<StructureType> SHIPWRECK;
    public static final TypedKey<StructureType> STRONGHOLD;
    public static final TypedKey<StructureType> SWAMP_HUT;
    public static final TypedKey<StructureType> WOODLAND_MANSION;
    
    private StructureTypeKeys() {
    }
    
    private static TypedKey<StructureType> create(final Key key) {
        return TypedKey.create(RegistryKey.STRUCTURE_TYPE, key);
    }
    
    static {
        BURIED_TREASURE = create(Key.key("buried_treasure"));
        DESERT_PYRAMID = create(Key.key("desert_pyramid"));
        END_CITY = create(Key.key("end_city"));
        FORTRESS = create(Key.key("fortress"));
        IGLOO = create(Key.key("igloo"));
        JIGSAW = create(Key.key("jigsaw"));
        JUNGLE_TEMPLE = create(Key.key("jungle_temple"));
        MINESHAFT = create(Key.key("mineshaft"));
        NETHER_FOSSIL = create(Key.key("nether_fossil"));
        OCEAN_MONUMENT = create(Key.key("ocean_monument"));
        OCEAN_RUIN = create(Key.key("ocean_ruin"));
        RUINED_PORTAL = create(Key.key("ruined_portal"));
        SHIPWRECK = create(Key.key("shipwreck"));
        STRONGHOLD = create(Key.key("stronghold"));
        SWAMP_HUT = create(Key.key("swamp_hut"));
        WOODLAND_MANSION = create(Key.key("woodland_mansion"));
    }
}
