// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import net.minecraft.util.StringRepresentable;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.gamerules.GameRuleMap;
import com.mojang.logging.LogUtils;
import java.util.function.BiFunction;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import org.slf4j.Logger;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

public interface TestEnvironmentDefinition
{
    public static final Codec<TestEnvironmentDefinition> DIRECT_CODEC = BuiltInRegistries.TEST_ENVIRONMENT_DEFINITION_TYPE.byNameCodec().dispatch((Function<? super TestEnvironmentDefinition, ? extends MapCodec<? extends TestEnvironmentDefinition>>)TestEnvironmentDefinition::codec, mapCodec -> mapCodec);
    public static final Codec<Holder<TestEnvironmentDefinition>> CODEC = RegistryFileCodec.create(Registries.TEST_ENVIRONMENT, TestEnvironmentDefinition.DIRECT_CODEC);
    
    default MapCodec<? extends TestEnvironmentDefinition> bootstrap(final Registry<MapCodec<? extends TestEnvironmentDefinition>> registry) {
        Registry.register(registry, "all_of", AllOf.CODEC);
        Registry.register(registry, "game_rules", SetGameRules.CODEC);
        Registry.register(registry, "time_of_day", TimeOfDay.CODEC);
        Registry.register(registry, "weather", Weather.CODEC);
        return Registry.register(registry, "function", Functions.CODEC);
    }
    
    void setup(final ServerLevel p0);
    
    default void teardown(final ServerLevel level) {
    }
    
    MapCodec<? extends TestEnvironmentDefinition> codec();
    
    record AllOf(List<Holder<TestEnvironmentDefinition>> definitions) implements TestEnvironmentDefinition {
        public static final MapCodec<AllOf> CODEC;
        
        public AllOf(final TestEnvironmentDefinition... definitions) {
            this(Arrays.stream(definitions).map((Function<? super TestEnvironmentDefinition, ? extends Holder<TestEnvironmentDefinition>>)Holder::direct).toList());
        }
        
        @Override
        public void setup(final ServerLevel level) {
            this.definitions.forEach(definition -> definition.value().setup(level));
        }
        
        @Override
        public void teardown(final ServerLevel level) {
            this.definitions.forEach(definition -> definition.value().teardown(level));
        }
        
        @Override
        public MapCodec<AllOf> codec() {
            return AllOf.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TestEnvironmentDefinition.CODEC.listOf().fieldOf("definitions").forGetter(AllOf::definitions)).apply(instance, AllOf::new));
        }
    }
    
    record Functions(Optional<Identifier> setupFunction, Optional<Identifier> teardownFunction) implements TestEnvironmentDefinition {
        private static final Logger LOGGER;
        public static final MapCodec<Functions> CODEC;
        
        @Override
        public void setup(final ServerLevel level) {
            this.setupFunction.ifPresent(function -> run(level, function));
        }
        
        @Override
        public void teardown(final ServerLevel level) {
            this.teardownFunction.ifPresent(function -> run(level, function));
        }
        
        private static void run(final ServerLevel level, final Identifier function) {
            final MinecraftServer server = level.getServer();
            final ServerFunctionManager functions = server.getFunctions();
            final Optional<CommandFunction<CommandSourceStack>> optional = functions.get(function);
            if (optional.isPresent()) {
                final CommandSourceStack commandSourceStack = server.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER).withSuppressedOutput().withLevel(level);
                functions.execute(optional.get(), commandSourceStack);
            }
            else {
                Functions.LOGGER.error("Test Batch failed for non-existent function {}", function);
            }
        }
        
        @Override
        public MapCodec<Functions> codec() {
            return Functions.CODEC;
        }
        
        static {
            LOGGER = LogUtils.getLogger();
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Identifier.CODEC.optionalFieldOf("setup").forGetter(Functions::setupFunction), Identifier.CODEC.optionalFieldOf("teardown").forGetter(Functions::teardownFunction)).apply(instance, Functions::new));
        }
    }
    
    record SetGameRules(GameRuleMap gameRulesMap) implements TestEnvironmentDefinition {
        public static final MapCodec<SetGameRules> CODEC;
        
        @Override
        public void setup(final ServerLevel level) {
            final GameRules gameRules = level.getGameRules();
            final MinecraftServer server = level.getServer();
            gameRules.setAll(this.gameRulesMap, level);
        }
        
        @Override
        public void teardown(final ServerLevel level) {
            this.gameRulesMap.keySet().forEach(gameRule -> this.resetRule(level, (GameRule<Object>)gameRule));
        }
        
        private <T> void resetRule(final ServerLevel level, final GameRule<T> rule) {
            level.getGameRules().set(rule, rule.defaultValue(), level);
        }
        
        @Override
        public MapCodec<SetGameRules> codec() {
            return SetGameRules.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(GameRuleMap.CODEC.fieldOf("rules").forGetter(SetGameRules::gameRulesMap)).apply(instance, SetGameRules::new));
        }
    }
    
    record TimeOfDay(int time) implements TestEnvironmentDefinition {
        public static final MapCodec<TimeOfDay> CODEC;
        
        @Override
        public void setup(final ServerLevel level) {
            level.setDayTime(this.time);
        }
        
        @Override
        public MapCodec<TimeOfDay> codec() {
            return TimeOfDay.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("time").forGetter(TimeOfDay::time)).apply(instance, TimeOfDay::new));
        }
    }
    
    record Weather(Type weather) implements TestEnvironmentDefinition {
        public static final MapCodec<Weather> CODEC;
        
        @Override
        public void setup(final ServerLevel level) {
            this.weather.apply(level);
        }
        
        @Override
        public void teardown(final ServerLevel level) {
            level.resetWeatherCycle();
        }
        
        @Override
        public MapCodec<Weather> codec() {
            return Weather.CODEC;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Type.CODEC.fieldOf("weather").forGetter(Weather::weather)).apply(instance, Weather::new));
        }
        
        public enum Type implements StringRepresentable
        {
            CLEAR("clear", 100000, 0, false, false), 
            RAIN("rain", 0, 100000, true, false), 
            THUNDER("thunder", 0, 100000, true, true);
            
            public static final Codec<Type> CODEC;
            private final String id;
            private final int clearTime;
            private final int rainTime;
            private final boolean raining;
            private final boolean thundering;
            
            private Type(final String id, final int clearTime, final int rainTime, final boolean raining, final boolean thundering) {
                this.id = id;
                this.clearTime = clearTime;
                this.rainTime = rainTime;
                this.raining = raining;
                this.thundering = thundering;
            }
            
            void apply(final ServerLevel level) {
                level.setWeatherParameters(this.clearTime, this.rainTime, this.raining, this.thundering);
            }
            
            @Override
            public String getSerializedName() {
                return this.id;
            }
            
            static {
                CODEC = StringRepresentable.fromEnum(Type::values);
            }
        }
    }
}
