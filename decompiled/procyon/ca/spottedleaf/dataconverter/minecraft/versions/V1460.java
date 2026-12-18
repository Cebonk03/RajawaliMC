// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import java.util.Locale;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;

public final class V1460
{
    private static final Map<String, String> MOTIVE_REMAP;
    private static final int VERSION = 1460;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:painting", new DataConverter<MapType, MapType>(1460) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                String motive = data.getString("Motive");
                if (motive != null) {
                    motive = motive.toLowerCase(Locale.ROOT);
                    data.setString("Motive", NamespaceUtil.correctNamespace(V1460.MOTIVE_REMAP.getOrDefault(motive, motive)));
                }
                return null;
            }
        });
    }
    
    private V1460() {
    }
    
    static {
        (MOTIVE_REMAP = new HashMap<String, String>()).put("donkeykong", "donkey_kong");
        V1460.MOTIVE_REMAP.put("burningskull", "burning_skull");
        V1460.MOTIVE_REMAP.put("skullandroses", "skull_and_roses");
    }
}
