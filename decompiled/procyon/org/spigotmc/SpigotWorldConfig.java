// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc;

import org.apache.commons.lang3.math.NumberUtils;
import java.util.function.Function;
import java.util.Locale;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;

public class SpigotWorldConfig
{
    private static SpigotWorldConfig defaultConfig;
    private final String worldName;
    private final YamlConfiguration config;
    private boolean verbose;
    public int cactusModifier;
    public int caneModifier;
    public int melonModifier;
    public int mushroomModifier;
    public int pumpkinModifier;
    public int saplingModifier;
    public int beetrootModifier;
    public int carrotModifier;
    public int potatoModifier;
    public int torchFlowerModifier;
    public int wheatModifier;
    public int wartModifier;
    public int vineModifier;
    public int cocoaModifier;
    public int bambooModifier;
    public int sweetBerryModifier;
    public int kelpModifier;
    public int twistingVinesModifier;
    public int weepingVinesModifier;
    public int caveVinesModifier;
    public int glowBerryModifier;
    public int pitcherPlantModifier;
    public double itemMerge;
    public double expMerge;
    public int viewDistance;
    public int simulationDistance;
    public byte mobSpawnRange;
    public int itemDespawnRate;
    public int animalActivationRange;
    public int monsterActivationRange;
    public int raiderActivationRange;
    public int miscActivationRange;
    public int flyingMonsterActivationRange;
    public int waterActivationRange;
    public int villagerActivationRange;
    public int wakeUpInactiveAnimals;
    public int wakeUpInactiveAnimalsEvery;
    public int wakeUpInactiveAnimalsFor;
    public int wakeUpInactiveMonsters;
    public int wakeUpInactiveMonstersEvery;
    public int wakeUpInactiveMonstersFor;
    public int wakeUpInactiveVillagers;
    public int wakeUpInactiveVillagersEvery;
    public int wakeUpInactiveVillagersFor;
    public int wakeUpInactiveFlying;
    public int wakeUpInactiveFlyingEvery;
    public int wakeUpInactiveFlyingFor;
    public int villagersWorkImmunityAfter;
    public int villagersWorkImmunityFor;
    public boolean villagersActiveForPanic;
    public boolean tickInactiveVillagers;
    public boolean ignoreSpectatorActivation;
    public int playerTrackingRange;
    public int animalTrackingRange;
    public int monsterTrackingRange;
    public int miscTrackingRange;
    public int displayTrackingRange;
    public int otherTrackingRange;
    public int hopperTransfer;
    public int hopperCheck;
    public int hopperAmount;
    public boolean hopperCanLoadChunks;
    public int arrowDespawnRate;
    public int tridentDespawnRate;
    public boolean zombieAggressiveTowardsVillager;
    public boolean nerfSpawnerMobs;
    public boolean enableZombiePigmenPortalSpawns;
    public int dragonDeathSoundRadius;
    public int witherSpawnSoundRadius;
    public int endPortalSoundRadius;
    public int villageSeed;
    public int desertSeed;
    public int iglooSeed;
    public int jungleSeed;
    public int swampSeed;
    public int monumentSeed;
    public int oceanSeed;
    public int outpostSeed;
    public int shipwreckSeed;
    public int slimeSeed;
    public int endCitySeed;
    public int netherSeed;
    public int mansionSeed;
    public int fossilSeed;
    public int portalSeed;
    public int ancientCitySeed;
    public int trailRuinsSeed;
    public int trialChambersSeed;
    public int buriedTreasureSeed;
    public Integer mineshaftSeed;
    public Long strongholdSeed;
    public float jumpWalkExhaustion;
    public float jumpSprintExhaustion;
    public float combatExhaustion;
    public float regenExhaustion;
    public float swimMultiplier;
    public float sprintMultiplier;
    public float otherMultiplier;
    public int currentPrimedTnt;
    public int maxTntTicksPerTick;
    public int hangingTickFrequency;
    public int tileMaxTickTime;
    public int entityMaxTickTime;
    public int thunderChance;
    public boolean belowZeroGenerationInExistingChunks;
    public boolean unloadFrozenChunks;
    
