// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.network.chat.Component;

public interface ProgressListener
{
    void progressStartNoAbort(final Component p0);
    
    void progressStart(final Component p0);
    
    void progressStage(final Component p0);
    
    void progressStagePercentage(final int p0);
    
    void stop();
}
