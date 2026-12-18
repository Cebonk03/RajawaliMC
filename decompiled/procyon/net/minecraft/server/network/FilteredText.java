// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import java.util.Objects;
import net.minecraft.network.chat.FilterMask;

record FilteredText(String raw, FilterMask mask) {
    public static final FilteredText EMPTY;
    
    public static FilteredText passThrough(final String raw) {
        return new FilteredText(raw, FilterMask.PASS_THROUGH);
    }
    
    public static FilteredText fullyFiltered(final String raw) {
        return new FilteredText(raw, FilterMask.FULLY_FILTERED);
    }
    
    public String filtered() {
        return this.mask.apply(this.raw);
    }
    
    public String filteredOrEmpty() {
        return Objects.requireNonNullElse(this.filtered(), "");
    }
    
    public boolean isFiltered() {
        return !this.mask.isEmpty();
    }
    
    static {
        EMPTY = passThrough("");
    }
}
