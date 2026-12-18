// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import com.google.common.base.Preconditions;
import com.google.common.base.Strings;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.map.MapCursor;
import java.util.Map;

@Deprecated(since = "1.19")
public final class StructureType implements Keyed
{
    private static final Map<String, StructureType> structureTypeMap;
    public static final StructureType MINESHAFT;
    public static final StructureType VILLAGE;
    public static final StructureType NETHER_FORTRESS;
    public static final StructureType STRONGHOLD;
    public static final StructureType JUNGLE_PYRAMID;
    public static final StructureType OCEAN_RUIN;
    public static final StructureType DESERT_PYRAMID;
    public static final StructureType IGLOO;
    public static final StructureType SWAMP_HUT;
    public static final StructureType OCEAN_MONUMENT;
    public static final StructureType END_CITY;
    public static final StructureType WOODLAND_MANSION;
    public static final StructureType BURIED_TREASURE;
    public static final StructureType SHIPWRECK;
    public static final StructureType PILLAGER_OUTPOST;
    public static final StructureType NETHER_FOSSIL;
    public static final StructureType RUINED_PORTAL;
    public static final StructureType BASTION_REMNANT;
    private final NamespacedKey key;
    private final MapCursor.Type mapCursor;
    
    private StructureType(@NotNull final String name, @Nullable final MapCursor.Type mapIcon) {
        Preconditions.checkArgument(!Strings.isNullOrEmpty(name), (Object)"Structure name cannot be empty");
        this.key = NamespacedKey.minecraft(name);
        this.mapCursor = mapIcon;
    }
    
    @NotNull
    public String getName() {
        return this.key.getKey();
    }
    
    @Nullable
    public MapCursor.Type getMapIcon() {
        return this.mapCursor;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof StructureType)) {
            return false;
        }
        final StructureType that = (StructureType)other;
        return this.key.equals(that.key) && this.mapCursor == that.mapCursor;
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 71 * hash + Objects.hashCode(this.key);
        hash = 71 * hash + Objects.hashCode(this.mapCursor);
        return hash;
    }
    
    @Override
    public String toString() {
        return "StructureType{key=" + String.valueOf(this.key) + ", cursor=" + String.valueOf(this.mapCursor);
    }
    
    @NotNull
    private static <T extends StructureType> T register(@NotNull final T type) {
        Preconditions.checkNotNull(type, (Object)"Cannot register null StructureType.");
        Preconditions.checkArgument(!StructureType.structureTypeMap.containsKey(type.getName()), "Cannot register same StructureType twice. %s", type.getName());
        StructureType.structureTypeMap.put(type.getName(), type);
        return type;
    }
    
    @NotNull
    public static Map<String, StructureType> getStructureTypes() {
        return (Map<String, StructureType>)ImmutableMap.copyOf((Map<?, ?>)StructureType.structureTypeMap);
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    static {
        structureTypeMap = new HashMap<String, StructureType>();
        MINESHAFT = register(new StructureType("mineshaft", MapCursor.Type.RED_X));
        VILLAGE = register(new StructureType("village", MapCursor.Type.MANSION));
        NETHER_FORTRESS = register(new StructureType("fortress", MapCursor.Type.RED_X));
        STRONGHOLD = register(new StructureType("stronghold", MapCursor.Type.MANSION));
        JUNGLE_PYRAMID = register(new StructureType("jungle_pyramid", MapCursor.Type.RED_X));
        OCEAN_RUIN = register(new StructureType("ocean_ruin", MapCursor.Type.MONUMENT));
        DESERT_PYRAMID = register(new StructureType("desert_pyramid", MapCursor.Type.RED_X));
        IGLOO = register(new StructureType("igloo", MapCursor.Type.RED_X));
        SWAMP_HUT = register(new StructureType("swamp_hut", MapCursor.Type.RED_X));
        OCEAN_MONUMENT = register(new StructureType("monument", MapCursor.Type.MONUMENT));
        END_CITY = register(new StructureType("end_city", MapCursor.Type.RED_X));
        WOODLAND_MANSION = register(new StructureType("mansion", MapCursor.Type.MANSION));
        BURIED_TREASURE = register(new StructureType("buried_treasure", MapCursor.Type.RED_X));
        SHIPWRECK = register(new StructureType("shipwreck", MapCursor.Type.RED_X));
        PILLAGER_OUTPOST = register(new StructureType("pillager_outpost", MapCursor.Type.RED_X));
        NETHER_FOSSIL = register(new StructureType("nether_fossil", MapCursor.Type.RED_X));
        RUINED_PORTAL = register(new StructureType("ruined_portal", MapCursor.Type.RED_X));
        BASTION_REMNANT = register(new StructureType("bastion_remnant", MapCursor.Type.RED_X));
    }
}
