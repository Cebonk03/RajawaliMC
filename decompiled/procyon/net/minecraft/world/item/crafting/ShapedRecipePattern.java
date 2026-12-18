// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import java.util.Iterator;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.chars.CharSet;
import java.util.Set;
import it.unimi.dsi.fastutil.chars.CharArraySet;
import java.util.ArrayList;
import com.mojang.serialization.DataResult;
import java.util.Map;
import net.minecraft.util.Util;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Optional;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

public final class ShapedRecipePattern
{
    private static final int MAX_SIZE = 3;
    public static final char EMPTY_SLOT = ' ';
    public static final MapCodec<ShapedRecipePattern> MAP_CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, ShapedRecipePattern> STREAM_CODEC;
    private final int width;
    private final int height;
    private final List<Optional<Ingredient>> ingredients;
    private final Optional<Data> data;
    private final int ingredientCount;
    private final boolean symmetrical;
    
    public ShapedRecipePattern(final int width, final int height, final List<Optional<Ingredient>> ingredients, final Optional<Data> data) {
        this.width = width;
        this.height = height;
        this.ingredients = ingredients;
        this.data = data;
        this.ingredientCount = (int)ingredients.stream().flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).count();
        this.symmetrical = Util.isSymmetrical(width, height, ingredients);
    }
    
    private static ShapedRecipePattern createFromNetwork(final Integer width, final Integer height, final List<Optional<Ingredient>> ingredients) {
        return new ShapedRecipePattern(width, height, ingredients, Optional.empty());
    }
    
    public static ShapedRecipePattern of(final Map<Character, Ingredient> key, final String... pattern) {
        return of(key, List.of(pattern));
    }
    
    public static ShapedRecipePattern of(final Map<Character, Ingredient> key, final List<String> pattern) {
        final Data data = new Data(key, pattern);
        return unpack(data).getOrThrow();
    }
    
    private static DataResult<ShapedRecipePattern> unpack(final Data data) {
        final String[] strings = shrink(data.pattern);
        final int len = strings[0].length();
        final int i = strings.length;
        final List<Optional<Ingredient>> list = new ArrayList<Optional<Ingredient>>(len * i);
        final CharSet set = new CharArraySet(data.key.keySet());
        for (final String string : strings) {
            for (int i2 = 0; i2 < string.length(); ++i2) {
                final char c = string.charAt(i2);
                Optional<Ingredient> optional;
                if (c == ' ') {
                    optional = Optional.empty();
                }
                else {
                    final Ingredient ingredient = data.key.get(c);
                    if (ingredient == null) {
                        return DataResult.error(() -> "Pattern references symbol '" + c + "' but it's not defined in the key");
                    }
                    optional = Optional.of(ingredient);
                }
                set.remove(c);
                list.add(optional);
            }
        }
        return set.isEmpty() ? DataResult.success(new ShapedRecipePattern(len, i, list, Optional.of(data))) : DataResult.error(() -> "Key defines symbols that aren't used in pattern: " + String.valueOf(set));
    }
    
    @VisibleForTesting
    static String[] shrink(final List<String> pattern) {
        int i = Integer.MAX_VALUE;
        int i2 = 0;
        int i3 = 0;
        int i4 = 0;
        for (int i5 = 0; i5 < pattern.size(); ++i5) {
            final String string = pattern.get(i5);
            i = Math.min(i, firstNonEmpty(string));
            final int i6 = lastNonEmpty(string);
            i2 = Math.max(i2, i6);
            if (i6 < 0) {
                if (i3 == i5) {
                    ++i3;
                }
                ++i4;
            }
            else {
                i4 = 0;
            }
        }
        if (pattern.size() == i4) {
            return new String[0];
        }
        final String[] strings = new String[pattern.size() - i4 - i3];
        for (int i7 = 0; i7 < strings.length; ++i7) {
            strings[i7] = pattern.get(i7 + i3).substring(i, i2 + 1);
        }
        return strings;
    }
    
    private static int firstNonEmpty(final String row) {
        int i;
        for (i = 0; i < row.length() && row.charAt(i) == ' '; ++i) {}
        return i;
    }
    
    private static int lastNonEmpty(final String row) {
        int i;
        for (i = row.length() - 1; i >= 0 && row.charAt(i) == ' '; --i) {}
        return i;
    }
    
    public boolean matches(final CraftingInput input) {
        if (input.ingredientCount() != this.ingredientCount) {
            return false;
        }
        if (input.width() == this.width && input.height() == this.height) {
            if (!this.symmetrical && this.matches(input, true)) {
                return true;
            }
            if (this.matches(input, false)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean matches(final CraftingInput input, final boolean symmetrical) {
        for (int i = 0; i < this.height; ++i) {
            for (int i2 = 0; i2 < this.width; ++i2) {
                Optional<Ingredient> optional;
                if (symmetrical) {
                    optional = this.ingredients.get(this.width - i2 - 1 + i * this.width);
                }
                else {
                    optional = this.ingredients.get(i2 + i * this.width);
                }
                final ItemStack item = input.getItem(i2, i);
                if (!Ingredient.testOptionalIngredient(optional, item)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    public int width() {
        return this.width;
    }
    
    public int height() {
        return this.height;
    }
    
    public List<Optional<Ingredient>> ingredients() {
        return this.ingredients;
    }
    
    static {
        MAP_CODEC = Data.MAP_CODEC.flatXmap((Function<? super Data, ? extends DataResult<? extends ShapedRecipePattern>>)ShapedRecipePattern::unpack, pattern -> pattern.data.map((Function<? super Data, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Cannot encode unpacked recipe")));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, shapedRecipePattern -> shapedRecipePattern.width, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, shapedRecipePattern -> shapedRecipePattern.height, (StreamCodec<? super RegistryFriendlyByteBuf, List<Optional<Ingredient>>>)Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, Optional<Ingredient>, T3>)ByteBufCodecs.list()), shapedRecipePattern -> shapedRecipePattern.ingredients, ShapedRecipePattern::createFromNetwork);
    }
    
    record Data(Map<Character, Ingredient> key, List<String> pattern) {
        private static final Codec<List<String>> PATTERN_CODEC;
        private static final Codec<Character> SYMBOL_CODEC;
        public static final MapCodec<Data> MAP_CODEC;
        
        static {
            PATTERN_CODEC = Codec.STRING.listOf().comapFlatMap(patternEntry -> {
                if (patternEntry.size() > 3) {
                    return DataResult.error(() -> "Invalid pattern: too many rows, 3 is maximum");
                }
                else if (patternEntry.isEmpty()) {
                    return DataResult.error(() -> "Invalid pattern: empty pattern not allowed");
                }
                else {
                    final int len = patternEntry.getFirst().length();
                    patternEntry.iterator();
                    final Iterator iterator;
                    while (iterator.hasNext()) {
                        final String string = iterator.next();
                        if (string.length() > 3) {
                            return DataResult.error(() -> "Invalid pattern: too many columns, 3 is maximum");
                        }
                        else if (len != string.length()) {
                            return DataResult.error(() -> "Invalid pattern: each row must be the same width");
                        }
                        else {
                            continue;
                        }
                    }
                    return (DataResult<Object>)DataResult.success(patternEntry);
                }
            }, (Function<? super List<String>, ? extends List<Object>>)Function.identity());
            SYMBOL_CODEC = Codec.STRING.comapFlatMap(symbol -> {
                if (symbol.length() != 1) {
                    return DataResult.error(() -> "Invalid key entry: '" + symbol + "' is an invalid symbol (must be 1 character only).");
                }
                else {
                    return (DataResult<Object>)(" ".equals(symbol) ? DataResult.error(() -> "Invalid key entry: ' ' is a reserved symbol.") : DataResult.success(symbol.charAt(0)));
                }
            }, (Function<? super Character, ?>)String::valueOf);
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.strictUnboundedMap(Data.SYMBOL_CODEC, Ingredient.CODEC).fieldOf("key").forGetter(data -> data.key), Data.PATTERN_CODEC.fieldOf("pattern").forGetter(data -> data.pattern)).apply(instance, Data::new));
        }
    }
}
