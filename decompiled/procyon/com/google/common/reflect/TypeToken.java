// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.reflect;

import java.util.Objects;
import com.google.common.annotations.VisibleForTesting;
import java.util.Iterator;
import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Modifier;
import com.google.common.collect.UnmodifiableIterator;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import com.google.common.primitives.Primitives;
import java.lang.reflect.GenericArrayType;
import com.google.common.collect.ImmutableList;
import java.lang.reflect.WildcardType;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import java.lang.reflect.ParameterizedType;
import com.google.common.base.Preconditions;
import java.lang.reflect.TypeVariable;
import com.google.errorprone.annotations.concurrent.LazyInit;
import java.lang.reflect.Type;
import java.io.Serializable;

public abstract class TypeToken<T> extends TypeCapture<T> implements Serializable
{
    private final Type runtimeType;
    @LazyInit
    private transient TypeResolver invariantTypeResolver;
    @LazyInit
    private transient TypeResolver covariantTypeResolver;
    private static final long serialVersionUID = 3637540370352322684L;
    
    protected TypeToken() {
        this.runtimeType = this.capture();
        Preconditions.checkState(!(this.runtimeType instanceof TypeVariable), "Cannot construct a TypeToken for a type variable.\nYou probably meant to call new TypeToken<%s>(getClass()) that can resolve the type variable for you.\nIf you do need to create a TypeToken of a type variable, please use TypeToken.of() instead.", this.runtimeType);
    }
    
    protected TypeToken(final Class<?> declaringClass) {
        final Type captured = super.capture();
        if (captured instanceof Class) {
            this.runtimeType = captured;
        }
        else {
            this.runtimeType = TypeResolver.covariantly((Type)declaringClass).resolveType(captured);
        }
    }
    
    private TypeToken(final Type type) {
        this.runtimeType = Preconditions.checkNotNull(type);
    }
    
    public static <T> TypeToken<T> of(final Class<T> type) {
        return (TypeToken<T>)new TypeToken.SimpleTypeToken((Type)type);
    }
    
    public static TypeToken<?> of(final Type type) {
        return (TypeToken<?>)new TypeToken.SimpleTypeToken(type);
    }
    
    public final Class<? super T> getRawType() {
        if (this.runtimeType instanceof Class) {
            final Class<? super T> result = (Class<? super T>)this.runtimeType;
            return result;
        }
        if (this.runtimeType instanceof ParameterizedType) {
            final Class<? super T> result = (Class<? super T>)((ParameterizedType)this.runtimeType).getRawType();
            return result;
        }
        return this.getRawTypes().iterator().next();
    }
    
    public final Type getType() {
        return this.runtimeType;
    }
    
    public final <X> TypeToken<T> where(final TypeParameter<X> typeParam, final TypeToken<X> typeArg) {
        final TypeResolver resolver = new TypeResolver().where((Map)ImmutableMap.of(new TypeResolver.TypeVariableKey(typeParam.typeVariable), typeArg.runtimeType));
        return (TypeToken<T>)new TypeToken.SimpleTypeToken(resolver.resolveType(this.runtimeType));
    }
    
    public final <X> TypeToken<T> where(final TypeParameter<X> typeParam, final Class<X> typeArg) {
        return this.where(typeParam, (TypeToken<X>)of((Class<X>)typeArg));
    }
    
    public final TypeToken<?> resolveType(final Type type) {
        Preconditions.checkNotNull(type);
        return of(this.getInvariantTypeResolver().resolveType(type));
    }
    
    private TypeToken<?> resolveSupertype(final Type type) {
        final TypeToken<?> supertype = of(this.getCovariantTypeResolver().resolveType(type));
        supertype.covariantTypeResolver = this.covariantTypeResolver;
        supertype.invariantTypeResolver = this.invariantTypeResolver;
        return supertype;
    }
    
    final TypeToken<? super T> getGenericSuperclass() {
        if (this.runtimeType instanceof TypeVariable) {
            return this.boundAsSuperclass(((TypeVariable)this.runtimeType).getBounds()[0]);
        }
        if (this.runtimeType instanceof WildcardType) {
            return this.boundAsSuperclass(((WildcardType)this.runtimeType).getUpperBounds()[0]);
        }
        final Type superclass = this.getRawType().getGenericSuperclass();
        if (superclass == null) {
            return null;
        }
        final TypeToken<? super T> superToken = (TypeToken<? super T>)this.resolveSupertype(superclass);
        return superToken;
    }
    
