// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.optics.Optic;
import com.google.common.reflect.TypeToken;
import com.mojang.datafixers.optics.profunctors.TraversalP;
import java.util.function.Function;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import com.mojang.datafixers.DataFixUtils;
import java.util.Optional;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import com.mojang.datafixers.util.Either;
import javax.annotation.Nullable;
import com.mojang.datafixers.TypedOptic;
import com.mojang.datafixers.FamilyOptic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.families.TypeFamily;

record Sum(TypeTemplate f, TypeTemplate g) implements TypeTemplate {
    @Override
    public int size() {
        return Math.max(this.f.size(), this.g.size());
    }
    
    @Override
    public TypeFamily apply(final TypeFamily family) {
        return new TypeFamily() {
            @Override
            public Type<?> apply(final int index) {
                return DSL.or(Sum.this.f.apply(family).apply(index), Sum.this.g.apply(family).apply(index));
            }
        };
    }
    
    @Override
    public <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> input, final Type<A> aType, final Type<B> bType) {
        return TypeFamily.familyOptic(i -> this.cap((com.mojang.datafixers.FamilyOptic<Object, Object>)this.f.applyO((com.mojang.datafixers.FamilyOptic<A, B>)input, aType, bType), (com.mojang.datafixers.FamilyOptic<Object, Object>)this.g.applyO((com.mojang.datafixers.FamilyOptic<A, B>)input, aType, bType), i));
    }
    
    private <A, B, LS, RS, LT, RT> TypedOptic<?, ?, A, B> cap(final FamilyOptic<A, B> lo, final FamilyOptic<A, B> ro, final int index) {
        return SumType.mergeOptics((com.mojang.datafixers.TypedOptic<Object, Object, A, B>)lo.apply(index), (com.mojang.datafixers.TypedOptic<Object, Object, A, B>)ro.apply(index));
    }
    
    @Override
    public <FT, FR> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int index, @Nullable final String name, final Type<FT> type, final Type<FR> resultType) {
        final Either<TypeTemplate, Type.FieldNotFoundException> either = this.f.findFieldOrType(index, name, type, resultType);
        return either.map(f2 -> Either.left(new Sum(f2, this.g)), r -> this.g.findFieldOrType(index, name, (Type<Object>)type, (Type<Object>)resultType).mapLeft(g2 -> new Sum(this.f, g2)));
    }
    
    @Override
    public IntFunction<RewriteResult<?, ?>> hmap(final TypeFamily family, final IntFunction<RewriteResult<?, ?>> function) {
        return i -> {
            final RewriteResult<?, ?> f1 = this.f.hmap(family, function).apply(i);
            final RewriteResult<?, ?> f2 = this.g.hmap(family, function).apply(i);
            return this.cap(this.apply(family).apply(i), f1, f2);
        };
    }
    
    private <L, R> RewriteResult<?, ?> cap(final Type<?> type, final RewriteResult<L, ?> f1, final RewriteResult<R, ?> f2) {
        return ((SumType)type).mergeViews(f1, f2);
    }
    
    @Override
    public String toString() {
        return "(" + String.valueOf(this.f) + " | " + String.valueOf(this.g);
    }
    
    public static final class SumType<F, G> extends Type<Either<F, G>>
    {
        protected final Type<F> first;
        protected final Type<G> second;
        private int hashCode;
        
        public SumType(final Type<F> first, final Type<G> second) {
            this.first = first;
            this.second = second;
        }
        
        public Type<F> first() {
            return this.first;
        }
        
        public Type<G> second() {
            return this.second;
        }
        
        @Override
        public RewriteResult<Either<F, G>, ?> all(final TypeRewriteRule rule, final boolean recurse, final boolean checkIndex) {
            return this.mergeViews(this.first.rewriteOrNop(rule), this.second.rewriteOrNop(rule));
        }
        
        public <F2, G2> RewriteResult<Either<F, G>, ?> mergeViews(final RewriteResult<F, F2> leftView, final RewriteResult<G, G2> rightView) {
            final RewriteResult<Either<F, G>, Either<F2, G>> v1 = fixLeft(this, this.first, this.second, leftView);
            final RewriteResult<Either<F2, G>, Either<F2, G2>> v2 = fixRight(v1.view().newType(), (Type<F2>)leftView.view().newType(), this.second, rightView);
            return (RewriteResult<Either<F, G>, ?>)v2.compose((RewriteResult)v1);
        }
        
        @Override
        public Optional<RewriteResult<Either<F, G>, ?>> one(final TypeRewriteRule rule) {
            return DataFixUtils.or(rule.rewrite((Type)this.first).map(v -> fixLeft(this, this.first, this.second, (com.mojang.datafixers.RewriteResult<F, Object>)v)), () -> rule.rewrite((Type)this.second).map(v -> fixRight(this, this.first, this.second, (com.mojang.datafixers.RewriteResult<G, Object>)v)));
        }
        
        private static <F, G, F2> RewriteResult<Either<F, G>, Either<F2, G>> fixLeft(final Type<Either<F, G>> type, final Type<F> first, final Type<G> second, final RewriteResult<F, F2> view) {
            return Type.opticView(type, view, (com.mojang.datafixers.TypedOptic<Either<F, G>, Either<F2, G>, F, F2>)TypedOptic.inj1((Type)first, (Type)second, view.view().newType()));
        }
        
        private static <F, G, G2> RewriteResult<Either<F, G>, Either<F, G2>> fixRight(final Type<Either<F, G>> type, final Type<F> first, final Type<G> second, final RewriteResult<G, G2> view) {
            return Type.opticView(type, view, (com.mojang.datafixers.TypedOptic<Either<F, G>, Either<F, G2>, G, G2>)TypedOptic.inj2((Type)first, (Type)second, view.view().newType()));
        }
        
        @Override
        public Type<?> updateMu(final RecursiveTypeFamily newFamily) {
            return DSL.or(this.first.updateMu(newFamily), this.second.updateMu(newFamily));
        }
        
        @Override
        public TypeTemplate buildTemplate() {
            return DSL.or(this.first.template(), this.second.template());
        }
        
        @Override
        public Optional<TaggedChoice.TaggedChoiceType<?>> findChoiceType(final String name, final int index) {
            return DataFixUtils.or((Optional<? extends TaggedChoice.TaggedChoiceType<?>>)this.first.findChoiceType(name, index), () -> this.second.findChoiceType(name, index));
        }
        
        @Override
        public Optional<Type<?>> findCheckedType(final int index) {
            return DataFixUtils.or((Optional<? extends Type<?>>)this.first.findCheckedType(index), () -> this.second.findCheckedType(index));
        }
        
        @Override
        protected Codec<Either<F, G>> buildCodec() {
            return Codec.either(this.first.codec(), this.second.codec());
        }
        
        @Override
        public String toString() {
            return "(" + String.valueOf(this.first) + " | " + String.valueOf(this.second);
        }
        
        @Override
        public boolean equals(final Object obj, final boolean ignoreRecursionPoints, final boolean checkIndex) {
            if (!(obj instanceof SumType)) {
                return false;
            }
            final SumType<?, ?> that = (SumType<?, ?>)obj;
            return this.first.equals(that.first, ignoreRecursionPoints, checkIndex) && this.second.equals(that.second, ignoreRecursionPoints, checkIndex);
        }
        
        @Override
        public int hashCode() {
            if (this.hashCode == 0) {
                int result = this.first.hashCode();
                result = 31 * result + this.second.hashCode();
                this.hashCode = result;
            }
            return this.hashCode;
        }
        
        @Override
        public Optional<Type<?>> findFieldTypeOpt(final String name) {
            return DataFixUtils.or((Optional<? extends Type<?>>)this.first.findFieldTypeOpt(name), () -> this.second.findFieldTypeOpt(name));
        }
        
        @Override
        public Optional<Either<F, G>> point(final DynamicOps<?> ops) {
            return DataFixUtils.or(this.second.point(ops).map((Function<? super G, ? extends Either<F, G>>)Either::right), () -> this.first.point(ops).map((Function<? super F, ?>)Either::left));
        }
        
        private static <A, B, LS, RS, LT, RT> TypedOptic<Either<LS, RS>, Either<LT, RT>, A, B> mergeOptics(final TypedOptic<LS, LT, A, B> lo, final TypedOptic<RS, RT, A, B> ro) {
            final TypeToken<TraversalP.Mu> bound = TraversalP.Mu.TYPE_TOKEN;
            return (TypedOptic<Either<LS, RS>, Either<LT, RT>, A, B>)new TypedOptic((TypeToken)bound, (Type)DSL.or((Type<Object>)lo.sType(), (Type<Object>)ro.sType()), (Type)DSL.or((Type<Object>)lo.tType(), (Type<Object>)ro.tType()), lo.aType(), lo.bType(), (Optic)new SumType.Sum$SumType$1((TypedOptic)lo, (TypeToken)bound, (TypedOptic)ro));
        }
        
        @Override
        public <FT, FR> Either<TypedOptic<Either<F, G>, ?, FT, FR>, Type.FieldNotFoundException> findTypeInChildren(final Type<FT> type, final Type<FR> resultType, final TypeMatcher<FT, FR> matcher, final boolean recurse) {
            final Either<TypedOptic<F, ?, FT, FR>, Type.FieldNotFoundException> firstOptic = this.first.findType(type, resultType, matcher, recurse);
            final Either<TypedOptic<G, ?, FT, FR>, Type.FieldNotFoundException> secondOptic = this.second.findType(type, resultType, matcher, recurse);
            if (firstOptic.left().isPresent() && secondOptic.left().isPresent()) {
                return (Either<TypedOptic<Either<F, G>, ?, FT, FR>, Type.FieldNotFoundException>)Either.left(mergeOptics(firstOptic.left().get(), secondOptic.left().get()));
            }
            if (firstOptic.left().isPresent()) {
                return firstOptic.mapLeft((Function<? super TypedOptic<F, ?, FT, FR>, ? extends TypedOptic<Either<F, G>, ?, FT, FR>>)this::capLeft);
            }
            return secondOptic.mapLeft((Function<? super TypedOptic<G, ?, FT, FR>, ? extends TypedOptic<Either<F, G>, ?, FT, FR>>)this::capRight);
        }
        
        private <FT, FR, F2> TypedOptic<Either<F, G>, ?, FT, FR> capLeft(final TypedOptic<F, F2, FT, FR> optic) {
            return (TypedOptic<Either<F, G>, ?, FT, FR>)TypedOptic.inj1(optic.sType(), (Type)this.second, optic.tType()).compose((TypedOptic)optic);
        }
        
        private <FT, FR, G2> TypedOptic<Either<F, G>, ?, FT, FR> capRight(final TypedOptic<G, G2, FT, FR> optic) {
            return (TypedOptic<Either<F, G>, ?, FT, FR>)TypedOptic.inj2((Type)this.first, optic.sType(), optic.tType()).compose((TypedOptic)optic);
        }
    }
}
