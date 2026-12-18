package io.papermc.paper.configuration.type;

import io.papermc.paper.configuration.type.number.IntOr;
import java.lang.reflect.Type;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

public final class DespawnRange {
   public static final TypeSerializer<DespawnRange> SERIALIZER = new DespawnRange.Serializer();
   private final IntOr.Default horizontalLimit;
   private final IntOr.Default verticalLimit;
   private final boolean wasDefinedViaLongSyntax;
   private double preComputedHorizontalLimitSquared;
   private double preComputedHorizontalLimitSquaredOverVerticalLimitSquared;
   private int preComputedVanillaDefaultLimit;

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
      if (!this.horizontalLimit.isDefined() && !this.verticalLimit.isDefined()) {
         this.preComputedHorizontalLimitSquaredOverVerticalLimitSquared = 1.0;
      } else {
         this.preComputedHorizontalLimitSquaredOverVerticalLimitSquared = this.preComputedHorizontalLimitSquared
            / Math.pow(this.verticalLimit.or(defaultDistanceLimit), 2.0);
      }
   }

   public boolean shouldDespawn(DespawnRange.Shape shape, double dxSqr, double dySqr, double dzSqr, double dy) {
      return shape == DespawnRange.Shape.ELLIPSOID
         ? dxSqr + dzSqr + dySqr * this.preComputedHorizontalLimitSquaredOverVerticalLimitSquared > this.preComputedHorizontalLimitSquared
         : dxSqr + dzSqr > this.preComputedHorizontalLimitSquared || dy > this.verticalLimit.or(this.preComputedVanillaDefaultLimit);
   }

   public boolean wasDefinedViaLongSyntax() {
      return this.wasDefinedViaLongSyntax;
   }

   static final class Serializer implements TypeSerializer<DespawnRange> {
      public static final String HORIZONTAL = "horizontal";
      public static final String VERTICAL = "vertical";

      public DespawnRange deserialize(Type type, ConfigurationNode node) throws SerializationException {
         if (node.hasChild("horizontal") && node.hasChild("vertical")) {
            return new DespawnRange(node.node("horizontal").require(IntOr.Default.class), node.node("vertical").require(IntOr.Default.class), true);
         } else if (!node.hasChild("horizontal") && !node.hasChild("vertical")) {
            return new DespawnRange(node.require(IntOr.Default.class));
         } else {
            throw new SerializationException(node, DespawnRange.class, "Expected both horizontal and vertical despawn ranges to be defined");
         }
      }

      public void serialize(Type type, @Nullable DespawnRange despawnRange, ConfigurationNode node) throws SerializationException {
         if (despawnRange == null) {
            node.raw(null);
         } else {
            if (despawnRange.wasDefinedViaLongSyntax()) {
               node.node("horizontal").set(despawnRange.horizontalLimit);
               node.node("vertical").set(despawnRange.verticalLimit);
            } else {
               node.set(despawnRange.verticalLimit);
            }
         }
      }
   }

   public enum Shape {
      CYLINDER,
      ELLIPSOID;
   }
}
