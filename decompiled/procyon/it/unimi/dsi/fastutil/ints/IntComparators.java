// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.ints;

import java.io.Serializable;
import java.util.Comparator;

public final class IntComparators
{
    public static final IntComparator NATURAL_COMPARATOR;
    public static final IntComparator OPPOSITE_COMPARATOR;
    
    private IntComparators() {
    }
    
    public static IntComparator oppositeComparator(final IntComparator c) {
        if (c instanceof IntComparators.OppositeComparator) {
            return ((IntComparators.OppositeComparator)c).comparator;
        }
        return (IntComparator)new IntComparators.OppositeComparator(c);
    }
    
    public static IntComparator asIntComparator(final Comparator<? super Integer> c) {
        if (c == null || c instanceof IntComparator) {
            return (IntComparator)c;
        }
        return (IntComparator)new IntComparators.IntComparators$1((Comparator)c);
    }
    
    static {
        NATURAL_COMPARATOR = new NaturalImplicitComparator();
        OPPOSITE_COMPARATOR = new OppositeImplicitComparator();
    }
    
    protected static class NaturalImplicitComparator implements IntComparator, Serializable
    {
        private static final long serialVersionUID = 1L;
        
        @Override
        public final int compare(final int a, final int b) {
            return Integer.compare(a, b);
        }
        
        @Override
        public IntComparator reversed() {
            return IntComparators.OPPOSITE_COMPARATOR;
        }
        
        private Object readResolve() {
            return IntComparators.NATURAL_COMPARATOR;
        }
    }
    
    protected static class OppositeImplicitComparator implements IntComparator, Serializable
    {
        private static final long serialVersionUID = 1L;
        
        @Override
        public final int compare(final int a, final int b) {
            return -Integer.compare(a, b);
        }
        
        @Override
        public IntComparator reversed() {
            return IntComparators.NATURAL_COMPARATOR;
        }
        
        private Object readResolve() {
            return IntComparators.OPPOSITE_COMPARATOR;
        }
    }
}
