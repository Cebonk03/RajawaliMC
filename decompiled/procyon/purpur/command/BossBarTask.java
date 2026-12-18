// 
// Decompiled by Procyon v0.6.0
// 

package purpur.command;

import net.minecraft.server.level.ServerPlayer;
import purpur.command.tpsbar.TPSBarTask;
import purpur.command.rambar.RamBarTask;
import org.bukkit.plugin.Plugin;
import com.universeprojects.util.MinecraftInternalPlugin;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import java.util.HashMap;
import net.kyori.adventure.bossbar.BossBar;
import java.util.UUID;
import java.util.Map;
import org.bukkit.scheduler.BukkitRunnable;

public abstract class BossBarTask extends BukkitRunnable
{
    private final Map<UUID, BossBar> bossbars;
    private boolean started;
    
    public BossBarTask() {
        this.bossbars = new HashMap<UUID, BossBar>();
    }
    
    public abstract BossBar createBossBar();
    
    public abstract void updateBossBar(final BossBar p0, final Player p1);
    
    @Override
    public void run() {
        final Iterator<Map.Entry<UUID, BossBar>> iter = this.bossbars.entrySet().iterator();
        while (iter.hasNext()) {
            final Map.Entry<UUID, BossBar> entry = iter.next();
            final Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null) {
                iter.remove();
            }
            else {
                this.updateBossBar(entry.getValue(), player);
            }
        }
    }
    
    @Override
    public void cancel() {
        super.cancel();
        new HashSet(this.bossbars.keySet()).forEach(uuid -> {
            final Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                this.removePlayer(player);
            }
            return;
        });
        this.bossbars.clear();
    }
    
    public boolean removePlayer(final Player player) {
        final BossBar bossbar = this.bossbars.remove(player.getUniqueId());
        if (bossbar != null) {
            player.hideBossBar(bossbar);
            return true;
        }
        return false;
    }
    
    public void addPlayer(final Player player) {
        this.removePlayer(player);
        final BossBar bossbar = this.createBossBar();
        this.bossbars.put(player.getUniqueId(), bossbar);
        this.updateBossBar(bossbar, player);
        player.showBossBar(bossbar);
    }
    
    public boolean hasPlayer(final UUID uuid) {
        return this.bossbars.containsKey(uuid);
    }
    
    public boolean togglePlayer(final Player player) {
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
    
    public static void addToAll(final ServerPlayer player) {
        final Player bukkit = player.getBukkitEntity();
        if (player.ramBar) {
            RamBarTask.instance().addPlayer(bukkit);
        }
        if (player.tpsBar) {
            TPSBarTask.instance().addPlayer(bukkit);
        }
    }
    
    public static void removeFromAll(final Player player) {
        RamBarTask.instance().removePlayer(player);
        TPSBarTask.instance().removePlayer(player);
    }
}
