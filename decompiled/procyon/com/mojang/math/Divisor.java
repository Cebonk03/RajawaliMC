// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.math;

import java.util.Iterator;
import com.google.common.annotations.VisibleForTesting;
import java.util.NoSuchElementException;
import it.unimi.dsi.fastutil.ints.IntIterator;

public class Divisor implements IntIterator
{
    private final int denominator;
    private final int quotient;
    private final int mod;
    private int returnedParts;
    private int remainder;
    
    public Divisor(final int numerator, final int denominator) {
        this.denominator = denominator;
        if (denominator > 0) {
            this.quotient = numerator / denominator;
            this.mod = numerator % denominator;
        }
        else {
            this.quotient = 0;
            this.mod = 0;
        }
    }
    
    @Override
    public boolean hasNext() {
        return this.returnedParts < this.denominator;
    }
    
    @Override
    public int nextInt() {
        if (!this.hasNext()) {
            throw new NoSuchElementException();
        }
        int i = this.quotient;
        this.remainder += this.mod;
        if (this.remainder >= this.denominator) {
            this.remainder -= this.denominator;
            ++i;
        }
        ++this.returnedParts;
        return i;
    }
    
    @VisibleForTesting
    public static Iterable<Integer> asIterable(final int numerator, final int denominator) {
        return () -> new Divisor(numerator, denominator);
    }
}
