// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.math;

import java.math.RoundingMode;
import java.math.BigInteger;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class MathPreconditions
{
    @CanIgnoreReturnValue
    static int checkPositive(final String role, final int x) {
        if (x <= 0) {
            throw new IllegalArgumentException(role + " (" + x + ") must be > 0");
        }
        return x;
    }
    
    @CanIgnoreReturnValue
    static long checkPositive(final String role, final long x) {
        if (x <= 0L) {
            throw new IllegalArgumentException(role + " (" + x + ") must be > 0");
        }
        return x;
    }
    
    @CanIgnoreReturnValue
    static BigInteger checkPositive(final String role, final BigInteger x) {
        if (x.signum() <= 0) {
            throw new IllegalArgumentException(role + " (" + x + ") must be > 0");
        }
        return x;
    }
    
    @CanIgnoreReturnValue
    static int checkNonNegative(final String role, final int x) {
        if (x < 0) {
            throw new IllegalArgumentException(role + " (" + x + ") must be >= 0");
        }
        return x;
    }
    
    @CanIgnoreReturnValue
    static long checkNonNegative(final String role, final long x) {
        if (x < 0L) {
            throw new IllegalArgumentException(role + " (" + x + ") must be >= 0");
        }
        return x;
    }
    
    @CanIgnoreReturnValue
    static BigInteger checkNonNegative(final String role, final BigInteger x) {
        if (x.signum() < 0) {
            throw new IllegalArgumentException(role + " (" + x + ") must be >= 0");
        }
        return x;
    }
    
    @CanIgnoreReturnValue
    static double checkNonNegative(final String role, final double x) {
        if (x < 0.0) {
            throw new IllegalArgumentException(role + " (" + x + ") must be >= 0");
        }
        return x;
    }
    
    static void checkRoundingUnnecessary(final boolean condition) {
        if (!condition) {
            throw new ArithmeticException("mode was UNNECESSARY, but rounding was necessary");
        }
    }
    
    static void checkInRangeForRoundingInputs(final boolean condition, final double input, final RoundingMode mode) {
        if (!condition) {
            throw new ArithmeticException("rounded value is out of range for input " + input + " and rounding mode " + mode);
        }
    }
    
    static void checkNoOverflow(final boolean condition, final String methodName, final int a, final int b) {
        if (!condition) {
            throw new ArithmeticException("overflow: " + methodName + "(" + a + ", " + b + ")");
        }
    }
    
    static void checkNoOverflow(final boolean condition, final String methodName, final long a, final long b) {
        if (!condition) {
            throw new ArithmeticException("overflow: " + methodName + "(" + a + ", " + b + ")");
        }
    }
    
    private MathPreconditions() {
    }
}
