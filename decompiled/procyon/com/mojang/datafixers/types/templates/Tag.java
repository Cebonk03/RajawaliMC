// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import java.util.function.Function;
import java.util.Optional;
import com.mojang.datafixers.optics.Optic;
import com.mojang.datafixers.optics.Optics;
import com.mojang.datafixers.optics.profunctors.Profunctor;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.TypedOptic;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import java.util.Objects;
import com.mojang.datafixers.util.Either;
import javax.annotation.Nullable;
import com.mojang.datafixers.FamilyOptic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.families.TypeFamily;

record Tag(String name, TypeTemplate element) implements TypeTemplate {
    @Override
    public int size() {
        return this.element.size();
    }
    
    @Override
    public TypeFamily apply(final TypeFamily family) {
        return new TypeFamily() {
            @Override
            public Type<?> apply(final int index) {
                return DSL.field(Tag.this.name, Tag.this.element.apply(family).apply(index));
            }
        };
    }
    
    @Override
    public <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> input, final Type<A> aType, final Type<B> bType) {
        return TypeFamily.familyOptic(i -> this.element.applyO((com.mojang.datafixers.FamilyOptic<Object, Object>)input, aType, bType).apply(i));
    }
    
    @Override
    public <FT, FR> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int index, @Nullable final String name, final Type<FT> type, final Type<FR> resultType) {
        if (!Objects.equals(name, this.name)) {
            return Either.right(new Type.FieldNotFoundException("Names don't match"));
        }
        if (this.element instanceof final Const c) {
            if (Objects.equals(type, c.type())) {
                return (Either<TypeTemplate, Type.FieldNotFoundException>)Either.left(new Tag(name, new Const(resultType)));
            }
            return Either.right(new Type.FieldNotFoundException("don't match"));
        }
        else {
            if (Objects.equals(type, resultType)) {
                return (Either<TypeTemplate, Type.FieldNotFoundException>)Either.left(this);
            }
            if (type instanceof RecursivePoint.RecursivePointType && this.element instanceof RecursivePoint && ((RecursivePoint)this.element).index() == ((RecursivePoint.RecursivePointType)type).index()) {
                if (!(resultType instanceof RecursivePoint.RecursivePointType)) {
                    return Either.left(DSL.constType(resultType));
                }
                if (((RecursivePoint.RecursivePointType)resultType).index() == ((RecursivePoint)this.element).index()) {
                    return (Either<TypeTemplate, Type.FieldNotFoundException>)Either.left(this);
                }
            }
            return Either.right(new Type.FieldNotFoundException("Recursive field"));
        }
    }
    
    @Override
    public IntFunction<RewriteResult<?, ?>> hmap(final TypeFamily family, final IntFunction<RewriteResult<?, ?>> function) {
        return this.element.hmap(family, function);
    }
    
    @Override
    public String toString() {
        return "NameTag[" + this.name + ": " + String.valueOf(this.element);
    }
    
    public static final class TagType<A> extends Type<A>
    {
        protected final String name;
        protected final Type<A> element;
        
        public TagType(final String name, final Type<A> element) {
            this.name = name;
            this.element = element;
        }
        
        @Override
        public RewriteResult<A, ?> all(final TypeRewriteRule rule, final boolean recurse, final boolean checkIndex) {
            return this.wrap(this.element.rewriteOrNop(rule));
        }
        
        private <B> RewriteResult<A, B> wrap(final RewriteResult<A, B> instance) {
            if (instance.view().isNop()) {
                return instance;
            }
            final Type<B> output = (Type<B>)DSL.field(this.name, (Type<Object>)instance.view().newType());
            return Type.opticView(this, instance, (com.mojang.datafixers.TypedOptic<A, B, A, B>)new TypedOptic(Profunctor.Mu.TYPE_TOKEN, (Type)this, (Type)output, instance.view().type(), instance.view().newType(), (Optic)Optics.id()));
        }
        
        @Override
        public Optional<RewriteResult<A, ?>> one(final TypeRewriteRule rule) {
            final Optional<RewriteResult<A, ?>> view = rule.rewrite((Type)this.element);
            return view.map((Function<? super RewriteResult<A, ?>, ? extends RewriteResult<A, ?>>)this::wrap);
        }
        
        @Override
        public Type<?> updateMu(final RecursiveTypeFamily newFamily) {
            return DSL.field(this.name, this.element.updateMu(newFamily));
        }
        
        @Override
        public TypeTemplate buildTemplate() {
            return DSL.field(this.name, this.element.template());
        }
        
        @Override
        protected Codec<A> buildCodec() {
            return this.element.codec().fieldOf(this.name).codec();
        }
        
        @Override
        public String toString() {
            return "Tag[\"" + this.name + "\", " + String.valueOf(this.element);
        }
        
        @Override
        public boolean equals(final Object o, final boolean ignoreRecursionPoints, final boolean checkIndex) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final TagType<?> tagType = (TagType<?>)o;
            return Objects.equals(this.name, tagType.name) && this.element.equals(tagType.element, ignoreRecursionPoints, checkIndex);
        }
        
        @Override
        public int hashCode() {
            int result = this.name.hashCode();
            result = 31 * result + this.element.hashCode();
            return result;
        }
        
        @Override
        public Optional<Type<?>> findFieldTypeOpt(final String name) {
            if (Objects.equals(name, this.name)) {
                return (Optional<Type<?>>)Optional.of(this.element);
            }
            return Optional.empty();
        }
        
        @Override
        public Optional<A> point(final DynamicOps<?> ops) {
            return this.element.point(ops);
        }
        
        @Override
        public <FT, FR> Either<TypedOptic<A, ?, FT, FR>, Type.FieldNotFoundException> findTypeInChildren(final Type<FT> type, final Type<FR> resultType, final TypeMatcher<FT, FR> matcher, final boolean recurse) {
            return this.element.findType(type, resultType, matcher, recurse).mapLeft((Function<? super com.mojang.datafixers.TypedOptic<A, ?, FT, FR>, ? extends TypedOptic<A, ?, FT, FR>>)this::wrapOptic);
        }
        
        private <B, FT, FR> TypedOptic<A, B, FT, FR> wrapOptic(final TypedOptic<A, B, FT, FR> optic) {
            return (TypedOptic<A, B, FT, FR>)optic.castOuter((Type)DSL.field(this.name, (Type<Object>)optic.sType()), (Type)DSL.field(this.name, (Type<Object>)optic.tType()));
        }
        
        public String name() {
            return this.name;
        }
        
        public Type<A> element() {
            return this.element;
        }
    }
}
