// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import com.mojang.serialization.Codec;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import java.util.Optional;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import java.util.function.Function;
import com.mojang.datafixers.util.Either;
import javax.annotation.Nullable;
import com.mojang.datafixers.optics.Optic;
import com.mojang.datafixers.optics.Optics;
import com.mojang.datafixers.optics.profunctors.TraversalP;
import com.mojang.datafixers.TypedOptic;
import com.mojang.datafixers.FamilyOptic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.families.TypeFamily;

record List(TypeTemplate element) implements TypeTemplate {
    @Override
    public int size() {
        return this.element.size();
    }
    
    @Override
    public TypeFamily apply(final TypeFamily family) {
        return new TypeFamily() {
            @Override
            public Type<?> apply(final int index) {
                return DSL.list(List.this.element.apply(family).apply(index));
            }
        };
    }
    
    @Override
    public <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> input, final Type<A> aType, final Type<B> bType) {
        return TypeFamily.familyOptic(i -> this.cap((com.mojang.datafixers.TypedOptic<Object, Object, Object, Object>)this.element.applyO((com.mojang.datafixers.FamilyOptic<Object, Object>)input, aType, bType).apply(i)));
    }
    
    private <S, T, A, B> TypedOptic<?, ?, A, B> cap(final TypedOptic<S, T, A, B> concreteOptic) {
        return (TypedOptic<?, ?, A, B>)new TypedOptic(TraversalP.Mu.TYPE_TOKEN, (Type)DSL.list((Type<Object>)concreteOptic.sType()), (Type)DSL.list((Type<Object>)concreteOptic.tType()), concreteOptic.sType(), concreteOptic.tType(), (Optic)Optics.listTraversal()).compose((TypedOptic)concreteOptic);
    }
    
    @Override
    public <FT, FR> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int index, @Nullable final String name, final Type<FT> type, final Type<FR> resultType) {
        return this.element.findFieldOrType(index, name, type, resultType).mapLeft((Function<? super TypeTemplate, ? extends TypeTemplate>)List::new);
    }
    
    @Override
    public IntFunction<RewriteResult<?, ?>> hmap(final TypeFamily family, final IntFunction<RewriteResult<?, ?>> function) {
        return i -> {
            final RewriteResult<?, ?> view = this.element.hmap(family, function).apply(i);
            return this.cap(this.apply(family).apply(i), view);
        };
    }
    
    private <E> RewriteResult<?, ?> cap(final Type<?> type, final RewriteResult<E, ?> view) {
        return ((ListType)type).fix(view);
    }
    
    @Override
    public String toString() {
        return "List[" + String.valueOf(this.element);
    }
    
    public static final class ListType<A> extends Type<java.util.List<A>>
    {
        protected final Type<A> element;
        
        public ListType(final Type<A> element) {
            this.element = element;
        }
        
        @Override
        public RewriteResult<java.util.List<A>, ?> all(final TypeRewriteRule rule, final boolean recurse, final boolean checkIndex) {
            final RewriteResult<A, ?> view = this.element.rewriteOrNop(rule);
            return this.fix(view);
        }
        
        @Override
        public Optional<RewriteResult<java.util.List<A>, ?>> one(final TypeRewriteRule rule) {
            return rule.rewrite((Type)this.element).map(this::fix);
        }
        
        @Override
        public Type<?> updateMu(final RecursiveTypeFamily newFamily) {
            return DSL.list(this.element.updateMu(newFamily));
        }
        
        @Override
        public TypeTemplate buildTemplate() {
            return DSL.list(this.element.template());
        }
        
        @Override
        public Optional<java.util.List<A>> point(final DynamicOps<?> ops) {
            return Optional.of((java.util.List<A>)ImmutableList.of());
        }
        
        @Override
        public <FT, FR> Either<TypedOptic<java.util.List<A>, ?, FT, FR>, Type.FieldNotFoundException> findTypeInChildren(final Type<FT> type, final Type<FR> resultType, final TypeMatcher<FT, FR> matcher, final boolean recurse) {
            final Either<TypedOptic<A, ?, FT, FR>, Type.FieldNotFoundException> firstFieldLens = this.element.findType(type, resultType, matcher, recurse);
            return firstFieldLens.mapLeft((Function<? super TypedOptic<A, ?, FT, FR>, ? extends TypedOptic<java.util.List<A>, ?, FT, FR>>)this::capLeft);
        }
        
        private <FT, FR, B> TypedOptic<java.util.List<A>, ?, FT, FR> capLeft(final TypedOptic<A, B, FT, FR> optic) {
            return (TypedOptic<java.util.List<A>, ?, FT, FR>)TypedOptic.list(optic.sType(), optic.tType()).compose((TypedOptic)optic);
        }
        
        public <B> RewriteResult<java.util.List<A>, ?> fix(final RewriteResult<A, B> view) {
            return Type.opticView(this, view, (com.mojang.datafixers.TypedOptic<java.util.List<A>, ?, A, B>)TypedOptic.list((Type)this.element, view.view().newType()));
        }
        
        public Codec<java.util.List<A>> buildCodec() {
            return Codec.list(this.element.codec());
        }
        
        @Override
        public String toString() {
            return "List[" + String.valueOf(this.element);
        }
        
        @Override
        public boolean equals(final Object obj, final boolean ignoreRecursionPoints, final boolean checkIndex) {
            return obj instanceof ListType && this.element.equals(((ListType)obj).element, ignoreRecursionPoints, checkIndex);
        }
        
        @Override
        public int hashCode() {
            return this.element.hashCode();
        }
        
        public Type<A> getElement() {
            return this.element;
        }
    }
}
