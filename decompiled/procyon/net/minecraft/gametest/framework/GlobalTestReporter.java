// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

public class GlobalTestReporter
{
    private static TestReporter DELEGATE;
    
    public static void replaceWith(final TestReporter testReporter) {
        GlobalTestReporter.DELEGATE = testReporter;
    }
    
    public static void onTestFailed(final GameTestInfo testInfo) {
        GlobalTestReporter.DELEGATE.onTestFailed(testInfo);
    }
    
    public static void onTestSuccess(final GameTestInfo testInfo) {
        GlobalTestReporter.DELEGATE.onTestSuccess(testInfo);
    }
    
    public static void finish() {
        GlobalTestReporter.DELEGATE.finish();
    }
    
    static {
        GlobalTestReporter.DELEGATE = new LogTestReporter();
    }
}
