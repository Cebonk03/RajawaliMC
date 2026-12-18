// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

class ExhaustedAttemptsException extends Throwable
{
    public ExhaustedAttemptsException(final int madeAttempts, final int successfulAttempts, final GameTestInfo testInfo) {
        super("Not enough successes: " + successfulAttempts + " out of " + madeAttempts + " attempts. Required successes: " + testInfo.requiredSuccesses() + ". max attempts: " + testInfo.maxAttempts(), (Throwable)testInfo.getError());
    }
}
