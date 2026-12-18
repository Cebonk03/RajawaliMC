// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Collection;
import java.util.HashSet;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.Set;

public final class V3322
{
    private static final int VERSION = 3322;
    private static final Set<String> EFFECT_ITEM_TYPES;
    
    private static void updateEffectList(final MapType root, final String path) {
        if (root == null) {
            return;
        }
        final ListType effects = root.getList(path, ObjectType.MAP);
        if (effects == null) {
            return;
        }
        for (int i = 0, len = effects.size(); i < len; ++i) {
            final MapType data = effects.getMap(i);
            final MapType factorData = data.getMap("FactorCalculationData");
            if (factorData != null) {
                final int timestamp = factorData.getInt("effect_changed_timestamp", -1);
                factorData.remove("effect_changed_timestamp");
                final int duration = data.getInt("Duration", -1);
                final int ticksActive = timestamp - duration;
                factorData.setInt("ticks_active", ticksActive);
            }
        }
    }
    
    public static void register() {
        final DataConverter<MapType, MapType> entityEffectFix = new DataConverter<MapType, MapType>(3322) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V3322.updateEffectList(data, "Effects");
                V3322.updateEffectList(data, "ActiveEffects");
                V3322.updateEffectList(data, "CustomPotionEffects");
                return null;
            }
        };
        MCTypeRegistry.PLAYER.addStructureConverter(entityEffectFix);
        MCTypeRegistry.ENTITY.addStructureConverter(entityEffectFix);
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(3322) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String id = data.getString("id");
                if (!V3322.EFFECT_ITEM_TYPES.contains(id)) {
                    return null;
                }
                V3322.updateEffectList(data.getMap("tag"), "CustomPotionEffects");
                return null;
            }
        });
    }
    
    private V3322() {
    }
    
    static {
        EFFECT_ITEM_TYPES = new HashSet<String>(Set.of("minecraft:potion", "minecraft:splash_potion", "minecraft:lingering_potion", "minecraft:tipped_arrow"));
    }
}
