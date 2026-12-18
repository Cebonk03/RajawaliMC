// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.optics.Optic;
import com.mojang.datafixers.optics.Optics;
import com.mojang.datafixers.optics.profunctors.Cartesian;
import com.mojang.serialization.DynamicOps;
import java.util.Objects;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import java.util.Optional;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.TypedOptic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import com.mojang.datafixers.util.Either;
import javax.annotation.Nullable;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.FamilyOptic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.families.TypeFamily;

record Named(String name, TypeTemplate element) implements TypeTemplate {
    @Override
    public int size() {
        return this.element.size();
    }
    
    @Override
    public TypeFamily apply(final TypeFamily family) {
        return index -> DSL.named(this.name, this.element.apply(family).apply(index));
    }
    
    @Override
    public <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> input, final Type<A> aType, final Type<B> bType) {
        return TypeFamily.familyOptic(i -> this.element.applyO((com.mojang.datafixers.FamilyOptic<Object, Object>)input, aType, bType).apply(i));
    }
    
    @Override
    public <FT, FR> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int index, @Nullable final String name, final Type<FT> type, final Type<FR> resultType) {
        return this.element.findFieldOrType(index, name, type, resultType);
    }
    
    @Override
    public IntFunction<RewriteResult<?, ?>> hmap(final TypeFamily family, final IntFunction<RewriteResult<?, ?>> function) {
        return (IntFunction<RewriteResult<?, ?>>)(index -> {
            final RewriteResult<?, ?> elementResult = this.element.hmap(family, function).apply(index);
            return this.cap(family, index, elementResult);
        });
    }
    
    private <A> RewriteResult<Pair<String, A>, ?> cap(final TypeFamily family, final int index, final RewriteResult<A, ?> elementResult) {
        return NamedType.fix((NamedType)this.apply(family).apply(index), elementResult);
    }
    
    @Override
    public String toString() {
        return "NamedTypeTag[" + this.name + ": " + String.valueOf(this.element);
    }
    
    public static final class NamedType<A> extends Type<Pair<String, A>>
    {
        protected final String name;
        protected final Type<A> element;
        
        public NamedType(final String name, final Type<A> element) {
            this.name = name;
            this.element = element;
        }
        
        public static <A, B> RewriteResult<Pair<String, A>, ?> fix(final NamedType<A> type, final RewriteResult<A, B> instance) {
            if (instance.view().isNop()) {
                return (RewriteResult<Pair<String, A>, ?>)RewriteResult.nop((Type)type);
            }
            return Type.opticView(type, instance, (com.mojang.datafixers.TypedOptic<Pair<String, A>, ?, A, B>)wrapOptic(type.name, (com.mojang.datafixers.TypedOptic<A, Object, A, B>)TypedOptic.adapter(instance.view().type(), instance.view().newType())));
        }
        
        @Override
        public RewriteResult<Pair<String, A>, ?> all(final TypeRewriteRule rule, final boolean recurse, final boolean checkIndex) {
            final RewriteResult<A, ?> elementView = this.element.rewriteOrNop(rule);
            return fix(this, elementView);
        }
        
        @Override
        public Optional<RewriteResult<Pair<String, A>, ?>> one(final TypeRewriteRule rule) {
            final Optional<RewriteResult<A, ?>> view = rule.rewrite((Type)this.element);
            return view.map(instance -> fix((NamedType<Object>)this, (com.mojang.datafixers.RewriteResult<Object, Object>)instance));
        }
        
        @Override
        public Type<?> updateMu(final RecursiveTypeFamily newFamily) {
            return DSL.named(this.name, this.element.updateMu(newFamily));
        }
        
        @Override
        public TypeTemplate buildTemplate() {
            return DSL.named(this.name, this.element.template());
        }
        
        @Override
        public Optional<TaggedChoice.TaggedChoiceType<?>> findChoiceType(final String name, final int index) {
            return this.element.findChoiceType(name, index);
        }
        
        @Override
        public Optional<Type<?>> findCheckedType(final int index) {
            return this.element.findCheckedType(index);
        }
        
        @Override
        protected Codec<Pair<String, A>> buildCodec() {
            return (Codec<Pair<String, A>>)new NamedType.Named$NamedType$1(this);
        }
        
        @Override
        public String toString() {
            return "NamedType[\"" + this.name + "\", " + String.valueOf(this.element);
        }
        
        public String name() {
            return this.name;
        }
        
        public Type<A> element() {
            return this.element;
        }
        
        @Override
        public boolean equals(final Object obj, final boolean ignoreRecursionPoints, final boolean checkIndex) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof NamedType)) {
                return false;
            }
            final NamedType<?> other = (NamedType<?>)obj;
            return Objects.equals(this.name, other.name) && this.element.equals(other.element, ignoreRecursionPoints, checkIndex);
        }
        
        @Override
        public int hashCode() {
            int result = this.name.hashCode();
            result = 31 * result + this.element.hashCode();
            return result;
        }
        
        @Override
        public Optional<Type<?>> findFieldTypeOpt(final String name) {
            return this.element.findFieldTypeOpt(name);
        }
        
        @Override
        public Optional<Pair<String, A>> point(final DynamicOps<?> ops) {
            return this.element.point(ops).map(value -> Pair.of(this.name, value));
        }
        
        @Override
        public <FT, FR> Either<TypedOptic<Pair<String, A>, ?, FT, FR>, Type.FieldNotFoundException> findTypeInChildren(final Type<FT> type, final Type<FR> resultType, final TypeMatcher<FT, FR> matcher, final boolean recurse) {
            return this.element.findType(type, resultType, matcher, recurse).mapLeft(o -> wrapOptic(this.name, (com.mojang.datafixers.TypedOptic<Object, Object, Object, Object>)o));
        }
        
        protected static <A, B, FT, FR> TypedOptic<Pair<String, A>, Pair<String, B>, FT, FR> wrapOptic(final String name, final TypedOptic<A, B, FT, FR> optic) {
            return (TypedOptic<Pair<String, A>, Pair<String, B>, FT, FR>)new TypedOptic(Cartesian.Mu.TYPE_TOKEN, (Type)DSL.named(name, (Type<Object>)optic.sType()), (Type)DSL.named(name, (Type<Object>)optic.tType()), optic.sType(), optic.tType(), (Optic)Optics.proj2()).compose((TypedOptic)optic);
        }
    }
}
