// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import java.util.Optional;
import java.util.List;
import java.util.stream.IntStream;
import it.unimi.dsi.fastutil.ints.IntImmutableList;
import ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess;

public final class IntegerProperty extends Property<Integer> implements PropertyAccess<Integer>
{
    private final IntImmutableList values;
    public final int min;
    public final int max;
    
    @Override
    public final int moonrise$getIdFor(final Integer value) {
        final int val = value;
        final int ret = val - this.min;
        return ret | this.max - ret >> 31;
    }
    
    private void init() {
        final int min = this.min;
        final int max = this.max;
        final Integer[] byId = new Integer[max - min + 1];
        for (int i = min; i <= max; ++i) {
            byId[i - min] = i;
        }
        this.moonrise$setById(byId);
    }
    
    private IntegerProperty(final String name, final int min, final int max) {
        super(name, Integer.class);
        if (min < 0) {
            throw new IllegalArgumentException("Min value of " + name + " must be 0 or greater");
        }
        if (max <= min) {
            throw new IllegalArgumentException("Max value of " + name + " must be greater than min (" + min);
        }
        this.min = min;
        this.max = max;
        this.values = IntImmutableList.toList(IntStream.range(min, max + 1));
        this.init();
    }
    
    @Override
    public List<Integer> getPossibleValues() {
        return this.values;
    }
    
    public boolean equals_unused(final Object other) {
        if (this != other) {
            if (other instanceof final IntegerProperty integerProperty) {
                if (super.equals(other) && this.values.equals(integerProperty.values)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int generateHashCode() {
        return 31 * super.generateHashCode() + this.values.hashCode();
    }
    
    public static IntegerProperty create(final String name, final int min, final int max) {
        return new IntegerProperty(name, min, max);
    }
    
    @Override
    public Optional<Integer> getValue(final String value) {
        try {
            final int i = Integer.parseInt(value);
            return (i >= this.min && i <= this.max) ? Optional.of(i) : Optional.empty();
        }
        catch (final NumberFormatException var3) {
            return Optional.empty();
        }
    }
    
    @Override
    public String getName(final Integer value) {
        return value.toString();
    }
    
    @Override
    public int getInternalIndex(final Integer value) {
        return (value <= this.max) ? (value - this.min) : -1;
    }
}
