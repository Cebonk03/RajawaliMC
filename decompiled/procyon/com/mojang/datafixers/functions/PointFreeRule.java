// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers.functions;

import java.util.Arrays;
import java.util.BitSet;
import com.mojang.datafixers.types.families.Algebra;
import com.mojang.datafixers.types.families.RecursiveTypeFamily;
import com.mojang.datafixers.RewriteResult;
import com.mojang.datafixers.types.families.ListAlgebra;
import com.google.common.collect.Lists;
import java.util.Objects;
import com.mojang.datafixers.kinds.K1;
import com.google.common.reflect.TypeToken;
import java.util.List;
import java.util.Set;
import com.google.common.collect.Sets;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.types.templates.Sum;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.templates.Product;
import com.mojang.datafixers.types.Func;
import com.mojang.datafixers.optics.Optics;
import java.util.Deque;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayDeque;
import com.mojang.datafixers.TypedOptic;
import java.util.function.Function;
import com.mojang.datafixers.DataFixUtils;
import java.util.Optional;

public interface PointFreeRule
{
     <A> Optional<? extends PointFree<A>> rewrite(final PointFree<A> p0);
    
    default <A> PointFree<A> rewriteOrNop(final PointFree<A> expr) {
        return DataFixUtils.orElse(this.rewrite(expr), expr);
    }
    
    default PointFreeRule nop() {
        return (PointFreeRule)PointFreeRule.Nop.INSTANCE;
    }
    
    default PointFreeRule seq(final PointFreeRule... rules) {
        return new Seq(rules);
    }
    
    default PointFreeRule choice(final PointFreeRule... rules) {
        if (rules.length == 1) {
            return rules[0];
        }
        if (rules.length == 2) {
            return (PointFreeRule)new PointFreeRule.Choice2(rules[0], rules[1]);
        }
        return (PointFreeRule)new PointFreeRule.Choice(rules);
    }
    
    default PointFreeRule all(final PointFreeRule rule) {
        return (PointFreeRule)new PointFreeRule.All(rule);
    }
    
    default PointFreeRule one(final PointFreeRule rule) {
        return (PointFreeRule)new PointFreeRule.One(rule);
    }
    
    default PointFreeRule once(final PointFreeRule rule) {
        return (PointFreeRule)new PointFreeRule.Once(rule);
    }
    
    default PointFreeRule many(final PointFreeRule rule) {
        return (PointFreeRule)new PointFreeRule.Many(rule);
    }
    
    default PointFreeRule everywhere(final PointFreeRule topDown, final PointFreeRule bottomUp) {
        return new Everywhere(topDown, bottomUp);
    }
    
    public enum AppNest implements PointFreeRule
    {
        INSTANCE;
        
        @Override
        public <A> Optional<? extends PointFree<A>> rewrite(final PointFree<A> expr) {
            if (expr instanceof Apply) {
                final Apply<?, ?> applyFirst = (Apply<?, ?>)expr;
                final PointFree arg = applyFirst.arg;
                if (arg instanceof Apply) {
                    final Apply<?, ?> applySecond = (Apply<?, ?>)arg;
                    return Optional.of(Functions.app((PointFree)this.compose(applyFirst.func, applySecond.func), applySecond.arg));
                }
            }
            return Optional.empty();
        }
        
        private <A, B, C> PointFree<Function<A, C>> compose(final PointFree<? extends Function<?, ?>> first, final PointFree<? extends Function<?, ?>> second) {
            if (first instanceof final ProfunctorTransformer profunctorTransformer2) {
                final ProfunctorTransformer<?, ?, ?, ?> firstOptic = profunctorTransformer2;
                if (second instanceof final ProfunctorTransformer profunctorTransformer) {
                    final ProfunctorTransformer<?, ?, ?, ?> secondOptic = profunctorTransformer;
                    return this.cap(firstOptic, secondOptic);
                }
            }
            return Functions.comp((PointFree)first, (PointFree)second);
        }
        
        private <R, X, Y, S, T, A, B> R cap(final ProfunctorTransformer<X, Y, ?, ?> first, final ProfunctorTransformer<S, T, A, B> second) {
            final ProfunctorTransformer<X, Y, S, T> firstCasted = (ProfunctorTransformer<X, Y, S, T>)first;
            return (R)Functions.profunctorTransformer(firstCasted.optic.compose((TypedOptic)second.optic));
        }
    }
    
