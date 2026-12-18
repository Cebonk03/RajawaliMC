// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.FamilyOptic;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import com.mojang.datafixers.util.Either;
import javax.annotation.Nullable;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.families.TypeFamily;

public interface TypeTemplate
{
    int size();
    
    TypeFamily apply(final TypeFamily p0);
    
    default Type<?> toSimpleType() {
        return this.apply((TypeFamily)new TypeTemplate.TypeTemplate$1(this)).apply(-1);
    }
    
     <A, B> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int p0, @Nullable final String p1, final Type<A> p2, final Type<B> p3);
    
    IntFunction<RewriteResult<?, ?>> hmap(final TypeFamily p0, final IntFunction<RewriteResult<?, ?>> p1);
    
     <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> p0, final Type<A> p1, final Type<B> p2);
}
