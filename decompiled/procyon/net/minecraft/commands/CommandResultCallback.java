// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

@FunctionalInterface
public interface CommandResultCallback
{
    public static final CommandResultCallback EMPTY = new CommandResultCallback() {
        @Override
        public void onResult(final boolean success, final int result) {
        }
        
        @Override
        public String toString() {
            return "<empty>";
        }
    };
    
    void onResult(final boolean p0, final int p1);
    
    default void onSuccess(final int result) {
        this.onResult(true, result);
    }
    
    default void onFailure() {
        this.onResult(false, 0);
    }
    
    default CommandResultCallback chain(final CommandResultCallback first, final CommandResultCallback second) {
        if (first == CommandResultCallback.EMPTY) {
            return second;
        }
        return (second == CommandResultCallback.EMPTY) ? first : ((success, result) -> {
            first.onResult(success, result);
            second.onResult(success, result);
        });
    }
}
