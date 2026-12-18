// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import com.mojang.logging.LogUtils;
import java.util.function.Function;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.craftbukkit.CraftWorld;
import com.google.common.base.Preconditions;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import net.minecraft.nbt.CompoundTag;
import org.slf4j.Logger;
import org.bukkit.entity.EntitySnapshot;

public class CraftEntitySnapshot implements EntitySnapshot
{
    private static final Logger LOGGER;
    private final CompoundTag data;
    private final EntityType type;
    
    private CraftEntitySnapshot(final CompoundTag data, final EntityType type) {
        this.data = data;
        this.type = type;
    }
    
    @Override
    public EntityType getEntityType() {
        return this.type;
    }
    
    @Override
    public Entity createEntity(final World world) {
        final net.minecraft.world.entity.Entity internal = this.createInternal(world);
        return internal.getBukkitEntity();
    }
    
    @Override
    public Entity createEntity(final Location location) {
        Preconditions.checkArgument(location.getWorld() != null, (Object)"Location has no world");
        final net.minecraft.world.entity.Entity internal = this.createInternal(location.getWorld());
        internal.setPos(location.getX(), location.getY(), location.getZ());
        return location.getWorld().addEntity(internal.getBukkitEntity());
    }
    
    @Override
    public String getAsString() {
        return this.data.toString();
    }
    
    private net.minecraft.world.entity.Entity createInternal(final World world) {
        final Level level = ((CraftWorld)world).getHandle();
        net.minecraft.world.entity.Entity internal = net.minecraft.world.entity.EntityType.loadEntityRecursive(this.data, level, EntitySpawnReason.LOAD, EntityProcessor.NOP);
        if (internal == null) {
            internal = (net.minecraft.world.entity.Entity)CraftEntityType.bukkitToMinecraft(this.type).create(level, EntitySpawnReason.LOAD);
        }
        Preconditions.checkArgument(internal != null, (Object)"Error creating new entity.");
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "EntitySnapshot#createEntity", CraftEntitySnapshot.LOGGER)) {
            internal.load(TagValueInput.createGlobal(problemReporter, this.data));
        }
        return internal;
    }
    
    public CompoundTag getData() {
        return this.data;
    }
    
    public static CraftEntitySnapshot create(final CraftEntity entity) {
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "create@" + String.valueOf(entity.getUniqueId()), CraftEntitySnapshot.LOGGER)) {
            final TagValueOutput output = TagValueOutput.createWithContext(problemReporter, CraftRegistry.getMinecraftRegistry());
            if (!entity.getHandle().saveAsPassenger(output, false, false, false)) {
                final CraftEntitySnapshot craftEntitySnapshot = null;
                problemReporter.close();
                return craftEntitySnapshot;
            }
            return new CraftEntitySnapshot(output.buildResult(), entity.getType());
        }
    }
    
    public static CraftEntitySnapshot create(final CompoundTag tag, final EntityType type) {
        if (tag == null || tag.isEmpty() || type == null) {
            return null;
        }
        return new CraftEntitySnapshot(tag, type);
    }
    
    public static CraftEntitySnapshot create(final CompoundTag tag) {
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "create", CraftEntitySnapshot.LOGGER)) {
            final EntityType type = net.minecraft.world.entity.EntityType.by(TagValueInput.createGlobal(problemReporter, tag)).map((Function<? super net.minecraft.world.entity.EntityType<?>, ? extends EntityType>)CraftEntityType::minecraftToBukkit).orElse(null);
            return create(tag, type);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
