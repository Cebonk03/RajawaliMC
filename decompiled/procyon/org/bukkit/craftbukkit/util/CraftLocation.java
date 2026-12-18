// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import org.bukkit.World;
import org.bukkit.Location;
import net.minecraft.world.phys.Vec3;

public final class CraftLocation
{
    private CraftLocation() {
    }
    
    public static Location toBukkit(final Vec3 pos) {
        return toBukkit(pos, (World)null);
    }
    
    public static Location toBukkit(final Vec3 pos, final World world) {
        return toBukkit(pos, world, 0.0f, 0.0f);
    }
    
    public static Location toBukkit(final Vec3 pos, final World world, final float yaw, final float pitch) {
        return new Location(world, pos.x(), pos.y(), pos.z(), yaw, pitch);
    }
    
    public static Location toBukkit(final Vec3 pos, final Level level) {
        return toBukkit(pos, level.getWorld());
    }
    
    public static Location toBukkit(final Vec3 pos, final Level level, final float yaw, final float pitch) {
        return toBukkit(pos, level.getWorld(), yaw, pitch);
    }
    
    public static Location toBukkit(final Vec3i pos) {
        return toBukkit(pos, (World)null);
    }
    
    public static Location toBukkit(final Vec3i pos, final World world) {
        return toBukkit(pos, world, 0.0f, 0.0f);
    }
    
    public static Location toBukkit(final Vec3i pos, final World world, final float yaw, final float pitch) {
        return new Location(world, pos.getX(), pos.getY(), pos.getZ(), yaw, pitch);
    }
    
    public static Location toBukkit(final Vec3i pos, final Level level) {
        return toBukkit(pos, level.getWorld());
    }
    
    public static Location toBukkit(final Vec3i pos, final Level level, final float yaw, final float pitch) {
        return toBukkit(pos, level.getWorld(), yaw, pitch);
    }
    
    public static Location toBukkit(final Node point, final Level level) {
        return new Location(level.getWorld(), point.x, point.y, point.z);
    }
    
    public static BlockPos toBlockPosition(final Location loc) {
        return new BlockPos(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
    }
    
    public static GlobalPos toGlobalPos(final Location loc) {
        return GlobalPos.of(((CraftWorld)loc.getWorld()).getHandle().dimension(), toBlockPosition(loc));
    }
    
    public static Location fromGlobalPos(final GlobalPos globalPos) {
        return toBukkit(globalPos.pos(), MinecraftServer.getServer().getLevel(globalPos.dimension()));
    }
    
    public static Vec3 toVec3(final Location loc) {
        return new Vec3(loc.getX(), loc.getY(), loc.getZ());
    }
}
