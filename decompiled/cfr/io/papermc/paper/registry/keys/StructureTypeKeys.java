/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.generator.structure.StructureType;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class StructureTypeKeys {
    public static final TypedKey<StructureType> BURIED_TREASURE = StructureTypeKeys.create(Key.key("buried_treasure"));
    public static final TypedKey<StructureType> DESERT_PYRAMID = StructureTypeKeys.create(Key.key("desert_pyramid"));
    public static final TypedKey<StructureType> END_CITY = StructureTypeKeys.create(Key.key("end_city"));
    public static final TypedKey<StructureType> FORTRESS = StructureTypeKeys.create(Key.key("fortress"));
    public static final TypedKey<StructureType> IGLOO = StructureTypeKeys.create(Key.key("igloo"));
    public static final TypedKey<StructureType> JIGSAW = StructureTypeKeys.create(Key.key("jigsaw"));
    public static final TypedKey<StructureType> JUNGLE_TEMPLE = StructureTypeKeys.create(Key.key("jungle_temple"));
    public static final TypedKey<StructureType> MINESHAFT = StructureTypeKeys.create(Key.key("mineshaft"));
    public static final TypedKey<StructureType> NETHER_FOSSIL = StructureTypeKeys.create(Key.key("nether_fossil"));
    public static final TypedKey<StructureType> OCEAN_MONUMENT = StructureTypeKeys.create(Key.key("ocean_monument"));
    public static final TypedKey<StructureType> OCEAN_RUIN = StructureTypeKeys.create(Key.key("ocean_ruin"));
    public static final TypedKey<StructureType> RUINED_PORTAL = StructureTypeKeys.create(Key.key("ruined_portal"));
    public static final TypedKey<StructureType> SHIPWRECK = StructureTypeKeys.create(Key.key("shipwreck"));
    public static final TypedKey<StructureType> STRONGHOLD = StructureTypeKeys.create(Key.key("stronghold"));
    public static final TypedKey<StructureType> SWAMP_HUT = StructureTypeKeys.create(Key.key("swamp_hut"));
    public static final TypedKey<StructureType> WOODLAND_MANSION = StructureTypeKeys.create(Key.key("woodland_mansion"));
    private static transient /* synthetic */ String FbmSFFmaOD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructureTypeKeys() {
    }

    private static TypedKey<StructureType> create(Key key) {
        return TypedKey.create(RegistryKey.STRUCTURE_TYPE, key);
    }
}

