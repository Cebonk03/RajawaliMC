// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.Component;

public interface ScoreAccess
{
    int get();
    
    void set(final int p0);
    
    default int add(final int increment) {
        final int i = this.get() + increment;
        this.set(i);
        return i;
    }
    
    default int increment() {
        return this.add(1);
    }
    
    default void reset() {
        this.set(0);
    }
    
    boolean locked();
    
    void unlock();
    
    void lock();
    
    Component display();
    
    void display(final Component p0);
    
    void numberFormatOverride(final NumberFormat p0);
}
