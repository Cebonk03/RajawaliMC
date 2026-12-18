// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.entity.Player;
import java.util.function.Predicate;
import org.bukkit.entity.LivingEntity;
import java.util.Collection;
import org.bukkit.entity.Entity;
import io.papermc.paper.math.Rotation;
import org.jetbrains.annotations.Contract;
import org.bukkit.util.NumberConversions;
import org.bukkit.util.Vector;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import java.lang.ref.WeakReference;
import java.lang.ref.Reference;
import io.papermc.paper.math.FinePosition;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

public class Location implements Cloneable, ConfigurationSerializable, FinePosition
{
    private Reference<World> world;
    private double x;
    private double y;
    private double z;
    private float pitch;
    private float yaw;
    
    public Location(@UndefinedNullability final World world, final double x, final double y, final double z) {
        this(world, x, y, z, 0.0f, 0.0f);
    }
    
    public Location(@UndefinedNullability final World world, final double x, final double y, final double z, final float yaw, final float pitch) {
        if (world != null) {
            this.world = new WeakReference<World>(world);
        }
        this.x = x;
        this.y = y;
        this.z = z;
        this.pitch = pitch;
        this.yaw = yaw;
    }
    
    public void setWorld(@Nullable final World world) {
        this.world = ((world == null) ? null : new WeakReference<World>(world));
    }
    
    public boolean isWorldLoaded() {
        if (this.world == null) {
            return false;
        }
        final World world = this.world.get();
        return world != null && world.equals(Bukkit.getWorld(world.getUID()));
    }
    
    @UndefinedNullability
    public World getWorld() {
        if (this.world == null) {
            return null;
        }
        final World world = this.world.get();
        Preconditions.checkArgument(world != null, (Object)"World unloaded");
        return world;
    }
    
    @NotNull
    public Chunk getChunk() {
        return this.getWorld().getChunkAt(this);
    }
    
    @NotNull
    public Block getBlock() {
        return this.getWorld().getBlockAt(this);
    }
    
    public void setX(final double x) {
        this.x = x;
    }
    
    public double getX() {
        return this.x;
    }
    
    public int getBlockX() {
        return locToBlock(this.x);
    }
    
    public void setY(final double y) {
        this.y = y;
    }
    
    public double getY() {
        return this.y;
    }
    
    public int getBlockY() {
        return locToBlock(this.y);
    }
    
    public void setZ(final double z) {
        this.z = z;
    }
    
    public double getZ() {
        return this.z;
    }
    
    public int getBlockZ() {
        return locToBlock(this.z);
    }
    
    public void setYaw(final float yaw) {
        this.yaw = yaw;
    }
    
    public float getYaw() {
        return this.yaw;
    }
    
    public void setPitch(final float pitch) {
        this.pitch = pitch;
    }
    
    public float getPitch() {
        return this.pitch;
    }
    
    @NotNull
    public Vector getDirection() {
        final Vector vector = new Vector();
        final double rotX = this.getYaw();
        final double rotY = this.getPitch();
        vector.setY(-Math.sin(Math.toRadians(rotY)));
        final double xz = Math.cos(Math.toRadians(rotY));
        vector.setX(-xz * Math.sin(Math.toRadians(rotX)));
        vector.setZ(xz * Math.cos(Math.toRadians(rotX)));
        return vector;
    }
    
    @NotNull
    public Location setDirection(@NotNull final Vector vector) {
        final double _2PI = 6.283185307179586;
        final double x = vector.getX();
        final double z = vector.getZ();
        if (x == 0.0 && z == 0.0) {
            this.pitch = ((vector.getY() > 0.0) ? -90.0f : 90.0f);
            return this;
        }
        final double theta = Math.atan2(-x, z);
        this.yaw = (float)Math.toDegrees((theta + 6.283185307179586) % 6.283185307179586);
        final double x2 = NumberConversions.square(x);
        final double z2 = NumberConversions.square(z);
        final double xz = Math.sqrt(x2 + z2);
        this.pitch = (float)Math.toDegrees(Math.atan(-vector.getY() / xz));
        return this;
    }
    
