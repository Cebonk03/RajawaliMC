// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.converters.entity;

import java.util.function.IntFunction;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class ConverterEntityToVariant extends DataConverter<MapType, MapType>
{
    public final String path;
    public final IntFunction<String> conversion;
    
    public ConverterEntityToVariant(final int toVersion, final String path, final IntFunction<String> conversion) {
        super(toVersion);
        this.path = path;
        this.conversion = conversion;
    }
    
    public ConverterEntityToVariant(final int toVersion, final int versionStep, final String path, final IntFunction<String> conversion) {
        super(toVersion, versionStep);
        this.path = path;
        this.conversion = conversion;
    }
    
    @Override
    public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
        final Number value = data.getNumber(this.path);
        if (value == null) {
            return null;
        }
        final String converted = this.conversion.apply(value.intValue());
        if (converted == null) {
            throw new NullPointerException("Conversion " + String.valueOf(this.conversion) + " cannot return null value!");
        }
        data.setString("variant", converted);
        return null;
    }
}
