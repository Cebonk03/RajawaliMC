// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;

public final class V143
{
    private static final int VERSION = 143;
    
    public static void register() {
        ConverterAbstractEntityRename.register(143, input -> "TippedArrow".equals(input) ? "Arrow" : null);
    }
    
    private V143() {
    }
}