    @NotNull
    public Location add(@NotNull final Location vec) {
        if (vec == null || vec.getWorld() != this.getWorld()) {
            throw new IllegalArgumentException("Cannot add Locations of differing worlds");
        }
        this.x += vec.x;
        this.y += vec.y;
        this.z += vec.z;
        return this;
    }
    
    @NotNull
    public Location add(@NotNull final Vector vec) {
        this.x += vec.getX();
        this.y += vec.getY();
        this.z += vec.getZ();
        return this;
    }
    
    @NotNull
    public Location add(final double x, final double y, final double z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }
    
    @NotNull
    @Contract(value = "_,_ -> this", mutates = "this")
    public Location addRotation(final float yaw, final float pitch) {
        this.yaw += yaw;
        this.pitch += pitch;
        return this;
    }
    
    @NotNull
    @Contract(value = "_ -> this", mutates = "this")
    public Location addRotation(@NotNull final Rotation rotation) {
        return this.addRotation(rotation.yaw(), rotation.pitch());
    }
    
    @NotNull
    @Contract(value = " -> new", pure = true)
    public Rotation getRotation() {
        return Rotation.rotation(this.yaw, this.pitch);
    }
    
    @NotNull
    public Location subtract(@NotNull final Location vec) {
        if (vec == null || vec.getWorld() != this.getWorld()) {
            throw new IllegalArgumentException("Cannot add Locations of differing worlds");
        }
        this.x -= vec.x;
        this.y -= vec.y;
        this.z -= vec.z;
        return this;
    }
    
    @NotNull
    public Location subtract(@NotNull final Vector vec) {
        this.x -= vec.getX();
        this.y -= vec.getY();
        this.z -= vec.getZ();
        return this;
    }
    
    @NotNull
    public Location subtract(final double x, final double y, final double z) {
        this.x -= x;
        this.y -= y;
        this.z -= z;
        return this;
    }
    
    @NotNull
    @Contract(value = "_,_ -> this", mutates = "this")
    public Location subtractRotation(final float yaw, final float pitch) {
        this.yaw -= yaw;
        this.pitch -= pitch;
        return this;
    }
    
    @NotNull
    @Contract(value = "_ -> this", mutates = "this")
    public Location subtractRotation(@NotNull final Rotation rotation) {
        return this.subtractRotation(rotation.yaw(), rotation.pitch());
    }
    
    public double length() {
        return Math.sqrt(NumberConversions.square(this.x) + NumberConversions.square(this.y) + NumberConversions.square(this.z));
    }
    
    public double lengthSquared() {
        return NumberConversions.square(this.x) + NumberConversions.square(this.y) + NumberConversions.square(this.z);
    }
    
    public double distance(@NotNull final Location o) {
        return Math.sqrt(this.distanceSquared(o));
    }
    
    public double distanceSquared(@NotNull final Location o) {
        if (o == null) {
            throw new IllegalArgumentException("Cannot measure distance to a null location");
        }
        if (o.getWorld() == null || this.getWorld() == null) {
            throw new IllegalArgumentException("Cannot measure distance to a null world");
        }
        if (o.getWorld() != this.getWorld()) {
            throw new IllegalArgumentException("Cannot measure distance between " + this.getWorld().getName() + " and " + o.getWorld().getName());
        }
        return NumberConversions.square(this.x - o.x) + NumberConversions.square(this.y - o.y) + NumberConversions.square(this.z - o.z);
    }
    
    @NotNull
    public Location multiply(final double m) {
        this.x *= m;
        this.y *= m;
        this.z *= m;
        return this;
    }
    
    @NotNull
    public Location zero() {
        this.x = 0.0;
        this.y = 0.0;
        this.z = 0.0;
        return this;
    }
    
    public boolean isChunkLoaded() {
        return this.getWorld().isChunkLoaded(locToBlock(this.x) >> 4, locToBlock(this.z) >> 4);
    }
    
