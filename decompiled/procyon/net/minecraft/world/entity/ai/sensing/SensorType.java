// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import io.papermc.paper.entity.temptation.GlobalTemptationLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Supplier;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.LivingEntity;

public class SensorType<U extends Sensor<?>>
{
    public static final SensorType<DummySensor> DUMMY;
    public static final SensorType<NearestItemSensor> NEAREST_ITEMS;
    public static final SensorType<NearestLivingEntitySensor<LivingEntity>> NEAREST_LIVING_ENTITIES;
    public static final SensorType<PlayerSensor> NEAREST_PLAYERS;
    public static final SensorType<NearestBedSensor> NEAREST_BED;
    public static final SensorType<HurtBySensor> HURT_BY;
    public static final SensorType<VillagerHostilesSensor> VILLAGER_HOSTILES;
    public static final SensorType<VillagerBabiesSensor> VILLAGER_BABIES;
    public static final SensorType<SecondaryPoiSensor> SECONDARY_POIS;
    public static final SensorType<GolemSensor> GOLEM_DETECTED;
    public static final SensorType<MobSensor<Armadillo>> ARMADILLO_SCARE_DETECTED;
    public static final SensorType<PiglinSpecificSensor> PIGLIN_SPECIFIC_SENSOR;
    public static final SensorType<PiglinBruteSpecificSensor> PIGLIN_BRUTE_SPECIFIC_SENSOR;
    public static final SensorType<HoglinSpecificSensor> HOGLIN_SPECIFIC_SENSOR;
    public static final SensorType<AdultSensor> NEAREST_ADULT;
    public static final SensorType<AdultSensor> NEAREST_ADULT_ANY_TYPE;
    public static final SensorType<AxolotlAttackablesSensor> AXOLOTL_ATTACKABLES;
    public static final SensorType<TemptingSensor> FOOD_TEMPTATIONS;
    public static final SensorType<TemptingSensor> AXOLOTL_TEMPTATIONS;
    public static final SensorType<TemptingSensor> GOAT_TEMPTATIONS;
    public static final SensorType<TemptingSensor> CAMEL_TEMPTATIONS;
    public static final SensorType<TemptingSensor> ARMADILLO_TEMPTATIONS;
    public static final SensorType<TemptingSensor> SNIFFER_TEMPTATIONS;
    public static final SensorType<TemptingSensor> HAPPY_GHAST_TEMPTATIONS;
    public static final SensorType<TemptingSensor> FROG_TEMPTATIONS;
    public static final SensorType<TemptingSensor> NAUTILUS_TEMPTATIONS;
    public static final SensorType<FrogAttackablesSensor> FROG_ATTACKABLES;
    public static final SensorType<IsInWaterSensor> IS_IN_WATER;
    public static final SensorType<WardenEntitySensor> WARDEN_ENTITY_SENSOR;
    public static final SensorType<BreezeAttackEntitySensor> BREEZE_ATTACK_ENTITY_SENSOR;
    private final Supplier<U> factory;
    
    private SensorType(final Supplier<U> factory) {
        this.factory = factory;
    }
    
    public U create() {
        return this.factory.get();
    }
    
    private static <U extends Sensor<?>> SensorType<U> register(final String key, final Supplier<U> sensorSupplier) {
        return Registry.register(BuiltInRegistries.SENSOR_TYPE, Identifier.withDefaultNamespace(key), new SensorType<U>(sensorSupplier));
    }
    
    static {
        DUMMY = register("dummy", DummySensor::new);
        NEAREST_ITEMS = register("nearest_items", NearestItemSensor::new);
        NEAREST_LIVING_ENTITIES = register("nearest_living_entities", NearestLivingEntitySensor::new);
        NEAREST_PLAYERS = register("nearest_players", PlayerSensor::new);
        NEAREST_BED = register("nearest_bed", NearestBedSensor::new);
        HURT_BY = register("hurt_by", HurtBySensor::new);
        VILLAGER_HOSTILES = register("villager_hostiles", VillagerHostilesSensor::new);
        VILLAGER_BABIES = register("villager_babies", VillagerBabiesSensor::new);
        SECONDARY_POIS = register("secondary_pois", SecondaryPoiSensor::new);
        GOLEM_DETECTED = register("golem_detected", GolemSensor::new);
        ARMADILLO_SCARE_DETECTED = register("armadillo_scare_detected", () -> new MobSensor(5, Armadillo::isScaredBy, Armadillo::canStayRolledUp, MemoryModuleType.DANGER_DETECTED_RECENTLY, 80));
        PIGLIN_SPECIFIC_SENSOR = register("piglin_specific_sensor", PiglinSpecificSensor::new);
        PIGLIN_BRUTE_SPECIFIC_SENSOR = register("piglin_brute_specific_sensor", PiglinBruteSpecificSensor::new);
        HOGLIN_SPECIFIC_SENSOR = register("hoglin_specific_sensor", HoglinSpecificSensor::new);
        NEAREST_ADULT = register("nearest_adult", AdultSensor::new);
        NEAREST_ADULT_ANY_TYPE = register("nearest_adult_any_type", AdultSensorAnyType::new);
        AXOLOTL_ATTACKABLES = register("axolotl_attackables", AxolotlAttackablesSensor::new);
        FOOD_TEMPTATIONS = register("food_temptations", TemptingSensor::forAnimal);
        AXOLOTL_TEMPTATIONS = register("axolotl_temptations", () -> new TemptingSensor(GlobalTemptationLookup.AXOLOTL_TEMPTATIONS));
        GOAT_TEMPTATIONS = register("goat_temptations", () -> new TemptingSensor(GlobalTemptationLookup.GOAT_TEMPTATIONS));
        CAMEL_TEMPTATIONS = register("camel_temptations", () -> new TemptingSensor(GlobalTemptationLookup.CAMEL_TEMPTATIONS));
        ARMADILLO_TEMPTATIONS = register("armadillo_temptations", () -> new TemptingSensor(GlobalTemptationLookup.ARMADILLO_TEMPTATIONS));
        SNIFFER_TEMPTATIONS = register("sniffer_temptations", () -> new TemptingSensor(GlobalTemptationLookup.SNIFFER_TEMPTATIONS));
        HAPPY_GHAST_TEMPTATIONS = register("happy_ghast_temptations", () -> new TemptingSensor(GlobalTemptationLookup.HAPPY_GHAST_TEMPTATIONS));
        FROG_TEMPTATIONS = register("frog_temptations", () -> new TemptingSensor(GlobalTemptationLookup.FROG_TEMPTATIONS));
        NAUTILUS_TEMPTATIONS = register("nautilus_temptations", () -> new TemptingSensor(GlobalTemptationLookup.NAUTILUS_TEMPTATIONS));
        FROG_ATTACKABLES = register("frog_attackables", FrogAttackablesSensor::new);
        IS_IN_WATER = register("is_in_water", IsInWaterSensor::new);
        WARDEN_ENTITY_SENSOR = register("warden_entity_sensor", WardenEntitySensor::new);
        BREEZE_ATTACK_ENTITY_SENSOR = register("breeze_attack_entity_sensor", BreezeAttackEntitySensor::new);
    }
}
