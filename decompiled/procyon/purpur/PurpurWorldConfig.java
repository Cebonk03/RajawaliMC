// 
// Decompiled by Procyon v0.6.0
// 

package purpur;

import java.util.Map;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;

public class PurpurWorldConfig
{
    private final String worldName;
    public boolean playerFixStuckPortal;
    public boolean totemOfUndyingWorksInInventory;
    public boolean entitiesCanUsePortals;
    public boolean endPortalSafeTeleporting;
    public float enderPearlDamage;
    public int enderPearlCooldown;
    public int enderPearlCooldownCreative;
    public float enderPearlEndermiteChance;
    public int snowballDamage;
    public int thrownEggDamage;
    public int villagerAcquirePoiSearchRadius;
    public int villagerAcquirePoiMaxSearchRadius;
    public int villagerNearestBedSensorSearchRadius;
    public boolean villagerLobotomizeEnabled;
    public int villagerLobotomizeCheckInterval;
    public boolean villagerLobotomizeWaitUntilTradeLocked;
    
    public PurpurWorldConfig(final String worldName) {
        this.playerFixStuckPortal = false;
        this.entitiesCanUsePortals = true;
        this.endPortalSafeTeleporting = true;
        this.enderPearlDamage = 5.0f;
        this.enderPearlCooldown = 20;
        this.enderPearlCooldownCreative = 20;
        this.enderPearlEndermiteChance = 0.05f;
        this.snowballDamage = -1;
        this.thrownEggDamage = -1;
        this.villagerAcquirePoiSearchRadius = 48;
        this.villagerAcquirePoiMaxSearchRadius = 2304;
        this.villagerNearestBedSensorSearchRadius = 48;
        this.villagerLobotomizeEnabled = false;
        this.villagerLobotomizeCheckInterval = 100;
        this.villagerLobotomizeWaitUntilTradeLocked = false;
        this.worldName = worldName;
        this.init();
    }
    
    public void init() {
        PurpurConfig.log("-------- World Settings For [" + this.worldName + "] --------");
        PurpurConfig.readConfig(PurpurWorldConfig.class, this);
    }
    
    private void set(final String path, final Object val) {
        PurpurConfig.config.addDefault("world-settings.default." + path, val);
        PurpurConfig.config.set("world-settings.default." + path, val);
        if (PurpurConfig.config.get("world-settings." + this.worldName + "." + path) != null) {
            PurpurConfig.config.addDefault("world-settings." + this.worldName + "." + path, val);
            PurpurConfig.config.set("world-settings." + this.worldName + "." + path, val);
        }
    }
    
    private ConfigurationSection getConfigurationSection(final String path) {
        final ConfigurationSection section = PurpurConfig.config.getConfigurationSection("world-settings." + this.worldName + "." + path);
        return (section != null) ? section : PurpurConfig.config.getConfigurationSection("world-settings.default." + path);
    }
    
    private String getString(final String path, final String def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, (Object)def);
        return PurpurConfig.config.getString("world-settings." + this.worldName + "." + path, PurpurConfig.config.getString("world-settings.default." + path));
    }
    
    private boolean getBoolean(final String path, final boolean def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, (Object)def);
        return PurpurConfig.config.getBoolean("world-settings." + this.worldName + "." + path, PurpurConfig.config.getBoolean("world-settings.default." + path));
    }
    
    private double getDouble(final String path, final double def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, (Object)def);
        return PurpurConfig.config.getDouble("world-settings." + this.worldName + "." + path, PurpurConfig.config.getDouble("world-settings.default." + path));
    }
    
    private int getInt(final String path, final int def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, (Object)def);
        return PurpurConfig.config.getInt("world-settings." + this.worldName + "." + path, PurpurConfig.config.getInt("world-settings.default." + path));
    }
    
    private <T> List<?> getList(final String path, final T def) {
        PurpurConfig.config.addDefault("world-settings.default." + path, (Object)def);
        return PurpurConfig.config.getList("world-settings." + this.worldName + "." + path, PurpurConfig.config.getList("world-settings.default." + path));
    }
    
    private Map<String, Object> getMap(final String path, final Map<String, Object> def) {
        final Map<String, Object> fallback = PurpurConfig.getMap("world-settings.default." + path, def);
        final Map<String, Object> value = PurpurConfig.getMap("world-settings." + this.worldName + "." + path, (Map<String, Object>)null);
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
        this.villagerAcquirePoiSearchRadius = this.getInt("mobs.villager.search-radius.acquire-poi", this.villagerAcquirePoiSearchRadius);
        this.villagerAcquirePoiMaxSearchRadius = this.villagerAcquirePoiSearchRadius * this.villagerAcquirePoiSearchRadius;
        this.villagerNearestBedSensorSearchRadius = this.getInt("mobs.villager.search-radius.nearest-bed-sensor", this.villagerNearestBedSensorSearchRadius);
        if (PurpurConfig.version < 9) {
            final boolean oldValue = this.getBoolean("mobs.villager.lobotomize-1x1", this.villagerLobotomizeEnabled);
            this.set("mobs.villager.lobotomize.enabled", oldValue);
            this.set("mobs.villager.lobotomize-1x1", null);
        }
        if (PurpurConfig.version < 27) {
            final int oldValue2 = this.getInt("mobs.villager.lobotomize.check-interval", this.villagerLobotomizeCheckInterval);
            this.set("mobs.villager.lobotomize.check-interval", (oldValue2 == 60) ? 100 : oldValue2);
        }
        this.villagerLobotomizeEnabled = this.getBoolean("mobs.villager.lobotomize.enabled", this.villagerLobotomizeEnabled);
        this.villagerLobotomizeCheckInterval = this.getInt("mobs.villager.lobotomize.check-interval", this.villagerLobotomizeCheckInterval);
        this.villagerLobotomizeWaitUntilTradeLocked = this.getBoolean("mobs.villager.lobotomize.wait-until-trade-locked", this.villagerLobotomizeWaitUntilTradeLocked);
    }
}
