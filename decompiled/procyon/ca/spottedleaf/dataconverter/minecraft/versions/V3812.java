// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3812
{
    private static final int VERSION = 3812;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:wolf", new DataConverter<MapType, MapType>(3812) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                boolean doubleHealth = false;
                final ListType attributes = data.getList("Attributes", ObjectType.MAP);
                if (attributes != null) {
                    for (int i = 0, len = attributes.size(); i < len; ++i) {
                        final MapType attribute = attributes.getMap(i);
                        if ("minecraft:generic.max_health".equals(NamespaceUtil.correctNamespace(attribute.getString("Name")))) {
                            final double base = attribute.getDouble("Base", 0.0);
                            if (base == 20.0) {
                                attribute.setDouble("Base", 40.0);
                                doubleHealth = true;
                            }
                        }
                    }
                }
                if (doubleHealth) {
                    data.setFloat("Health", data.getFloat("Health", 0.0f) * 2.0f);
                }
                return null;
            }
        });
    }
    
    private V3812() {
    }
}
