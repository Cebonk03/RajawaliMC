// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryFileCodec;
import com.mojang.datafixers.util.Function11;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.data.worldgen.SurfaceRuleData;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.biome.Climate;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;

record NoiseGeneratorSettings(NoiseSettings noiseSettings, BlockState defaultBlock, BlockState defaultFluid, NoiseRouter noiseRouter, SurfaceRules.RuleSource surfaceRule, List<Climate.ParameterPoint> spawnTarget, int seaLevel, @Deprecated boolean disableMobGeneration, boolean aquifersEnabled, boolean oreVeinsEnabled, boolean useLegacyRandomSource) {
    public static final Codec<NoiseGeneratorSettings> DIRECT_CODEC;
    public static final Codec<Holder<NoiseGeneratorSettings>> CODEC;
    public static final ResourceKey<NoiseGeneratorSettings> OVERWORLD;
    public static final ResourceKey<NoiseGeneratorSettings> LARGE_BIOMES;
    public static final ResourceKey<NoiseGeneratorSettings> AMPLIFIED;
    public static final ResourceKey<NoiseGeneratorSettings> NETHER;
    public static final ResourceKey<NoiseGeneratorSettings> END;
    public static final ResourceKey<NoiseGeneratorSettings> CAVES;
    public static final ResourceKey<NoiseGeneratorSettings> FLOATING_ISLANDS;
    
    public boolean isAquifersEnabled() {
        return this.aquifersEnabled && !SharedConstants.DEBUG_DISABLE_AQUIFERS;
    }
    
    public boolean oreVeinsEnabled() {
        return this.oreVeinsEnabled && !SharedConstants.DEBUG_DISABLE_ORE_VEINS;
    }
    
    public WorldgenRandom.Algorithm getRandomSource() {
        return this.useLegacyRandomSource ? WorldgenRandom.Algorithm.LEGACY : WorldgenRandom.Algorithm.XOROSHIRO;
    }
    
    public static void bootstrap(final BootstrapContext<NoiseGeneratorSettings> context) {
        context.register(NoiseGeneratorSettings.OVERWORLD, overworld(context, false, false));
        context.register(NoiseGeneratorSettings.LARGE_BIOMES, overworld(context, false, true));
        context.register(NoiseGeneratorSettings.AMPLIFIED, overworld(context, true, false));
        context.register(NoiseGeneratorSettings.NETHER, nether(context));
        context.register(NoiseGeneratorSettings.END, end(context));
        context.register(NoiseGeneratorSettings.CAVES, caves(context));
        context.register(NoiseGeneratorSettings.FLOATING_ISLANDS, floatingIslands(context));
    }
    
