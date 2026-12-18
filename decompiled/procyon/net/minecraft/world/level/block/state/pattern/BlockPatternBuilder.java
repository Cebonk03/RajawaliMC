// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.pattern;

import java.lang.reflect.Array;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.ArrayUtils;
import it.unimi.dsi.fastutil.chars.CharOpenHashSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.chars.CharSet;
import java.util.function.Predicate;
import java.util.Map;
import java.util.List;

public class BlockPatternBuilder
{
    private final List<String[]> pattern;
    private final Map<Character, Predicate<BlockInWorld>> lookup;
    private int height;
    private int width;
    private final CharSet unknownCharacters;
    
    private BlockPatternBuilder() {
        this.pattern = (List<String[]>)Lists.newArrayList();
        this.lookup = (Map<Character, Predicate<BlockInWorld>>)Maps.newHashMap();
        this.unknownCharacters = new CharOpenHashSet();
        this.lookup.put(' ', blockInWorld -> true);
    }
    
    public BlockPatternBuilder aisle(final String... aisle) {
        if (ArrayUtils.isEmpty(aisle) || StringUtils.isEmpty(aisle[0])) {
            throw new IllegalArgumentException("Empty pattern for aisle");
        }
        if (this.pattern.isEmpty()) {
            this.height = aisle.length;
            this.width = aisle[0].length();
        }
        if (aisle.length != this.height) {
            throw new IllegalArgumentException("Expected aisle with height of " + this.height + ", but was given one with a height of " + aisle.length);
        }
        for (final String string : aisle) {
            if (string.length() != this.width) {
                throw new IllegalArgumentException("Not all rows in the given aisle are the correct width (expected " + this.width + ", found one with " + string.length());
            }
            for (final char c : string.toCharArray()) {
                if (!this.lookup.containsKey(c)) {
                    this.unknownCharacters.add(c);
                }
            }
        }
        this.pattern.add(aisle);
        return this;
    }
    
    public static BlockPatternBuilder start() {
        return new BlockPatternBuilder();
    }
    
    public BlockPatternBuilder where(final char symbol, final Predicate<BlockInWorld> blockMatcher) {
        this.lookup.put(symbol, blockMatcher);
        this.unknownCharacters.remove(symbol);
        return this;
    }
    
    public BlockPattern build() {
        return new BlockPattern(this.createPattern());
    }
    
    private Predicate<BlockInWorld>[][][] createPattern() {
        if (!this.unknownCharacters.isEmpty()) {
            throw new IllegalStateException("Predicates for character(s) " + String.valueOf(this.unknownCharacters) + " are missing");
        }
        final Predicate<BlockInWorld>[][][] predicates = (Predicate<BlockInWorld>[][][])Array.newInstance(Predicate.class, this.pattern.size(), this.height, this.width);
        for (int i = 0; i < this.pattern.size(); ++i) {
            for (int i2 = 0; i2 < this.height; ++i2) {
                for (int i3 = 0; i3 < this.width; ++i3) {
                    predicates[i][i2][i3] = this.lookup.get(this.pattern.get(i)[i2].charAt(i3));
                }
            }
        }
        return predicates;
    }
}
