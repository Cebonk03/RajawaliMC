// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.types.families;

import com.google.common.collect.Interners;
import java.util.BitSet;
import com.mojang.datafixers.DataFixUtils;
import java.util.Optional;
import com.mojang.datafixers.functions.PointFreeRule;
import com.mojang.datafixers.TypeRewriteRule;
import java.util.List;
import com.mojang.datafixers.FamilyOptic;
import com.google.common.collect.Lists;
import com.mojang.datafixers.TypedOptic;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.functions.Functions;
import java.util.function.Function;
import com.mojang.datafixers.functions.PointFree;
import com.mojang.datafixers.View;
import com.mojang.datafixers.RewriteResult;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import com.mojang.datafixers.types.Type;
import java.util.Objects;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import com.mojang.datafixers.types.templates.RecursivePoint;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.google.common.collect.Interner;

public final class RecursiveTypeFamily implements TypeFamily
{
    private static final Interner<TypeTemplate> TEMPLATE_INTERNER;
    private final String name;
    private final TypeTemplate template;
    private final int size;
    private final Int2ObjectMap<RecursivePoint.RecursivePointType<?>> types;
    private final int hashCode;
    
    public RecursiveTypeFamily(final String name, final TypeTemplate template) {
        this.types = Int2ObjectMaps.synchronize(new Int2ObjectOpenHashMap<RecursivePoint.RecursivePointType<?>>());
        this.name = name;
        this.template = RecursiveTypeFamily.TEMPLATE_INTERNER.intern(template);
        this.size = template.size();
        this.hashCode = Objects.hashCode(template);
    }
    
    public <A> RecursivePoint.RecursivePointType<A> buildMuType(final Type<A> newType, @Nullable RecursiveTypeFamily newFamily) {
        if (newFamily == null) {
            final TypeTemplate newTypeTemplate = newType.template();
            if (Objects.equals(this.template, newTypeTemplate)) {
                newFamily = this;
            }
            else {
                newFamily = new RecursiveTypeFamily("ruled " + this.name, newTypeTemplate);
            }
        }
        RecursivePoint.RecursivePointType<A> newMuType = null;
        for (int i1 = 0; i1 < newFamily.size; ++i1) {
            final RecursivePoint.RecursivePointType<?> type = newFamily.apply(i1);
            final Type<?> unfold = type.unfold();
            if (newType.equals(unfold, true, false)) {
                newMuType = (RecursivePoint.RecursivePointType<A>)type;
                break;
            }
        }
        if (newMuType == null) {
            throw new IllegalStateException("Couldn't determine the new type properly");
        }
        return newMuType;
    }
    
    public String name() {
        return this.name;
    }
    
    public TypeTemplate template() {
        return this.template;
    }
    
    public int size() {
        return this.size;
    }
    
    public IntFunction<RewriteResult<?, ?>> fold(final Algebra algebra, final RecursiveTypeFamily newFamily) {
        return (IntFunction<RewriteResult<?, ?>>)(index -> {
            final RewriteResult<?, ?> result = algebra.apply(index);
            return RewriteResult.create(View.create((PointFree)foldUnchecked(this, newFamily, algebra, index)), result.recData());
        });
    }
    
    private static <A, B> PointFree<Function<A, B>> foldUnchecked(final RecursiveTypeFamily family, final RecursiveTypeFamily newFamily, final Algebra algebra, final int index) {
        final RecursivePoint.RecursivePointType<A> type = (RecursivePoint.RecursivePointType<A>)family.apply(index);
        final RecursivePoint.RecursivePointType<B> newType = (RecursivePoint.RecursivePointType<B>)newFamily.apply(index);
        return Functions.fold((RecursivePoint.RecursivePointType)type, (RecursivePoint.RecursivePointType)newType, algebra, index);
    }
    
    @Override
    public RecursivePoint.RecursivePointType<?> apply(final int index) {
        if (index < 0) {
            throw new IndexOutOfBoundsException();
        }
        return this.types.computeIfAbsent(index, i -> new RecursivePoint.RecursivePointType(this, i, () -> this.template.apply(this).apply(i)));
    }
    