    public static boolean isLevelConfigured(final String levelName) {
        return SpigotConfig.config.get("world-settings." + levelName, (Object)null) != null;
    }
    
    public static SpigotWorldConfig getDefault() {
        if (SpigotWorldConfig.defaultConfig == null) {
            SpigotWorldConfig.defaultConfig = new SpigotWorldConfig("default") {
                @Override
                public void init() {
                    SpigotConfig.readConfig(SpigotWorldConfig.class, this);
                }
            };
        }
        return SpigotWorldConfig.defaultConfig;
    }
    
    public static SpigotWorldConfig getOrDefault(final String levelName) {
        return isLevelConfigured(levelName) ? new SpigotWorldConfig(levelName) : getDefault();
    }
    
    public SpigotWorldConfig(final String worldName) {
        this.animalActivationRange = 32;
        this.monsterActivationRange = 32;
        this.raiderActivationRange = 64;
        this.miscActivationRange = 16;
        this.flyingMonsterActivationRange = 32;
        this.waterActivationRange = 16;
        this.villagerActivationRange = 32;
        this.wakeUpInactiveAnimals = 4;
        this.wakeUpInactiveAnimalsEvery = 1200;
        this.wakeUpInactiveAnimalsFor = 100;
        this.wakeUpInactiveMonsters = 8;
        this.wakeUpInactiveMonstersEvery = 400;
        this.wakeUpInactiveMonstersFor = 100;
        this.wakeUpInactiveVillagers = 4;
        this.wakeUpInactiveVillagersEvery = 600;
        this.wakeUpInactiveVillagersFor = 100;
        this.wakeUpInactiveFlying = 8;
        this.wakeUpInactiveFlyingEvery = 200;
        this.wakeUpInactiveFlyingFor = 100;
        this.villagersWorkImmunityAfter = 100;
        this.villagersWorkImmunityFor = 20;
        this.villagersActiveForPanic = true;
        this.tickInactiveVillagers = true;
        this.ignoreSpectatorActivation = false;
        this.playerTrackingRange = 128;
        this.animalTrackingRange = 96;
        this.monsterTrackingRange = 96;
        this.miscTrackingRange = 96;
        this.displayTrackingRange = 128;
        this.otherTrackingRange = 64;
        this.currentPrimedTnt = 0;
        this.worldName = worldName;
        this.config = SpigotConfig.config;
        this.init();
    }
    
    public void init() {
        this.verbose = this.getBoolean("verbose", false);
        this.log("-------- World Settings For [" + this.worldName + "] --------");
        SpigotConfig.readConfig(SpigotWorldConfig.class, this);
    }
    
    private void log(final String s) {
        if (this.verbose) {
            Bukkit.getLogger().info(s);
        }
    }
    
    private void set(final String path, final Object val) {
        this.config.set("world-settings.default." + path, val);
    }
    
    public boolean getBoolean(final String path, final boolean def) {
        this.config.addDefault("world-settings.default." + path, (Object)def);
        return this.config.getBoolean("world-settings." + this.worldName + "." + path, this.config.getBoolean("world-settings.default." + path));
    }
    
    public double getDouble(final String path, final double def) {
        this.config.addDefault("world-settings.default." + path, (Object)def);
        return this.config.getDouble("world-settings." + this.worldName + "." + path, this.config.getDouble("world-settings.default." + path));
    }
    
    public int getInt(final String path) {
        return this.config.getInt("world-settings." + this.worldName + "." + path);
    }
    
    public int getInt(final String path, final int def) {
        return this.getInt(path, def, true);
    }
    
    public int getInt(final String path, final int def, final boolean setDef) {
        if (setDef) {
            this.config.addDefault("world-settings.default." + path, (Object)def);
        }
        return this.config.getInt("world-settings." + this.worldName + "." + path, this.config.getInt("world-settings.default." + path, def));
    }
    
    public <T> List getList(final String path, final T def) {
        this.config.addDefault("world-settings.default." + path, (Object)def);
        return this.config.getList("world-settings." + this.worldName + "." + path, this.config.getList("world-settings.default." + path));
    }
    
