// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.generator.structure.Structure;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class StructureTagKeys
{
    public static final TagKey<Structure> CATS_SPAWN_AS_BLACK;
    public static final TagKey<Structure> CATS_SPAWN_IN;
    public static final TagKey<Structure> DOLPHIN_LOCATED;
    public static final TagKey<Structure> EYE_OF_ENDER_LOCATED;
    public static final TagKey<Structure> MINESHAFT;
    public static final TagKey<Structure> OCEAN_RUIN;
    public static final TagKey<Structure> ON_DESERT_VILLAGE_MAPS;
    public static final TagKey<Structure> ON_JUNGLE_EXPLORER_MAPS;
    public static final TagKey<Structure> ON_OCEAN_EXPLORER_MAPS;
    public static final TagKey<Structure> ON_PLAINS_VILLAGE_MAPS;
    public static final TagKey<Structure> ON_SAVANNA_VILLAGE_MAPS;
    public static final TagKey<Structure> ON_SNOWY_VILLAGE_MAPS;
    public static final TagKey<Structure> ON_SWAMP_EXPLORER_MAPS;
    public static final TagKey<Structure> ON_TAIGA_VILLAGE_MAPS;
    public static final TagKey<Structure> ON_TREASURE_MAPS;
    public static final TagKey<Structure> ON_TRIAL_CHAMBERS_MAPS;
    public static final TagKey<Structure> ON_WOODLAND_EXPLORER_MAPS;
    public static final TagKey<Structure> RUINED_PORTAL;
    public static final TagKey<Structure> SHIPWRECK;
    public static final TagKey<Structure> VILLAGE;
    
    private StructureTagKeys() {
    }
    
    public static TagKey<Structure> create(final Key key) {
        return TagKey.create(RegistryKey.STRUCTURE, key);
    }
    
    static {
        CATS_SPAWN_AS_BLACK = create(Key.key("cats_spawn_as_black"));
        CATS_SPAWN_IN = create(Key.key("cats_spawn_in"));
        DOLPHIN_LOCATED = create(Key.key("dolphin_located"));
        EYE_OF_ENDER_LOCATED = create(Key.key("eye_of_ender_located"));
        MINESHAFT = create(Key.key("mineshaft"));
        OCEAN_RUIN = create(Key.key("ocean_ruin"));
        ON_DESERT_VILLAGE_MAPS = create(Key.key("on_desert_village_maps"));
        ON_JUNGLE_EXPLORER_MAPS = create(Key.key("on_jungle_explorer_maps"));
        ON_OCEAN_EXPLORER_MAPS = create(Key.key("on_ocean_explorer_maps"));
        ON_PLAINS_VILLAGE_MAPS = create(Key.key("on_plains_village_maps"));
        ON_SAVANNA_VILLAGE_MAPS = create(Key.key("on_savanna_village_maps"));
        ON_SNOWY_VILLAGE_MAPS = create(Key.key("on_snowy_village_maps"));
        ON_SWAMP_EXPLORER_MAPS = create(Key.key("on_swamp_explorer_maps"));
        ON_TAIGA_VILLAGE_MAPS = create(Key.key("on_taiga_village_maps"));
        ON_TREASURE_MAPS = create(Key.key("on_treasure_maps"));
        ON_TRIAL_CHAMBERS_MAPS = create(Key.key("on_trial_chambers_maps"));
        ON_WOODLAND_EXPLORER_MAPS = create(Key.key("on_woodland_explorer_maps"));
        RUINED_PORTAL = create(Key.key("ruined_portal"));
        SHIPWRECK = create(Key.key("shipwreck"));
        VILLAGE = create(Key.key("village"));
    }
}
