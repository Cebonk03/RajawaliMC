// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm;

public interface ClassProcessingContext
{
    ClassInfoProvider classInfoProvider();
    
    String processingClassName();
    
    String processingClassSuperClassName();
}