    private TypeToken<? super T> boundAsSuperclass(final Type bound) {
        final TypeToken<?> token = of(bound);
        if (token.getRawType().isInterface()) {
            return null;
        }
        final TypeToken<? super T> superclass = (TypeToken<? super T>)token;
        return superclass;
    }
    
    final ImmutableList<TypeToken<? super T>> getGenericInterfaces() {
        if (this.runtimeType instanceof TypeVariable) {
            return this.boundsAsInterfaces(((TypeVariable)this.runtimeType).getBounds());
        }
        if (this.runtimeType instanceof WildcardType) {
            return this.boundsAsInterfaces(((WildcardType)this.runtimeType).getUpperBounds());
        }
        final ImmutableList.Builder<TypeToken<? super T>> builder = ImmutableList.builder();
        for (final Type interfaceType : this.getRawType().getGenericInterfaces()) {
            final TypeToken<? super T> resolvedInterface = (TypeToken<? super T>)this.resolveSupertype(interfaceType);
            builder.add(resolvedInterface);
        }
        return builder.build();
    }
    
    private ImmutableList<TypeToken<? super T>> boundsAsInterfaces(final Type[] bounds) {
        final ImmutableList.Builder<TypeToken<? super T>> builder = ImmutableList.builder();
        for (final Type bound : bounds) {
            final TypeToken<? super T> boundType = (TypeToken<? super T>)of(bound);
            if (boundType.getRawType().isInterface()) {
                builder.add(boundType);
            }
        }
        return builder.build();
    }
    
    public final TypeToken.TypeSet getTypes() {
        return new TypeToken.TypeSet(this);
    }
    
    public final TypeToken<? super T> getSupertype(final Class<? super T> superclass) {
        Preconditions.checkArgument(this.someRawTypeIsSubclassOf(superclass), "%s is not a super class of %s", superclass, this);
        if (this.runtimeType instanceof TypeVariable) {
            return this.getSupertypeFromUpperBounds(superclass, ((TypeVariable)this.runtimeType).getBounds());
        }
        if (this.runtimeType instanceof WildcardType) {
            return this.getSupertypeFromUpperBounds(superclass, ((WildcardType)this.runtimeType).getUpperBounds());
        }
        if (superclass.isArray()) {
            return this.getArraySupertype(superclass);
        }
        final TypeToken<? super T> supertype = (TypeToken<? super T>)this.resolveSupertype(toGenericType(superclass).runtimeType);
        return supertype;
    }
    
    public final TypeToken<? extends T> getSubtype(final Class<?> subclass) {
        Preconditions.checkArgument(!(this.runtimeType instanceof TypeVariable), "Cannot get subtype of type variable <%s>", this);
        if (this.runtimeType instanceof WildcardType) {
            return this.getSubtypeFromLowerBounds(subclass, ((WildcardType)this.runtimeType).getLowerBounds());
        }
        if (this.isArray()) {
            return this.getArraySubtype(subclass);
        }
        Preconditions.checkArgument(this.getRawType().isAssignableFrom(subclass), "%s isn't a subclass of %s", subclass, this);
        final Type resolvedTypeArgs = this.resolveTypeArgsForSubclass(subclass);
        final TypeToken<? extends T> subtype = (TypeToken<? extends T>)of(resolvedTypeArgs);
        Preconditions.checkArgument(subtype.isSubtypeOf(this), "%s does not appear to be a subtype of %s", subtype, this);
        return subtype;
    }
    
    public final boolean isSupertypeOf(final TypeToken<?> type) {
        return type.isSubtypeOf(this.getType());
    }
    
    public final boolean isSupertypeOf(final Type type) {
        return of(type).isSubtypeOf(this.getType());
    }
    
    public final boolean isSubtypeOf(final TypeToken<?> type) {
        return this.isSubtypeOf(type.getType());
    }
    
    public final boolean isSubtypeOf(final Type supertype) {
        Preconditions.checkNotNull(supertype);
        if (supertype instanceof WildcardType) {
            return any(((WildcardType)supertype).getLowerBounds()).isSupertypeOf(this.runtimeType);
        }
        if (this.runtimeType instanceof WildcardType) {
            return any(((WildcardType)this.runtimeType).getUpperBounds()).isSubtypeOf(supertype);
        }
        if (this.runtimeType instanceof TypeVariable) {
            return this.runtimeType.equals(supertype) || any(((TypeVariable)this.runtimeType).getBounds()).isSubtypeOf(supertype);
        }
        if (this.runtimeType instanceof GenericArrayType) {
            return of(supertype).isSupertypeOfArray((GenericArrayType)this.runtimeType);
        }
        if (supertype instanceof Class) {
            return this.someRawTypeIsSubclassOf((Class<?>)supertype);
        }
        if (supertype instanceof ParameterizedType) {
            return this.isSubtypeOfParameterizedType((ParameterizedType)supertype);
        }
        return supertype instanceof GenericArrayType && this.isSubtypeOfArrayType((GenericArrayType)supertype);
    }
    