    public interface CompRewrite extends PointFreeRule
    {
        default CompRewrite together(final CompRewrite... rules) {
            return (first, second) -> {
                final int length = rules.length;
                int i = 0;
                while (i < length) {
                    final CompRewrite rule = rules[i];
                    final Optional<? extends PointFree<? extends Function<?, ?>>> view = rule.doRewrite(first, second);
                    if (view.isPresent()) {
                        return view;
                    }
                    else {
                        ++i;
                    }
                }
                return Optional.empty();
            };
        }
        
        default <A> Optional<? extends PointFree<A>> rewrite(final PointFree<A> expr) {
            if (expr instanceof final Comp comp2) {
                final Comp<?, ?> comp = comp2;
                return this.rewrite(comp.functions).map(rewrite -> {
                    if (rewrite.length == 1) {
                        return (PointFree<A>)(PointFree<A>)rewrite[0];
                    }
                    else {
                        return (PointFree<A>)(PointFree<A>)new Comp((PointFree[])rewrite);
                    }
                });
            }
            return Optional.empty();
        }
        
        default Optional<PointFree<? extends Function<?, ?>>[]> rewrite(final PointFree<? extends Function<?, ?>>[] functions) {
            final Deque<PointFree<? extends Function<?, ?>>> result = new ArrayDeque<PointFree<? extends Function<?, ?>>>(functions.length);
            boolean rewritten = false;
            final Deque<PointFree<? extends Function<?, ?>>> queue = new ArrayDeque<PointFree<? extends Function<?, ?>>>(functions.length);
            Collections.addAll(queue, functions);
            while (!queue.isEmpty()) {
                final PointFree<? extends Function<?, ?>> next = queue.removeFirst();
                final PointFree<? extends Function<?, ?>> last = result.peekLast();
                final Optional<? extends PointFree<? extends Function<?, ?>>> rewrite = (last != null) ? this.doRewrite(last, next) : Optional.empty();
                if (rewrite.isPresent()) {
                    result.removeLast();
                    addFirst(queue, (PointFree<? extends Function<?, ?>>)rewrite.get());
                    rewritten = true;
                }
                else {
                    result.add(next);
                }
            }
            return (Optional<PointFree<? extends Function<?, ?>>[]>)(rewritten ? Optional.of(result.toArray(PointFree[]::new)) : Optional.empty());
        }
        
        default void addFirst(final Deque<PointFree<? extends Function<?, ?>>> queue, final PointFree<? extends Function<?, ?>> function) {
            if (function instanceof final Comp comp2) {
                final Comp<?, ?> comp = comp2;
                for (int i = comp.functions.length - 1; i >= 0; --i) {
                    queue.addFirst(comp.functions[i]);
                }
            }
            else {
                queue.addFirst(function);
            }
        }
        
        Optional<? extends PointFree<? extends Function<?, ?>>> doRewrite(final PointFree<? extends Function<?, ?>> p0, final PointFree<? extends Function<?, ?>> p1);
    }
    
    public enum SortProj implements CompRewrite
    {
        INSTANCE;
        
        @Override
        public Optional<? extends PointFree<? extends Function<?, ?>>> doRewrite(final PointFree<? extends Function<?, ?>> first, final PointFree<? extends Function<?, ?>> second) {
            if (first instanceof Apply) {
                final Apply<?, ?> applyFirst = (Apply<?, ?>)first;
                if (second instanceof Apply) {
                    final Apply<?, ?> applySecond = (Apply<?, ?>)second;
                    final PointFree<? extends Function<?, ?>> firstFunc = applyFirst.func;
                    final PointFree<? extends Function<?, ?>> secondFunc = applySecond.func;
                    if (firstFunc instanceof final ProfunctorTransformer profunctorTransformer2) {
                        final ProfunctorTransformer<?, ?, ?, ?> firstOptic = profunctorTransformer2;
                        if (secondFunc instanceof final ProfunctorTransformer profunctorTransformer) {
                            final ProfunctorTransformer<?, ?, ?, ?> secondOptic = profunctorTransformer;
                            if (!Optics.isProj2(firstOptic.optic.outermost())) {
                                return Optional.empty();
                            }
                            if (!Optics.isProj1(secondOptic.optic.outermost())) {
                                return Optional.empty();
                            }
                            return Optional.of(this.cap(applyFirst, applySecond));
                        }
                    }
                }
            }
            return Optional.empty();
        }
        
