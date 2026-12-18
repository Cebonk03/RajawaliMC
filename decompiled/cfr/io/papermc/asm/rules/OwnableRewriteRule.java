/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.rules;

import io.papermc.asm.ClassProcessingContext;
import io.papermc.asm.rules.RewriteRule;
import io.papermc.asm.util.DescriptorUtils;
import java.lang.constant.ClassDesc;
import java.util.Set;
import java.util.function.Predicate;

public interface OwnableRewriteRule
extends RewriteRule {
    public Set<ClassDesc> owners();

    default public boolean matchesOwner(ClassProcessingContext context, String owner) {
        return this.owners().stream().map(DescriptorUtils::toOwner).anyMatch(Predicate.isEqual(owner));
    }
}

