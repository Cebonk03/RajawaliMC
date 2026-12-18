/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.type;

import io.papermc.paper.configuration.type.number.IntOr;
import java.lang.reflect.Type;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

public final class DespawnRange {
    public static final TypeSerializer<DespawnRange> SERIALIZER = new Serializer();
    private final IntOr.Default horizontalLimit;
    private final IntOr.Default verticalLimit;
    private final boolean wasDefinedViaLongSyntax;
    private double preComputedHorizontalLimitSquared;
    private double preComputedHorizontalLimitSquaredOverVerticalLimitSquared;
    private int preComputedVanillaDefaultLimit;
    private static transient /* synthetic */ String tGlJXgJcWs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DespawnRange(IntOr.Default generalLimit) {
        this(generalLimit, generalLimit, false);
    }

    public DespawnRange(IntOr.Default horizontalLimit, IntOr.Default verticalLimit, boolean wasDefinedViaLongSyntax) {
        this.horizontalLimit = horizontalLimit;
        this.verticalLimit = verticalLimit;
        this.wasDefinedViaLongSyntax = wasDefinedViaLongSyntax;
    }

    public void preComputed(int defaultDistanceLimit, String identifier) throws SerializationException {
        if (this.verticalLimit.or(defaultDistanceLimit) <= 0) {
            throw new SerializationException("Vertical limit must be greater than 0 for " + identifier);
        }
        if (this.horizontalLimit.or(defaultDistanceLimit) <= 0) {
            throw new SerializationException("Horizontal limit must be greater than 0 for " + identifier);
        }
        this.preComputedVanillaDefaultLimit = defaultDistanceLimit;
        this.preComputedHorizontalLimitSquared = Math.pow(this.horizontalLimit.or(defaultDistanceLimit), 2.0);
        this.preComputedHorizontalLimitSquaredOverVerticalLimitSquared = !this.horizontalLimit.isDefined() && !this.verticalLimit.isDefined() ? 1.0 : this.preComputedHorizontalLimitSquared / Math.pow(this.verticalLimit.or(defaultDistanceLimit), 2.0);
    }

    public boolean shouldDespawn(Shape shape, double dxSqr, double dySqr, double dzSqr, double dy) {
        if (shape == Shape.ELLIPSOID) {
            return dxSqr + dzSqr + dySqr * this.preComputedHorizontalLimitSquaredOverVerticalLimitSquared > this.preComputedHorizontalLimitSquared;
        }
        return dxSqr + dzSqr > this.preComputedHorizontalLimitSquared || dy > (double)this.verticalLimit.or(this.preComputedVanillaDefaultLimit);
    }

    public boolean wasDefinedViaLongSyntax() {
        return this.wasDefinedViaLongSyntax;
    }

    public static enum Shape {
        CYLINDER,
        ELLIPSOID;

    }

    static final class Serializer
    implements TypeSerializer<DespawnRange> {
        public static final String HORIZONTAL = "horizontal";
        public static final String VERTICAL = "vertical";
        private static transient /* synthetic */ String FnlHvzsWXl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        Serializer() {
        }

        @Override
        public DespawnRange deserialize(Type type, ConfigurationNode node) throws SerializationException {
            if (node.hasChild(HORIZONTAL) && node.hasChild(VERTICAL)) {
                return new DespawnRange(node.node(HORIZONTAL).require(IntOr.Default.class), node.node(VERTICAL).require(IntOr.Default.class), true);
            }
            if (node.hasChild(HORIZONTAL) || node.hasChild(VERTICAL)) {
                throw new SerializationException(node, (Type)((Object)DespawnRange.class), "Expected both horizontal and vertical despawn ranges to be defined");
            }
            return new DespawnRange(node.require(IntOr.Default.class));
        }

        @Override
        public void serialize(Type type, @Nullable DespawnRange despawnRange, ConfigurationNode node) throws SerializationException {
            if (despawnRange == null) {
                node.raw(null);
                return;
            }
            if (despawnRange.wasDefinedViaLongSyntax()) {
                node.node(HORIZONTAL).set(despawnRange.horizontalLimit);
                node.node(VERTICAL).set(despawnRange.verticalLimit);
            } else {
                node.set(despawnRange.verticalLimit);
            }
        }
    }
}