    public boolean isGenerated() {
        final World world = this.getWorld();
        Preconditions.checkNotNull(world, (Object)"Location has no world!");
        return world.isChunkGenerated(locToBlock(this.x) >> 4, locToBlock(this.z) >> 4);
    }
    
    @NotNull
    public Location set(final double x, final double y, final double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }
    
    @NotNull
    @Contract(value = "_,_ -> this", mutates = "this")
    public Location setRotation(final float yaw, final float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
        return this;
    }
    
    @NotNull
    @Contract(value = "_ -> this", mutates = "this")
    public Location setRotation(@NotNull final Rotation rotation) {
        return this.setRotation(rotation.yaw(), rotation.pitch());
    }
    
    @NotNull
    public Location add(@NotNull final Location base, final double x, final double y, final double z) {
        return this.set(base.x + x, base.y + y, base.z + z);
    }
    
    @NotNull
    public Location subtract(@NotNull final Location base, final double x, final double y, final double z) {
        return this.set(base.x - x, base.y - y, base.z - z);
    }
    
    @NotNull
    public Location toBlockLocation() {
        final Location blockLoc = this.clone();
        blockLoc.setX(this.getBlockX());
        blockLoc.setY(this.getBlockY());
        blockLoc.setZ(this.getBlockZ());
        return blockLoc;
    }
    
    @Deprecated(since = "1.18.1")
    public long toBlockKey() {
        return Block.getBlockKey(this.getBlockX(), this.getBlockY(), this.getBlockZ());
    }
    
    @NotNull
    public Location toCenterLocation() {
        final Location centerLoc = this.clone();
        centerLoc.setX(this.getBlockX() + 0.5);
        centerLoc.setY(this.getBlockY() + 0.5);
        centerLoc.setZ(this.getBlockZ() + 0.5);
        return centerLoc;
    }
    
    @NotNull
    public Location toHighestLocation() {
        return this.toHighestLocation(HeightMap.WORLD_SURFACE);
    }
    
    @NotNull
    public Location toHighestLocation(@NotNull final HeightMap heightMap) {
        final Location ret = this.clone();
        ret.setY(this.getWorld().getHighestBlockYAt(this, heightMap));
        return ret;
    }
    
    public boolean createExplosion(final float power) {
        return this.getWorld().createExplosion(this, power);
    }
    
    public boolean createExplosion(final float power, final boolean setFire) {
        return this.getWorld().createExplosion(this, power, setFire);
    }
    
    public boolean createExplosion(final float power, final boolean setFire, final boolean breakBlocks) {
        return this.getWorld().createExplosion(this, power, setFire, breakBlocks);
    }
    
    public boolean createExplosion(@Nullable final Entity source, final float power) {
        return this.getWorld().createExplosion(source, this, power, true, true);
    }
    
    public boolean createExplosion(@Nullable final Entity source, final float power, final boolean setFire) {
        return this.getWorld().createExplosion(source, this, power, setFire, true);
    }
    
    public boolean createExplosion(@Nullable final Entity source, final float power, final boolean setFire, final boolean breakBlocks) {
        return this.getWorld().createExplosion(source, this, power, setFire, breakBlocks);
    }
    
    @NotNull
    public Collection<Entity> getNearbyEntities(final double x, final double y, final double z) {
        final World world = this.getWorld();
        if (world == null) {
            throw new IllegalArgumentException("Location has no world");
        }
        return world.getNearbyEntities(this, x, y, z);
    }
    
