// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.universeprojects.config.UniverseConfig;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.StringUtils;
import java.util.OptionalLong;
import com.universeprojects.util.secureseed.Globals;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import com.google.gson.Gson;

public class WorldOptions
{
    private static final Gson gson;
    private static final boolean isSecureSeedEnabled;
    public static final MapCodec<WorldOptions> CODEC;
    public static final WorldOptions DEMO_OPTIONS;
    private long[] featureSeed;
    private final long seed;
    private final boolean generateStructures;
    private final boolean generateBonusChest;
    private final Optional<String> legacyCustomOptions;
    
    public WorldOptions(final long seed, final long[] featureSeed, final boolean generateStructures, final boolean bonusChest) {
        this(seed, featureSeed, generateStructures, bonusChest, Optional.empty());
    }
    
    private WorldOptions(final long seed, final String featureSeedJson, final boolean generateStructures, final boolean bonusChest, final Optional<String> legacyCustomOptions) {
        this(seed, WorldOptions.gson.fromJson(featureSeedJson, long[].class), generateStructures, bonusChest, legacyCustomOptions);
    }
    
    private WorldOptions(final long seed, final long[] featureSeed, final boolean generateStructures, final boolean bonusChest, final Optional<String> legacyCustomOptions) {
        this(seed, generateStructures, bonusChest, legacyCustomOptions);
        this.featureSeed = featureSeed;
    }
    
    public WorldOptions(final long seed, final boolean generateStructures, final boolean generateBonusChest) {
        this(seed, generateStructures, generateBonusChest, Optional.empty());
    }
    
    public static WorldOptions defaultWithRandomSeed() {
        return WorldOptions.isSecureSeedEnabled ? new WorldOptions(randomSeed(), Globals.createRandomWorldSeed(), true, false) : new WorldOptions(randomSeed(), true, false);
    }
    
    public static WorldOptions testWorldWithRandomSeed() {
        return new WorldOptions(randomSeed(), false, false);
    }
    
    private WorldOptions(final long seed, final boolean generateStructures, final boolean generateBonusChest, final Optional<String> legacyCustomOptions) {
        this.featureSeed = Globals.createRandomWorldSeed();
        this.seed = seed;
        this.generateStructures = generateStructures;
        this.generateBonusChest = generateBonusChest;
        this.legacyCustomOptions = legacyCustomOptions;
    }
    
    public long[] featureSeed() {
        return this.featureSeed;
    }
    
    private String featureSeedSerialize() {
        return WorldOptions.gson.toJson(this.featureSeed);
    }
    
    public long seed() {
        return this.seed;
    }
    
    public boolean generateStructures() {
        return this.generateStructures;
    }
    
    public boolean generateBonusChest() {
        return this.generateBonusChest;
    }
    
    public boolean isOldCustomizedWorld() {
        return this.legacyCustomOptions.isPresent();
    }
    
    public WorldOptions withBonusChest(final boolean generateBonusChest) {
        return WorldOptions.isSecureSeedEnabled ? new WorldOptions(this.seed, this.featureSeed, this.generateStructures, generateBonusChest, this.legacyCustomOptions) : new WorldOptions(this.seed, this.generateStructures, generateBonusChest, this.legacyCustomOptions);
    }
    
    public WorldOptions withStructures(final boolean generateStructures) {
        return WorldOptions.isSecureSeedEnabled ? new WorldOptions(this.seed, this.featureSeed, generateStructures, this.generateBonusChest, this.legacyCustomOptions) : new WorldOptions(this.seed, generateStructures, this.generateBonusChest, this.legacyCustomOptions);
    }
    
    public WorldOptions withSeed(final OptionalLong seed) {
        return WorldOptions.isSecureSeedEnabled ? new WorldOptions(seed.orElse(randomSeed()), Globals.createRandomWorldSeed(), this.generateStructures, this.generateBonusChest, this.legacyCustomOptions) : new WorldOptions(seed.orElse(randomSeed()), this.generateStructures, this.generateBonusChest, this.legacyCustomOptions);
    }
    
    public static OptionalLong parseSeed(String seed) {
        seed = seed.trim();
        if (StringUtils.isEmpty(seed)) {
            return OptionalLong.empty();
        }
        try {
            return OptionalLong.of(Long.parseLong(seed));
        }
        catch (final NumberFormatException var2) {
            return OptionalLong.of(seed.hashCode());
        }
    }
    
    public static long randomSeed() {
        return RandomSource.create().nextLong();
    }
    
    static {
        gson = new Gson();
        isSecureSeedEnabled = UniverseConfig.useSecureSeedLogic;
        CODEC = RecordCodecBuilder.mapCodec(instance -> WorldOptions.isSecureSeedEnabled ? instance.group(Codec.LONG.fieldOf("seed").stable().forGetter(WorldOptions::seed), Codec.STRING.fieldOf("feature_seed").orElse(WorldOptions.gson.toJson(Globals.createRandomWorldSeed())).stable().forGetter(WorldOptions::featureSeedSerialize), Codec.BOOL.fieldOf("generate_features").orElse(true).stable().forGetter(WorldOptions::generateStructures), Codec.BOOL.fieldOf("bonus_chest").orElse(false).stable().forGetter(WorldOptions::generateBonusChest), Codec.STRING.lenientOptionalFieldOf("legacy_custom_options").stable().forGetter(worldOptions -> worldOptions.legacyCustomOptions)).apply(instance, instance.stable(WorldOptions::new)) : instance.group(Codec.LONG.fieldOf("seed").stable().forGetter(WorldOptions::seed), Codec.BOOL.fieldOf("generate_features").orElse(true).stable().forGetter(WorldOptions::generateStructures), Codec.BOOL.fieldOf("bonus_chest").orElse(false).stable().forGetter(WorldOptions::generateBonusChest), Codec.STRING.lenientOptionalFieldOf("legacy_custom_options").stable().forGetter(worldOptions -> worldOptions.legacyCustomOptions)).apply(instance, instance.stable(WorldOptions::new)));
        DEMO_OPTIONS = (WorldOptions.isSecureSeedEnabled ? new WorldOptions("North Carolina".hashCode(), Globals.createRandomWorldSeed(), true, true) : new WorldOptions("North Carolina".hashCode(), true, true));
    }
}
