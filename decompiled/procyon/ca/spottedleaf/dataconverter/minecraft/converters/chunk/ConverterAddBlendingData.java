// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.converters.chunk;

import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import ca.spottedleaf.dataconverter.types.Types;
import java.util.Set;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class ConverterAddBlendingData extends DataConverter<MapType, MapType>
{
    private static final Set<String> STATUSES_TO_SKIP_BLENDING;
    
    public ConverterAddBlendingData(final int toVersion) {
        super(toVersion);
    }
    
    public ConverterAddBlendingData(final int toVersion, final int versionStep) {
        super(toVersion, versionStep);
    }
    
    private static MapType createBlendingData(final int height, final int minY) {
        final MapType ret = Types.NBT.createEmptyMap();
        ret.setInt("min_section", minY >> 4);
        ret.setInt("max_section", minY + height >> 4);
        return ret;
    }
    
    @Override
    public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
        data.remove("blending_data");
        final MapType context = data.getMap("__context");
        if (!"minecraft:overworld".equals((context == null) ? null : context.getString("dimension"))) {
            return null;
        }
        final String status = NamespaceUtil.correctNamespace(data.getString("Status"));
        if (status == null) {
            return null;
        }
        final MapType belowZeroRetrogen = data.getMap("below_zero_retrogen");
        if (!ConverterAddBlendingData.STATUSES_TO_SKIP_BLENDING.contains(status)) {
            data.setMap("blending_data", createBlendingData(384, -64));
        }
        else if (belowZeroRetrogen != null) {
            final String realStatus = NamespaceUtil.correctNamespace(belowZeroRetrogen.getString("target_status", "empty"));
            if (!ConverterAddBlendingData.STATUSES_TO_SKIP_BLENDING.contains(realStatus)) {
                data.setMap("blending_data", createBlendingData(256, 0));
            }
        }
        return null;
    }
    
    static {
        STATUSES_TO_SKIP_BLENDING = new HashSet<String>(Arrays.asList("minecraft:empty", "minecraft:structure_starts", "minecraft:structure_references", "minecraft:biomes"));
    }
}
