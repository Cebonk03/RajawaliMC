/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.maps;

import io.papermc.paper.configuration.type.DespawnRange;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.bukkit.event.entity.EntityRemoveEvent;

public final class DespawnMap {
    private static final Player[] EMPTY_PLAYER_ARRAY = new Player[0];
    private Player[] players = EMPTY_PLAYER_ARRAY;
    private double[] positions = new double[0];
    private static transient /* synthetic */ String fxRhJucYyb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void collect(Level level) {
        List<? extends Player> players = level.players();
        int playerLen = players.size();
        Player[] temp = new Player[playerLen];
        int index = 0;
        for (int itr = 0; itr < playerLen; ++itr) {
            Player player = players.get(itr);
            if (!player.affectsSpawning || player.isSpectator() || !player.isAlive()) continue;
            temp[index++] = player;
        }
        Player[] result = ObjectArrays.trim(temp, index);
        double[] positions = new double[index * 3];
        for (int itr = 0; itr < index; ++itr) {
            Player player = result[itr];
            int mulOfThree = itr * 3;
            positions[mulOfThree] = player.getX();
            positions[mulOfThree + 1] = player.getY();
            positions[mulOfThree + 2] = player.getZ();
        }
        this.players = result;
        this.positions = positions;
    }

    public void clear() {
        this.players = EMPTY_PLAYER_ARRAY;
    }

    public void checkDespawn(Mob mob) {
        double dzSqr;
        double x = mob.getX();
        double y = mob.getY();
        double z = mob.getZ();
        double distance = Double.MAX_VALUE;
        Entity nearestPlayer = null;
        int len = this.players.length;
        for (int itr = 0; itr < len; ++itr) {
            int mulOfThree = itr * 3;
            double dx = this.positions[mulOfThree] - x;
            double dy = this.positions[mulOfThree + 1] - y;
            double dz = this.positions[mulOfThree + 2] - z;
            double d1 = dx * dx + dy * dy + dz * dz;
            if (!(d1 < distance)) continue;
            distance = d1;
            nearestPlayer = this.players[itr];
        }
        if (nearestPlayer == null) {
            return;
        }
        DespawnRange.Shape shape = mob.level().cachedDespawnShape;
        double dy = Math.abs(nearestPlayer.getY() - y);
        double dySqr = Mth.square(dy);
        double dxSqr = Mth.square(nearestPlayer.getX() - x);
        if (mob.cachedHardDespawnRange.shouldDespawn(shape, dxSqr, dySqr, dzSqr = Mth.square(nearestPlayer.getZ() - z), dy) && mob.removeWhenFarAway(dxSqr + dzSqr + dySqr)) {
            mob.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        if (mob.cachedSoftDespawnRange.shouldDespawn(shape, dxSqr, dySqr, dzSqr, dy)) {
            if (mob.noActionTime > 600 && mob.random.nextInt(800) == 0 && mob.removeWhenFarAway(dxSqr + dzSqr + dySqr)) {
                mob.discard(EntityRemoveEvent.Cause.DESPAWN);
            }
        } else {
            mob.noActionTime = 0;
        }
    }
}

