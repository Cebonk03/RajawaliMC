// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4651
{
    public static final int VERSION = 4651;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(4651) {
            private static void convertTo(final String graphicsMode, final MapType dst, final String dstPath, final String fast, final String fancy, final String fabulous) {
                String toSet = null;
                if (graphicsMode == null) {
                    toSet = fancy;
                }
                else {
                    switch (graphicsMode) {
                        case "0": {
                            toSet = fast;
                            break;
                        }
                        default: {
                            toSet = fancy;
                            break;
                        }
                        case "2": {
                            toSet = fabulous;
                            break;
                        }
                    }
                }
                dst.setString(dstPath, toSet);
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String graphicsMode = data.getString("graphicsMode");
                convertTo(graphicsMode, data, "cutoutLeaves", "false", "true", "true");
                convertTo(graphicsMode, data, "weatherRadius", "5", "10", "10");
                convertTo(graphicsMode, data, "vignette", "false", "true", "true");
                convertTo(graphicsMode, data, "improvedTransparency", "false", "false", "true");
                return null;
            }
        });
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(4651) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                data.setString("graphicsPreset", "custom");
                return null;
            }
        });
    }
    
    private V4651() {
    }
}
