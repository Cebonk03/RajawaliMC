// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.templates;

import com.mojang.datafixers.kinds.K1;
import java.util.Set;
import com.mojang.datafixers.optics.Optic;
import com.google.common.reflect.TypeToken;
import java.util.Arrays;
import com.mojang.datafixers.optics.profunctors.TraversalP;
import com.mojang.datafixers.optics.profunctors.AffineP;
import com.mojang.datafixers.optics.profunctors.Cartesian;
import java.util.Collection;
import com.google.common.collect.Sets;
import java.util.stream.Collector;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import com.mojang.datafixers.TypedOptic;
import java.util.Optional;
import com.mojang.datafixers.View;
import java.util.function.Function;
import com.mojang.datafixers.functions.Functions;
import java.util.BitSet;
import com.mojang.datafixers.TypeRewriteRule;
import com.google.common.base.Joiner;
import java.util.Objects;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import com.mojang.datafixers.util.Either;
import javax.annotation.Nullable;
import com.mojang.datafixers.FamilyOptic;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import com.mojang.datafixers.DSL;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.types.families.TypeFamily;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import com.mojang.datafixers.types.Type;

public final class TaggedChoice<K> implements TypeTemplate
{
    private final String name;
    private final Type<K> keyType;
    private final Object2ObjectMap<K, TypeTemplate> templates;
    private final Map<Pair<TypeFamily, Integer>, Type<?>> types;
    private final int size;
    
