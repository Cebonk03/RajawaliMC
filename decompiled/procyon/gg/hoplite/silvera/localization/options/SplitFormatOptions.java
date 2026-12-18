// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.localization.options;

import net.kyori.adventure.text.Component;
import java.util.List;

public class SplitFormatOptions implements LocaleFormatOptions<List<Component>>
{
    private final int splitLength;
    private boolean centered;
    
    public SplitFormatOptions() {
        this(40);
    }
    
    public SplitFormatOptions(final int length) {
        this.centered = false;
        this.splitLength = length;
    }
    
    public SplitFormatOptions centered() {
        this.centered = true;
        return this;
    }
    
    public SplitFormatOptions centered(final boolean centered) {
        this.centered = centered;
        return this;
    }
    
    public int getSplitLength() {
        return this.splitLength;
    }
    
    public boolean isCentered() {
        return this.centered;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof final SplitFormatOptions that) {
            return this.splitLength == that.splitLength && this.centered == that.centered;
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return (this.centered ? 1 : -1) * (4 + this.splitLength);
    }
}
