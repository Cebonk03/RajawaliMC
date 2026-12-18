/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.chunk;

import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.palette.CompactHashPalette;
import net.minecraft.core.IdMap;
import net.minecraft.util.Mth;
import net.minecraft.world.level.chunk.Configuration;
import net.minecraft.world.level.chunk.GlobalPalette;
import net.minecraft.world.level.chunk.HashMapPalette;
import net.minecraft.world.level.chunk.LinearPalette;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.SingleValuePalette;

public abstract class Strategy<T> {
    private static final Palette.Factory HASH = CompactHashPalette::create;
    private static final Configuration HASH_4BIT = new Configuration.Simple(HASH, 4);
    private static final Configuration HASH_5BIT = new Configuration.Simple(HASH, 5);
    private static final Configuration HASH_6BIT = new Configuration.Simple(HASH, 6);
    private static final Configuration HASH_7BIT = new Configuration.Simple(HASH, 7);
    private static final Configuration HASH_8BIT = new Configuration.Simple(HASH, 8);
    public static final Palette.Factory SINGLE_VALUE_PALETTE_FACTORY = SingleValuePalette::create;
    private static final Palette.Factory LINEAR_PALETTE_FACTORY = LinearPalette::create;
    private static final Palette.Factory HASHMAP_PALETTE_FACTORY = HashMapPalette::create;
    static final Configuration ZERO_BITS = new Configuration.Simple(SINGLE_VALUE_PALETTE_FACTORY, 0);
    static final Configuration ONE_BIT_LINEAR = new Configuration.Simple(LINEAR_PALETTE_FACTORY, 1);
    static final Configuration TWO_BITS_LINEAR = new Configuration.Simple(LINEAR_PALETTE_FACTORY, 2);
    static final Configuration THREE_BITS_LINEAR = new Configuration.Simple(LINEAR_PALETTE_FACTORY, 3);
    static final Configuration FOUR_BITS_LINEAR = new Configuration.Simple(LINEAR_PALETTE_FACTORY, 4);
    static final Configuration FIVE_BITS_HASHMAP = new Configuration.Simple(HASHMAP_PALETTE_FACTORY, 5);
    static final Configuration SIX_BITS_HASHMAP = new Configuration.Simple(HASHMAP_PALETTE_FACTORY, 6);
    static final Configuration SEVEN_BITS_HASHMAP = new Configuration.Simple(HASHMAP_PALETTE_FACTORY, 7);
    static final Configuration EIGHT_BITS_HASHMAP = new Configuration.Simple(HASHMAP_PALETTE_FACTORY, 8);
    private final IdMap<T> globalMap;
    private final GlobalPalette<T> globalPalette;
    protected final int globalPaletteBitsInMemory;
    private final int bitsPerAxis;
    private final int entryCount;

    Strategy(IdMap<T> globalMap, int bitsPerAxis) {
        this.globalMap = globalMap;
        this.globalPalette = new GlobalPalette<T>(globalMap);
        this.globalPaletteBitsInMemory = Strategy.minimumBitsRequiredForDistinctValues(globalMap.size());
        this.bitsPerAxis = bitsPerAxis;
        this.entryCount = 1 << bitsPerAxis * 3;
    }

    public static <T> Strategy<T> createForBlockStates(IdMap<T> globalMap) {
        if (UniverseConfig.compactPalettes) {
            return new Strategy<T>((IdMap)globalMap, 4){
                private static transient /* synthetic */ String NaOWerQwGG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                @Override
                public Configuration getConfigurationForBitCount(int bits) {
                    return switch (bits) {
                        case 0 -> ZERO_BITS;
                        case 1, 2 -> FOUR_BITS_LINEAR;
                        case 3, 4 -> HASH_4BIT;
                        case 5 -> HASH_5BIT;
                        case 6 -> HASH_6BIT;
                        case 7 -> HASH_7BIT;
                        case 8 -> HASH_8BIT;
                        default -> new Configuration.Global(this.globalPaletteBitsInMemory, bits);
                    };
                }
            };
        }
        return new Strategy<T>((IdMap)globalMap, 4){
            private static transient /* synthetic */ String clhxWgfwoa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public Configuration getConfigurationForBitCount(int bits) {
                return switch (bits) {
                    case 0 -> ZERO_BITS;
                    case 1, 2, 3, 4 -> FOUR_BITS_LINEAR;
                    case 5 -> FIVE_BITS_HASHMAP;
                    case 6 -> SIX_BITS_HASHMAP;
                    case 7 -> SEVEN_BITS_HASHMAP;
                    case 8 -> EIGHT_BITS_HASHMAP;
                    default -> new Configuration.Global(this.globalPaletteBitsInMemory, bits);
                };
            }
        };
    }

    public static <T> Strategy<T> createForBiomes(IdMap<T> globalMap) {
        return new Strategy<T>((IdMap)globalMap, 2){
            private static transient /* synthetic */ String FDmBsumWKD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public Configuration getConfigurationForBitCount(int bits) {
                return switch (bits) {
                    case 0 -> ZERO_BITS;
                    case 1 -> ONE_BIT_LINEAR;
                    case 2 -> TWO_BITS_LINEAR;
                    case 3 -> THREE_BITS_LINEAR;
                    default -> new Configuration.Global(this.globalPaletteBitsInMemory, bits);
                };
            }
        };
    }

    public int entryCount() {
        return this.entryCount;
    }

    public int getIndex(int x, int y, int z) {
        return (y << this.bitsPerAxis | z) << this.bitsPerAxis | x;
    }

    public IdMap<T> globalMap() {
        return this.globalMap;
    }

    public GlobalPalette<T> globalPalette() {
        return this.globalPalette;
    }

    protected abstract Configuration getConfigurationForBitCount(int var1);

    protected Configuration getConfigurationForPaletteSize(int size) {
        int i = Strategy.minimumBitsRequiredForDistinctValues(size);
        return this.getConfigurationForBitCount(i);
    }

    private static int minimumBitsRequiredForDistinctValues(int size) {
        return Mth.ceillog2(size);
    }
}