    public String getString(final String path, final String def) {
        this.config.addDefault("world-settings.default." + path, (Object)def);
        return this.config.getString("world-settings." + this.worldName + "." + path, this.config.getString("world-settings.default." + path));
    }
    
    private Object get(final String path, final Object def) {
        this.config.addDefault("world-settings.default." + path, def);
        return this.config.get("world-settings." + this.worldName + "." + path, this.config.get("world-settings.default." + path));
    }
    
    private int getAndValidateGrowth(final String crop) {
        int modifier = this.getInt("growth." + crop.toLowerCase(Locale.ENGLISH) + "-modifier", 100);
        if (modifier == 0) {
            this.log("Cannot set " + crop + " growth to zero, defaulting to 100");
            modifier = 100;
        }
        this.log(crop + " Growth Modifier: " + modifier);
        return modifier;
    }
    
    private void growthModifiers() {
        this.cactusModifier = this.getAndValidateGrowth("Cactus");
        this.caneModifier = this.getAndValidateGrowth("Cane");
        this.melonModifier = this.getAndValidateGrowth("Melon");
        this.mushroomModifier = this.getAndValidateGrowth("Mushroom");
        this.pumpkinModifier = this.getAndValidateGrowth("Pumpkin");
        this.saplingModifier = this.getAndValidateGrowth("Sapling");
        this.beetrootModifier = this.getAndValidateGrowth("Beetroot");
        this.carrotModifier = this.getAndValidateGrowth("Carrot");
        this.potatoModifier = this.getAndValidateGrowth("Potato");
        this.torchFlowerModifier = this.getAndValidateGrowth("TorchFlower");
        this.wheatModifier = this.getAndValidateGrowth("Wheat");
        this.wartModifier = this.getAndValidateGrowth("NetherWart");
        this.vineModifier = this.getAndValidateGrowth("Vine");
        this.cocoaModifier = this.getAndValidateGrowth("Cocoa");
        this.bambooModifier = this.getAndValidateGrowth("Bamboo");
        this.sweetBerryModifier = this.getAndValidateGrowth("SweetBerry");
        this.kelpModifier = this.getAndValidateGrowth("Kelp");
        this.twistingVinesModifier = this.getAndValidateGrowth("TwistingVines");
        this.weepingVinesModifier = this.getAndValidateGrowth("WeepingVines");
        this.caveVinesModifier = this.getAndValidateGrowth("CaveVines");
        this.glowBerryModifier = this.getAndValidateGrowth("GlowBerry");
        this.pitcherPlantModifier = this.getAndValidateGrowth("PitcherPlant");
    }
    
    private void itemMerge() {
        this.itemMerge = this.getDouble("merge-radius.item", 0.5);
        this.log("Item Merge Radius: " + this.itemMerge);
    }
    
    private void expMerge() {
        this.expMerge = this.getDouble("merge-radius.exp", -1.0);
        this.log("Experience Merge Radius: " + this.expMerge);
    }
    
    private void viewDistance() {
        if (SpigotConfig.version < 12) {
            this.set("view-distance", null);
        }
        final Object viewDistanceObject = this.get("view-distance", "default");
        this.viewDistance = ((viewDistanceObject instanceof Number) ? ((Number)viewDistanceObject).intValue() : -1);
        if (this.viewDistance <= 0) {
            this.viewDistance = Bukkit.getViewDistance();
        }
        this.viewDistance = Math.max(Math.min(this.viewDistance, 32), 3);
        this.log("View Distance: " + this.viewDistance);
    }
    
    private void simulationDistance() {
        final Object simulationDistanceObject = this.get("simulation-distance", "default");
        this.simulationDistance = ((simulationDistanceObject instanceof Number) ? ((Number)simulationDistanceObject).intValue() : -1);
        if (this.simulationDistance <= 0) {
            this.simulationDistance = Bukkit.getSimulationDistance();
        }
        this.log("Simulation Distance: " + this.simulationDistance);
    }
    
    private void mobSpawnRange() {
        this.mobSpawnRange = (byte)this.getInt("mob-spawn-range", 8);
        this.log("Mob Spawn Range: " + this.mobSpawnRange);
    }
    
    private void itemDespawnRate() {
        this.itemDespawnRate = this.getInt("item-despawn-rate", 6000);
        this.log("Item Despawn Rate: " + this.itemDespawnRate);
    }
    
