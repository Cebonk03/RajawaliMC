// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3094
{
    private static final int VERSION = 3094;
    private static final String[] SOUND_VARIANT_TO_INSTRUMENT;
    
    public static void register() {
        MCTypeRegistry.ITEM_STACK.addConverterForId("minecraft:goat_horn", new DataConverter<MapType, MapType>(3094) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType tag = data.getMap("tag");
                if (tag == null) {
                    return null;
                }
                final int soundVariant = tag.getInt("SoundVariant");
                tag.remove("SoundVariant");
                tag.setString("instrument", V3094.SOUND_VARIANT_TO_INSTRUMENT[(soundVariant < 0 || soundVariant >= V3094.SOUND_VARIANT_TO_INSTRUMENT.length) ? 0 : soundVariant]);
                return null;
            }
        });
    }
    
    private V3094() {
    }
    
    static {
        SOUND_VARIANT_TO_INSTRUMENT = new String[] { "minecraft:ponder_goat_horn", "minecraft:sing_goat_horn", "minecraft:seek_goat_horn", "minecraft:feel_goat_horn", "minecraft:admire_goat_horn", "minecraft:call_goat_horn", "minecraft:yearn_goat_horn", "minecraft:dream_goat_horn" };
    }
}