    public final boolean isArray() {
        return this.getComponentType() != null;
    }
    
    public final boolean isPrimitive() {
        return this.runtimeType instanceof Class && ((Class)this.runtimeType).isPrimitive();
    }
    
    public final TypeToken<T> wrap() {
        if (this.isPrimitive()) {
            final Class<T> type = (Class<T>)this.runtimeType;
            return of((Class<T>)Primitives.wrap((Class)type));
        }
        return this;
    }
    
    private boolean isWrapper() {
        return Primitives.allWrapperTypes().contains(this.runtimeType);
    }
    
    public final TypeToken<T> unwrap() {
        if (this.isWrapper()) {
            final Class<T> type = (Class<T>)this.runtimeType;
            return of((Class<T>)Primitives.unwrap((Class)type));
        }
        return this;
    }
    
    public final TypeToken<?> getComponentType() {
        final Type componentType = Types.getComponentType(this.runtimeType);
        if (componentType == null) {
            return null;
        }
        return of(componentType);
    }
    
    public final Invokable<T, Object> method(final Method method) {
        Preconditions.checkArgument(this.someRawTypeIsSubclassOf(method.getDeclaringClass()), "%s not declared by %s", method, this);
        return (Invokable<T, Object>)new TypeToken.TypeToken$1(this, method);
    }
    
