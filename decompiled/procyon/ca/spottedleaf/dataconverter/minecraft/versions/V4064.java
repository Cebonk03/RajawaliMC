// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4064
{
    private static final int VERSION = 4064;
    
    public static void register() {
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(4064) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType components = data.getMap("components");
                if (components == null) {
                    return null;
                }
                if (components.hasKey("minecraft:fire_resistant")) {
                    components.remove("minecraft:fire_resistant");
                    final MapType damageResistant = components.getTypeUtil().createEmptyMap();
                    components.setMap("minecraft:damage_resistant", damageResistant);
                    damageResistant.setString("types", "#minecraft:is_fire");
                }
                if (components.hasKey("minecraft:enchantments")) {
                    final MapType levels = components.getMap("minecraft:enchantments").getMap("levels");
                    if (levels != null && levels.hasKey("glow:glow")) {
                        levels.remove("glow:glow");
                        components.setByte("minecraft:enchantment_glint_override", (byte)1);
                    }
                }
                return null;
            }
        });
    }
    
    private V4064() {
    }
}
