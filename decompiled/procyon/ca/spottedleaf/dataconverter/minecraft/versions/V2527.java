// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.ListType;
import net.minecraft.util.Mth;
import com.mojang.datafixers.DataFixUtils;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2527
{
    private static final int VERSION = 2527;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(2527) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType level = data.getMap("Level");
                if (level == null) {
                    return null;
                }
                final ListType sections = level.getList("Sections", ObjectType.MAP);
                if (sections != null) {
                    for (int i = 0, len = sections.size(); i < len; ++i) {
                        final MapType section = sections.getMap(i);
                        final ListType palette = section.getList("Palette", ObjectType.MAP);
                        if (palette != null) {
                            final int bits = Math.max(4, DataFixUtils.ceillog2(palette.size()));
                            if (!Mth.isPowerOfTwo(bits)) {
                                final long[] states = section.getLongs("BlockStates");
                                if (states != null) {
                                    section.setLongs("BlockStates", V2527.addPadding(4096, bits, states));
                                }
                            }
                        }
                    }
                }
                final MapType heightMaps = level.getMap("Heightmaps");
                if (heightMaps != null) {
                    for (final String key : heightMaps.keys()) {
                        final long[] old = heightMaps.getLongs(key);
                        heightMaps.setLongs(key, V2527.addPadding(256, 9, old));
                    }
                }
                return null;
            }
        });
    }
    
    public static long[] addPadding(final int indices, final int bits, final long[] old) {
        final int k = old.length;
        if (k == 0) {
            return old;
        }
        final long l = (1L << bits) - 1L;
        final int m = 64 / bits;
        final int n = (indices + m - 1) / m;
        final long[] padded = new long[n];
        int o = 0;
        int p = 0;
        long q = 0L;
        int r = 0;
        long s = old[0];
        long t = (k > 1) ? old[1] : 0L;
        for (int u = 0; u < indices; ++u) {
            final int v = u * bits;
            final int w = v >> 6;
            final int x = (u + 1) * bits - 1 >> 6;
            final int y = v ^ w << 6;
            if (w != r) {
                s = t;
                t = ((w + 1 < k) ? old[w + 1] : 0L);
                r = w;
            }
            long ab;
            if (w == x) {
                ab = (s >>> y & l);
            }
            else {
                final int ac = 64 - y;
                ab = ((s >>> y | t << ac) & l);
            }
            final int ac = p + bits;
            if (ac >= 64) {
                padded[o++] = q;
                q = ab;
                p = bits;
            }
            else {
                q |= ab << p;
                p = ac;
            }
        }
        if (q != 0L) {
            padded[o] = q;
        }
        return padded;
    }
    
    private V2527() {
    }
}
