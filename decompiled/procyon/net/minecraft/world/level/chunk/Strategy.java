// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import com.universeprojects.util.palette.CompactHashPalette;
import net.minecraft.util.Mth;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.core.IdMap;

public abstract class Strategy<T>
{
    private static final Palette.Factory HASH;
    private static final Configuration HASH_4BIT;
    private static final Configuration HASH_5BIT;
    private static final Configuration HASH_6BIT;
    private static final Configuration HASH_7BIT;
    private static final Configuration HASH_8BIT;
    public static final Palette.Factory SINGLE_VALUE_PALETTE_FACTORY;
    private static final Palette.Factory LINEAR_PALETTE_FACTORY;
    private static final Palette.Factory HASHMAP_PALETTE_FACTORY;
    static final Configuration ZERO_BITS;
    static final Configuration ONE_BIT_LINEAR;
    static final Configuration TWO_BITS_LINEAR;
    static final Configuration THREE_BITS_LINEAR;
    static final Configuration FOUR_BITS_LINEAR;
    static final Configuration FIVE_BITS_HASHMAP;
    static final Configuration SIX_BITS_HASHMAP;
    static final Configuration SEVEN_BITS_HASHMAP;
    static final Configuration EIGHT_BITS_HASHMAP;
    private final IdMap<T> globalMap;
    private final GlobalPalette<T> globalPalette;
    protected final int globalPaletteBitsInMemory;
    private final int bitsPerAxis;
    private final int entryCount;
    
    Strategy(final IdMap<T> globalMap, final int bitsPerAxis) {
        this.globalMap = globalMap;
        this.globalPalette = new GlobalPalette<T>(globalMap);
        this.globalPaletteBitsInMemory = minimumBitsRequiredForDistinctValues(globalMap.size());
        this.bitsPerAxis = bitsPerAxis;
        this.entryCount = 1 << bitsPerAxis * 3;
    }
    
    public static <T> Strategy<T> createForBlockStates(final IdMap<T> globalMap) {
        if (UniverseConfig.compactPalettes) {
            return new Strategy<T>(globalMap, 4) {
                public Configuration getConfigurationForBitCount(final int bits) {
                    return switch (bits) {
                        case 0 -> Strategy.ZERO_BITS;
                        case 1,  2 -> Strategy.FOUR_BITS_LINEAR;
                        case 3,  4 -> Strategy.HASH_4BIT;
                        case 5 -> Strategy.HASH_5BIT;
                        case 6 -> Strategy.HASH_6BIT;
                        case 7 -> Strategy.HASH_7BIT;
                        case 8 -> Strategy.HASH_8BIT;
                        default -> new Configuration.Global(super.globalPaletteBitsInMemory, bits);
                    };
                }
            };
        }
        return new Strategy<T>(globalMap, 4) {
            public Configuration getConfigurationForBitCount(final int bits) {
                return switch (bits) {
                    case 0 -> Strategy.ZERO_BITS;
                    case 1,  2,  3,  4 -> Strategy.FOUR_BITS_LINEAR;
                    case 5 -> Strategy.FIVE_BITS_HASHMAP;
                    case 6 -> Strategy.SIX_BITS_HASHMAP;
                    case 7 -> Strategy.SEVEN_BITS_HASHMAP;
                    case 8 -> Strategy.EIGHT_BITS_HASHMAP;
                    default -> new Configuration.Global(super.globalPaletteBitsInMemory, bits);
                };
            }
        };
    }
    
    public static <T> Strategy<T> createForBiomes(final IdMap<T> globalMap) {
        return new Strategy<T>(globalMap, 2) {
            public Configuration getConfigurationForBitCount(final int bits) {
                return switch (bits) {
                    case 0 -> Strategy.ZERO_BITS;
                    case 1 -> Strategy.ONE_BIT_LINEAR;
                    case 2 -> Strategy.TWO_BITS_LINEAR;
                    case 3 -> Strategy.THREE_BITS_LINEAR;
                    default -> new Configuration.Global(super.globalPaletteBitsInMemory, bits);
                };
            }
        };
    }
    
    public int entryCount() {
        return this.entryCount;
    }
    
    public int getIndex(final int x, final int y, final int z) {
        return (y << this.bitsPerAxis | z) << this.bitsPerAxis | x;
    }
    
    public IdMap<T> globalMap() {
        return this.globalMap;
    }
    
    public GlobalPalette<T> globalPalette() {
        return this.globalPalette;
    }
    
    protected abstract Configuration getConfigurationForBitCount(final int p0);
    
    protected Configuration getConfigurationForPaletteSize(final int size) {
        final int i = minimumBitsRequiredForDistinctValues(size);
        return this.getConfigurationForBitCount(i);
    }
    
    private static int minimumBitsRequiredForDistinctValues(final int size) {
        return Mth.ceillog2(size);
    }
    
    static {
        HASH = CompactHashPalette::create;
        HASH_4BIT = new Configuration.Simple(Strategy.HASH, 4);
        HASH_5BIT = new Configuration.Simple(Strategy.HASH, 5);
        HASH_6BIT = new Configuration.Simple(Strategy.HASH, 6);
        HASH_7BIT = new Configuration.Simple(Strategy.HASH, 7);
        HASH_8BIT = new Configuration.Simple(Strategy.HASH, 8);
        SINGLE_VALUE_PALETTE_FACTORY = SingleValuePalette::create;
        LINEAR_PALETTE_FACTORY = LinearPalette::create;
        HASHMAP_PALETTE_FACTORY = HashMapPalette::create;
        ZERO_BITS = new Configuration.Simple(Strategy.SINGLE_VALUE_PALETTE_FACTORY, 0);
        ONE_BIT_LINEAR = new Configuration.Simple(Strategy.LINEAR_PALETTE_FACTORY, 1);
        TWO_BITS_LINEAR = new Configuration.Simple(Strategy.LINEAR_PALETTE_FACTORY, 2);
        THREE_BITS_LINEAR = new Configuration.Simple(Strategy.LINEAR_PALETTE_FACTORY, 3);
        FOUR_BITS_LINEAR = new Configuration.Simple(Strategy.LINEAR_PALETTE_FACTORY, 4);
        FIVE_BITS_HASHMAP = new Configuration.Simple(Strategy.HASHMAP_PALETTE_FACTORY, 5);
        SIX_BITS_HASHMAP = new Configuration.Simple(Strategy.HASHMAP_PALETTE_FACTORY, 6);
        SEVEN_BITS_HASHMAP = new Configuration.Simple(Strategy.HASHMAP_PALETTE_FACTORY, 7);
        EIGHT_BITS_HASHMAP = new Configuration.Simple(Strategy.HASHMAP_PALETTE_FACTORY, 8);
    }
}
