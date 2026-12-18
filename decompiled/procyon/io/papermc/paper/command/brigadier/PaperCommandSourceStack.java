// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import org.bukkit.craftbukkit.entity.CraftEntity;
import com.google.common.base.Preconditions;
import org.bukkit.entity.Entity;
import org.bukkit.command.CommandSender;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.Vec2;
import org.bukkit.World;
import org.bukkit.Location;
import com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource;

public interface PaperCommandSourceStack extends CommandSourceStack, BukkitBrigadierCommandSource
{
    net.minecraft.commands.CommandSourceStack getHandle();
    
    default Location getLocation() {
        final Vec2 rot = this.getHandle().getRotation();
        final Vec3 pos = this.getHandle().getPosition();
        final Level level = this.getHandle().getLevel();
        return new Location(level.getWorld(), pos.x, pos.y, pos.z, rot.y, rot.x);
    }
    
    default CommandSender getSender() {
        return this.getHandle().getBukkitSender();
    }
    
    default Entity getExecutor() {
        final net.minecraft.world.entity.Entity nmsEntity = this.getHandle().getEntity();
        if (nmsEntity == null) {
            return null;
        }
        return nmsEntity.getBukkitEntity();
    }
    
    default CommandSourceStack withExecutor(final Entity executor) {
        Preconditions.checkNotNull(executor, (Object)"Executor cannot be null.");
        return this.getHandle().withEntity(((CraftEntity)executor).getHandle());
    }
    
    default Entity getBukkitEntity() {
        return this.getExecutor();
    }
    
    default World getBukkitWorld() {
        return this.getLocation().getWorld();
    }
    
    default Location getBukkitLocation() {
        return this.getLocation();
    }
    
    default CommandSender getBukkitSender() {
        return this.getSender();
    }
}
