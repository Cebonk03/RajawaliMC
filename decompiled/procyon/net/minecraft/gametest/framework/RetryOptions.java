// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

record RetryOptions(int numberOfTries, boolean haltOnFailure) {
    private static final RetryOptions NO_RETRIES;
    
    public static RetryOptions noRetries() {
        return RetryOptions.NO_RETRIES;
    }
    
    public boolean unlimitedTries() {
        return this.numberOfTries < 1;
    }
    
    public boolean hasTriesLeft(final int attempts, final int successes) {
        final boolean flag = attempts != successes;
        final boolean flag2 = this.unlimitedTries() || attempts < this.numberOfTries;
        return flag2 && (!flag || !this.haltOnFailure);
    }
    
    public boolean hasRetries() {
        return this.numberOfTries != 1;
    }
    
    static {
        NO_RETRIES = new RetryOptions(1, true);
    }
}
