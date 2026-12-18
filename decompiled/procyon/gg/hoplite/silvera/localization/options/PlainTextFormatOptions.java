// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.localization.options;

public class PlainTextFormatOptions implements LocaleFormatOptions<String>
{
    @Override
    public boolean equals(final Object o) {
        return o instanceof PlainTextFormatOptions;
    }
    
    @Override
    public int hashCode() {
        return 1;
    }
}
