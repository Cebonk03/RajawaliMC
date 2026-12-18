package org.bukkit.craftbukkit.entity;

import io.papermc.paper.entity.PaperLeashable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.bukkit.Material;
import org.bukkit.TreeSpecies;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.entity.Boat;

public abstract class CraftBoat extends CraftVehicle implements Boat, PaperLeashable {
   public CraftBoat(CraftServer server, AbstractBoat entity) {
      super(server, entity);
   }

   public AbstractBoat getHandle() {
      return (AbstractBoat)super.entity;
   }

   @Override
   public TreeSpecies getWoodType() {
      return getTreeSpecies(this.getHandle().getType());
   }

   @Override
   public void setWoodType(TreeSpecies species) {
      throw new UnsupportedOperationException("Not supported - you must spawn a new entity to change boat type.");
   }

   @Override
   public Boat.Type getBoatType() {
      return boatTypeFromNms(this.getHandle().getType());
   }

   @Override
   public void setBoatType(Boat.Type type) {
      throw new UnsupportedOperationException("Not supported - you must spawn a new entity to change boat type.");
   }

   @Override
   public double getMaxSpeed() {
      return this.getHandle().maxSpeed;
   }

   @Override
   public void setMaxSpeed(double speed) {
      if (speed >= 0.0) {
         this.getHandle().maxSpeed = speed;
      }
   }

   @Override
   public double getOccupiedDeceleration() {
      return this.getHandle().occupiedDeceleration;
   }

   @Override
   public void setOccupiedDeceleration(double speed) {
      if (speed >= 0.0) {
         this.getHandle().occupiedDeceleration = speed;
      }
   }

   @Override
   public double getUnoccupiedDeceleration() {
      return this.getHandle().unoccupiedDeceleration;
   }

   @Override
   public void setUnoccupiedDeceleration(double speed) {
      this.getHandle().unoccupiedDeceleration = speed;
   }

   @Override
   public boolean getWorkOnLand() {
      return this.getHandle().landBoats;
   }

   @Override
   public void setWorkOnLand(boolean workOnLand) {
      this.getHandle().landBoats = workOnLand;
   }

   @Override
   public Material getBoatMaterial() {
      return CraftMagicNumbers.getMaterial(this.getHandle().getDropItem());
   }

   @Override
   public Boat.Status getStatus() {
      AbstractBoat handle = this.getHandle();
      if (handle.status == null) {
         return handle.valid ? boatStatusFromNms(handle.getStatus()) : Boat.Status.NOT_IN_WORLD;
      } else {
         return boatStatusFromNms(this.getHandle().status);
      }
   }

   public static Boat.Type boatTypeFromNms(EntityType<?> boatType) {
      if (boatType == EntityType.OAK_BOAT || boatType == EntityType.OAK_CHEST_BOAT) {
         return Boat.Type.OAK;
      } else if (boatType == EntityType.BIRCH_BOAT || boatType == EntityType.BIRCH_CHEST_BOAT) {
         return Boat.Type.BIRCH;
      } else if (boatType == EntityType.ACACIA_BOAT || boatType == EntityType.ACACIA_CHEST_BOAT) {
         return Boat.Type.ACACIA;
      } else if (boatType == EntityType.CHERRY_BOAT || boatType == EntityType.CHERRY_CHEST_BOAT) {
         return Boat.Type.CHERRY;
      } else if (boatType == EntityType.JUNGLE_BOAT || boatType == EntityType.JUNGLE_CHEST_BOAT) {
         return Boat.Type.JUNGLE;
      } else if (boatType == EntityType.SPRUCE_BOAT || boatType == EntityType.SPRUCE_CHEST_BOAT) {
         return Boat.Type.SPRUCE;
      } else if (boatType == EntityType.DARK_OAK_BOAT || boatType == EntityType.DARK_OAK_CHEST_BOAT) {
         return Boat.Type.DARK_OAK;
      } else if (boatType == EntityType.MANGROVE_BOAT || boatType == EntityType.MANGROVE_CHEST_BOAT) {
         return Boat.Type.MANGROVE;
      } else if (boatType != EntityType.BAMBOO_RAFT && boatType != EntityType.BAMBOO_CHEST_RAFT) {
         throw new EnumConstantNotPresentException(Boat.Type.class, boatType.toString());
      } else {
         return Boat.Type.BAMBOO;
      }
   }

   public static Boat.Status boatStatusFromNms(AbstractBoat.Status enumStatus) {
      return switch (enumStatus) {
         case IN_AIR -> Boat.Status.IN_AIR;
         case ON_LAND -> Boat.Status.ON_LAND;
         case UNDER_WATER -> Boat.Status.UNDER_WATER;
         case UNDER_FLOWING_WATER -> Boat.Status.UNDER_FLOWING_WATER;
         case IN_WATER -> Boat.Status.IN_WATER;
         default -> throw new EnumConstantNotPresentException(Boat.Status.class, enumStatus.name());
      };
   }

   @Deprecated
   public static TreeSpecies getTreeSpecies(EntityType<?> boatType) {
      if (boatType == EntityType.SPRUCE_BOAT || boatType == EntityType.SPRUCE_CHEST_BOAT) {
         return TreeSpecies.REDWOOD;
      } else if (boatType == EntityType.BIRCH_BOAT || boatType == EntityType.BIRCH_CHEST_BOAT) {
         return TreeSpecies.BIRCH;
      } else if (boatType == EntityType.JUNGLE_BOAT || boatType == EntityType.JUNGLE_CHEST_BOAT) {
         return TreeSpecies.JUNGLE;
      } else if (boatType == EntityType.ACACIA_BOAT || boatType == EntityType.ACACIA_CHEST_BOAT) {
         return TreeSpecies.ACACIA;
      } else {
         return boatType != EntityType.DARK_OAK_BOAT && boatType != EntityType.DARK_OAK_CHEST_BOAT ? TreeSpecies.GENERIC : TreeSpecies.DARK_OAK;
      }
   }
}
