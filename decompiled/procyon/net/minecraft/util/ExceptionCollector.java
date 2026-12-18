// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

public class ExceptionCollector<T extends Throwable>
{
    private T result;
    
    public void add(final T exception) {
        if (this.result == null) {
            this.result = exception;
        }
        else {
            this.result.addSuppressed(exception);
        }
    }
    
    public void throwIfPresent() throws T, Throwable {
        if (this.result != null) {
            throw this.result;
        }
    }
}
