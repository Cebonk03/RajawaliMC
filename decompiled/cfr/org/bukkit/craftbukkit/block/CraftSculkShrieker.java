/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.SculkShrieker;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;

public class CraftSculkShrieker
extends CraftBlockEntityState<SculkShriekerBlockEntity>
implements SculkShrieker {
    private static transient /* synthetic */ String heVlBilYCh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftSculkShrieker(World world, SculkShriekerBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftSculkShrieker(CraftSculkShrieker state, Location location) {
        super(state, location);
    }

    @Override
    public int getWarningLevel() {
        return ((SculkShriekerBlockEntity)this.getSnapshot()).warningLevel;
    }

    @Override
    public void setWarningLevel(int level) {
        ((SculkShriekerBlockEntity)this.getSnapshot()).warningLevel = level;
    }

    @Override
    public void tryShriek(Player player) {
        this.requirePlaced();
        ServerPlayer serverPlayer = player == null ? null : ((CraftPlayer)player).getHandle();
        ((SculkShriekerBlockEntity)this.getBlockEntity()).tryShriek(this.world.getHandle(), serverPlayer);
    }

    @Override
    public CraftSculkShrieker copy() {
        return new CraftSculkShrieker(this, null);
    }

    @Override
    public CraftSculkShrieker copy(Location location) {
        return new CraftSculkShrieker(this, location);
    }
}

