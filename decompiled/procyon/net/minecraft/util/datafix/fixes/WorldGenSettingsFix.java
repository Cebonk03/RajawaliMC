// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.Typed;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.apache.commons.lang3.math.NumberUtils;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.Optional;
import java.util.Locale;
import java.util.Map;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicLike;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.DataFix;

public class WorldGenSettingsFix extends DataFix
{
    private static final String VILLAGE = "minecraft:village";
    private static final String DESERT_PYRAMID = "minecraft:desert_pyramid";
    private static final String IGLOO = "minecraft:igloo";
    private static final String JUNGLE_TEMPLE = "minecraft:jungle_pyramid";
    private static final String SWAMP_HUT = "minecraft:swamp_hut";
    private static final String PILLAGER_OUTPOST = "minecraft:pillager_outpost";
    private static final String END_CITY = "minecraft:endcity";
    private static final String WOODLAND_MANSION = "minecraft:mansion";
    private static final String OCEAN_MONUMENT = "minecraft:monument";
    private static final ImmutableMap<String, StructureFeatureConfiguration> DEFAULTS;
    
    public WorldGenSettingsFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("WorldGenSettings building", this.getInputSchema().getType(References.WORLD_GEN_SETTINGS), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)WorldGenSettingsFix::fix));
    }
    
    private static <T> Dynamic<T> noise(final long seed, final DynamicLike<T> data, final Dynamic<T> settings, final Dynamic<T> biomeNoise) {
        return data.createMap(ImmutableMap.of(data.createString("type"), data.createString("minecraft:noise"), data.createString("biome_source"), biomeNoise, data.createString("seed"), data.createLong(seed), data.createString("settings"), settings));
    }
    
    private static <T> Dynamic<T> vanillaBiomeSource(final Dynamic<T> data, final long seed, final boolean legacyBiomeInitLayer, final boolean largeBiomes) {
        final ImmutableMap.Builder<Dynamic<T>, Dynamic<T>> builder = (ImmutableMap.Builder<Dynamic<T>, Dynamic<T>>)ImmutableMap.builder().put(data.createString("type"), data.createString("minecraft:vanilla_layered")).put(data.createString("seed"), data.createLong(seed)).put(data.createString("large_biomes"), data.createBoolean(largeBiomes));
        if (legacyBiomeInitLayer) {
            builder.put(data.createString("legacy_biome_init_layer"), data.createBoolean(legacyBiomeInitLayer));
        }
        return data.createMap(builder.build());
    }
    
    private static <T> Dynamic<T> fix(final Dynamic<T> data) {
        final DynamicOps<T> ops = data.getOps();
        final long _long = data.get("RandomSeed").asLong(0L);
        final Optional<String> optional = data.get("generatorName").asString().map(string1 -> string1.toLowerCase(Locale.ROOT)).result();
        final Optional<String> optional2 = data.get("legacy_custom_options").asString().result().map((Function<? super String, ? extends Optional<String>>)Optional::of).orElseGet(() -> optional.equals(Optional.of("customized")) ? data.get("generatorOptions").asString().result() : Optional.empty());
        boolean flag = false;
        Dynamic<T> dynamic;
        if (optional.equals(Optional.of("customized"))) {
            dynamic = defaultOverworld(data, _long);
        }
        else if (optional.isEmpty()) {
            dynamic = defaultOverworld(data, _long);
        }
        else {
            final String s;
            final String _boolean = s = optional.get();
            switch (s) {
                case "flat": {
                    final OptionalDynamic<T> optionalDynamic = data.get("generatorOptions");
                    final Map<Dynamic<T>, Dynamic<T>> map = fixFlatStructures(ops, optionalDynamic);
                    dynamic = data.createMap(ImmutableMap.of(data.createString("type"), data.createString("minecraft:flat"), data.createString("settings"), data.createMap(ImmutableMap.of(data.createString("structures"), data.createMap(map), data.createString("layers"), (Dynamic<Object>)optionalDynamic.get("layers").result().orElseGet(() -> data.createList(Stream.of(data.createMap(ImmutableMap.of(data.createString("height"), data.createInt(1), data.createString("block"), data.createString("minecraft:bedrock"))), data.createMap(ImmutableMap.of(data.createString("height"), data.createInt(2), data.createString("block"), data.createString("minecraft:dirt"))), data.createMap(ImmutableMap.of(data.createString("height"), data.createInt(1), data.createString("block"), data.createString("minecraft:grass_block")))))), data.createString("biome"), data.createString(optionalDynamic.get("biome").asString("minecraft:plains"))))));
                    break;
                }
                case "debug_all_block_states": {
                    dynamic = data.createMap(ImmutableMap.of(data.createString("type"), data.createString("minecraft:debug")));
                    break;
                }
                case "buffet": {
                    final OptionalDynamic<T> optionalDynamic2 = data.get("generatorOptions");
                    final OptionalDynamic<?> optionalDynamic3 = optionalDynamic2.get("chunk_generator");
                    final Optional<String> optional3 = optionalDynamic3.get("type").asString().result();
                    Dynamic<T> dynamic2;
                    if (Objects.equals(optional3, Optional.of("minecraft:caves"))) {
                        dynamic2 = data.createString("minecraft:caves");
                        flag = true;
                    }
                    else if (Objects.equals(optional3, Optional.of("minecraft:floating_islands"))) {
                        dynamic2 = data.createString("minecraft:floating_islands");
                    }
                    else {
                        dynamic2 = data.createString("minecraft:overworld");
                    }
                    final Dynamic<T> dynamic3 = optionalDynamic2.get("biome_source").result().orElseGet(() -> data.createMap(ImmutableMap.of(data.createString("type"), data.createString("minecraft:fixed"))));
                    Dynamic<T> dynamic4 = null;
                    if (dynamic3.get("type").asString().result().equals(Optional.of("minecraft:fixed"))) {
                        final String string = dynamic3.get("options").get("biomes").asStream().findFirst().flatMap(dynamic4 -> dynamic4.asString().result()).orElse("minecraft:ocean");
                        dynamic4 = dynamic3.remove("options").set("biome", data.createString(string));
                    }
                    else {
                        dynamic4 = dynamic3;
                    }
                    dynamic = noise(_long, data, dynamic2, dynamic4);
                    break;
                }
                default: {
                    final boolean flag2 = optional.get().equals("default");
                    final boolean flag3 = optional.get().equals("default_1_1") || (flag2 && data.get("generatorVersion").asInt(0) == 0);
                    final boolean flag4 = optional.get().equals("amplified");
                    final boolean flag5 = optional.get().equals("largebiomes");
                    dynamic = noise(_long, data, data.createString(flag4 ? "minecraft:amplified" : "minecraft:overworld"), (Dynamic<T>)vanillaBiomeSource((Dynamic<T>)data, _long, flag3, flag5));
                    break;
                }
            }
        }
        final boolean _boolean2 = data.get("MapFeatures").asBoolean(true);
        final boolean _boolean3 = data.get("BonusChest").asBoolean(false);
        final ImmutableMap.Builder<T, T> builder = ImmutableMap.builder();
        builder.put(ops.createString("seed"), ops.createLong(_long));
        builder.put(ops.createString("generate_features"), ops.createBoolean(_boolean2));
        builder.put(ops.createString("bonus_chest"), ops.createBoolean(_boolean3));
        builder.put(ops.createString("dimensions"), vanillaLevels(data, _long, dynamic, flag));
        optional2.ifPresent(string1 -> builder.put(ops.createString("legacy_custom_options"), ops.createString(string1)));
        return new Dynamic<T>(ops, ops.createMap(builder.build()));
    }
    
    protected static <T> Dynamic<T> defaultOverworld(final Dynamic<T> data, final long seed) {
        return noise(seed, data, data.createString("minecraft:overworld"), (Dynamic<T>)vanillaBiomeSource((Dynamic<T>)data, seed, false, false));
    }
    
    protected static <T> T vanillaLevels(final Dynamic<T> data, final long seed, final Dynamic<T> generator, final boolean caves) {
        final DynamicOps<T> ops = data.getOps();
        return ops.createMap(ImmutableMap.of(ops.createString("minecraft:overworld"), ops.createMap(ImmutableMap.of(ops.createString("type"), ops.createString("minecraft:overworld" + (caves ? "_caves" : "")), ops.createString("generator"), generator.getValue())), ops.createString("minecraft:the_nether"), ops.createMap(ImmutableMap.of(ops.createString("type"), ops.createString("minecraft:the_nether"), ops.createString("generator"), noise(seed, data, data.createString("minecraft:nether"), data.createMap(ImmutableMap.of(data.createString("type"), data.createString("minecraft:multi_noise"), data.createString("seed"), data.createLong(seed), data.createString("preset"), data.createString("minecraft:nether")))).getValue())), ops.createString("minecraft:the_end"), ops.createMap(ImmutableMap.of(ops.createString("type"), ops.createString("minecraft:the_end"), ops.createString("generator"), noise(seed, data, data.createString("minecraft:end"), data.createMap(ImmutableMap.of(data.createString("type"), data.createString("minecraft:the_end"), data.createString("seed"), data.createLong(seed)))).getValue()))));
    }
    
    private static <T> Map<Dynamic<T>, Dynamic<T>> fixFlatStructures(final DynamicOps<T> ops, final OptionalDynamic<T> generatorOptions) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     3: dup            
        //     4: bipush          32
        //     6: invokespecial   org/apache/commons/lang3/mutable/MutableInt.<init>:(I)V
        //     9: astore_2        /* mutableInt */
        //    10: new             Lorg/apache/commons/lang3/mutable/MutableInt;
        //    13: dup            
        //    14: iconst_3       
        //    15: invokespecial   org/apache/commons/lang3/mutable/MutableInt.<init>:(I)V
        //    18: astore_3        /* mutableInt1 */
        //    19: new             Lorg/apache/commons/lang3/mutable/MutableInt;
        //    22: dup            
        //    23: sipush          128
        //    26: invokespecial   org/apache/commons/lang3/mutable/MutableInt.<init>:(I)V
        //    29: astore          mutableInt2
        //    31: new             Lorg/apache/commons/lang3/mutable/MutableBoolean;
        //    34: dup            
        //    35: iconst_0       
        //    36: invokespecial   org/apache/commons/lang3/mutable/MutableBoolean.<init>:(Z)V
        //    39: astore          mutableBoolean
        //    41: invokestatic    com/google/common/collect/Maps.newHashMap:()Ljava/util/HashMap;
        //    44: astore          map
        //    46: aload_1         /* generatorOptions */
        //    47: invokevirtual   com/mojang/serialization/OptionalDynamic.result:()Ljava/util/Optional;
        //    50: invokevirtual   java/util/Optional.isEmpty:()Z
        //    53: ifeq            82
        //    56: aload           mutableBoolean
        //    58: invokevirtual   org/apache/commons/lang3/mutable/MutableBoolean.setTrue:()V
        //    61: aload           map
        //    63: ldc             "minecraft:village"
        //    65: getstatic       net/minecraft/util/datafix/fixes/WorldGenSettingsFix.DEFAULTS:Lcom/google/common/collect/ImmutableMap;
        //    68: ldc             "minecraft:village"
        //    70: invokevirtual   com/google/common/collect/ImmutableMap.get:(Ljava/lang/Object;)Ljava/lang/Object;
        //    73: checkcast       Lnet/minecraft/util/datafix/fixes/WorldGenSettingsFix$StructureFeatureConfiguration;
        //    76: invokeinterface java/util/Map.put:(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        //    81: pop            
        //    82: aload_1         /* generatorOptions */
        //    83: ldc_w           "structures"
        //    86: invokevirtual   com/mojang/serialization/OptionalDynamic.get:(Ljava/lang/String;)Lcom/mojang/serialization/OptionalDynamic;
        //    89: invokedynamic   BootstrapMethod #9, apply:()Ljava/util/function/Function;
        //    94: invokevirtual   com/mojang/serialization/OptionalDynamic.flatMap:(Ljava/util/function/Function;)Lcom/mojang/serialization/DataResult;
        //    97: aload           mutableBoolean
        //    99: aload_2         /* mutableInt */
        //   100: aload_3         /* mutableInt1 */
        //   101: aload           mutableInt2
        //   103: aload           map
        //   105: invokedynamic   BootstrapMethod #10, accept:(Lorg/apache/commons/lang3/mutable/MutableBoolean;Lorg/apache/commons/lang3/mutable/MutableInt;Lorg/apache/commons/lang3/mutable/MutableInt;Lorg/apache/commons/lang3/mutable/MutableInt;Ljava/util/Map;)Ljava/util/function/Consumer;
        //   110: invokeinterface com/mojang/serialization/DataResult.ifSuccess:(Ljava/util/function/Consumer;)Lcom/mojang/serialization/DataResult;
        //   115: pop            
        //   116: invokestatic    com/google/common/collect/ImmutableMap.builder:()Lcom/google/common/collect/ImmutableMap$Builder;
        //   119: astore          builder
        //   121: aload           builder
        //   123: aload_1         /* generatorOptions */
        //   124: ldc_w           "structures"
        //   127: invokevirtual   com/mojang/serialization/OptionalDynamic.createString:(Ljava/lang/String;)Lcom/mojang/serialization/Dynamic;
        //   130: aload_1         /* generatorOptions */
        //   131: aload           map
        //   133: invokeinterface java/util/Map.entrySet:()Ljava/util/Set;
        //   138: invokeinterface java/util/Set.stream:()Ljava/util/stream/Stream;
        //   143: aload_1         /* generatorOptions */
        //   144: invokedynamic   BootstrapMethod #11, apply:(Lcom/mojang/serialization/OptionalDynamic;)Ljava/util/function/Function;
        //   149: aload_0         /* ops */
        //   150: invokedynamic   BootstrapMethod #12, apply:(Lcom/mojang/serialization/DynamicOps;)Ljava/util/function/Function;
        //   155: invokestatic    java/util/stream/Collectors.toMap:(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/stream/Collector;
        //   158: invokeinterface java/util/stream/Stream.collect:(Ljava/util/stream/Collector;)Ljava/lang/Object;
        //   163: checkcast       Ljava/util/Map;
        //   166: invokevirtual   com/mojang/serialization/OptionalDynamic.createMap:(Ljava/util/Map;)Lcom/mojang/serialization/Dynamic;
        //   169: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //   172: pop            
        //   173: aload           mutableBoolean
        //   175: invokevirtual   org/apache/commons/lang3/mutable/MutableBoolean.isTrue:()Z
        //   178: ifeq            247
        //   181: aload           builder
        //   183: aload_1         /* generatorOptions */
        //   184: ldc_w           "stronghold"
        //   187: invokevirtual   com/mojang/serialization/OptionalDynamic.createString:(Ljava/lang/String;)Lcom/mojang/serialization/Dynamic;
        //   190: aload_1         /* generatorOptions */
        //   191: aload_1         /* generatorOptions */
        //   192: ldc_w           "distance"
        //   195: invokevirtual   com/mojang/serialization/OptionalDynamic.createString:(Ljava/lang/String;)Lcom/mojang/serialization/Dynamic;
        //   198: aload_1         /* generatorOptions */
        //   199: aload_2         /* mutableInt */
        //   200: invokevirtual   org/apache/commons/lang3/mutable/MutableInt.intValue:()I
        //   203: invokevirtual   com/mojang/serialization/OptionalDynamic.createInt:(I)Lcom/mojang/serialization/Dynamic;
        //   206: aload_1         /* generatorOptions */
        //   207: ldc_w           "spread"
        //   210: invokevirtual   com/mojang/serialization/OptionalDynamic.createString:(Ljava/lang/String;)Lcom/mojang/serialization/Dynamic;
        //   213: aload_1         /* generatorOptions */
        //   214: aload_3         /* mutableInt1 */
        //   215: invokevirtual   org/apache/commons/lang3/mutable/MutableInt.intValue:()I
        //   218: invokevirtual   com/mojang/serialization/OptionalDynamic.createInt:(I)Lcom/mojang/serialization/Dynamic;
        //   221: aload_1         /* generatorOptions */
        //   222: ldc_w           "count"
        //   225: invokevirtual   com/mojang/serialization/OptionalDynamic.createString:(Ljava/lang/String;)Lcom/mojang/serialization/Dynamic;
        //   228: aload_1         /* generatorOptions */
        //   229: aload           mutableInt2
        //   231: invokevirtual   org/apache/commons/lang3/mutable/MutableInt.intValue:()I
        //   234: invokevirtual   com/mojang/serialization/OptionalDynamic.createInt:(I)Lcom/mojang/serialization/Dynamic;
        //   237: invokestatic    com/google/common/collect/ImmutableMap.of:(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        //   240: invokevirtual   com/mojang/serialization/OptionalDynamic.createMap:(Ljava/util/Map;)Lcom/mojang/serialization/Dynamic;
        //   243: invokevirtual   com/google/common/collect/ImmutableMap$Builder.put:(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        //   246: pop            
        //   247: aload           builder
        //   249: invokevirtual   com/google/common/collect/ImmutableMap$Builder.build:()Lcom/google/common/collect/ImmutableMap;
        //   252: areturn        
        //    Signature:
        //  <T:Ljava/lang/Object;>(Lcom/mojang/serialization/DynamicOps<TT;>;Lcom/mojang/serialization/OptionalDynamic<TT;>;)Ljava/util/Map<Lcom/mojang/serialization/Dynamic<TT;>;Lcom/mojang/serialization/Dynamic<TT;>;>;
        //    StackMapTable: 00 02 FF 00 52 00 07 07 01 0E 07 00 CA 07 02 0C 07 02 0C 07 02 0C 07 02 11 07 00 16 00 00 FC 00 A4 07 00 0E
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot invoke "com.strobel.assembler.metadata.TypeReference.getSimpleType()" because the return value of "com.strobel.decompiler.ast.Variable.getType()" is null
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.generateNameForVariable(NameVariables.java:252)
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.assignNamesToVariables(NameVariables.java:185)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.nameVariables(AstMethodBodyBuilder.java:1482)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.populateVariables(AstMethodBodyBuilder.java:1411)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:210)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    private static int getInt(final String string, final int defaultValue) {
        return NumberUtils.toInt(string, defaultValue);
    }
    
    private static int getInt(final String string, final int defaultValue, final int minValue) {
        return Math.max(minValue, getInt(string, defaultValue));
    }
    
    private static void setSpacing(final Map<String, StructureFeatureConfiguration> map, final String structure, final String spacing, final int minValue) {
        final StructureFeatureConfiguration structureFeatureConfiguration = map.getOrDefault(structure, WorldGenSettingsFix.DEFAULTS.get(structure));
        final int _int = getInt(spacing, structureFeatureConfiguration.spacing, minValue);
        map.put(structure, new StructureFeatureConfiguration(_int, structureFeatureConfiguration.separation, structureFeatureConfiguration.salt));
    }
    
    static {
        DEFAULTS = ImmutableMap.builder().put("minecraft:village", new StructureFeatureConfiguration(32, 8, 10387312)).put("minecraft:desert_pyramid", new StructureFeatureConfiguration(32, 8, 14357617)).put("minecraft:igloo", new StructureFeatureConfiguration(32, 8, 14357618)).put("minecraft:jungle_pyramid", new StructureFeatureConfiguration(32, 8, 14357619)).put("minecraft:swamp_hut", new StructureFeatureConfiguration(32, 8, 14357620)).put("minecraft:pillager_outpost", new StructureFeatureConfiguration(32, 8, 165745296)).put("minecraft:monument", new StructureFeatureConfiguration(32, 5, 10387313)).put("minecraft:endcity", new StructureFeatureConfiguration(20, 11, 10387313)).put("minecraft:mansion", new StructureFeatureConfiguration(80, 20, 10387319)).build();
    }
    
    static final class StructureFeatureConfiguration
    {
        public static final Codec<StructureFeatureConfiguration> CODEC;
        final int spacing;
        final int separation;
        final int salt;
        
        public StructureFeatureConfiguration(final int spacing, final int separation, final int salt) {
            this.spacing = spacing;
            this.separation = separation;
            this.salt = salt;
        }
        
        public <T> Dynamic<T> serialize(final DynamicOps<T> ops) {
            return new Dynamic<T>(ops, StructureFeatureConfiguration.CODEC.encodeStart(ops, this).result().orElse(ops.emptyMap()));
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("spacing").forGetter(config -> config.spacing), Codec.INT.fieldOf("separation").forGetter(config -> config.separation), Codec.INT.fieldOf("salt").forGetter(config -> config.salt)).apply(instance, StructureFeatureConfiguration::new));
        }
    }
}
