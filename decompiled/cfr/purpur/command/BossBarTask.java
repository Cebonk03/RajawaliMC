/*
 * Decompiled with CFR 0.152.
 */
package purpur.command;

import com.universeprojects.util.MinecraftInternalPlugin;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.bossbar.BossBar;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import purpur.command.rambar.RamBarTask;
import purpur.command.tpsbar.TPSBarTask;

public abstract class BossBarTask
extends BukkitRunnable {
    private final Map<UUID, BossBar> bossbars = new HashMap<UUID, BossBar>();
    private boolean started;

    public abstract BossBar createBossBar();

    public abstract void updateBossBar(BossBar var1, Player var2);

    @Override
    public void run() {
        Iterator<Map.Entry<UUID, BossBar>> iter = this.bossbars.entrySet().iterator();
        while (iter.hasNext()) {
            Map.Entry<UUID, BossBar> entry = iter.next();
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null) {
                iter.remove();
                continue;
            }
            this.updateBossBar(entry.getValue(), player);
        }
    }

    @Override
    public void cancel() {
        super.cancel();
        new HashSet<UUID>(this.bossbars.keySet()).forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                this.removePlayer(player);
            }
        });
        this.bossbars.clear();
    }

    public boolean removePlayer(Player player) {
        BossBar bossbar = this.bossbars.remove(player.getUniqueId());
        if (bossbar != null) {
            player.hideBossBar(bossbar);
            return true;
        }
        return false;
    }

    public void addPlayer(Player player) {
        this.removePlayer(player);
        BossBar bossbar = this.createBossBar();
        this.bossbars.put(player.getUniqueId(), bossbar);
        this.updateBossBar(bossbar, player);
        player.showBossBar(bossbar);
    }

    public boolean hasPlayer(UUID uuid) {
        return this.bossbars.containsKey(uuid);
    }

    public boolean togglePlayer(Player player) {
        if (this.removePlayer(player)) {
            return false;
        }
        this.addPlayer(player);
        return true;
    }

    public void start() {
        this.stop();
        this.runTaskTimerAsynchronously(new MinecraftInternalPlugin(), 1L, 1L);
        this.started = true;
    }

    public void stop() {
        if (this.started) {
            this.cancel();
        }
    }

    public static void startAll() {
        RamBarTask.instance().start();
        TPSBarTask.instance().start();
    }

    public static void stopAll() {
        RamBarTask.instance().stop();
        TPSBarTask.instance().stop();
    }

    public static void addToAll(ServerPlayer player) {
        CraftPlayer bukkit = player.getBukkitEntity();
        if (player.ramBar) {
            RamBarTask.instance().addPlayer(bukkit);
        }
        if (player.tpsBar) {
            TPSBarTask.instance().addPlayer(bukkit);
        }
    }

    public static void removeFromAll(Player player) {
        RamBarTask.instance().removePlayer(player);
        TPSBarTask.instance().removePlayer(player);
    }
}