        private <R, A, A2, B, B2> R cap(final Apply<?, ?> first, final Apply<?, ?> second) {
            final ProfunctorTransformer<Pair<A, B2>, Pair<A2, B2>, A, A2> firstFunc = (ProfunctorTransformer<Pair<A, B2>, Pair<A2, B2>, A, A2>)first.func;
            final ProfunctorTransformer<Pair<A, B>, Pair<A, B2>, B, B2> secondFunc = (ProfunctorTransformer<Pair<A, B>, Pair<A, B2>, B, B2>)second.func;
            final PointFree<Function<A, A2>> firstArg = first.arg;
            final PointFree<Function<B, B2>> secondArg = second.arg;
            final Func<Pair<A, B2>, Pair<A2, B2>> firstType = (Func<Pair<A, B2>, Pair<A2, B2>>)first.type;
            final Func<Pair<A, B>, Pair<A, B2>> secondType = (Func<Pair<A, B>, Pair<A, B2>>)second.type;
            final Product.ProductType<A, B> input = (Product.ProductType)secondType.first();
            final Product.ProductType<A2, B2> output = (Product.ProductType)firstType.second();
            return (R)new Comp((PointFree<? extends Function<?, ?>>[])new PointFree[] { (PointFree)new Apply((PointFree)secondFunc.castOuterUnchecked(DSL.and(output.first(), input.second()), (Type<Object>)output), (PointFree)secondArg), (PointFree)new Apply((PointFree)firstFunc.castOuterUnchecked((Type<Object>)input, DSL.and(output.first(), input.second())), (PointFree)firstArg) });
        }
    }
    
    public enum SortInj implements CompRewrite
    {
        INSTANCE;
        
        @Override
        public Optional<? extends PointFree<? extends Function<?, ?>>> doRewrite(final PointFree<? extends Function<?, ?>> first, final PointFree<? extends Function<?, ?>> second) {
            if (first instanceof Apply) {
                final Apply<?, ?> applyFirst = (Apply<?, ?>)first;
                if (second instanceof Apply) {
                    final Apply<?, ?> applySecond = (Apply<?, ?>)second;
                    final PointFree<? extends Function<?, ?>> firstFunc = applyFirst.func;
                    final PointFree<? extends Function<?, ?>> secondFunc = applySecond.func;
                    if (firstFunc instanceof final ProfunctorTransformer profunctorTransformer2) {
                        final ProfunctorTransformer<?, ?, ?, ?> firstOptic = profunctorTransformer2;
                        if (secondFunc instanceof final ProfunctorTransformer profunctorTransformer) {
                            final ProfunctorTransformer<?, ?, ?, ?> secondOptic = profunctorTransformer;
                            if (!Optics.isInj2(firstOptic.optic.outermost())) {
                                return Optional.empty();
                            }
                            if (!Optics.isInj1(secondOptic.optic.outermost())) {
                                return Optional.empty();
                            }
                            return Optional.of(this.cap(applyFirst, applySecond));
                        }
                    }
                }
            }
            return Optional.empty();
        }
        
        private <R, A, A2, B, B2> R cap(final Apply<?, ?> first, final Apply<?, ?> second) {
            final ProfunctorTransformer<Either<A, B2>, Either<A2, B2>, A, A2> firstFunc = (ProfunctorTransformer<Either<A, B2>, Either<A2, B2>, A, A2>)first.func;
            final ProfunctorTransformer<Either<A, B>, Either<A, B2>, B, B2> secondFunc = (ProfunctorTransformer<Either<A, B>, Either<A, B2>, B, B2>)second.func;
            final PointFree<Function<A, A2>> firstArg = first.arg;
            final PointFree<Function<B, B2>> secondArg = second.arg;
            final Func<Either<A, B2>, Either<A2, B2>> firstType = (Func<Either<A, B2>, Either<A2, B2>>)first.type;
            final Func<Either<A, B>, Either<A, B2>> secondType = (Func<Either<A, B>, Either<A, B2>>)second.type;
            final Sum.SumType<A, B> input = (Sum.SumType)secondType.first();
            final Sum.SumType<A2, B2> output = (Sum.SumType)firstType.second();
            return (R)new Comp((PointFree<? extends Function<?, ?>>[])new PointFree[] { (PointFree)new Apply((PointFree)secondFunc.castOuterUnchecked(DSL.or(output.first(), input.second()), (Type<Object>)output), (PointFree)secondArg), (PointFree)new Apply((PointFree)firstFunc.castOuterUnchecked((Type<Object>)input, DSL.or(output.first(), input.second())), (PointFree)firstArg) });
        }
    }
    
    public enum LensComp implements CompRewrite
    {
        INSTANCE;
        
