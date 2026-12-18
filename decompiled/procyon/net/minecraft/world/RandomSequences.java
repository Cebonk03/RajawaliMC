// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world;

import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.util.datafix.DataFixTypes;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiConsumer;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.resources.Identifier;
import java.util.Map;
import net.minecraft.world.level.saveddata.SavedDataType;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedData;

public class RandomSequences extends SavedData
{
    public static final Codec<RandomSequences> CODEC;
    public static final SavedDataType<RandomSequences> TYPE;
    private int salt;
    private boolean includeWorldSeed;
    private boolean includeSequenceId;
    private final Map<Identifier, RandomSequence> sequences;
    
    public RandomSequences() {
        this.includeWorldSeed = true;
        this.includeSequenceId = true;
        this.sequences = new Object2ObjectOpenHashMap<Identifier, RandomSequence>();
    }
    
    private RandomSequences(final int salt, final boolean includeWorldSeed, final boolean includeSequenceId, final Map<Identifier, RandomSequence> sequences) {
        this.includeWorldSeed = true;
        this.includeSequenceId = true;
        this.sequences = new Object2ObjectOpenHashMap<Identifier, RandomSequence>();
        this.salt = salt;
        this.includeWorldSeed = includeWorldSeed;
        this.includeSequenceId = includeSequenceId;
        this.sequences.putAll(sequences);
    }
    
    public RandomSource get(final Identifier location, final long seed) {
        final RandomSource randomSource = this.sequences.computeIfAbsent(location, identifier -> this.createSequence(identifier, seed)).random();
        return new DirtyMarkingRandomSource(randomSource);
    }
    
    private RandomSequence createSequence(final Identifier location, final long seed) {
        return this.createSequence(location, seed, this.salt, this.includeWorldSeed, this.includeSequenceId);
    }
    
    private RandomSequence createSequence(final Identifier location, final long seed, final int salt, final boolean includeWorldSeed, final boolean includeSequenceId) {
        final long l = (includeWorldSeed ? seed : 0L) ^ (long)salt;
        return new RandomSequence(l, includeSequenceId ? Optional.of(location) : Optional.empty());
    }
    
    public void forAllSequences(final BiConsumer<Identifier, RandomSequence> action) {
        this.sequences.forEach(action);
    }
    
    public void setSeedDefaults(final int salt, final boolean includeWorldSeed, final boolean includeSequenceId) {
        this.salt = salt;
        this.includeWorldSeed = includeWorldSeed;
        this.includeSequenceId = includeSequenceId;
    }
    
    public int clear() {
        final int size = this.sequences.size();
        this.sequences.clear();
        return size;
    }
    
    public void reset(final Identifier sequence, final long seed) {
        this.sequences.put(sequence, this.createSequence(sequence, seed));
    }
    
    public void reset(final Identifier sequence, final long seed, final int salt, final boolean includeWorldSeed, final boolean includeSequenceId) {
        this.sequences.put(sequence, this.createSequence(sequence, seed, salt, includeWorldSeed, includeSequenceId));
    }
    
    private int salt() {
        return this.salt;
    }
    
    private boolean includeWorldSeed() {
        return this.includeWorldSeed;
    }
    
    private boolean includeSequenceId() {
        return this.includeSequenceId;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("salt").forGetter(RandomSequences::salt), Codec.BOOL.optionalFieldOf("include_world_seed", true).forGetter(RandomSequences::includeWorldSeed), Codec.BOOL.optionalFieldOf("include_sequence_id", true).forGetter(RandomSequences::includeSequenceId), Codec.unboundedMap(Identifier.CODEC, RandomSequence.CODEC).fieldOf("sequences").forGetter(randomSequences -> randomSequences.sequences)).apply(instance, RandomSequences::new));
        TYPE = new SavedDataType<RandomSequences>("random_sequences", RandomSequences::new, RandomSequences.CODEC, DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES);
    }
    
    class DirtyMarkingRandomSource implements RandomSource
    {
        private final RandomSource random;
        
        DirtyMarkingRandomSource(final RandomSource random) {
            this.random = random;
        }
        
        @Override
        public RandomSource fork() {
            RandomSequences.this.setDirty();
            return this.random.fork();
        }
        
        @Override
        public PositionalRandomFactory forkPositional() {
            RandomSequences.this.setDirty();
            return this.random.forkPositional();
        }
        
        @Override
        public void setSeed(final long seed) {
            RandomSequences.this.setDirty();
            this.random.setSeed(seed);
        }
        
        @Override
        public int nextInt() {
            RandomSequences.this.setDirty();
            return this.random.nextInt();
        }
        
        @Override
        public int nextInt(final int bound) {
            RandomSequences.this.setDirty();
            return this.random.nextInt(bound);
        }
        
        @Override
        public long nextLong() {
            RandomSequences.this.setDirty();
            return this.random.nextLong();
        }
        
        @Override
        public boolean nextBoolean() {
            RandomSequences.this.setDirty();
            return this.random.nextBoolean();
        }
        
        @Override
        public float nextFloat() {
            RandomSequences.this.setDirty();
            return this.random.nextFloat();
        }
        
        @Override
        public double nextDouble() {
            RandomSequences.this.setDirty();
            return this.random.nextDouble();
        }
        
        @Override
        public double nextGaussian() {
            RandomSequences.this.setDirty();
            return this.random.nextGaussian();
        }
        
        @Override
        public boolean equals(final Object other) {
            if (this != other) {
                if (other instanceof final DirtyMarkingRandomSource dirtyMarkingRandomSource) {
                    if (this.random.equals(dirtyMarkingRandomSource.random)) {
                        return true;
                    }
                }
                return false;
            }
            return true;
        }
    }
}
