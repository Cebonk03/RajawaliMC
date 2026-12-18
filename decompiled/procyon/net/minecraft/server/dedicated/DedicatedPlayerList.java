// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dedicated;

import com.mojang.logging.LogUtils;
import net.minecraft.server.players.NameAndId;
import java.io.IOException;
import net.minecraft.server.notifications.NotificationService;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraft.server.RegistryLayer;
import net.minecraft.core.LayeredRegistryAccess;
import org.slf4j.Logger;
import net.minecraft.server.players.PlayerList;

public class DedicatedPlayerList extends PlayerList
{
    private static final Logger LOGGER;
    
    public DedicatedPlayerList(final DedicatedServer server, final LayeredRegistryAccess<RegistryLayer> registries, final PlayerDataStorage playerIo) {
        super(server, registries, playerIo, server.notificationManager());
        this.setViewDistance(server.viewDistance());
        this.setSimulationDistance(server.simulationDistance());
    }
    
    @Override
    public void loadAndSaveFiles() {
        this.loadUserBanList();
        this.saveUserBanList();
        this.loadIpBanList();
        this.saveIpBanList();
        this.loadOps();
        this.loadWhiteList();
        this.saveOps();
        if (!this.getWhiteList().getFile().exists()) {
            this.saveWhiteList();
        }
    }
    
    @Override
    public void reloadWhiteList() {
        this.loadWhiteList();
    }
    
    private void saveIpBanList() {
        try {
            this.getIpBans().save();
        }
        catch (final IOException var2) {
            DedicatedPlayerList.LOGGER.warn("Failed to save ip banlist: ", var2);
        }
    }
    
    private void saveUserBanList() {
        try {
            this.getBans().save();
        }
        catch (final IOException var2) {
            DedicatedPlayerList.LOGGER.warn("Failed to save user banlist: ", var2);
        }
    }
    
    private void loadIpBanList() {
        try {
            this.getIpBans().load();
        }
        catch (final IOException var2) {
            DedicatedPlayerList.LOGGER.warn("Failed to load ip banlist: ", var2);
        }
    }
    
    private void loadUserBanList() {
        try {
            this.getBans().load();
        }
        catch (final IOException var2) {
            DedicatedPlayerList.LOGGER.warn("Failed to load user banlist: ", var2);
        }
    }
    
    private void loadOps() {
        try {
            this.getOps().load();
        }
        catch (final Exception var2) {
            DedicatedPlayerList.LOGGER.warn("Failed to load operators list: ", var2);
        }
    }
    
    private void saveOps() {
        try {
            this.getOps().save();
        }
        catch (final Exception var2) {
            DedicatedPlayerList.LOGGER.warn("Failed to save operators list: ", var2);
        }
    }
    
    private void loadWhiteList() {
        try {
            this.getWhiteList().load();
        }
        catch (final Exception var2) {
            DedicatedPlayerList.LOGGER.warn("Failed to load white-list: ", var2);
        }
    }
    
    private void saveWhiteList() {
        try {
            this.getWhiteList().save();
        }
        catch (final Exception var2) {
            DedicatedPlayerList.LOGGER.warn("Failed to save white-list: ", var2);
        }
    }
    
    @Override
    public boolean isWhiteListed(final NameAndId nameAndId) {
        return !this.isUsingWhitelist() || this.isOp(nameAndId) || this.getWhiteList().isWhiteListed(nameAndId);
    }
    
    @Override
    public DedicatedServer getServer() {
        return (DedicatedServer)super.getServer();
    }
    
    @Override
    public boolean canBypassPlayerLimit(final NameAndId nameAndId) {
        return this.getOps().canBypassPlayerLimit(nameAndId);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
