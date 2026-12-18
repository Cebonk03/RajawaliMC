// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

public interface TestReporter
{
    void onTestFailed(final GameTestInfo p0);
    
    void onTestSuccess(final GameTestInfo p0);
    
    default void finish() {
    }
}
