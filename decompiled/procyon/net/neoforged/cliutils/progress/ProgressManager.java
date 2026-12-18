// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.cliutils.progress;

public interface ProgressManager
{
    void setMaxProgress(final int p0);
    
    void setProgress(final int p0);
    
    void setPercentageProgress(final double p0);
    
    void setStep(final String p0);
    
    void setIndeterminate(final boolean p0);
}