    @NotNull
    public Collection<LivingEntity> getNearbyLivingEntities(final double radius) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, radius, radius, radius);
    }
    
    @NotNull
    public Collection<LivingEntity> getNearbyLivingEntities(final double xzRadius, final double yRadius) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, xzRadius, yRadius, xzRadius);
    }
    
    @NotNull
    public Collection<LivingEntity> getNearbyLivingEntities(final double xRadius, final double yRadius, final double zRadius) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, xRadius, yRadius, zRadius);
    }
    
    @NotNull
    public Collection<LivingEntity> getNearbyLivingEntities(final double radius, @Nullable final Predicate<? super LivingEntity> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, radius, radius, radius, predicate);
    }
    
    @NotNull
    public Collection<LivingEntity> getNearbyLivingEntities(final double xzRadius, final double yRadius, @Nullable final Predicate<? super LivingEntity> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, xzRadius, yRadius, xzRadius, predicate);
    }
    
    @NotNull
    public Collection<LivingEntity> getNearbyLivingEntities(final double xRadius, final double yRadius, final double zRadius, @Nullable final Predicate<? super LivingEntity> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, xRadius, yRadius, zRadius, predicate);
    }
    
    @NotNull
    public Collection<Player> getNearbyPlayers(final double radius) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, radius, radius, radius);
    }
    
    @NotNull
    public Collection<Player> getNearbyPlayers(final double xzRadius, final double yRadius) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, xzRadius, yRadius, xzRadius);
    }
    
    @NotNull
    public Collection<Player> getNearbyPlayers(final double xRadius, final double yRadius, final double zRadius) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, xRadius, yRadius, zRadius);
    }
    
    @NotNull
    public Collection<Player> getNearbyPlayers(final double radius, @Nullable final Predicate<? super Player> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, radius, radius, radius, predicate);
    }
    
    @NotNull
    public Collection<Player> getNearbyPlayers(final double xzRadius, final double yRadius, @Nullable final Predicate<? super Player> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, xzRadius, yRadius, xzRadius, predicate);
    }
    
    @NotNull
    public Collection<Player> getNearbyPlayers(final double xRadius, final double yRadius, final double zRadius, @Nullable final Predicate<? super Player> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, xRadius, yRadius, zRadius, predicate);
    }
    
    @NotNull
    public <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, final double radius) {
        return this.getNearbyEntitiesByType(clazz, radius, radius, radius, (Predicate<? super T>)null);
    }
    
    @NotNull
    public <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, final double xzRadius, final double yRadius) {
        return this.getNearbyEntitiesByType(clazz, xzRadius, yRadius, xzRadius, (Predicate<? super T>)null);
    }
    
    @NotNull
    public <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, final double xRadius, final double yRadius, final double zRadius) {
        return this.getNearbyEntitiesByType(clazz, xRadius, yRadius, zRadius, (Predicate<? super T>)null);
    }
    
    @NotNull
    public <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, final double radius, @Nullable final Predicate<? super T> predicate) {
        return this.getNearbyEntitiesByType(clazz, radius, radius, radius, predicate);
    }
    
    @NotNull
    public <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, final double xzRadius, final double yRadius, @Nullable final Predicate<? super T> predicate) {
        return this.getNearbyEntitiesByType(clazz, xzRadius, yRadius, xzRadius, predicate);
    }
    
    @NotNull
    public <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, final double xRadius, final double yRadius, final double zRadius, @Nullable final Predicate<? super T> predicate) {
        final World world = this.getWorld();
        if (world == null) {
            throw new IllegalArgumentException("Location has no world");
        }
        return world.getNearbyEntitiesByType(clazz, this, xRadius, yRadius, zRadius, predicate);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final Location other = (Location)obj;
        final World world = (this.world == null) ? null : this.world.get();
        final World otherWorld = (other.world == null) ? null : other.world.get();
        return (world == otherWorld || (world != null && world.equals(otherWorld))) && Double.doubleToLongBits(this.x) == Double.doubleToLongBits(other.x) && Double.doubleToLongBits(this.y) == Double.doubleToLongBits(other.y) && Double.doubleToLongBits(this.z) == Double.doubleToLongBits(other.z) && Float.floatToIntBits(this.pitch) == Float.floatToIntBits(other.pitch) && Float.floatToIntBits(this.yaw) == Float.floatToIntBits(other.yaw);
    }
    
    @Override
    public int hashCode() {
        int hash = 3;
        final World world = (this.world == null) ? null : this.world.get();
        hash = 19 * hash + ((world != null) ? world.hashCode() : 0);
        hash = 19 * hash + (int)(Double.doubleToLongBits(this.x) ^ Double.doubleToLongBits(this.x) >>> 32);
        hash = 19 * hash + (int)(Double.doubleToLongBits(this.y) ^ Double.doubleToLongBits(this.y) >>> 32);
        hash = 19 * hash + (int)(Double.doubleToLongBits(this.z) ^ Double.doubleToLongBits(this.z) >>> 32);
        hash = 19 * hash + Float.floatToIntBits(this.pitch);
        hash = 19 * hash + Float.floatToIntBits(this.yaw);
        return hash;
    }
    
    @Override
    public String toString() {
        final World world = (this.world == null) ? null : this.world.get();
        return "Location{world=" + String.valueOf(world) + ",x=" + this.x + ",y=" + this.y + ",z=" + this.z + ",pitch=" + this.pitch + ",yaw=" + this.yaw;
    }
    
    @NotNull
    @Override
    public Vector toVector() {
        return new Vector(this.x, this.y, this.z);
    }
    
    @NotNull
    public Location copy() {
        return new Location((this.world == null) ? null : this.world.get(), this.x, this.y, this.z, this.yaw, this.pitch);
    }
    
    @NotNull
    public Location clone() {
        try {
            return (Location)super.clone();
        }
        catch (final CloneNotSupportedException e) {
            throw new Error(e);
        }
    }
    
    public void checkFinite() throws IllegalArgumentException {
        NumberConversions.checkFinite(this.x, "x not finite");
        NumberConversions.checkFinite(this.y, "y not finite");
        NumberConversions.checkFinite(this.z, "z not finite");
        NumberConversions.checkFinite(this.pitch, "pitch not finite");
        NumberConversions.checkFinite(this.yaw, "yaw not finite");
    }
    
    public static int locToBlock(final double loc) {
        return NumberConversions.floor(loc);
    }
    
    @NotNull
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> data = new HashMap<String, Object>();
        if (this.world != null) {
            data.put("world", this.getWorld().getName());
        }
        data.put("x", this.x);
        data.put("y", this.y);
        data.put("z", this.z);
        data.put("yaw", this.yaw);
        data.put("pitch", this.pitch);
        return data;
    }
    
    @NotNull
    public static Location deserialize(@NotNull final Map<String, Object> args) {
        World world = null;
        if (args.containsKey("world")) {
            world = Bukkit.getWorld(args.get("world"));
            if (world == null) {
                throw new IllegalArgumentException("unknown world");
            }
        }
        return new Location(world, NumberConversions.toDouble(args.get("x")), NumberConversions.toDouble(args.get("y")), NumberConversions.toDouble(args.get("z")), NumberConversions.toFloat(args.get("yaw")), NumberConversions.toFloat(args.get("pitch")));
    }
    
    public static float normalizeYaw(float yaw) {
        yaw %= 360.0f;
        if (yaw >= 180.0f) {
            yaw -= 360.0f;
        }
        else if (yaw < -180.0f) {
            yaw += 360.0f;
        }
        return yaw;
    }
    
    public static float normalizePitch(float pitch) {
        if (pitch > 90.0f) {
            pitch = 90.0f;
        }
        else if (pitch < -90.0f) {
            pitch = -90.0f;
        }
        return pitch;
    }
    
    @Override
    public double x() {
        return this.getX();
    }
    
    @Override
    public double y() {
        return this.getY();
    }
    
    @Override
    public double z() {
        return this.getZ();
    }
    
    @Override
    public boolean isFinite() {
        return super.isFinite() && Float.isFinite(this.getYaw()) && Float.isFinite(this.getPitch());
    }
    
    @NotNull
    @Override
    public Location toLocation(@NotNull final World world) {
        return new Location(world, this.x(), this.y(), this.z(), this.getYaw(), this.getPitch());
    }
}