    private static NoiseGeneratorSettings end(final BootstrapContext<?> context) {
        return new NoiseGeneratorSettings(NoiseSettings.END_NOISE_SETTINGS, Blocks.END_STONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), NoiseRouterData.end(context.lookup((ResourceKey<? extends Registry<? extends DensityFunction>>)Registries.DENSITY_FUNCTION)), SurfaceRuleData.end(), List.of(), 0, true, false, false, true);
    }
    
    private static NoiseGeneratorSettings nether(final BootstrapContext<?> context) {
        return new NoiseGeneratorSettings(NoiseSettings.NETHER_NOISE_SETTINGS, Blocks.NETHERRACK.defaultBlockState(), Blocks.LAVA.defaultBlockState(), NoiseRouterData.nether(context.lookup((ResourceKey<? extends Registry<? extends DensityFunction>>)Registries.DENSITY_FUNCTION), context.lookup((ResourceKey<? extends Registry<? extends NormalNoise.NoiseParameters>>)Registries.NOISE)), SurfaceRuleData.nether(), List.of(), 32, false, false, false, true);
    }
    
    private static NoiseGeneratorSettings overworld(final BootstrapContext<?> context, final boolean amplified, final boolean large) {
        return new NoiseGeneratorSettings(NoiseSettings.OVERWORLD_NOISE_SETTINGS, Blocks.STONE.defaultBlockState(), Blocks.WATER.defaultBlockState(), NoiseRouterData.overworld(context.lookup((ResourceKey<? extends Registry<? extends DensityFunction>>)Registries.DENSITY_FUNCTION), context.lookup((ResourceKey<? extends Registry<? extends NormalNoise.NoiseParameters>>)Registries.NOISE), large, amplified), SurfaceRuleData.overworld(), new OverworldBiomeBuilder().spawnTarget(), 63, false, true, true, false);
    }
    
    private static NoiseGeneratorSettings caves(final BootstrapContext<?> context) {
        return new NoiseGeneratorSettings(NoiseSettings.CAVES_NOISE_SETTINGS, Blocks.STONE.defaultBlockState(), Blocks.WATER.defaultBlockState(), NoiseRouterData.caves(context.lookup((ResourceKey<? extends Registry<? extends DensityFunction>>)Registries.DENSITY_FUNCTION), context.lookup((ResourceKey<? extends Registry<? extends NormalNoise.NoiseParameters>>)Registries.NOISE)), SurfaceRuleData.overworldLike(false, true, true), List.of(), 32, false, false, false, true);
    }
    
    private static NoiseGeneratorSettings floatingIslands(final BootstrapContext<?> context) {
        return new NoiseGeneratorSettings(NoiseSettings.FLOATING_ISLANDS_NOISE_SETTINGS, Blocks.STONE.defaultBlockState(), Blocks.WATER.defaultBlockState(), NoiseRouterData.floatingIslands(context.lookup((ResourceKey<? extends Registry<? extends DensityFunction>>)Registries.DENSITY_FUNCTION), context.lookup((ResourceKey<? extends Registry<? extends NormalNoise.NoiseParameters>>)Registries.NOISE)), SurfaceRuleData.overworldLike(false, false, false), List.of(), -64, false, false, false, true);
    }
    
    public static NoiseGeneratorSettings dummy() {
        return new NoiseGeneratorSettings(NoiseSettings.OVERWORLD_NOISE_SETTINGS, Blocks.STONE.defaultBlockState(), Blocks.AIR.defaultBlockState(), NoiseRouterData.none(), SurfaceRuleData.air(), List.of(), 63, true, false, false, false);
    }
    
    @Deprecated
    public boolean disableMobGeneration() {
        return this.disableMobGeneration;
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(NoiseSettings.CODEC.fieldOf("noise").forGetter(NoiseGeneratorSettings::noiseSettings), BlockState.CODEC.fieldOf("default_block").forGetter(NoiseGeneratorSettings::defaultBlock), BlockState.CODEC.fieldOf("default_fluid").forGetter(NoiseGeneratorSettings::defaultFluid), NoiseRouter.CODEC.fieldOf("noise_router").forGetter(NoiseGeneratorSettings::noiseRouter), SurfaceRules.RuleSource.CODEC.fieldOf("surface_rule").forGetter(NoiseGeneratorSettings::surfaceRule), Climate.ParameterPoint.CODEC.listOf().fieldOf("spawn_target").forGetter(NoiseGeneratorSettings::spawnTarget), Codec.INT.fieldOf("sea_level").forGetter(NoiseGeneratorSettings::seaLevel), Codec.BOOL.fieldOf("disable_mob_generation").forGetter(NoiseGeneratorSettings::disableMobGeneration), Codec.BOOL.fieldOf("aquifers_enabled").forGetter(NoiseGeneratorSettings::isAquifersEnabled), Codec.BOOL.fieldOf("ore_veins_enabled").forGetter(NoiseGeneratorSettings::oreVeinsEnabled), Codec.BOOL.fieldOf("legacy_random_source").forGetter(NoiseGeneratorSettings::useLegacyRandomSource)).apply(instance, NoiseGeneratorSettings::new));
        CODEC = RegistryFileCodec.create(Registries.NOISE_SETTINGS, NoiseGeneratorSettings.DIRECT_CODEC);
        OVERWORLD = ResourceKey.create((ResourceKey<? extends Registry<NoiseGeneratorSettings>>)Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("overworld"));
        LARGE_BIOMES = ResourceKey.create((ResourceKey<? extends Registry<NoiseGeneratorSettings>>)Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("large_biomes"));
        AMPLIFIED = ResourceKey.create((ResourceKey<? extends Registry<NoiseGeneratorSettings>>)Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("amplified"));
        NETHER = ResourceKey.create((ResourceKey<? extends Registry<NoiseGeneratorSettings>>)Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("nether"));
        END = ResourceKey.create((ResourceKey<? extends Registry<NoiseGeneratorSettings>>)Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("end"));
        CAVES = ResourceKey.create((ResourceKey<? extends Registry<NoiseGeneratorSettings>>)Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("caves"));
        FLOATING_ISLANDS = ResourceKey.create((ResourceKey<? extends Registry<NoiseGeneratorSettings>>)Registries.NOISE_SETTINGS, Identifier.withDefaultNamespace("floating_islands"));
    }
}
