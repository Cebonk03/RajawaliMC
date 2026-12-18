// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.functions.Functions;
import com.mojang.datafixers.View;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.functions.PointFreeRule;
import java.util.Optional;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import com.mojang.datafixers.TypedOptic;
import java.util.BitSet;
import java.util.Objects;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import com.mojang.datafixers.util.Either;
import javax.annotation.Nullable;
import com.mojang.datafixers.FamilyOptic;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.families.TypeFamily;

record RecursivePoint(int index) implements TypeTemplate {
    @Override
    public int size() {
        return this.index + 1;
    }
    
    @Override
    public TypeFamily apply(final TypeFamily family) {
        final Type<?> result = family.apply(this.index);
        return new TypeFamily() {
            @Override
            public Type<?> apply(final int index) {
                return result;
            }
        };
    }
    
    @Override
    public <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> input, final Type<A> aType, final Type<B> bType) {
        return TypeFamily.familyOptic(i -> input.apply(this.index));
    }
    
    @Override
    public <FT, FR> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int index, @Nullable final String name, final Type<FT> type, final Type<FR> resultType) {
        return Either.right(new Type.FieldNotFoundException("Recursion point"));
    }
    
    @Override
    public IntFunction<RewriteResult<?, ?>> hmap(final TypeFamily family, final IntFunction<RewriteResult<?, ?>> function) {
        return i -> {
            final RewriteResult<?, ?> result = (RewriteResult<?, ?>)function.apply(this.index);
            return this.cap(family, result);
        };
    }
    
    public <S, T> RewriteResult<S, T> cap(final TypeFamily family, final RewriteResult<S, T> result) {
        final Type<?> sourceType = family.apply(this.index);
        if (!(sourceType instanceof RecursivePointType)) {
            throw new IllegalArgumentException("Type error: Recursive point template template got a non-recursice type as an input.");
        }
        if (!Objects.equals(result.view().type(), sourceType)) {
            throw new IllegalArgumentException("Type error: hmap function input type");
        }
        final BitSet bitSet = (BitSet)result.recData().clone();
        bitSet.set(this.index);
        return (RewriteResult<S, T>)RewriteResult.create(result.view(), bitSet);
    }
    
    @Override
    public String toString() {
        return "Id[" + this.index;
    }
    
    public static final class RecursivePointType<A> extends Type<A>
    {
        private final RecursiveTypeFamily family;
        private final int index;
        private final Supplier<Type<A>> delegate;
        @Nullable
        private volatile Type<A> type;
        
        public RecursivePointType(final RecursiveTypeFamily family, final int index, final Supplier<Type<A>> delegate) {
            this.family = family;
            this.index = index;
            this.delegate = delegate;
        }
        
        public RecursiveTypeFamily family() {
            return this.family;
        }
        
        public int index() {
            return this.index;
        }
        
        public Type<A> unfold() {
            if (this.type == null) {
                this.type = this.delegate.get();
            }
            return this.type;
        }
        
        @Override
        protected Codec<A> buildCodec() {
            return (Codec<A>)new RecursivePointType.RecursivePoint$RecursivePointType$1(this);
        }
        
        @Override
        public RewriteResult<A, ?> all(final TypeRewriteRule rule, final boolean recurse, final boolean checkIndex) {
            return this.unfold().all(rule, recurse, checkIndex);
        }
        
        @Override
        public Optional<RewriteResult<A, ?>> one(final TypeRewriteRule rule) {
            return this.unfold().one(rule);
        }
        
        @Override
        public Optional<RewriteResult<A, ?>> everywhere(final TypeRewriteRule rule, final PointFreeRule optimizationRule, final boolean recurse, final boolean checkIndex) {
            if (recurse) {
                final Optional<RewriteResult<A, ?>> result = this.family.everywhere(this.index, rule, optimizationRule).map(view -> view);
                if (result.isPresent()) {
                    return result;
                }
            }
            return Optional.of(RewriteResult.nop((Type)this));
        }
        
        @Override
        public Type<?> updateMu(final RecursiveTypeFamily newFamily) {
            return newFamily.apply(this.index);
        }
        
        @Override
        public TypeTemplate buildTemplate() {
            return DSL.id(this.index);
        }
        
        @Override
        public Optional<TaggedChoice.TaggedChoiceType<?>> findChoiceType(final String name, final int index) {
            return this.unfold().findChoiceType(name, this.index);
        }
        
        @Override
        public Optional<Type<?>> findCheckedType(final int index) {
            return this.unfold().findCheckedType(this.index);
        }
        
        @Override
        public Optional<Type<?>> findFieldTypeOpt(final String name) {
            return this.unfold().findFieldTypeOpt(name);
        }
        
        @Override
        public Optional<A> point(final DynamicOps<?> ops) {
            return this.unfold().point(ops);
        }
        
        @Override
        public <FT, FR> Either<TypedOptic<A, ?, FT, FR>, Type.FieldNotFoundException> findTypeInChildren(final Type<FT> type, final Type<FR> resultType, final TypeMatcher<FT, FR> matcher, final boolean recurse) {
            return this.family.findType(this.index, type, resultType, matcher, recurse).mapLeft(o -> {
                if (!Objects.equals(this, o.sType())) {
                    throw new IllegalStateException(":/");
                }
                else {
                    return o;
                }
            });
        }
        
        @Override
        public String toString() {
            return "MuType[" + this.family.name() + "_" + this.index;
        }
        
        @Override
        public boolean equals(final Object obj, final boolean ignoreRecursionPoints, final boolean checkIndex) {
            if (!(obj instanceof RecursivePointType)) {
                return false;
            }
            final RecursivePointType<?> type = (RecursivePointType<?>)obj;
            return (ignoreRecursionPoints || Objects.equals(this.family, type.family)) && this.index == type.index;
        }
        
        @Override
        public int hashCode() {
            int result = this.family.hashCode();
            result = 31 * result + this.index;
            return result;
        }
        
        public View<A, A> in() {
            return (View<A, A>)View.create(Functions.in(this));
        }
        
        public View<A, A> out() {
            return (View<A, A>)View.create(Functions.out(this));
        }
    }
}
