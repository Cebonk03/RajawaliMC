// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm.rules;

import java.util.function.Predicate;
import java.util.function.Function;
import io.papermc.asm.util.DescriptorUtils;
import io.papermc.asm.ClassProcessingContext;
import java.lang.constant.ClassDesc;
import java.util.Set;

public interface OwnableRewriteRule extends RewriteRule
{
    Set<ClassDesc> owners();
    
    default boolean matchesOwner(final ClassProcessingContext context, final String owner) {
        return this.owners().stream().map((Function<? super Object, ?>)DescriptorUtils::toOwner).anyMatch(Predicate.isEqual(owner));
    }
}