        @Override
        public Optional<? extends PointFree<? extends Function<?, ?>>> doRewrite(final PointFree<? extends Function<?, ?>> first, final PointFree<? extends Function<?, ?>> second) {
            if (first instanceof Apply) {
                final Apply<?, ?> applyFirst = (Apply<?, ?>)first;
                if (second instanceof Apply) {
                    final Apply<?, ?> applySecond = (Apply<?, ?>)second;
                    final PointFree<? extends Function<?, ?>> firstFunc = applyFirst.func;
                    final PointFree<? extends Function<?, ?>> secondFunc = applySecond.func;
                    if (firstFunc instanceof final ProfunctorTransformer profunctorTransformer2) {
                        final ProfunctorTransformer<?, ?, ?, ?> transformerFirst = profunctorTransformer2;
                        if (secondFunc instanceof final ProfunctorTransformer profunctorTransformer) {
                            final ProfunctorTransformer<?, ?, ?, ?> transformerSecond = profunctorTransformer;
                            final List<? extends TypedOptic.Element<?, ?, ?, ?>> decomposedFirst = transformerFirst.optic.elements();
                            final List<? extends TypedOptic.Element<?, ?, ?, ?>> decomposedSecond = transformerSecond.optic.elements();
                            final int prefixSize = findCommonPrefix(decomposedFirst, decomposedSecond);
                            if (prefixSize == 0) {
                                return Optional.empty();
                            }
                            if (prefixSize == decomposedFirst.size() && prefixSize == decomposedSecond.size()) {
                                return Optional.of(this.capApp(transformerFirst.optic, this.capComp(applyFirst.arg, applySecond.arg)));
                            }
                            final Set<TypeToken<? extends K1>> bounds = (Set<TypeToken<? extends K1>>)Sets.union((Set<?>)transformerFirst.optic.bounds(), (Set<?>)transformerSecond.optic.bounds());
                            final TypedOptic<?, ?, ?, ?> prefix = (TypedOptic<?, ?, ?, ?>)new TypedOptic((Set)bounds, (List)decomposedFirst.subList(0, prefixSize));
                            final PointFree<?> firstFork = this.capApp((com.mojang.datafixers.TypedOptic<Object, Object, Object, Object>)new TypedOptic((Set)bounds, (List)decomposedFirst.subList(prefixSize, decomposedFirst.size())), applyFirst.arg);
                            final PointFree<?> secondFork = this.capApp((com.mojang.datafixers.TypedOptic<Object, Object, Object, Object>)new TypedOptic((Set)bounds, (List)decomposedSecond.subList(prefixSize, decomposedSecond.size())), applySecond.arg);
                            return Optional.of(this.capApp(prefix, this.capComp(firstFork, secondFork)));
                        }
                    }
                }
            }
            return Optional.empty();
        }
        
        private static int findCommonPrefix(final List<? extends TypedOptic.Element<?, ?, ?, ?>> first, final List<? extends TypedOptic.Element<?, ?, ?, ?>> second) {
            final int size = Math.min(first.size(), second.size());
            for (int i = 0; i < size; ++i) {
                if (!((TypedOptic.Element)first.get(i)).optic().equals(((TypedOptic.Element)second.get(i)).optic())) {
                    return i;
                }
            }
            return size;
        }
        
        private <A, B, C> PointFree<Function<A, C>> capComp(final PointFree<?> f1, final PointFree<?> f2) {
            return Functions.comp((PointFree)f1, (PointFree)f2);
        }
        
        private <R, A, B, S, T> PointFree<R> capApp(final TypedOptic<S, T, A, B> optic, final PointFree<?> f) {
            if (optic.elements().isEmpty()) {
                return (PointFree<R>)f;
            }
            return Functions.app((PointFree)new ProfunctorTransformer(optic), (PointFree)f);
        }
    }
    
    public enum CataFuseSame implements CompRewrite
    {
        INSTANCE;
        
        @Override
        public Optional<? extends PointFree<? extends Function<?, ?>>> doRewrite(final PointFree<? extends Function<?, ?>> first, final PointFree<? extends Function<?, ?>> second) {
            if (first instanceof Fold) {
                final Fold<?, ?> firstFold = (Fold<?, ?>)first;
                if (second instanceof Fold) {
                    final Fold<?, ?> secondFold = (Fold<?, ?>)second;
                    final RecursiveTypeFamily family = firstFold.aType.family();
                    if (firstFold.index == secondFold.index && Objects.equals(family, secondFold.aType.family())) {
                        final RecursiveTypeFamily newFamily = firstFold.bType.family();
                        final List<RewriteResult<?, ?>> newAlgebra = (List<RewriteResult<?, ?>>)Lists.newArrayList();
                        boolean foundOne = false;
                        for (int i = 0; i < family.size(); ++i) {
                            final RewriteResult<?, ?> firstAlgFunc = firstFold.algebra.apply(i);
                            final RewriteResult<?, ?> secondAlgFunc = secondFold.algebra.apply(i);
                            final boolean firstId = firstAlgFunc.view().isNop();
                            final boolean secondId = secondAlgFunc.view().isNop();
                            if (firstId && secondId) {
                                newAlgebra.add(firstAlgFunc);
                            }
                            else {
                                if (foundOne || firstId || secondId) {
                                    return Optional.empty();
                                }
                                newAlgebra.add(this.getCompose(firstAlgFunc, secondAlgFunc));
                                foundOne = true;
                            }
                        }
                        final Algebra algebra = (Algebra)new ListAlgebra("FusedSame", (List)newAlgebra);
                        return Optional.of(family.fold(algebra, newFamily).apply(firstFold.index).view().function());
                    }
                }
            }
            return Optional.empty();
        }
        
