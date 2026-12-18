// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.generator.structure.Structure;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class StructureKeys
{
    public static final TypedKey<Structure> ANCIENT_CITY;
    public static final TypedKey<Structure> BASTION_REMNANT;
    public static final TypedKey<Structure> BURIED_TREASURE;
    public static final TypedKey<Structure> DESERT_PYRAMID;
    public static final TypedKey<Structure> END_CITY;
    public static final TypedKey<Structure> FORTRESS;
    public static final TypedKey<Structure> IGLOO;
    public static final TypedKey<Structure> JUNGLE_PYRAMID;
    public static final TypedKey<Structure> MANSION;
    public static final TypedKey<Structure> MINESHAFT;
    public static final TypedKey<Structure> MINESHAFT_MESA;
    public static final TypedKey<Structure> MONUMENT;
    public static final TypedKey<Structure> NETHER_FOSSIL;
    public static final TypedKey<Structure> OCEAN_RUIN_COLD;
    public static final TypedKey<Structure> OCEAN_RUIN_WARM;
    public static final TypedKey<Structure> PILLAGER_OUTPOST;
    public static final TypedKey<Structure> RUINED_PORTAL;
    public static final TypedKey<Structure> RUINED_PORTAL_DESERT;
    public static final TypedKey<Structure> RUINED_PORTAL_JUNGLE;
    public static final TypedKey<Structure> RUINED_PORTAL_MOUNTAIN;
    public static final TypedKey<Structure> RUINED_PORTAL_NETHER;
    public static final TypedKey<Structure> RUINED_PORTAL_OCEAN;
    public static final TypedKey<Structure> RUINED_PORTAL_SWAMP;
    public static final TypedKey<Structure> SHIPWRECK;
    public static final TypedKey<Structure> SHIPWRECK_BEACHED;
    public static final TypedKey<Structure> STRONGHOLD;
    public static final TypedKey<Structure> SWAMP_HUT;
    public static final TypedKey<Structure> TRAIL_RUINS;
    public static final TypedKey<Structure> TRIAL_CHAMBERS;
    public static final TypedKey<Structure> VILLAGE_DESERT;
    public static final TypedKey<Structure> VILLAGE_PLAINS;
    public static final TypedKey<Structure> VILLAGE_SAVANNA;
    public static final TypedKey<Structure> VILLAGE_SNOWY;
    public static final TypedKey<Structure> VILLAGE_TAIGA;
    
    private StructureKeys() {
    }
    
    public static TypedKey<Structure> create(final Key key) {
        return TypedKey.create(RegistryKey.STRUCTURE, key);
    }
    
    static {
        ANCIENT_CITY = create(Key.key("ancient_city"));
        BASTION_REMNANT = create(Key.key("bastion_remnant"));
        BURIED_TREASURE = create(Key.key("buried_treasure"));
        DESERT_PYRAMID = create(Key.key("desert_pyramid"));
        END_CITY = create(Key.key("end_city"));
        FORTRESS = create(Key.key("fortress"));
        IGLOO = create(Key.key("igloo"));
        JUNGLE_PYRAMID = create(Key.key("jungle_pyramid"));
        MANSION = create(Key.key("mansion"));
        MINESHAFT = create(Key.key("mineshaft"));
        MINESHAFT_MESA = create(Key.key("mineshaft_mesa"));
        MONUMENT = create(Key.key("monument"));
        NETHER_FOSSIL = create(Key.key("nether_fossil"));
        OCEAN_RUIN_COLD = create(Key.key("ocean_ruin_cold"));
        OCEAN_RUIN_WARM = create(Key.key("ocean_ruin_warm"));
        PILLAGER_OUTPOST = create(Key.key("pillager_outpost"));
        RUINED_PORTAL = create(Key.key("ruined_portal"));
        RUINED_PORTAL_DESERT = create(Key.key("ruined_portal_desert"));
        RUINED_PORTAL_JUNGLE = create(Key.key("ruined_portal_jungle"));
        RUINED_PORTAL_MOUNTAIN = create(Key.key("ruined_portal_mountain"));
        RUINED_PORTAL_NETHER = create(Key.key("ruined_portal_nether"));
        RUINED_PORTAL_OCEAN = create(Key.key("ruined_portal_ocean"));
        RUINED_PORTAL_SWAMP = create(Key.key("ruined_portal_swamp"));
        SHIPWRECK = create(Key.key("shipwreck"));
        SHIPWRECK_BEACHED = create(Key.key("shipwreck_beached"));
        STRONGHOLD = create(Key.key("stronghold"));
        SWAMP_HUT = create(Key.key("swamp_hut"));
        TRAIL_RUINS = create(Key.key("trail_ruins"));
        TRIAL_CHAMBERS = create(Key.key("trial_chambers"));
        VILLAGE_DESERT = create(Key.key("village_desert"));
        VILLAGE_PLAINS = create(Key.key("village_plains"));
        VILLAGE_SAVANNA = create(Key.key("village_savanna"));
        VILLAGE_SNOWY = create(Key.key("village_snowy"));
        VILLAGE_TAIGA = create(Key.key("village_taiga"));
    }
}
