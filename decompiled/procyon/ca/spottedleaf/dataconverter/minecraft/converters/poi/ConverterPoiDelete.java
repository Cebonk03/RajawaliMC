// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.converters.poi;

import ca.spottedleaf.dataconverter.types.ListType;
import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.ObjectType;
import java.util.function.Predicate;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class ConverterPoiDelete extends DataConverter<MapType, MapType>
{
    private final Predicate<String> delete;
    
    public ConverterPoiDelete(final int toVersion, final Predicate<String> delete) {
        super(toVersion);
        this.delete = delete;
    }
    
    public ConverterPoiDelete(final int toVersion, final int versionStep, final Predicate<String> delete) {
        super(toVersion, versionStep);
        this.delete = delete;
    }
    
    @Override
    public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
        final MapType sections = data.getMap("Sections");
        if (sections == null) {
            return null;
        }
        for (final String key : sections.keys()) {
            final MapType section = sections.getMap(key);
            final ListType records = section.getList("Records", ObjectType.MAP);
            if (records == null) {
                continue;
            }
            int i = 0;
            while (i < records.size()) {
                final MapType record = records.getMap(i);
                final String type = record.getString("type");
                if (type != null && this.delete.test(type)) {
                    records.remove(i);
                }
                else {
                    ++i;
                }
            }
        }
        return null;
    }
}
