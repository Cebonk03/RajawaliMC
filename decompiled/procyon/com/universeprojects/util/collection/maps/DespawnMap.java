// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.maps;

import io.papermc.paper.configuration.type.DespawnRange;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import java.util.List;
import it.unimi.dsi.fastutil.objects.ObjectArrays;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;

public final class DespawnMap
{
    private static final Player[] EMPTY_PLAYER_ARRAY;
    private Player[] players;
    private double[] positions;
    
    public DespawnMap() {
        this.players = DespawnMap.EMPTY_PLAYER_ARRAY;
        this.positions = new double[0];
    }
    
    public void collect(final Level level) {
        final List<? extends Player> players = level.players();
        final int playerLen = players.size();
        final Player[] temp = new Player[playerLen];
        int index = 0;
        for (int itr = 0; itr < playerLen; ++itr) {
            final Player player = (Player)players.get(itr);
            if (player.affectsSpawning && !player.isSpectator() && player.isAlive()) {
                temp[index++] = player;
            }
        }
        final Player[] result = ObjectArrays.trim(temp, index);
        final double[] positions = new double[index * 3];
        for (int itr2 = 0; itr2 < index; ++itr2) {
            final Player player2 = result[itr2];
            final int mulOfThree = itr2 * 3;
            positions[mulOfThree] = player2.getX();
            positions[mulOfThree + 1] = player2.getY();
            positions[mulOfThree + 2] = player2.getZ();
        }
        this.players = result;
        this.positions = positions;
    }
    
    public void clear() {
        this.players = DespawnMap.EMPTY_PLAYER_ARRAY;
    }
    
    public void checkDespawn(final Mob mob) {
        final double x = mob.getX();
        final double y = mob.getY();
        final double z = mob.getZ();
        double distance = Double.MAX_VALUE;
        Player nearestPlayer = null;
        for (int itr = 0, len = this.players.length; itr < len; ++itr) {
            final int mulOfThree = itr * 3;
            final double dx = this.positions[mulOfThree] - x;
            final double dy = this.positions[mulOfThree + 1] - y;
            final double dz = this.positions[mulOfThree + 2] - z;
            final double d1 = dx * dx + dy * dy + dz * dz;
            if (d1 < distance) {
                distance = d1;
                nearestPlayer = this.players[itr];
            }
        }
        if (nearestPlayer == null) {
            return;
        }
        final DespawnRange.Shape shape = mob.level().cachedDespawnShape;
        final double dy2 = Math.abs(nearestPlayer.getY() - y);
        final double dySqr = Mth.square(dy2);
        final double dxSqr = Mth.square(nearestPlayer.getX() - x);
        final double dzSqr = Mth.square(nearestPlayer.getZ() - z);
        if (mob.cachedHardDespawnRange.shouldDespawn(shape, dxSqr, dySqr, dzSqr, dy2) && mob.removeWhenFarAway(dxSqr + dzSqr + dySqr)) {
            mob.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
        if (mob.cachedSoftDespawnRange.shouldDespawn(shape, dxSqr, dySqr, dzSqr, dy2)) {
            if (mob.noActionTime > 600 && mob.random.nextInt(800) == 0 && mob.removeWhenFarAway(dxSqr + dzSqr + dySqr)) {
                mob.discard(EntityRemoveEvent.Cause.DESPAWN);
            }
        }
        else {
            mob.noActionTime = 0;
        }
    }
    
    static {
        EMPTY_PLAYER_ARRAY = new Player[0];
    }
}