    public <A, B> Either<TypedOptic<?, ?, A, B>, Type.FieldNotFoundException> findType(final int index, final Type<A> aType, final Type<B> bType, final Type.TypeMatcher<A, B> matcher, final boolean recurse) {
        return this.apply(index).unfold().findType(aType, bType, matcher, false).flatMap(optic -> {
            final TypeTemplate nc = optic.tType().template();
            final List<FamilyOptic<Object, Object>> fo = (List<FamilyOptic<Object, Object>>)Lists.newArrayList();
            final RecursiveTypeFamily newFamily = new RecursiveTypeFamily(this.name, nc);
            final RecursivePoint.RecursivePointType<?> sType = this.apply(index);
            final RecursivePoint.RecursivePointType<?> tType = newFamily.apply(index);
            if (recurse) {
                final FamilyOptic<Object, Object> arg = (FamilyOptic<Object, Object>)(i -> fo.get(0).apply(i));
                fo.add(this.template.applyO(arg, aType, bType));
                final TypedOptic<?, ?, Object, Object> parts = (TypedOptic<?, ?, Object, Object>)fo.get(0).apply(index);
                return Either.left(parts.castOuterUnchecked((Type)sType, (Type)tType));
            }
            else {
                return (Either<TypedOptic, Object>)this.mkSimpleOptic(sType, tType, aType, bType, (Type.TypeMatcher<Object, Object>)matcher);
            }
        });
    }
    
    private <S, T, A, B> Either<TypedOptic<?, ?, A, B>, Type.FieldNotFoundException> mkSimpleOptic(final RecursivePoint.RecursivePointType<S> sType, final RecursivePoint.RecursivePointType<T> tType, final Type<A> aType, final Type<B> bType, final Type.TypeMatcher<A, B> matcher) {
        return sType.unfold().findType(aType, bType, matcher, false).mapLeft(o -> o.castOuterUnchecked((Type)sType, (Type)tType));
    }
    
    public Optional<RewriteResult<?, ?>> everywhere(final int index, final TypeRewriteRule rule, final PointFreeRule optimizationRule) {
        final Type<?> sourceType = this.apply(index).unfold();
        final RewriteResult<?, ?> sourceView = (RewriteResult<?, ?>)DataFixUtils.orElse(sourceType.everywhere(rule, optimizationRule, false, false), RewriteResult.nop((Type)sourceType));
        final RecursivePoint.RecursivePointType<?> newType = this.buildMuType((Type<?>)sourceView.view().newType(), null);
        final RecursiveTypeFamily newFamily = newType.family();
        final List<RewriteResult<?, ?>> views = (List<RewriteResult<?, ?>>)Lists.newArrayList();
        boolean foundAny = false;
        for (int i = 0; i < this.size; ++i) {
            final RecursivePoint.RecursivePointType<?> type = this.apply(i);
            final Type<?> unfold = type.unfold();
            boolean nop1 = true;
            final RewriteResult<?, ?> view = (RewriteResult<?, ?>)DataFixUtils.orElse(unfold.everywhere(rule, optimizationRule, false, true), RewriteResult.nop((Type)unfold));
            if (!view.view().isNop()) {
                nop1 = false;
            }
            final RecursivePoint.RecursivePointType<?> newMuType = this.buildMuType((Type<?>)view.view().newType(), newFamily);
            final boolean nop2 = this.cap2(views, type, rule, optimizationRule, nop1, view, newMuType);
            foundAny = (foundAny || !nop2);
        }
        if (!foundAny) {
            return Optional.empty();
        }
        final Algebra algebra = (Algebra)new ListAlgebra("everywhere", (List)views);
        final RewriteResult<?, ?> fold = this.fold(algebra, newFamily).apply(index);
        return Optional.of(RewriteResult.create(View.create(fold.view().function()), fold.recData()));
    }
    
    private <A, B> boolean cap2(final List<RewriteResult<?, ?>> views, final RecursivePoint.RecursivePointType<A> type, final TypeRewriteRule rule, final PointFreeRule optimizationRule, boolean nop, RewriteResult<?, ?> view, final RecursivePoint.RecursivePointType<B> newType) {
        final RewriteResult<A, B> newView = (RewriteResult<A, B>)RewriteResult.create((View)newType.in(), new BitSet()).compose((RewriteResult)view);
        final Optional<RewriteResult<B, ?>> rewrite = rule.rewrite(newView.view().newType());
        if (rewrite.isPresent() && !rewrite.get().view().isNop()) {
            nop = false;
            view = (RewriteResult<?, ?>)rewrite.get().compose((RewriteResult)newView);
        }
        view = (RewriteResult<?, ?>)RewriteResult.create(view.view().rewriteOrNop(optimizationRule), view.recData());
        views.add(view);
        return nop;
    }
    
    @Override
    public String toString() {
        return "Mu[" + this.name + ", " + this.size + ", " + String.valueOf(this.template);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RecursiveTypeFamily)) {
            return false;
        }
        final RecursiveTypeFamily family = (RecursiveTypeFamily)o;
        return this.template == family.template;
    }
    
    @Override
    public int hashCode() {
        return this.hashCode;
    }
    
    static {
        TEMPLATE_INTERNER = Interners.newWeakInterner();
    }
}
