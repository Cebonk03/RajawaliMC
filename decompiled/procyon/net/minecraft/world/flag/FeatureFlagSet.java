// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.flag;

import it.unimi.dsi.fastutil.HashCommon;
import java.util.Iterator;
import java.util.Arrays;
import java.util.Collection;

public final class FeatureFlagSet
{
    private static final FeatureFlagSet EMPTY;
    public static final int MAX_CONTAINER_SIZE = 64;
    private final FeatureFlagUniverse universe;
    private final long mask;
    
    private FeatureFlagSet(final FeatureFlagUniverse universe, final long mask) {
        this.universe = universe;
        this.mask = mask;
    }
    
    static FeatureFlagSet create(final FeatureFlagUniverse universe, final Collection<FeatureFlag> flags) {
        if (flags.isEmpty()) {
            return FeatureFlagSet.EMPTY;
        }
        final long l = computeMask(universe, 0L, flags);
        return new FeatureFlagSet(universe, l);
    }
    
    public static FeatureFlagSet of() {
        return FeatureFlagSet.EMPTY;
    }
    
    public static FeatureFlagSet of(final FeatureFlag flag) {
        return new FeatureFlagSet(flag.universe, flag.mask);
    }
    
    public static FeatureFlagSet of(final FeatureFlag flag, final FeatureFlag... others) {
        final long l = (others.length == 0) ? flag.mask : computeMask(flag.universe, flag.mask, Arrays.asList(others));
        return new FeatureFlagSet(flag.universe, l);
    }
    
    private static long computeMask(final FeatureFlagUniverse universe, long mask, final Iterable<FeatureFlag> flags) {
        for (final FeatureFlag featureFlag : flags) {
            if (universe != featureFlag.universe) {
                throw new IllegalStateException("Mismatched feature universe, expected '" + String.valueOf(universe) + "', but got '" + String.valueOf(featureFlag.universe));
            }
            mask |= featureFlag.mask;
        }
        return mask;
    }
    
    public boolean contains(final FeatureFlag flag) {
        return this.universe == flag.universe && (this.mask & flag.mask) != 0x0L;
    }
    
    public boolean isEmpty() {
        return this.equals(FeatureFlagSet.EMPTY);
    }
    
    public boolean isSubsetOf(final FeatureFlagSet set) {
        return this.universe == null || (this.universe == set.universe && (this.mask & ~set.mask) == 0x0L);
    }
    
    public boolean intersects(final FeatureFlagSet set) {
        return this.universe != null && set.universe != null && this.universe == set.universe && (this.mask & set.mask) != 0x0L;
    }
    
    public FeatureFlagSet join(final FeatureFlagSet other) {
        if (this.universe == null) {
            return other;
        }
        if (other.universe == null) {
            return this;
        }
        if (this.universe != other.universe) {
            throw new IllegalArgumentException("Mismatched set elements: '" + String.valueOf(this.universe) + "' != '" + String.valueOf(other.universe));
        }
        return new FeatureFlagSet(this.universe, this.mask | other.mask);
    }
    
    public FeatureFlagSet subtract(final FeatureFlagSet other) {
        if (this.universe == null || other.universe == null) {
            return this;
        }
        if (this.universe != other.universe) {
            throw new IllegalArgumentException("Mismatched set elements: '" + String.valueOf(this.universe) + "' != '" + String.valueOf(other.universe));
        }
        final long l = this.mask & ~other.mask;
        return (l == 0L) ? FeatureFlagSet.EMPTY : new FeatureFlagSet(this.universe, l);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final FeatureFlagSet featureFlagSet) {
                if (this.universe == featureFlagSet.universe && this.mask == featureFlagSet.mask) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return (int)HashCommon.mix(this.mask);
    }
    
    static {
        EMPTY = new FeatureFlagSet(null, 0L);
    }
}
