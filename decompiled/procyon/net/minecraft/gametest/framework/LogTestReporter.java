// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import com.mojang.logging.LogUtils;
import net.minecraft.util.Util;
import org.slf4j.Logger;

public class LogTestReporter implements TestReporter
{
    private static final Logger LOGGER;
    
    @Override
    public void onTestFailed(final GameTestInfo testInfo) {
        final String string = testInfo.getTestBlockPos().toShortString();
        if (testInfo.isRequired()) {
            LogTestReporter.LOGGER.error("{} failed at {}! {}", testInfo.id(), string, Util.describeError(testInfo.getError()));
        }
        else {
            LogTestReporter.LOGGER.warn("(optional) {} failed at {}. {}", testInfo.id(), string, Util.describeError(testInfo.getError()));
        }
    }
    
    @Override
    public void onTestSuccess(final GameTestInfo testInfo) {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
