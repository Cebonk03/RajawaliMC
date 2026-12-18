/*
 * Decompiled with CFR 0.152.
 */
package purpur;

import java.util.List;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;
import purpur.PurpurConfig;

public class PurpurWorldConfig {
    private final String worldName;
    public boolean playerFixStuckPortal = false;
    public boolean totemOfUndyingWorksInInventory;
    public boolean entitiesCanUsePortals = true;
    public boolean endPortalSafeTeleporting = true;
    public float enderPearlDamage = 5.0f;
    public int enderPearlCooldown = 20;
    public int enderPearlCooldownCreative = 20;
    public float enderPearlEndermiteChance = 0.05f;
    public int snowballDamage = -1;
    public int thrownEggDamage = -1;
    public int villagerAcquirePoiSearchRadius = 48;
    public int villagerAcquirePoiMaxSearchRadius = 2304;
    public int villagerNearestBedSensorSearchRadius = 48;
    public boolean villagerLobotomizeEnabled = false;
    public int villagerLobotomizeCheckInterval = 100;
    public boolean villagerLobotomizeWaitUntilTradeLocked = false;
    private static transient /* synthetic */ String kIPmHwesPk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PurpurWorldConfig(String worldName) {
        this.worldName = worldName;
        this.init();
    }

    public void init() {
        PurpurConfig.log("-------- World Settings For [" + this.worldName + "] --------");
        PurpurConfig.readConfig(PurpurWorldConfig.class, this);
    }

    private void set(String path, Object val) {
        PurpurConfig.config.addDefault("world-settings.default." + path, val);
        PurpurConfig.config.set("world-settings.default." + path, val);
        if (PurpurConfig.config.get("world-settings." + this.worldName + "." + path) != null) {
            PurpurConfig.config.addDefault("world-settings." + this.worldName + "." + path, val);
            PurpurConfig.config.set("world-settings." + this.worldName + "." + path, val);
        }
    }

    private ConfigurationSection getConfigurationSection(String path) {
        ConfigurationSection section = PurpurConfig.config.getConfigurationSection("world-settings." + this.worldName + "." + path);
        return section != null ? section : PurpurConfig.config.getConfigurationSection("world-settings.default." + path);
    }

    private String getString(String path, String def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, def);
        return PurpurConfig.config.getString("world-settings." + this.worldName + "." + path, PurpurConfig.config.getString("world-settings.default." + path));
    }

    private boolean getBoolean(String path, boolean def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, def);
        return PurpurConfig.config.getBoolean("world-settings." + this.worldName + "." + path, PurpurConfig.config.getBoolean("world-settings.default." + path));
    }

    private double getDouble(String path, double def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, def);
        return PurpurConfig.config.getDouble("world-settings." + this.worldName + "." + path, PurpurConfig.config.getDouble("world-settings.default." + path));
    }

    private int getInt(String path, int def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, def);
        return PurpurConfig.config.getInt("world-settings." + this.worldName + "." + path, PurpurConfig.config.getInt("world-settings.default." + path));
    }

    private <T> List<?> getList(String path, T def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, def);
        return PurpurConfig.config.getList("world-settings." + this.worldName + "." + path, PurpurConfig.config.getList("world-settings.default." + path));
    }

    private Map<String, Object> getMap(String path, Map<String, Object> def) {
        Map<String, Object> fallback = PurpurConfig.getMap("world-settings.default." + path, def);
        Map<String, Object> value = PurpurConfig.getMap("world-settings." + this.worldName + "." + path, null);
        return value.isEmpty() ? fallback : value;
    }

    private void playerSettings() {
        this.totemOfUndyingWorksInInventory = this.getBoolean("gameplay-mechanics.player.totem-of-undying-works-in-inventory", this.totemOfUndyingWorksInInventory);
        this.playerFixStuckPortal = this.getBoolean("gameplay-mechanics.player.fix-stuck-in-portal", this.playerFixStuckPortal);
    }

    private void miscGameplayMechanicsSettings() {
        this.entitiesCanUsePortals = this.getBoolean("gameplay-mechanics.entities-can-use-portals", this.entitiesCanUsePortals);
    }

    private void endPortalSettings() {
        this.endPortalSafeTeleporting = this.getBoolean("blocks.end_portal.safe-teleporting", this.endPortalSafeTeleporting);
    }

    private void itemSettings() {
        this.enderPearlDamage = (float)this.getDouble("gameplay-mechanics.item.ender-pearl.damage", this.enderPearlDamage);
        this.enderPearlCooldown = this.getInt("gameplay-mechanics.item.ender-pearl.cooldown", this.enderPearlCooldown);
        this.enderPearlCooldownCreative = this.getInt("gameplay-mechanics.item.ender-pearl.creative-cooldown", this.enderPearlCooldownCreative);
        this.enderPearlEndermiteChance = (float)this.getDouble("gameplay-mechanics.item.ender-pearl.endermite-spawn-chance", this.enderPearlEndermiteChance);
    }

    private void projectileDamage() {
        this.snowballDamage = this.getInt("gameplay-mechanics.projectile-damage.snowball", this.snowballDamage);
        this.thrownEggDamage = this.getInt("gameplay-mechanics.projectile-damage.thrownegg", this.thrownEggDamage);
    }

    private void villagerSettings() {
        int oldValue;
        this.villagerAcquirePoiSearchRadius = this.getInt("mobs.villager.search-radius.acquire-poi", this.villagerAcquirePoiSearchRadius);
        this.villagerAcquirePoiMaxSearchRadius = this.villagerAcquirePoiSearchRadius * this.villagerAcquirePoiSearchRadius;
        this.villagerNearestBedSensorSearchRadius = this.getInt("mobs.villager.search-radius.nearest-bed-sensor", this.villagerNearestBedSensorSearchRadius);
        if (PurpurConfig.version < 9) {
            oldValue = this.getBoolean("mobs.villager.lobotomize-1x1", this.villagerLobotomizeEnabled);
            this.set("mobs.villager.lobotomize.enabled", oldValue != 0);
            this.set("mobs.villager.lobotomize-1x1", null);
        }
        if (PurpurConfig.version < 27) {
            oldValue = this.getInt("mobs.villager.lobotomize.check-interval", this.villagerLobotomizeCheckInterval);
            this.set("mobs.villager.lobotomize.check-interval", oldValue == 60 ? 100 : oldValue);
        }
        this.villagerLobotomizeEnabled = this.getBoolean("mobs.villager.lobotomize.enabled", this.villagerLobotomizeEnabled);
        this.villagerLobotomizeCheckInterval = this.getInt("mobs.villager.lobotomize.check-interval", this.villagerLobotomizeCheckInterval);
        this.villagerLobotomizeWaitUntilTradeLocked = this.getBoolean("mobs.villager.lobotomize.wait-until-trade-locked", this.villagerLobotomizeWaitUntilTradeLocked);
    }
}

