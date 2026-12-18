// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.localization.options;

import net.kyori.adventure.text.Component;

public class CenteredFormatOptions implements LocaleFormatOptions<Component>
{
    public SplitFormatOptions split() {
        final SplitFormatOptions slf = new SplitFormatOptions();
        return slf.centered();
    }
    
    public SplitFormatOptions split(final int length) {
        final SplitFormatOptions slf = new SplitFormatOptions(length);
        return slf.centered();
    }
    
    @Override
    public boolean equals(final Object o) {
        return o instanceof CenteredFormatOptions;
    }
    
    @Override
    public int hashCode() {
        return 3;
    }
}
