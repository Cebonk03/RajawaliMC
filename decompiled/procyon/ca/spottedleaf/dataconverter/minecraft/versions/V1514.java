// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1514
{
    private static final int VERSION = 1514;
    
    public static void register() {
        MCTypeRegistry.OBJECTIVE.addStructureConverter(new DataConverter<MapType, MapType>(1514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String displayName = data.getString("DisplayName");
                if (displayName == null) {
                    return null;
                }
                final String update = ComponentUtils.createPlainTextComponent(displayName);
                data.setString("DisplayName", update);
                return null;
            }
        });
        MCTypeRegistry.TEAM.addStructureConverter(new DataConverter<MapType, MapType>(1514) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String displayName = data.getString("DisplayName");
                if (displayName == null) {
                    return null;
                }
                final String update = ComponentUtils.createPlainTextComponent(displayName);
                data.setString("DisplayName", update);
                return null;
            }
        });
        MCTypeRegistry.OBJECTIVE.addStructureConverter(new DataConverter<MapType, MapType>(1514) {
            private static String getRenderType(final String string) {
                return string.equals("health") ? "hearts" : "integer";
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String renderType = data.getString("RenderType");
                if (renderType != null) {
                    return null;
                }
                final String criteriaName = data.getString("CriteriaName", "");
                data.setString("RenderType", getRenderType(criteriaName));
                return null;
            }
        });
    }
    
    private V1514() {
    }
}
