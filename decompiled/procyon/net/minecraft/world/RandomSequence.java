// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.RandomSupport;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import com.mojang.serialization.Codec;

public class RandomSequence
{
    public static final Codec<RandomSequence> CODEC;
    private final XoroshiroRandomSource source;
    
    public RandomSequence(final XoroshiroRandomSource source) {
        this.source = source;
    }
    
    public RandomSequence(final long seed, final Identifier location) {
        this(createSequence(seed, Optional.of(location)));
    }
    
    public RandomSequence(final long seed, final Optional<Identifier> location) {
        this(createSequence(seed, location));
    }
    
    private static XoroshiroRandomSource createSequence(final long seed, final Optional<Identifier> location) {
        RandomSupport.Seed128bit seed128bit = RandomSupport.upgradeSeedTo128bitUnmixed(seed);
        if (location.isPresent()) {
            seed128bit = seed128bit.xor(seedForKey(location.get()));
        }
        return new XoroshiroRandomSource(seed128bit.mixed());
    }
    
    public static RandomSupport.Seed128bit seedForKey(final Identifier key) {
        return RandomSupport.seedFromHashOf(key.toString());
    }
    
    public RandomSource random() {
        return this.source;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(XoroshiroRandomSource.CODEC.fieldOf("source").forGetter(randomSequence -> randomSequence.source)).apply(instance, RandomSequence::new));
    }
}
