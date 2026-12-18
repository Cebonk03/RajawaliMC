// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

public interface GameTestListener
{
    void testStructureLoaded(final GameTestInfo p0);
    
    void testPassed(final GameTestInfo p0, final GameTestRunner p1);
    
    void testFailed(final GameTestInfo p0, final GameTestRunner p1);
    
    void testAddedForRerun(final GameTestInfo p0, final GameTestInfo p1, final GameTestRunner p2);
}
