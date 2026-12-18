// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.selector;

import java.util.function.Function;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;

record SelectorPattern(String pattern, EntitySelector resolved) {
    public static final Codec<SelectorPattern> CODEC;
    
    public static DataResult<SelectorPattern> parse(final String pattern) {
        try {
            final EntitySelectorParser entitySelectorParser = new EntitySelectorParser(new StringReader(pattern), true);
            return DataResult.success(new SelectorPattern(pattern, entitySelectorParser.parse()));
        }
        catch (final CommandSyntaxException var2) {
            return DataResult.error(() -> "Invalid selector component");
        }
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other instanceof final SelectorPattern selectorPattern) {
            if (this.pattern.equals(selectorPattern.pattern)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.pattern.hashCode();
    }
    
    @Override
    public String toString() {
        return this.pattern;
    }
    
    static {
        CODEC = Codec.STRING.comapFlatMap((Function<? super Object, ? extends DataResult<? extends SelectorPattern>>)SelectorPattern::parse, (Function<? super SelectorPattern, ?>)SelectorPattern::pattern);
    }
}
