// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.resources.Identifier;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.Optional;
import com.mojang.serialization.Codec;

public class IdentifierPattern
{
    public static final Codec<IdentifierPattern> CODEC;
    private final Optional<Pattern> namespacePattern;
    private final Predicate<String> namespacePredicate;
    private final Optional<Pattern> pathPattern;
    private final Predicate<String> pathPredicate;
    private final Predicate<Identifier> locationPredicate;
    
    private IdentifierPattern(final Optional<Pattern> namespacePattern, final Optional<Pattern> pathPattern) {
        this.namespacePattern = namespacePattern;
        this.namespacePredicate = namespacePattern.map((Function<? super Pattern, ? extends Predicate<String>>)Pattern::asPredicate).orElse(namespace -> true);
        this.pathPattern = pathPattern;
        this.pathPredicate = pathPattern.map((Function<? super Pattern, ? extends Predicate<String>>)Pattern::asPredicate).orElse(path -> true);
        this.locationPredicate = (location -> this.namespacePredicate.test(location.getNamespace()) && this.pathPredicate.test(location.getPath()));
    }
    
    public Predicate<String> namespacePredicate() {
        return this.namespacePredicate;
    }
    
    public Predicate<String> pathPredicate() {
        return this.pathPredicate;
    }
    
    public Predicate<Identifier> locationPredicate() {
        return this.locationPredicate;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.PATTERN.optionalFieldOf("namespace").forGetter(identifierPattern -> identifierPattern.namespacePattern), ExtraCodecs.PATTERN.optionalFieldOf("path").forGetter(identifierPattern -> identifierPattern.pathPattern)).apply(instance, IdentifierPattern::new));
    }
}