        private <B> RewriteResult<?, ?> getCompose(final RewriteResult<B, ?> firstAlgFunc, final RewriteResult<?, ?> secondAlgFunc) {
            return (RewriteResult<?, ?>)firstAlgFunc.compose((RewriteResult)secondAlgFunc);
        }
    }
    
    public enum CataFuseDifferent implements CompRewrite
    {
        INSTANCE;
        
        @Override
        public Optional<? extends PointFree<? extends Function<?, ?>>> doRewrite(final PointFree<? extends Function<?, ?>> first, final PointFree<? extends Function<?, ?>> second) {
            if (first instanceof Fold) {
                final Fold<?, ?> firstFold = (Fold<?, ?>)first;
                if (second instanceof Fold) {
                    final Fold<?, ?> secondFold = (Fold<?, ?>)second;
                    final RecursiveTypeFamily family = firstFold.aType.family();
                    if (firstFold.index == secondFold.index && Objects.equals(family, secondFold.aType.family())) {
                        final RecursiveTypeFamily newFamily = firstFold.bType.family();
                        final List<RewriteResult<?, ?>> newAlgebra = (List<RewriteResult<?, ?>>)Lists.newArrayList();
                        final BitSet firstModifies = new BitSet(family.size());
                        final BitSet secondModifies = new BitSet(family.size());
                        for (int i = 0; i < family.size(); ++i) {
                            final RewriteResult<?, ?> firstAlgFunc = firstFold.algebra.apply(i);
                            final RewriteResult<?, ?> secondAlgFunc = secondFold.algebra.apply(i);
                            final boolean firstId = firstAlgFunc.view().isNop();
                            final boolean secondId = secondAlgFunc.view().isNop();
                            if (!firstId && !secondId) {
                                return Optional.empty();
                            }
                            firstModifies.set(i, !firstId);
                            secondModifies.set(i, !secondId);
                        }
                        for (int i = 0; i < family.size(); ++i) {
                            final RewriteResult<?, ?> firstAlgFunc = firstFold.algebra.apply(i);
                            final RewriteResult<?, ?> secondAlgFunc = secondFold.algebra.apply(i);
                            if (firstAlgFunc.recData().intersects(secondModifies) || secondAlgFunc.recData().intersects(firstModifies)) {
                                return Optional.empty();
                            }
                            if (firstAlgFunc.view().isNop()) {
                                newAlgebra.add(secondAlgFunc);
                            }
                            else {
                                newAlgebra.add(firstAlgFunc);
                            }
                        }
                        final Algebra algebra = (Algebra)new ListAlgebra("FusedDifferent", (List)newAlgebra);
                        return Optional.of(family.fold(algebra, newFamily).apply(firstFold.index).view().function());
                    }
                }
            }
            return Optional.empty();
        }
    }
    
    record Seq(PointFreeRule[] rules) implements PointFreeRule {
        @Override
        public <A> Optional<? extends PointFree<A>> rewrite(final PointFree<A> expr) {
            PointFree<A> result = expr;
            for (final PointFreeRule rule : this.rules) {
                result = rule.rewriteOrNop(result);
            }
            return Optional.of(result);
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (obj == this) {
                return true;
            }
            if (obj instanceof final Seq that) {
                if (Arrays.equals(this.rules, that.rules)) {
                    return true;
                }
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return Arrays.hashCode(this.rules);
        }
    }
    
    record Everywhere(PointFreeRule topDown, PointFreeRule bottomUp) implements PointFreeRule {
        @Override
        public <A> Optional<? extends PointFree<A>> rewrite(final PointFree<A> expr) {
            final PointFree<A> topDown = this.topDown.rewriteOrNop(expr);
            final PointFree<A> all = DataFixUtils.orElse(topDown.all(this), topDown);
            final PointFree<A> bottomUp = this.bottomUp.rewriteOrNop(all);
            return Optional.of(bottomUp);
        }
    }
}