    private void activationRange() {
        final boolean hasAnimalsConfig = this.config.getInt("entity-activation-range.animals", this.animalActivationRange) != this.animalActivationRange;
        this.animalActivationRange = this.getInt("entity-activation-range.animals", this.animalActivationRange);
        this.monsterActivationRange = this.getInt("entity-activation-range.monsters", this.monsterActivationRange);
        this.raiderActivationRange = this.getInt("entity-activation-range.raiders", this.raiderActivationRange);
        this.miscActivationRange = this.getInt("entity-activation-range.misc", this.miscActivationRange);
        this.waterActivationRange = this.getInt("entity-activation-range.water", this.waterActivationRange);
        this.villagerActivationRange = this.getInt("entity-activation-range.villagers", hasAnimalsConfig ? this.animalActivationRange : this.villagerActivationRange);
        this.flyingMonsterActivationRange = this.getInt("entity-activation-range.flying-monsters", this.flyingMonsterActivationRange);
        this.wakeUpInactiveAnimals = this.getInt("entity-activation-range.wake-up-inactive.animals-max-per-tick", this.wakeUpInactiveAnimals);
        this.wakeUpInactiveAnimalsEvery = this.getInt("entity-activation-range.wake-up-inactive.animals-every", this.wakeUpInactiveAnimalsEvery);
        this.wakeUpInactiveAnimalsFor = this.getInt("entity-activation-range.wake-up-inactive.animals-for", this.wakeUpInactiveAnimalsFor);
        this.wakeUpInactiveMonsters = this.getInt("entity-activation-range.wake-up-inactive.monsters-max-per-tick", this.wakeUpInactiveMonsters);
        this.wakeUpInactiveMonstersEvery = this.getInt("entity-activation-range.wake-up-inactive.monsters-every", this.wakeUpInactiveMonstersEvery);
        this.wakeUpInactiveMonstersFor = this.getInt("entity-activation-range.wake-up-inactive.monsters-for", this.wakeUpInactiveMonstersFor);
        this.wakeUpInactiveVillagers = this.getInt("entity-activation-range.wake-up-inactive.villagers-max-per-tick", this.wakeUpInactiveVillagers);
        this.wakeUpInactiveVillagersEvery = this.getInt("entity-activation-range.wake-up-inactive.villagers-every", this.wakeUpInactiveVillagersEvery);
        this.wakeUpInactiveVillagersFor = this.getInt("entity-activation-range.wake-up-inactive.villagers-for", this.wakeUpInactiveVillagersFor);
        this.wakeUpInactiveFlying = this.getInt("entity-activation-range.wake-up-inactive.flying-monsters-max-per-tick", this.wakeUpInactiveFlying);
        this.wakeUpInactiveFlyingEvery = this.getInt("entity-activation-range.wake-up-inactive.flying-monsters-every", this.wakeUpInactiveFlyingEvery);
        this.wakeUpInactiveFlyingFor = this.getInt("entity-activation-range.wake-up-inactive.flying-monsters-for", this.wakeUpInactiveFlyingFor);
        this.villagersWorkImmunityAfter = this.getInt("entity-activation-range.villagers-work-immunity-after", this.villagersWorkImmunityAfter);
        this.villagersWorkImmunityFor = this.getInt("entity-activation-range.villagers-work-immunity-for", this.villagersWorkImmunityFor);
        this.villagersActiveForPanic = this.getBoolean("entity-activation-range.villagers-active-for-panic", this.villagersActiveForPanic);
        this.tickInactiveVillagers = this.getBoolean("entity-activation-range.tick-inactive-villagers", this.tickInactiveVillagers);
        this.ignoreSpectatorActivation = this.getBoolean("entity-activation-range.ignore-spectators", this.ignoreSpectatorActivation);
        this.log("Entity Activation Range: An " + this.animalActivationRange + " / Mo " + this.monsterActivationRange + " / Ra " + this.raiderActivationRange + " / Mi " + this.miscActivationRange + " / Tiv " + this.tickInactiveVillagers + " / Isa " + this.ignoreSpectatorActivation);
    }
    
