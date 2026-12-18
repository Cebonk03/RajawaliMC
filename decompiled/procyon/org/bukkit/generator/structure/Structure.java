// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.generator.structure;

import net.kyori.adventure.key.Key;
import org.bukkit.NamespacedKey;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Keyed;

public abstract class Structure implements Keyed
{
    public static final Structure ANCIENT_CITY;
    public static final Structure BASTION_REMNANT;
    public static final Structure BURIED_TREASURE;
    public static final Structure DESERT_PYRAMID;
    public static final Structure END_CITY;
    public static final Structure FORTRESS;
    public static final Structure IGLOO;
    public static final Structure JUNGLE_PYRAMID;
    public static final Structure MANSION;
    public static final Structure MINESHAFT;
    public static final Structure MINESHAFT_MESA;
    public static final Structure MONUMENT;
    public static final Structure NETHER_FOSSIL;
    public static final Structure OCEAN_RUIN_COLD;
    public static final Structure OCEAN_RUIN_WARM;
    public static final Structure PILLAGER_OUTPOST;
    public static final Structure RUINED_PORTAL;
    public static final Structure RUINED_PORTAL_DESERT;
    public static final Structure RUINED_PORTAL_JUNGLE;
    public static final Structure RUINED_PORTAL_MOUNTAIN;
    public static final Structure RUINED_PORTAL_NETHER;
    public static final Structure RUINED_PORTAL_OCEAN;
    public static final Structure RUINED_PORTAL_SWAMP;
    public static final Structure SHIPWRECK;
    public static final Structure SHIPWRECK_BEACHED;
    public static final Structure STRONGHOLD;
    public static final Structure SWAMP_HUT;
    public static final Structure TRAIL_RUINS;
    public static final Structure TRIAL_CHAMBERS;
    public static final Structure VILLAGE_DESERT;
    public static final Structure VILLAGE_PLAINS;
    public static final Structure VILLAGE_SAVANNA;
    public static final Structure VILLAGE_SNOWY;
    public static final Structure VILLAGE_TAIGA;
    
    @NotNull
    private static Structure getStructure(@NotNull final String name) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.STRUCTURE).getOrThrow(NamespacedKey.minecraft(name));
    }
    
    @NotNull
    public abstract StructureType getStructureType();
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @NotNull
    @Override
    public abstract NamespacedKey getKey();
    
    @Deprecated(since = "1.20.4", forRemoval = true)
    @Override
    public Key key() {
        return super.key();
    }
    
    static {
        ANCIENT_CITY = getStructure("ancient_city");
        BASTION_REMNANT = getStructure("bastion_remnant");
        BURIED_TREASURE = getStructure("buried_treasure");
        DESERT_PYRAMID = getStructure("desert_pyramid");
        END_CITY = getStructure("end_city");
        FORTRESS = getStructure("fortress");
        IGLOO = getStructure("igloo");
        JUNGLE_PYRAMID = getStructure("jungle_pyramid");
        MANSION = getStructure("mansion");
        MINESHAFT = getStructure("mineshaft");
        MINESHAFT_MESA = getStructure("mineshaft_mesa");
        MONUMENT = getStructure("monument");
        NETHER_FOSSIL = getStructure("nether_fossil");
        OCEAN_RUIN_COLD = getStructure("ocean_ruin_cold");
        OCEAN_RUIN_WARM = getStructure("ocean_ruin_warm");
        PILLAGER_OUTPOST = getStructure("pillager_outpost");
        RUINED_PORTAL = getStructure("ruined_portal");
        RUINED_PORTAL_DESERT = getStructure("ruined_portal_desert");
        RUINED_PORTAL_JUNGLE = getStructure("ruined_portal_jungle");
        RUINED_PORTAL_MOUNTAIN = getStructure("ruined_portal_mountain");
        RUINED_PORTAL_NETHER = getStructure("ruined_portal_nether");
        RUINED_PORTAL_OCEAN = getStructure("ruined_portal_ocean");
        RUINED_PORTAL_SWAMP = getStructure("ruined_portal_swamp");
        SHIPWRECK = getStructure("shipwreck");
        SHIPWRECK_BEACHED = getStructure("shipwreck_beached");
        STRONGHOLD = getStructure("stronghold");
        SWAMP_HUT = getStructure("swamp_hut");
        TRAIL_RUINS = getStructure("trail_ruins");
        TRIAL_CHAMBERS = getStructure("trial_chambers");
        VILLAGE_DESERT = getStructure("village_desert");
        VILLAGE_PLAINS = getStructure("village_plains");
        VILLAGE_SAVANNA = getStructure("village_savanna");
        VILLAGE_SNOWY = getStructure("village_snowy");
        VILLAGE_TAIGA = getStructure("village_taiga");
    }
}
