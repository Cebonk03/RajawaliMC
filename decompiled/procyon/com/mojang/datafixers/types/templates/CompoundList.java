// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import com.mojang.datafixers.DataFixUtils;
import java.util.Optional;
import com.mojang.datafixers.TypeRewriteRule;
import java.util.List;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import com.mojang.datafixers.util.Either;
import javax.annotation.Nullable;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.optics.profunctors.Cartesian;
import com.mojang.datafixers.optics.Optic;
import com.mojang.datafixers.optics.Optics;
import com.mojang.datafixers.optics.profunctors.TraversalP;
import com.mojang.datafixers.TypedOptic;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.FamilyOptic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.families.TypeFamily;

record CompoundList(TypeTemplate key, TypeTemplate element) implements TypeTemplate {
    @Override
    public int size() {
        return Math.max(this.key.size(), this.element.size());
    }
    
    @Override
    public TypeFamily apply(final TypeFamily family) {
        return index -> DSL.compoundList(this.key.apply(family).apply(index), this.element.apply(family).apply(index));
    }
    
    @Override
    public <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> input, final Type<A> aType, final Type<B> bType) {
        return TypeFamily.familyOptic(i -> this.cap((com.mojang.datafixers.TypedOptic<Object, Object, Object, Object>)this.element.applyO((com.mojang.datafixers.FamilyOptic<Object, Object>)input, aType, bType).apply(i)));
    }
    
    private <S, T, A, B> TypedOptic<?, ?, A, B> cap(final TypedOptic<S, T, A, B> concreteOptic) {
        final Type<Pair<String, S>> sTypeEntry = DSL.and(DSL.string(), (Type<S>)concreteOptic.sType());
        final Type<Pair<String, T>> tTypeEntry = DSL.and(DSL.string(), (Type<T>)concreteOptic.tType());
        return (TypedOptic<?, ?, A, B>)new TypedOptic(TraversalP.Mu.TYPE_TOKEN, (Type)DSL.compoundList((Type<Object>)concreteOptic.sType()), (Type)DSL.compoundList((Type<Object>)concreteOptic.tType()), (Type)sTypeEntry, (Type)tTypeEntry, (Optic)Optics.listTraversal()).compose(new TypedOptic(Cartesian.Mu.TYPE_TOKEN, (Type)sTypeEntry, (Type)tTypeEntry, concreteOptic.sType(), concreteOptic.tType(), (Optic)Optics.proj2())).compose((TypedOptic)concreteOptic);
    }
    
    @Override
    public <FT, FR> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int index, @Nullable final String name, final Type<FT> type, final Type<FR> resultType) {
        return this.element.findFieldOrType(index, name, type, resultType).mapLeft(element1 -> new CompoundList(this.key, element1));
    }
    
    @Override
    public IntFunction<RewriteResult<?, ?>> hmap(final TypeFamily family, final IntFunction<RewriteResult<?, ?>> function) {
        return i -> {
            final RewriteResult<?, ?> f1 = this.key.hmap(family, function).apply(i);
            final RewriteResult<?, ?> f2 = this.element.hmap(family, function).apply(i);
            return this.cap(this.apply(family).apply(i), f1, f2);
        };
    }
    
    private <L, R> RewriteResult<?, ?> cap(final Type<?> type, final RewriteResult<L, ?> f1, final RewriteResult<R, ?> f2) {
        return ((CompoundListType)type).mergeViews(f1, f2);
    }
    
    @Override
    public String toString() {
        return "CompoundList[" + String.valueOf(this.element);
    }
    
    public static final class CompoundListType<K, V> extends Type<List<Pair<K, V>>>
    {
        protected final Type<K> key;
        protected final Type<V> element;
        
        public CompoundListType(final Type<K> key, final Type<V> element) {
            this.key = key;
            this.element = element;
        }
        
        @Override
        public RewriteResult<List<Pair<K, V>>, ?> all(final TypeRewriteRule rule, final boolean recurse, final boolean checkIndex) {
            return this.mergeViews(this.key.rewriteOrNop(rule), this.element.rewriteOrNop(rule));
        }
        
        public <K2, V2> RewriteResult<List<Pair<K, V>>, ?> mergeViews(final RewriteResult<K, K2> leftView, final RewriteResult<V, V2> rightView) {
            final RewriteResult<List<Pair<K, V>>, List<Pair<K2, V>>> v1 = fixKeys(this, this.key, this.element, leftView);
            final RewriteResult<List<Pair<K2, V>>, List<Pair<K2, V2>>> v2 = fixValues(v1.view().newType(), (Type<K2>)leftView.view().newType(), this.element, rightView);
            return (RewriteResult<List<Pair<K, V>>, ?>)v2.compose((RewriteResult)v1);
        }
        
        @Override
        public Optional<RewriteResult<List<Pair<K, V>>, ?>> one(final TypeRewriteRule rule) {
            return DataFixUtils.or(rule.rewrite((Type)this.key).map(v -> fixKeys(this, this.key, this.element, (com.mojang.datafixers.RewriteResult<K, Object>)v)), () -> rule.rewrite((Type)this.element).map(v -> fixValues(this, this.key, this.element, (com.mojang.datafixers.RewriteResult<V, Object>)v)));
        }
        
        private static <K, V, K2> RewriteResult<List<Pair<K, V>>, List<Pair<K2, V>>> fixKeys(final Type<List<Pair<K, V>>> type, final Type<K> first, final Type<V> second, final RewriteResult<K, K2> view) {
            return Type.opticView(type, view, (com.mojang.datafixers.TypedOptic<List<Pair<K, V>>, List<Pair<K2, V>>, K, K2>)TypedOptic.compoundListKeys((Type)first, view.view().newType(), (Type)second));
        }
        
        private static <K, V, V2> RewriteResult<List<Pair<K, V>>, List<Pair<K, V2>>> fixValues(final Type<List<Pair<K, V>>> type, final Type<K> first, final Type<V> second, final RewriteResult<V, V2> view) {
            return Type.opticView(type, view, (com.mojang.datafixers.TypedOptic<List<Pair<K, V>>, List<Pair<K, V2>>, V, V2>)TypedOptic.compoundListElements((Type)first, (Type)second, view.view().newType()));
        }
        
        @Override
        public Type<?> updateMu(final RecursiveTypeFamily newFamily) {
            return DSL.compoundList(this.key.updateMu(newFamily), this.element.updateMu(newFamily));
        }
        
        @Override
        public TypeTemplate buildTemplate() {
            return new CompoundList(this.key.template(), this.element.template());
        }
        
        @Override
        public Optional<List<Pair<K, V>>> point(final DynamicOps<?> ops) {
            return Optional.of((List<Pair<K, V>>)ImmutableList.of());
        }
        
        @Override
        public <FT, FR> Either<TypedOptic<List<Pair<K, V>>, ?, FT, FR>, Type.FieldNotFoundException> findTypeInChildren(final Type<FT> type, final Type<FR> resultType, final TypeMatcher<FT, FR> matcher, final boolean recurse) {
            final Either<TypedOptic<K, ?, FT, FR>, Type.FieldNotFoundException> firstFieldLens = this.key.findType(type, resultType, matcher, recurse);
            return firstFieldLens.map((Function<? super TypedOptic<K, ?, FT, FR>, ? extends Either<TypedOptic<List<Pair<K, V>>, ?, FT, FR>, Type.FieldNotFoundException>>)this::capLeft, r -> {
                final Either<TypedOptic<V, ?, Object, Object>, Type.FieldNotFoundException> secondFieldLens = this.element.findType(type, resultType, (TypeMatcher<Object, Object>)matcher, recurse);
                return secondFieldLens.mapLeft((Function<? super TypedOptic<V, ?, Object, Object>, ?>)this::capRight);
            });
        }
        
        private <FT, K2, FR> Either<TypedOptic<List<Pair<K, V>>, ?, FT, FR>, Type.FieldNotFoundException> capLeft(final TypedOptic<K, K2, FT, FR> optic) {
            return Either.left(TypedOptic.compoundListKeys(optic.sType(), optic.tType(), (Type)this.element).compose((TypedOptic)optic));
        }
        
        private <FT, V2, FR> TypedOptic<List<Pair<K, V>>, ?, FT, FR> capRight(final TypedOptic<V, V2, FT, FR> optic) {
            return (TypedOptic<List<Pair<K, V>>, ?, FT, FR>)TypedOptic.compoundListElements((Type)this.key, optic.sType(), optic.tType()).compose((TypedOptic)optic);
        }
        
        @Override
        protected Codec<List<Pair<K, V>>> buildCodec() {
            return Codec.compoundList(this.key.codec(), this.element.codec());
        }
        
        @Override
        public String toString() {
            return "CompoundList[" + String.valueOf(this.key) + " -> " + String.valueOf(this.element);
        }
        
        @Override
        public boolean equals(final Object obj, final boolean ignoreRecursionPoints, final boolean checkIndex) {
            if (!(obj instanceof CompoundListType)) {
                return false;
            }
            final CompoundListType<?, ?> that = (CompoundListType<?, ?>)obj;
            return this.key.equals(that.key, ignoreRecursionPoints, checkIndex) && this.element.equals(that.element, ignoreRecursionPoints, checkIndex);
        }
        
        @Override
        public int hashCode() {
            int result = this.key.hashCode();
            result = 31 * result + this.element.hashCode();
            return result;
        }
        
        public Type<K> getKey() {
            return this.key;
        }
        
        public Type<V> getElement() {
            return this.element;
        }
    }
}
