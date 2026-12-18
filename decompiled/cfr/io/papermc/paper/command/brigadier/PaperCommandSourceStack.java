/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier;

import com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource;
import com.google.common.base.Preconditions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.entity.Entity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public interface PaperCommandSourceStack
extends CommandSourceStack,
BukkitBrigadierCommandSource {
    public net.minecraft.commands.CommandSourceStack getHandle();

    @Override
    default public @NonNull Location getLocation() {
        Vec2 rot = this.getHandle().getRotation();
        Vec3 pos = this.getHandle().getPosition();
        ServerLevel level = this.getHandle().getLevel();
        return new Location(level.getWorld(), pos.x, pos.y, pos.z, rot.y, rot.x);
    }

    @Override
    default public @NonNull CommandSender getSender() {
        return this.getHandle().getBukkitSender();
    }

    @Override
    default public @Nullable Entity getExecutor() {
        net.minecraft.world.entity.Entity nmsEntity = this.getHandle().getEntity();
        if (nmsEntity == null) {
            return null;
        }
        return nmsEntity.getBukkitEntity();
    }

    @Override
    default public CommandSourceStack withExecutor(@NonNull Entity executor) {
        Preconditions.checkNotNull(executor, "Executor cannot be null.");
        return this.getHandle().withEntity(((CraftEntity)executor).getHandle());
    }

    @Override
    default public Entity getBukkitEntity() {
        return this.getExecutor();
    }

    @Override
    default public World getBukkitWorld() {
        return this.getLocation().getWorld();
    }

    @Override
    default public Location getBukkitLocation() {
        return this.getLocation();
    }

    @Override
    default public CommandSender getBukkitSender() {
        return this.getSender();
    }
}