    private void trackingRange() {
        this.playerTrackingRange = this.getInt("entity-tracking-range.players", this.playerTrackingRange);
        this.animalTrackingRange = this.getInt("entity-tracking-range.animals", this.animalTrackingRange);
        this.monsterTrackingRange = this.getInt("entity-tracking-range.monsters", this.monsterTrackingRange);
        this.miscTrackingRange = this.getInt("entity-tracking-range.misc", this.miscTrackingRange);
        this.displayTrackingRange = this.getInt("entity-tracking-range.display", this.displayTrackingRange);
        this.otherTrackingRange = this.getInt("entity-tracking-range.other", this.otherTrackingRange);
        this.log("Entity Tracking Range: Pl " + this.playerTrackingRange + " / An " + this.animalTrackingRange + " / Mo " + this.monsterTrackingRange + " / Mi " + this.miscTrackingRange + " / Di " + this.displayTrackingRange + " / Other " + this.otherTrackingRange);
    }
    
    private void hoppers() {
        this.hopperTransfer = this.getInt("ticks-per.hopper-transfer", 8);
        if (SpigotConfig.version < 11) {
            this.set("ticks-per.hopper-check", 1);
        }
        this.hopperCheck = this.getInt("ticks-per.hopper-check", 1);
        this.hopperAmount = this.getInt("hopper-amount", 1);
        this.hopperCanLoadChunks = this.getBoolean("hopper-can-load-chunks", false);
        this.log("Hopper Transfer: " + this.hopperTransfer + " Hopper Check: " + this.hopperCheck + " Hopper Amount: " + this.hopperAmount + " Hopper Can Load Chunks: " + this.hopperCanLoadChunks);
    }
    
    private void arrowDespawnRate() {
        this.arrowDespawnRate = this.getInt("arrow-despawn-rate", 1200);
        this.tridentDespawnRate = this.getInt("trident-despawn-rate", this.arrowDespawnRate);
        this.log("Arrow Despawn Rate: " + this.arrowDespawnRate + " Trident Respawn Rate:" + this.tridentDespawnRate);
    }
    
    private void zombieAggressiveTowardsVillager() {
        this.zombieAggressiveTowardsVillager = this.getBoolean("zombie-aggressive-towards-villager", true);
        this.log("Zombie Aggressive Towards Villager: " + this.zombieAggressiveTowardsVillager);
    }
    
    private void nerfSpawnerMobs() {
        this.nerfSpawnerMobs = this.getBoolean("nerf-spawner-mobs", false);
        this.log("Nerfing mobs spawned from spawners: " + this.nerfSpawnerMobs);
    }
    
    private void enableZombiePigmenPortalSpawns() {
        this.enableZombiePigmenPortalSpawns = this.getBoolean("enable-zombie-pigmen-portal-spawns", true);
        this.log("Allow Zombie Pigmen to spawn from portal blocks: " + this.enableZombiePigmenPortalSpawns);
    }
    
    private void keepDragonDeathPerWorld() {
        this.dragonDeathSoundRadius = this.getInt("dragon-death-sound-radius", 0);
    }
    
    private void witherSpawnSoundRadius() {
        this.witherSpawnSoundRadius = this.getInt("wither-spawn-sound-radius", 0);
    }
    
    private void endPortalSoundRadius() {
        this.endPortalSoundRadius = this.getInt("end-portal-sound-radius", 0);
    }
    
    private <N extends Number> N getSeed(final String path, final Function<String, N> toNumberFunc) {
        final String value = this.getString(path, "default");
        return (N)(NumberUtils.isParsable(value) ? ((N)toNumberFunc.apply(value)) : null);
    }
    
