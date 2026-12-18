// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling;

import java.nio.file.Path;
import java.util.List;

public interface ProfileResults
{
    public static final char PATH_SEPARATOR = '\u001e';
    
    List<ResultField> getTimes(final String p0);
    
    boolean saveResults(final Path p0);
    
    long getStartTimeNano();
    
    int getStartTimeTicks();
    
    long getEndTimeNano();
    
    int getEndTimeTicks();
    
    default long getNanoDuration() {
        return this.getEndTimeNano() - this.getStartTimeNano();
    }
    
    default int getTickDuration() {
        return this.getEndTimeTicks() - this.getStartTimeTicks();
    }
    
    String getProfilerResults();
    
    default String demanglePath(final String path) {
        return path.replace('\u001e', '.');
    }
}
