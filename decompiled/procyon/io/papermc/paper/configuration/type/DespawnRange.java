// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type;

import org.spongepowered.configurate.ConfigurationNode;
import java.lang.reflect.Type;
import org.spongepowered.configurate.serialize.SerializationException;
import io.papermc.paper.configuration.type.number.IntOr;
import org.spongepowered.configurate.serialize.TypeSerializer;

public final class DespawnRange
{
    public static final TypeSerializer<DespawnRange> SERIALIZER;
    private final IntOr.Default horizontalLimit;
    private final IntOr.Default verticalLimit;
    private final boolean wasDefinedViaLongSyntax;
    private double preComputedHorizontalLimitSquared;
    private double preComputedHorizontalLimitSquaredOverVerticalLimitSquared;
    private int preComputedVanillaDefaultLimit;
    
    public DespawnRange(final IntOr.Default generalLimit) {
        this(generalLimit, generalLimit, false);
    }
    
    public DespawnRange(final IntOr.Default horizontalLimit, final IntOr.Default verticalLimit, final boolean wasDefinedViaLongSyntax) {
        this.horizontalLimit = horizontalLimit;
        this.verticalLimit = verticalLimit;
        this.wasDefinedViaLongSyntax = wasDefinedViaLongSyntax;
    }
    
    public void preComputed(final int defaultDistanceLimit, final String identifier) throws SerializationException {
        if (this.verticalLimit.or(defaultDistanceLimit) <= 0) {
            throw new SerializationException("Vertical limit must be greater than 0 for " + identifier);
        }
        if (this.horizontalLimit.or(defaultDistanceLimit) <= 0) {
            throw new SerializationException("Horizontal limit must be greater than 0 for " + identifier);
        }
        this.preComputedVanillaDefaultLimit = defaultDistanceLimit;
        this.preComputedHorizontalLimitSquared = Math.pow(this.horizontalLimit.or(defaultDistanceLimit), 2.0);
        if (!this.horizontalLimit.isDefined() && !this.verticalLimit.isDefined()) {
            this.preComputedHorizontalLimitSquaredOverVerticalLimitSquared = 1.0;
        }
        else {
            this.preComputedHorizontalLimitSquaredOverVerticalLimitSquared = this.preComputedHorizontalLimitSquared / Math.pow(this.verticalLimit.or(defaultDistanceLimit), 2.0);
        }
    }
    
    public boolean shouldDespawn(final Shape shape, final double dxSqr, final double dySqr, final double dzSqr, final double dy) {
        if (shape == Shape.ELLIPSOID) {
            return dxSqr + dzSqr + dySqr * this.preComputedHorizontalLimitSquaredOverVerticalLimitSquared > this.preComputedHorizontalLimitSquared;
        }
        return dxSqr + dzSqr > this.preComputedHorizontalLimitSquared || dy > this.verticalLimit.or(this.preComputedVanillaDefaultLimit);
    }
    
    public boolean wasDefinedViaLongSyntax() {
        return this.wasDefinedViaLongSyntax;
    }
    
    static {
        SERIALIZER = (TypeSerializer)new Serializer();
    }
    
    public enum Shape
    {
        CYLINDER, 
        ELLIPSOID;
    }
    
    static final class Serializer implements TypeSerializer<DespawnRange>
    {
        public static final String HORIZONTAL = "horizontal";
        public static final String VERTICAL = "vertical";
        
        public DespawnRange deserialize(final Type type, final ConfigurationNode node) throws SerializationException {
            if (node.hasChild(new Object[] { "horizontal" }) && node.hasChild(new Object[] { "vertical" })) {
                return new DespawnRange((IntOr.Default)node.node(new Object[] { "horizontal" }).require((Class)IntOr.Default.class), (IntOr.Default)node.node(new Object[] { "vertical" }).require((Class)IntOr.Default.class), true);
            }
            if (node.hasChild(new Object[] { "horizontal" }) || node.hasChild(new Object[] { "vertical" })) {
                throw new SerializationException(node, (Type)DespawnRange.class, "Expected both horizontal and vertical despawn ranges to be defined");
            }
            return new DespawnRange((IntOr.Default)node.require((Class)IntOr.Default.class));
        }
        
        public void serialize(final Type type, final DespawnRange despawnRange, final ConfigurationNode node) throws SerializationException {
            if (despawnRange == null) {
                node.raw((Object)null);
                return;
            }
            if (despawnRange.wasDefinedViaLongSyntax()) {
                node.node(new Object[] { "horizontal" }).set((Object)despawnRange.horizontalLimit);
                node.node(new Object[] { "vertical" }).set((Object)despawnRange.verticalLimit);
            }
            else {
                node.set((Object)despawnRange.verticalLimit);
            }
        }
    }
}
