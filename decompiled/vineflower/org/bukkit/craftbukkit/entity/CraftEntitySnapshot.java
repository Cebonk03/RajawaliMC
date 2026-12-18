package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntitySnapshot;
import org.bukkit.entity.EntityType;
import org.slf4j.Logger;

public class CraftEntitySnapshot implements EntitySnapshot {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final CompoundTag data;
   private final EntityType type;

   private CraftEntitySnapshot(CompoundTag data, EntityType type) {
      this.data = data;
      this.type = type;
   }

   @Override
   public EntityType getEntityType() {
      return this.type;
   }

   @Override
   public Entity createEntity(World world) {
      net.minecraft.world.entity.Entity internal = this.createInternal(world);
      return internal.getBukkitEntity();
   }

   @Override
   public Entity createEntity(Location location) {
      Preconditions.checkArgument(location.getWorld() != null, "Location has no world");
      net.minecraft.world.entity.Entity internal = this.createInternal(location.getWorld());
      internal.setPos(location.getX(), location.getY(), location.getZ());
      return location.getWorld().addEntity(internal.getBukkitEntity());
   }

   @Override
   public String getAsString() {
      return this.data.toString();
   }

   private net.minecraft.world.entity.Entity createInternal(World world) {
      Level level = ((CraftWorld)world).getHandle();
      net.minecraft.world.entity.Entity internal = net.minecraft.world.entity.EntityType.loadEntityRecursive(
         this.data, level, EntitySpawnReason.LOAD, EntityProcessor.NOP
      );
      if (internal == null) {
         internal = CraftEntityType.bukkitToMinecraft(this.type).create(level, EntitySpawnReason.LOAD);
      }

      Preconditions.checkArgument(internal != null, "Error creating new entity.");

      try (ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "EntitySnapshot#createEntity", LOGGER)) {
         internal.load(TagValueInput.createGlobal(problemReporter, this.data));
      }

      return internal;
   }

   public CompoundTag getData() {
      return this.data;
   }

   public static CraftEntitySnapshot create(CraftEntity entity) {
      try (ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "create@" + entity.getUniqueId(), LOGGER)) {
         TagValueOutput output = TagValueOutput.createWithContext(problemReporter, CraftRegistry.getMinecraftRegistry());
         return !entity.getHandle().saveAsPassenger(output, false, false, false) ? null : new CraftEntitySnapshot(output.buildResult(), entity.getType());
      }
   }

   public static CraftEntitySnapshot create(CompoundTag tag, EntityType type) {
      return tag != null && !tag.isEmpty() && type != null ? new CraftEntitySnapshot(tag, type) : null;
   }

   public static CraftEntitySnapshot create(CompoundTag tag) {
      try (ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "create", LOGGER)) {
         EntityType type = net.minecraft.world.entity.EntityType.by(TagValueInput.createGlobal(problemReporter, tag))
            .map(CraftEntityType::minecraftToBukkit)
            .orElse(null);
         return create(tag, type);
      }
   }
}