    public TaggedChoice(final String name, final Type<K> keyType, final Object2ObjectMap<K, TypeTemplate> templates) {
        this.types = (Map<Pair<TypeFamily, Integer>, Type<?>>)Maps.newConcurrentMap();
        this.name = name;
        this.keyType = keyType;
        this.templates = templates;
        this.size = templates.values().stream().mapToInt(TypeTemplate::size).max().orElse(0);
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public TypeFamily apply(final TypeFamily family) {
        return index -> this.types.computeIfAbsent(Pair.of(family, index), key -> {
            final Object2ObjectMap<K, Type<?>> types = new Object2ObjectOpenHashMap<K, Type<?>>(this.templates.size());
            Object2ObjectMaps.fastIterable(this.templates).iterator();
            final ObjectIterator objectIterator;
            while (objectIterator.hasNext()) {
                final Map.Entry<K, TypeTemplate> entry = (Map.Entry<K, TypeTemplate>)objectIterator.next();
                types.put(entry.getKey(), entry.getValue().apply(key.getFirst()).apply(key.getSecond()));
            }
            return DSL.taggedChoiceType(this.name, this.keyType, types);
        });
    }
    
    @Override
    public <A, B> FamilyOptic<A, B> applyO(final FamilyOptic<A, B> input, final Type<A> aType, final Type<B> bType) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public <A, B> Either<TypeTemplate, Type.FieldNotFoundException> findFieldOrType(final int index, @Nullable final String name, final Type<A> type, final Type<B> resultType) {
        return Either.right(new Type.FieldNotFoundException("Not implemented"));
    }
    
    @Override
    public IntFunction<RewriteResult<?, ?>> hmap(final TypeFamily family, final IntFunction<RewriteResult<?, ?>> function) {
        return (IntFunction<RewriteResult<?, ?>>)(index -> {
            RewriteResult<Pair<K, ?>, Pair<K, ?>> result = (RewriteResult<Pair<K, ?>, Pair<K, ?>>)RewriteResult.nop((Type)this.apply(family).apply(index));
            this.templates.entrySet().iterator();
            final ObjectIterator objectIterator;
            while (objectIterator.hasNext()) {
                final Map.Entry<K, TypeTemplate> entry = (Map.Entry<K, TypeTemplate>)objectIterator.next();
                final RewriteResult<?, ?> elementResult = entry.getValue().hmap(family, function).apply(index);
                result = (RewriteResult<Pair<K, ?>, Pair<K, ?>>)TaggedChoiceType.elementResult(entry.getKey(), (TaggedChoiceType<K>)result.view().newType(), elementResult).compose((RewriteResult)result);
            }
            return result;
        });
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof TaggedChoice)) {
            return false;
        }
        final TaggedChoice<?> other = (TaggedChoice<?>)obj;
        return Objects.equals(this.name, other.name) && Objects.equals(this.keyType, other.keyType) && Objects.equals(this.templates, other.templates);
    }
    
    @Override
    public int hashCode() {
        int result = this.name.hashCode();
        result = 31 * result + this.keyType.hashCode();
        result = 31 * result + this.templates.hashCode();
        return result;
    }
    
    @Override
    public String toString() {
        return "TaggedChoice[" + this.name + ", " + Joiner.on(", ").withKeyValueSeparator(" -> ").join((Map)this.templates);
    }
    
    public static final class TaggedChoiceType<K> extends Type<Pair<K, ?>>
    {
        private final String name;
        private final Type<K> keyType;
        protected final Object2ObjectMap<K, Type<?>> types;
        private final int hashCode;
        
        public TaggedChoiceType(final String name, final Type<K> keyType, final Object2ObjectMap<K, Type<?>> types) {
            this.name = name;
            this.keyType = keyType;
            this.types = types;
            this.hashCode = Objects.hash(name, keyType, types);
        }
        
        @Override
        public RewriteResult<Pair<K, ?>, ?> all(final TypeRewriteRule rule, final boolean recurse, final boolean checkIndex) {
            final Object2ObjectMap<K, RewriteResult<?, ?>> results = new Object2ObjectOpenHashMap<K, RewriteResult<?, ?>>(this.types.size());
            for (final Map.Entry<K, Type<?>> entry : Object2ObjectMaps.fastIterable(this.types)) {
                final Optional<? extends RewriteResult<?, ?>> result = rule.rewrite((Type)entry.getValue());
                if (result.isPresent() && !((RewriteResult)result.get()).view().isNop()) {
                    results.put(entry.getKey(), (RewriteResult<?, ?>)result.get());
                }
            }
            if (results.isEmpty()) {
                return (RewriteResult<Pair<K, ?>, ?>)RewriteResult.nop((Type)this);
            }
            if (results.size() == 1) {
                final Map.Entry<K, ? extends RewriteResult<?, ?>> entry2 = results.entrySet().iterator().next();
                return elementResult(entry2.getKey(), this, (com.mojang.datafixers.RewriteResult<Object, Object>)entry2.getValue());
            }
            final Object2ObjectMap<K, Type<?>> newTypes = new Object2ObjectOpenHashMap<K, Type<?>>(this.types);
            final BitSet recData = new BitSet();
            for (final Map.Entry<K, ? extends RewriteResult<?, ?>> entry3 : Object2ObjectMaps.fastIterable(results)) {
                newTypes.put(entry3.getKey(), ((RewriteResult)entry3.getValue()).view().newType());
                recData.or(((RewriteResult)entry3.getValue()).recData());
            }
            return (RewriteResult<Pair<K, ?>, ?>)RewriteResult.create(View.create(Functions.fun("TaggedChoiceTypeRewriteResult " + results.size(), (Function)new TaggedChoiceType.RewriteFunc((Map)results), (Type)this, (Type)DSL.taggedChoiceType(this.name, this.keyType, newTypes))), recData);
        }
        
        public static <K, FT, FR> RewriteResult<Pair<K, ?>, Pair<K, ?>> elementResult(final K key, final TaggedChoiceType<K> type, final RewriteResult<FT, FR> result) {
            return Type.opticView(type, result, (com.mojang.datafixers.TypedOptic<Pair<K, ?>, Pair<K, ?>, FT, FR>)TypedOptic.tagged((TaggedChoiceType)type, (Object)key, result.view().type(), result.view().newType()));
        }
        
        @Override
        public Optional<RewriteResult<Pair<K, ?>, ?>> one(final TypeRewriteRule rule) {
            for (final Map.Entry<K, Type<?>> entry : this.types.entrySet()) {
                final Optional<? extends RewriteResult<?, ?>> elementResult = rule.rewrite((Type)entry.getValue());
                if (elementResult.isPresent()) {
                    return (Optional<RewriteResult<Pair<K, ?>, ?>>)Optional.of(elementResult(entry.getKey(), this, (com.mojang.datafixers.RewriteResult<Object, Object>)elementResult.get()));
                }
            }
            return Optional.empty();
        }
        
        @Override
        public Type<?> updateMu(final RecursiveTypeFamily newFamily) {
            final Object2ObjectMap<K, Type<?>> newTypes = new Object2ObjectOpenHashMap<K, Type<?>>(this.types.size());
            for (final Object2ObjectMap.Entry<K, Type<?>> entry : Object2ObjectMaps.fastIterable(this.types)) {
                newTypes.put(entry.getKey(), entry.getValue().updateMu(newFamily));
            }
            return DSL.taggedChoiceType(this.name, this.keyType, newTypes);
        }
        
        @Override
        public TypeTemplate buildTemplate() {
            final Object2ObjectMap<K, TypeTemplate> templates = new Object2ObjectOpenHashMap<K, TypeTemplate>(this.types.size());
            for (final Object2ObjectMap.Entry<K, Type<?>> entry : Object2ObjectMaps.fastIterable(this.types)) {
                templates.put(entry.getKey(), entry.getValue().template());
            }
            return DSL.taggedChoice(this.name, this.keyType, templates);
        }
        
        @Override
        protected Codec<Pair<K, ?>> buildCodec() {
            return this.keyType.codec().partialDispatch(this.name, pair -> DataResult.success(pair.getFirst()), key -> this.getMapCodec(key).map(codec -> asEntryPair(key, (MapCodec<Object>)codec)));
        }
        
        private static <K, V> MapCodec<Pair<K, V>> asEntryPair(final K key, final MapCodec<V> valueCodec) {
            return valueCodec.xmap(value -> Pair.of(key, value), (Function<? super Pair<K, V>, ? extends V>)Pair::getSecond);
        }
        
        private DataResult<? extends MapCodec<?>> getMapCodec(final K key) {
            return Optional.ofNullable(this.types.get(key)).map(type -> DataResult.success(MapCodec.assumeMapUnsafe(type.codec()))).orElseGet(() -> DataResult.error(() -> "Unsupported key: " + String.valueOf(key)));
        }
        
        @Override
        public Optional<Type<?>> findFieldTypeOpt(final String name) {
            return this.types.values().stream().map(t -> t.findFieldTypeOpt(name)).filter(Optional::isPresent).findFirst().flatMap((Function<? super Object, ? extends Optional<? extends Type<?>>>)Function.identity());
        }
        
        @Override
        public Optional<Pair<K, ?>> point(final DynamicOps<?> ops) {
            return this.types.entrySet().stream().map(e -> e.getValue().point(ops).map(value -> Pair.of(e.getKey(), value))).filter(Optional::isPresent).findFirst().flatMap((Function<? super Object, ? extends Optional<?>>)Function.identity()).map(p -> p);
        }
        
        public Optional<Typed<Pair<K, ?>>> point(final DynamicOps<?> ops, final K key, final Object value) {
            if (!this.types.containsKey(key)) {
                return Optional.empty();
            }
            return Optional.of(new Typed((Type)this, (DynamicOps)ops, (Object)Pair.of(key, value)));
        }
        
        @Override
        public <FT, FR> Either<TypedOptic<Pair<K, ?>, ?, FT, FR>, Type.FieldNotFoundException> findTypeInChildren(final Type<FT> type, final Type<FR> resultType, final TypeMatcher<FT, FR> matcher, final boolean recurse) {
            final Map<K, ? extends TypedOptic<?, ?, FT, FR>> optics = this.types.entrySet().stream().map(e -> Pair.of(e.getKey(), e.getValue().findType(type, resultType, matcher, recurse))).filter(e -> e.getSecond().left().isPresent()).map(e -> e.mapSecond(o -> o.left().get())).collect((Collector<? super Object, ?, Map<K, ? extends TypedOptic<?, ?, FT, FR>>>)Pair.toMap());
            if (optics.isEmpty()) {
                return Either.right(new Type.FieldNotFoundException("Not found in any choices"));
            }
            if (optics.size() == 1) {
                final Map.Entry<K, ? extends TypedOptic<?, ?, FT, FR>> entry = optics.entrySet().iterator().next();
                return (Either<TypedOptic<Pair<K, ?>, ?, FT, FR>, Type.FieldNotFoundException>)Either.left(this.cap(this, entry.getKey(), (com.mojang.datafixers.TypedOptic<Object, Object, FT, FR>)entry.getValue()));
            }
            final Set<TypeToken<? extends K1>> bounds = (Set<TypeToken<? extends K1>>)Sets.newHashSet();
            optics.values().forEach(o -> bounds.addAll(o.bounds()));
            TypeToken<? extends K1> bound;
            Optic<?, Pair<K, ?>, Pair<K, ?>, FT, FR> optic;
            if (TypedOptic.instanceOf((Collection)bounds, Cartesian.Mu.TYPE_TOKEN) && optics.size() == this.types.size()) {
                bound = Cartesian.Mu.TYPE_TOKEN;
                optic = (Optic<?, Pair<K, ?>, Pair<K, ?>, FT, FR>)new TaggedChoiceType.TaggedChoice$TaggedChoiceType$1(this, (Map)optics);
            }
            else if (TypedOptic.instanceOf((Collection)bounds, AffineP.Mu.TYPE_TOKEN)) {
                bound = AffineP.Mu.TYPE_TOKEN;
                optic = (Optic<?, Pair<K, ?>, Pair<K, ?>, FT, FR>)new TaggedChoiceType.TaggedChoice$TaggedChoiceType$2(this, (Map)optics);
            }
            else {
                if (!TypedOptic.instanceOf((Collection)bounds, TraversalP.Mu.TYPE_TOKEN)) {
                    throw new IllegalStateException("Could not merge TaggedChoiceType optics, unknown bound: " + Arrays.toString(bounds.toArray()));
                }
                bound = TraversalP.Mu.TYPE_TOKEN;
                optic = (Optic<?, Pair<K, ?>, Pair<K, ?>, FT, FR>)new TaggedChoiceType.TaggedChoice$TaggedChoiceType$3(this, (Map)optics);
            }
            final Object2ObjectMap<K, Type<?>> newTypes = new Object2ObjectOpenHashMap<K, Type<?>>(this.types);
            for (final Object2ObjectMap.Entry<K, Type<?>> entry2 : Object2ObjectMaps.fastIterable(newTypes)) {
                final TypedOptic<?, ?, FT, FR> typeOptic = (TypedOptic<?, ?, FT, FR>)optics.get(entry2.getKey());
                if (typeOptic != null) {
                    entry2.setValue(typeOptic.tType());
                }
            }
            return Either.left(new TypedOptic((TypeToken)bound, (Type)this, (Type)DSL.taggedChoiceType(this.name, this.keyType, newTypes), (Type)type, (Type)resultType, (Optic)optic));
        }
        
        private <S, T, FT, FR> TypedOptic<Pair<K, ?>, Pair<K, ?>, FT, FR> cap(final TaggedChoiceType<K> choiceType, final K key, final TypedOptic<S, T, FT, FR> optic) {
            return (TypedOptic<Pair<K, ?>, Pair<K, ?>, FT, FR>)TypedOptic.tagged((TaggedChoiceType)choiceType, (Object)key, optic.sType(), optic.tType()).compose((TypedOptic)optic);
        }
        
        @Override
        public Optional<TaggedChoiceType<?>> findChoiceType(final String name, final int index) {
            if (Objects.equals(name, this.name)) {
                return (Optional<TaggedChoiceType<?>>)Optional.of(this);
            }
            return Optional.empty();
        }
        
        @Override
        public Optional<Type<?>> findCheckedType(final int index) {
            return this.types.values().stream().map(type -> type.findCheckedType(index)).filter(Optional::isPresent).findFirst().flatMap((Function<? super Object, ? extends Optional<? extends Type<?>>>)Function.identity());
        }
        
        @Override
        public boolean equals(final Object obj, final boolean ignoreRecursionPoints, final boolean checkIndex) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof TaggedChoiceType)) {
                return false;
            }
            final TaggedChoiceType<?> other = (TaggedChoiceType<?>)obj;
            if (!Objects.equals(this.name, other.name)) {
                return false;
            }
            if (!this.keyType.equals(other.keyType, ignoreRecursionPoints, checkIndex)) {
                return false;
            }
            if (this.types.size() != other.types.size()) {
                return false;
            }
            for (final Map.Entry<K, Type<?>> entry : this.types.entrySet()) {
                if (!entry.getValue().equals(other.types.get(entry.getKey()), ignoreRecursionPoints, checkIndex)) {
                    return false;
                }
            }
            return true;
        }
        
        @Override
        public int hashCode() {
            return this.hashCode;
        }
        
        @Override
        public String toString() {
            return "TaggedChoiceType[" + this.name + ", " + Joiner.on(", \n").withKeyValueSeparator(" -> ").join((Map)this.types) + "]\n";
        }
        
        public String getName() {
            return this.name;
        }
        
        public Type<K> getKeyType() {
            return this.keyType;
        }
        
        public boolean hasType(final K key) {
            return this.types.containsKey(key);
        }
        
        public Map<K, Type<?>> types() {
            return this.types;
        }
    }
}
