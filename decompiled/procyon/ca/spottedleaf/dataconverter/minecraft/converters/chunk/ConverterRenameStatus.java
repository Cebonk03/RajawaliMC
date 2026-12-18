// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.converters.chunk;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class ConverterRenameStatus extends DataConverter<MapType, MapType>
{
    private final Function<String, String> renamer;
    
    public ConverterRenameStatus(final int toVersion, final Function<String, String> renamer) {
        this(toVersion, 0, renamer);
    }
    
    public ConverterRenameStatus(final int toVersion, final int versionStep, final Function<String, String> renamer) {
        super(toVersion, versionStep);
        this.renamer = renamer;
    }
    
    @Override
    public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
        NamespaceUtil.enforceForPath(data, "Status");
        RenameHelper.renameString(data, "Status", this.renamer);
        NamespaceUtil.enforceForPath(data.getMap("below_zero_retrogen"), "target_status");
        RenameHelper.renameString(data.getMap("below_zero_retrogen"), "target_status", this.renamer);
        return null;
    }
}
