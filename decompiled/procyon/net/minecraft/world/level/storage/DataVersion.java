// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import net.minecraft.SharedConstants;

record DataVersion(int version, String series) {
    public static final String MAIN_SERIES = "main";
    
    public boolean isSideSeries() {
        return !this.series.equals("main");
    }
    
    public boolean isCompatible(final DataVersion dataVersion) {
        return SharedConstants.DEBUG_OPEN_INCOMPATIBLE_WORLDS || this.series().equals(dataVersion.series());
    }
}