    public final Invokable<T, T> constructor(final Constructor<?> constructor) {
        Preconditions.checkArgument(constructor.getDeclaringClass() == this.getRawType(), "%s not declared by %s", constructor, this.getRawType());
        return (Invokable<T, T>)new TypeToken.TypeToken$2(this, (Constructor)constructor);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (o instanceof TypeToken) {
            final TypeToken<?> that = (TypeToken<?>)o;
            return this.runtimeType.equals(that.runtimeType);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.runtimeType.hashCode();
    }
    
    @Override
    public String toString() {
        return Types.toString(this.runtimeType);
    }
    
    protected Object writeReplace() {
        return of(new TypeResolver().resolveType(this.runtimeType));
    }
    
    @CanIgnoreReturnValue
    final TypeToken<T> rejectTypeVariables() {
        new TypeToken.TypeToken$3(this).visit(new Type[] { this.runtimeType });
        return this;
    }
    
    private boolean someRawTypeIsSubclassOf(final Class<?> superclass) {
        for (final Class<?> rawType : this.getRawTypes()) {
            if (superclass.isAssignableFrom(rawType)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isSubtypeOfParameterizedType(final ParameterizedType supertype) {
        final Class<?> matchedClass = of(supertype).getRawType();
        if (!this.someRawTypeIsSubclassOf(matchedClass)) {
            return false;
        }
        final TypeVariable<?>[] typeVars = matchedClass.getTypeParameters();
        final Type[] supertypeArgs = supertype.getActualTypeArguments();
        for (int i = 0; i < typeVars.length; ++i) {
            final Type subtypeParam = this.getCovariantTypeResolver().resolveType((Type)typeVars[i]);
            if (!of(subtypeParam).is(supertypeArgs[i], typeVars[i])) {
                return false;
            }
        }
        return Modifier.isStatic(((Class)supertype.getRawType()).getModifiers()) || supertype.getOwnerType() == null || this.isOwnedBySubtypeOf(supertype.getOwnerType());
    }
    
    private boolean isSubtypeOfArrayType(final GenericArrayType supertype) {
        if (this.runtimeType instanceof Class) {
            final Class<?> fromClass = (Class<?>)this.runtimeType;
            return fromClass.isArray() && of(fromClass.getComponentType()).isSubtypeOf(supertype.getGenericComponentType());
        }
        if (this.runtimeType instanceof GenericArrayType) {
            final GenericArrayType fromArrayType = (GenericArrayType)this.runtimeType;
            return of(fromArrayType.getGenericComponentType()).isSubtypeOf(supertype.getGenericComponentType());
        }
        return false;
    }
    
    private boolean isSupertypeOfArray(final GenericArrayType subtype) {
        if (!(this.runtimeType instanceof Class)) {
            return this.runtimeType instanceof GenericArrayType && of(subtype.getGenericComponentType()).isSubtypeOf(((GenericArrayType)this.runtimeType).getGenericComponentType());
        }
        final Class<?> thisClass = (Class<?>)this.runtimeType;
        if (!thisClass.isArray()) {
            return thisClass.isAssignableFrom(Object[].class);
        }
        return of(subtype.getGenericComponentType()).isSubtypeOf(thisClass.getComponentType());
    }
    
    private boolean is(final Type formalType, final TypeVariable<?> declaration) {
        if (this.runtimeType.equals(formalType)) {
            return true;
        }
        if (formalType instanceof WildcardType) {
            final WildcardType your = canonicalizeWildcardType(declaration, (WildcardType)formalType);
            return every(your.getUpperBounds()).isSupertypeOf(this.runtimeType) && every(your.getLowerBounds()).isSubtypeOf(this.runtimeType);
        }
        return canonicalizeWildcardsInType(this.runtimeType).equals(canonicalizeWildcardsInType(formalType));
    }
    
    private static Type canonicalizeTypeArg(final TypeVariable<?> declaration, final Type typeArg) {
        return (typeArg instanceof WildcardType) ? canonicalizeWildcardType(declaration, (WildcardType)typeArg) : canonicalizeWildcardsInType(typeArg);
    }
    
    private static Type canonicalizeWildcardsInType(final Type type) {
        if (type instanceof ParameterizedType) {
            return canonicalizeWildcardsInParameterizedType((ParameterizedType)type);
        }
        if (type instanceof GenericArrayType) {
            return Types.newArrayType(canonicalizeWildcardsInType(((GenericArrayType)type).getGenericComponentType()));
        }
        return type;
    }
    
    private static WildcardType canonicalizeWildcardType(final TypeVariable<?> declaration, final WildcardType type) {
        final Type[] declared = declaration.getBounds();
        final List<Type> upperBounds = new ArrayList<Type>();
        for (final Type bound : type.getUpperBounds()) {
            if (!any(declared).isSubtypeOf(bound)) {
                upperBounds.add(canonicalizeWildcardsInType(bound));
            }
        }
        return (WildcardType)new Types.WildcardTypeImpl(type.getLowerBounds(), (Type[])upperBounds.toArray(new Type[0]));
    }
    
    private static ParameterizedType canonicalizeWildcardsInParameterizedType(final ParameterizedType type) {
        final Class<?> rawType = (Class<?>)type.getRawType();
        final TypeVariable<?>[] typeVars = rawType.getTypeParameters();
        final Type[] typeArgs = type.getActualTypeArguments();
        for (int i = 0; i < typeArgs.length; ++i) {
            typeArgs[i] = canonicalizeTypeArg(typeVars[i], typeArgs[i]);
        }
        return Types.newParameterizedTypeWithOwner(type.getOwnerType(), (Class)rawType, typeArgs);
    }
    
    private static TypeToken.Bounds every(final Type[] bounds) {
        return new TypeToken.Bounds(bounds, false);
    }
    
    private static TypeToken.Bounds any(final Type[] bounds) {
        return new TypeToken.Bounds(bounds, true);
    }
    
    private ImmutableSet<Class<? super T>> getRawTypes() {
        final ImmutableSet.Builder<Class<?>> builder = ImmutableSet.builder();
        new TypeToken.TypeToken$4(this, (ImmutableSet.Builder)builder).visit(new Type[] { this.runtimeType });
        final ImmutableSet<Class<? super T>> result = (ImmutableSet<Class<? super T>>)builder.build();
        return result;
    }
    
    private boolean isOwnedBySubtypeOf(final Type supertype) {
        for (final TypeToken<?> type : this.getTypes()) {
            final Type ownerType = type.getOwnerTypeIfPresent();
            if (ownerType != null && of(ownerType).isSubtypeOf(supertype)) {
                return true;
            }
        }
        return false;
    }
    
    private Type getOwnerTypeIfPresent() {
        if (this.runtimeType instanceof ParameterizedType) {
            return ((ParameterizedType)this.runtimeType).getOwnerType();
        }
        if (this.runtimeType instanceof Class) {
            return ((Class)this.runtimeType).getEnclosingClass();
        }
        return null;
    }
    
    @VisibleForTesting
    static <T> TypeToken<? extends T> toGenericType(final Class<T> cls) {
        if (cls.isArray()) {
            final Type arrayOfGenericType = Types.newArrayType(toGenericType(cls.getComponentType()).runtimeType);
            final TypeToken<? extends T> result = (TypeToken<? extends T>)of(arrayOfGenericType);
            return result;
        }
        final TypeVariable<Class<T>>[] typeParams = cls.getTypeParameters();
        final Type ownerType = (cls.isMemberClass() && !Modifier.isStatic(cls.getModifiers())) ? toGenericType(cls.getEnclosingClass()).runtimeType : null;
        if (typeParams.length > 0 || (ownerType != null && ownerType != cls.getEnclosingClass())) {
            final TypeToken<? extends T> type = (TypeToken<? extends T>)of(Types.newParameterizedTypeWithOwner(ownerType, (Class)cls, (Type[])typeParams));
            return type;
        }
        return of((Class<? extends T>)cls);
    }
    
    private TypeResolver getCovariantTypeResolver() {
        TypeResolver resolver = this.covariantTypeResolver;
        if (resolver == null) {
            final TypeResolver covariantly = TypeResolver.covariantly(this.runtimeType);
            this.covariantTypeResolver = covariantly;
            resolver = covariantly;
        }
        return resolver;
    }
    
    private TypeResolver getInvariantTypeResolver() {
        TypeResolver resolver = this.invariantTypeResolver;
        if (resolver == null) {
            final TypeResolver invariantly = TypeResolver.invariantly(this.runtimeType);
            this.invariantTypeResolver = invariantly;
            resolver = invariantly;
        }
        return resolver;
    }
    
    private TypeToken<? super T> getSupertypeFromUpperBounds(final Class<? super T> supertype, final Type[] upperBounds) {
        for (final Type upperBound : upperBounds) {
            final TypeToken<? super T> bound = (TypeToken<? super T>)of(upperBound);
            if (bound.isSubtypeOf(supertype)) {
                final TypeToken<? super T> result = bound.getSupertype(supertype);
                return result;
            }
        }
        throw new IllegalArgumentException(supertype + " isn't a super type of " + this);
    }
    
    private TypeToken<? extends T> getSubtypeFromLowerBounds(final Class<?> subclass, final Type[] lowerBounds) {
        if (lowerBounds.length > 0) {
            final TypeToken<? extends T> bound = (TypeToken<? extends T>)of(lowerBounds[0]);
            return bound.getSubtype(subclass);
        }
        throw new IllegalArgumentException(subclass + " isn't a subclass of " + this);
    }
    
    private TypeToken<? super T> getArraySupertype(final Class<? super T> supertype) {
        final TypeToken componentType = this.getComponentType();
        if (componentType == null) {
            throw new IllegalArgumentException(supertype + " isn't a super type of " + this);
        }
        final TypeToken<?> componentSupertype = componentType.getSupertype(Objects.requireNonNull(supertype.getComponentType()));
        final TypeToken<? super T> result = (TypeToken<? super T>)of(newArrayClassOrGenericArrayType(componentSupertype.runtimeType));
        return result;
    }
    
    private TypeToken<? extends T> getArraySubtype(final Class<?> subclass) {
        final Class<?> subclassComponentType = subclass.getComponentType();
        if (subclassComponentType == null) {
            throw new IllegalArgumentException(subclass + " does not appear to be a subtype of " + this);
        }
        final TypeToken<?> componentSubtype = Objects.requireNonNull(this.getComponentType()).getSubtype(subclassComponentType);
        final TypeToken<? extends T> result = (TypeToken<? extends T>)of(newArrayClassOrGenericArrayType(componentSubtype.runtimeType));
        return result;
    }
    
    private Type resolveTypeArgsForSubclass(final Class<?> subclass) {
        if (this.runtimeType instanceof Class && (subclass.getTypeParameters().length == 0 || this.getRawType().getTypeParameters().length != 0)) {
            return subclass;
        }
        final TypeToken<?> genericSubtype = toGenericType(subclass);
        final Type supertypeWithArgsFromSubtype = genericSubtype.getSupertype(this.getRawType()).runtimeType;
        return new TypeResolver().where(supertypeWithArgsFromSubtype, this.runtimeType).resolveType(genericSubtype.runtimeType);
    }
    
    private static Type newArrayClassOrGenericArrayType(final Type componentType) {
        return Types.JavaVersion.JAVA7.newArrayType(componentType);
    }
}
