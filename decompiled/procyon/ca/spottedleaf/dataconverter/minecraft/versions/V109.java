// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V109
{
    private static final int VERSION = 109;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(109) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final Number healF = data.getNumber("HealF");
                final Number heal = data.getNumber("Health");
                float newHealth;
                if (healF != null) {
                    data.remove("HealF");
                    newHealth = healF.floatValue();
                }
                else {
                    if (heal == null) {
                        return null;
                    }
                    newHealth = heal.floatValue();
                }
                data.setFloat("Health", newHealth);
                return null;
            }
        });
    }
    
    private V109() {
    }
}
