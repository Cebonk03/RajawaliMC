// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import com.mojang.serialization.Codec;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import com.mojang.datafixers.DSL;
import javax.annotation.Nullable;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.optics.profunctors.AffineP;
import com.mojang.datafixers.optics.Optic;
import java.util.Set;
import com.mojang.datafixers.TypedOptic;
import com.mojang.datafixers.optics.Optics;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.optics.profunctors.Profunctor;
import java.util.Objects;
import com.mojang.datafixers.FamilyOptic;
import com.mojang.datafixers.types.families.TypeFamily;
import com.mojang.datafixers.types.Type;

record Const(Type<?> type) implements TypeTemplate {
    @Override
    public int size() {
        return 0;
    }
    
    @Override
    public TypeFamily apply(final TypeFamily family) {
        return new TypeFamily() {
            @Override
            public Type<?> apply(final int index) {
                return Const.this.type;
            }
        };
    }
    
    @Override
    public <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> input, final Type<A> aType, final Type<B> bType) {
        if (Objects.equals(this.type, aType)) {
            return TypeFamily.familyOptic(i -> new TypedOptic((Set)ImmutableSet.of(Profunctor.Mu.TYPE_TOKEN), aType, bType, aType, bType, (Optic)Optics.id()));
        }
        final TypedOptic<?, ?, A, B> ignoreOptic = this.makeIgnoreOptic(this.type, aType, bType);
        return TypeFamily.familyOptic(i -> ignoreOptic);
    }
    
    private <T, A, B> TypedOptic<T, T, A, B> makeIgnoreOptic(final Type<T> type, final Type<A> aType, final Type<B> bType) {
        return (TypedOptic<T, T, A, B>)new TypedOptic(AffineP.Mu.TYPE_TOKEN, (Type)type, (Type)type, (Type)aType, (Type)bType, (Optic)Optics.affine((Function)Either::left, (b, t) -> t));
    }
    
    @Override
    public <FT, FR> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int index, @Nullable final String name, final Type<FT> type, final Type<FR> resultType) {
        return DSL.fieldFinder(name, type).findType(this.type, resultType, false).mapLeft(field -> new Const(field.tType()));
    }
    
    @Override
    public IntFunction<RewriteResult<?, ?>> hmap(final TypeFamily family, final IntFunction<RewriteResult<?, ?>> function) {
        return (IntFunction<RewriteResult<?, ?>>)(i -> RewriteResult.nop((Type)this.type));
    }
    
    @Override
    public String toString() {
        return "Const[" + String.valueOf(this.type);
    }
    
    public static final class PrimitiveType<A> extends Type<A>
    {
        private final Codec<A> codec;
        
        public PrimitiveType(final Codec<A> codec) {
            this.codec = codec;
        }
        
        @Override
        public boolean equals(final Object o, final boolean ignoreRecursionPoints, final boolean checkIndex) {
            return this == o;
        }
        
        @Override
        public TypeTemplate buildTemplate() {
            return DSL.constType(this);
        }
        
        @Override
        protected Codec<A> buildCodec() {
            return this.codec;
        }
        
        @Override
        public String toString() {
            return this.codec.toString();
        }
    }
}