    private void initWorldGenSeeds() {
        this.villageSeed = this.getInt("seed-village", 10387312);
        this.desertSeed = this.getInt("seed-desert", 14357617);
        this.iglooSeed = this.getInt("seed-igloo", 14357618);
        this.jungleSeed = this.getInt("seed-jungle", 14357619);
        this.swampSeed = this.getInt("seed-swamp", 14357620);
        this.monumentSeed = this.getInt("seed-monument", 10387313);
        this.shipwreckSeed = this.getInt("seed-shipwreck", 165745295);
        this.oceanSeed = this.getInt("seed-ocean", 14357621);
        this.outpostSeed = this.getInt("seed-outpost", 165745296);
        this.endCitySeed = this.getInt("seed-endcity", 10387313);
        this.slimeSeed = this.getInt("seed-slime", 987234911);
        this.netherSeed = this.getInt("seed-nether", 30084232);
        this.mansionSeed = this.getInt("seed-mansion", 10387319);
        this.fossilSeed = this.getInt("seed-fossil", 14357921);
        this.portalSeed = this.getInt("seed-portal", 34222645);
        this.ancientCitySeed = this.getInt("seed-ancientcity", 20083232);
        this.trailRuinsSeed = this.getInt("seed-trailruins", 83469867);
        this.trialChambersSeed = this.getInt("seed-trialchambers", 94251327);
        this.buriedTreasureSeed = this.getInt("seed-buriedtreasure", 10387320);
        this.mineshaftSeed = this.getSeed("seed-mineshaft", Integer::parseInt);
        this.strongholdSeed = this.getSeed("seed-stronghold", Long::parseLong);
        this.log("Custom Map Seeds:  Village: " + this.villageSeed + " Desert: " + this.desertSeed + " Igloo: " + this.iglooSeed + " Jungle: " + this.jungleSeed + " Swamp: " + this.swampSeed + " Monument: " + this.monumentSeed + " Ocean: " + this.oceanSeed + " Shipwreck: " + this.shipwreckSeed + " End City: " + this.endCitySeed + " Slime: " + this.slimeSeed + " Nether: " + this.netherSeed + " Mansion: " + this.mansionSeed + " Fossil: " + this.fossilSeed + " Portal: " + this.portalSeed);
    }
    
    private void initHunger() {
        if (SpigotConfig.version < 10) {
            this.set("hunger.walk-exhaustion", null);
            this.set("hunger.sprint-exhaustion", null);
            this.set("hunger.combat-exhaustion", 0.1);
            this.set("hunger.regen-exhaustion", 6.0);
        }
        this.jumpWalkExhaustion = (float)this.getDouble("hunger.jump-walk-exhaustion", 0.05);
        this.jumpSprintExhaustion = (float)this.getDouble("hunger.jump-sprint-exhaustion", 0.2);
        this.combatExhaustion = (float)this.getDouble("hunger.combat-exhaustion", 0.1);
        this.regenExhaustion = (float)this.getDouble("hunger.regen-exhaustion", 6.0);
        this.swimMultiplier = (float)this.getDouble("hunger.swim-multiplier", 0.01);
        this.sprintMultiplier = (float)this.getDouble("hunger.sprint-multiplier", 0.1);
        this.otherMultiplier = (float)this.getDouble("hunger.other-multiplier", 0.0);
    }
    
    private void maxTntPerTick() {
        if (SpigotConfig.version < 7) {
            this.set("max-tnt-per-tick", 100);
        }
        this.maxTntTicksPerTick = this.getInt("max-tnt-per-tick", 100);
        this.log("Max TNT Explosions: " + this.maxTntTicksPerTick);
    }
    
    private void hangingTickFrequency() {
        this.hangingTickFrequency = this.getInt("hanging-tick-frequency", 100);
    }
    
    private void maxTickTimes() {
        this.tileMaxTickTime = this.getInt("max-tick-time.tile", 50);
        this.entityMaxTickTime = this.getInt("max-tick-time.entity", 50);
        this.log("Tile Max Tick Time: " + this.tileMaxTickTime + "ms Entity max Tick Time: " + this.entityMaxTickTime + "ms");
    }
    
    private void thunderChance() {
        this.thunderChance = this.getInt("thunder-chance", 100000);
    }
    
    private void belowZeroGenerationInExistingChunks() {
        this.belowZeroGenerationInExistingChunks = this.getBoolean("below-zero-generation-in-existing-chunks", true);
    }
    
    private void unloadFrozenChunks() {
        this.unloadFrozenChunks = this.getBoolean("unload-frozen-chunks", false);
    }
    
    static {
        SpigotWorldConfig.defaultConfig = null;
    }
}
