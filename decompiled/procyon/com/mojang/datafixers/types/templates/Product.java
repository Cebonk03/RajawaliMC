// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import java.util.function.Function;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import com.mojang.datafixers.DataFixUtils;
import java.util.Optional;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import com.mojang.datafixers.util.Either;
import javax.annotation.Nullable;
import java.util.Set;
import com.mojang.datafixers.optics.Traversal;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.optics.Optics;
import java.util.function.Supplier;
import com.google.common.reflect.TypeToken;
import com.mojang.datafixers.optics.Optic;
import com.mojang.datafixers.optics.profunctors.TraversalP;
import com.mojang.datafixers.TypedOptic;
import com.mojang.datafixers.FamilyOptic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.families.TypeFamily;

record Product(TypeTemplate f, TypeTemplate g) implements TypeTemplate {
    @Override
    public int size() {
        return Math.max(this.f.size(), this.g.size());
    }
    
    @Override
    public TypeFamily apply(final TypeFamily family) {
        return new TypeFamily() {
            @Override
            public Type<?> apply(final int index) {
                return DSL.and(Product.this.f.apply(family).apply(index), Product.this.g.apply(family).apply(index));
            }
        };
    }
    
    @Override
    public <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> input, final Type<A> aType, final Type<B> bType) {
        return TypeFamily.familyOptic(i -> this.cap((com.mojang.datafixers.FamilyOptic<Object, Object>)this.f.applyO((com.mojang.datafixers.FamilyOptic<A, B>)input, aType, bType), (com.mojang.datafixers.FamilyOptic<Object, Object>)this.g.applyO((com.mojang.datafixers.FamilyOptic<A, B>)input, aType, bType), i));
    }
    
    private <A, B, LS, RS, LT, RT> TypedOptic<?, ?, A, B> cap(final FamilyOptic<A, B> lo, final FamilyOptic<A, B> ro, final int index) {
        final TypeToken<TraversalP.Mu> bound = TraversalP.Mu.TYPE_TOKEN;
        final TypedOptic<LS, LT, A, B> lp = (TypedOptic<LS, LT, A, B>)lo.apply(index);
        final TypedOptic<RS, RT, A, B> rp = (TypedOptic<RS, RT, A, B>)ro.apply(index);
        final Optic<? super TraversalP.Mu, LS, LT, A, B> l = lp.upCast((TypeToken)bound).orElseThrow(IllegalArgumentException::new);
        final Optic<? super TraversalP.Mu, RS, RT, A, B> r = rp.upCast((TypeToken)bound).orElseThrow(IllegalArgumentException::new);
        final Traversal<LS, LT, A, B> lt = (Traversal<LS, LT, A, B>)Optics.toTraversal((Optic)l);
        final Traversal<RS, RT, A, B> rt = (Traversal<RS, RT, A, B>)Optics.toTraversal((Optic)r);
        return (TypedOptic<?, ?, A, B>)new TypedOptic((Set)ImmutableSet.of(bound), (Type)DSL.and((Type<Object>)lp.sType(), (Type<Object>)rp.sType()), (Type)DSL.and((Type<Object>)lp.tType(), (Type<Object>)rp.tType()), lp.aType(), lp.bType(), (Optic)new Product.Product$2(this, (Traversal)lt, (Traversal)rt));
    }
    
    @Override
    public <FT, FR> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int index, @Nullable final String name, final Type<FT> type, final Type<FR> resultType) {
        final Either<TypeTemplate, Type.FieldNotFoundException> either = this.f.findFieldOrType(index, name, type, resultType);
        return either.map(f2 -> Either.left(new Product(f2, this.g)), r -> this.g.findFieldOrType(index, name, (Type<Object>)type, (Type<Object>)resultType).mapLeft(g2 -> new Product(this.f, g2)));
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
        return ((ProductType)type).mergeViews(f1, f2);
    }
    
    @Override
    public String toString() {
        return "(" + String.valueOf(this.f) + ", " + String.valueOf(this.g);
    }
    
    public static final class ProductType<F, G> extends Type<Pair<F, G>>
    {
        protected final Type<F> first;
        protected final Type<G> second;
        private int hashCode;
        
        public ProductType(final Type<F> first, final Type<G> second) {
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
        public RewriteResult<Pair<F, G>, ?> all(final TypeRewriteRule rule, final boolean recurse, final boolean checkIndex) {
            return this.mergeViews(this.first.rewriteOrNop(rule), this.second.rewriteOrNop(rule));
        }
        
        public <F2, G2> RewriteResult<Pair<F, G>, ?> mergeViews(final RewriteResult<F, F2> leftView, final RewriteResult<G, G2> rightView) {
            final RewriteResult<Pair<F, G>, Pair<F2, G>> v1 = fixLeft(this, this.first, this.second, leftView);
            final RewriteResult<Pair<F2, G>, Pair<F2, G2>> v2 = fixRight(v1.view().newType(), (Type<F2>)leftView.view().newType(), this.second, rightView);
            return (RewriteResult<Pair<F, G>, ?>)v2.compose((RewriteResult)v1);
        }
        
        @Override
        public Optional<RewriteResult<Pair<F, G>, ?>> one(final TypeRewriteRule rule) {
            return DataFixUtils.or(rule.rewrite((Type)this.first).map(v -> fixLeft(this, this.first, this.second, (com.mojang.datafixers.RewriteResult<F, Object>)v)), () -> rule.rewrite((Type)this.second).map(v -> fixRight(this, this.first, this.second, (com.mojang.datafixers.RewriteResult<G, Object>)v)));
        }
        
        private static <F, G, F2> RewriteResult<Pair<F, G>, Pair<F2, G>> fixLeft(final Type<Pair<F, G>> type, final Type<F> first, final Type<G> second, final RewriteResult<F, F2> view) {
            return Type.opticView(type, view, (com.mojang.datafixers.TypedOptic<Pair<F, G>, Pair<F2, G>, F, F2>)TypedOptic.proj1((Type)first, (Type)second, view.view().newType()));
        }
        
        private static <F, G, G2> RewriteResult<Pair<F, G>, Pair<F, G2>> fixRight(final Type<Pair<F, G>> type, final Type<F> first, final Type<G> second, final RewriteResult<G, G2> view) {
            return Type.opticView(type, view, (com.mojang.datafixers.TypedOptic<Pair<F, G>, Pair<F, G2>, G, G2>)TypedOptic.proj2((Type)first, (Type)second, view.view().newType()));
        }
        
        @Override
        public Type<?> updateMu(final RecursiveTypeFamily newFamily) {
            return DSL.and(this.first.updateMu(newFamily), this.second.updateMu(newFamily));
        }
        
        @Override
        public TypeTemplate buildTemplate() {
            return DSL.and(this.first.template(), this.second.template());
        }
        
        @Override
        public Optional<TaggedChoice.TaggedChoiceType<?>> findChoiceType(final String name, final int index) {
            return DataFixUtils.or((Optional<? extends TaggedChoice.TaggedChoiceType<?>>)this.first.findChoiceType(name, index), () -> this.second.findChoiceType(name, index));
        }
        
        @Override
        public Optional<Type<?>> findCheckedType(final int index) {
            return DataFixUtils.or((Optional<? extends Type<?>>)this.first.findCheckedType(index), () -> this.second.findCheckedType(index));
        }
        
        public Codec<Pair<F, G>> buildCodec() {
            return Codec.pair(this.first.codec(), this.second.codec());
        }
        
        @Override
        public String toString() {
            return "(" + String.valueOf(this.first) + ", " + String.valueOf(this.second);
        }
        
        @Override
        public boolean equals(final Object obj, final boolean ignoreRecursionPoints, final boolean checkIndex) {
            if (!(obj instanceof ProductType)) {
                return false;
            }
            final ProductType<?, ?> that = (ProductType<?, ?>)obj;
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
        public Optional<Pair<F, G>> point(final DynamicOps<?> ops) {
            return this.first.point(ops).flatMap(f -> this.second.point(ops).map(g -> Pair.of(f, g)));
        }
        
        @Override
        public <FT, FR> Either<TypedOptic<Pair<F, G>, ?, FT, FR>, Type.FieldNotFoundException> findTypeInChildren(final Type<FT> type, final Type<FR> resultType, final TypeMatcher<FT, FR> matcher, final boolean recurse) {
            final Either<TypedOptic<F, ?, FT, FR>, Type.FieldNotFoundException> firstFieldLens = this.first.findType(type, resultType, matcher, recurse);
            return firstFieldLens.map((Function<? super TypedOptic<F, ?, FT, FR>, ? extends Either<TypedOptic<Pair<F, G>, ?, FT, FR>, Type.FieldNotFoundException>>)this::capLeft, r -> {
                final Either<TypedOptic<G, ?, Object, Object>, Type.FieldNotFoundException> secondFieldLens = this.second.findType(type, resultType, (TypeMatcher<Object, Object>)matcher, recurse);
                return secondFieldLens.mapLeft((Function<? super TypedOptic<G, ?, Object, Object>, ?>)this::capRight);
            });
        }
        
        private <FT, F2, FR> Either<TypedOptic<Pair<F, G>, ?, FT, FR>, Type.FieldNotFoundException> capLeft(final TypedOptic<F, F2, FT, FR> optic) {
            return Either.left(TypedOptic.proj1(optic.sType(), (Type)this.second, optic.tType()).compose((TypedOptic)optic));
        }
        
        private <FT, G2, FR> TypedOptic<Pair<F, G>, ?, FT, FR> capRight(final TypedOptic<G, G2, FT, FR> optic) {
            return (TypedOptic<Pair<F, G>, ?, FT, FR>)TypedOptic.proj2((Type)this.first, optic.sType(), optic.tType()).compose((TypedOptic)optic);
        }
    }
}
