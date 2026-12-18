// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers;

import org.slf4j.LoggerFactory;
import java.util.function.Consumer;
import java.util.Optional;
import com.mojang.serialization.DataResult;
import com.mojang.datafixers.util.Pair;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import com.mojang.serialization.Dynamic;
import java.util.BitSet;
import com.mojang.serialization.DynamicOps;
import java.util.function.Function;
import com.mojang.datafixers.types.Type;
import javax.annotation.Nullable;
import com.mojang.datafixers.schemas.Schema;
import org.slf4j.Logger;

public abstract class DataFix
{
    private static final Logger LOGGER;
    private final Schema outputSchema;
    private final boolean changesType;
    @Nullable
    private TypeRewriteRule rule;
    
    public DataFix(final Schema outputSchema, final boolean changesType) {
        this.outputSchema = outputSchema;
        this.changesType = changesType;
    }
    
    protected <A> TypeRewriteRule fixTypeEverywhere(final String name, final Type<A> type, final Function<DynamicOps<?>, Function<A, A>> function) {
        return this.fixTypeEverywhere(name, type, type, function, new BitSet());
    }
    
    protected <A, B> TypeRewriteRule convertUnchecked(final String name, final Type<A> type, final Type<B> newType) {
        return this.fixTypeEverywhere(name, type, newType, ops -> Function.identity(), new BitSet());
    }
    
    protected TypeRewriteRule writeAndRead(final String name, final Type<?> type, final Type<?> newType) {
        return this.writeFixAndRead(name, type, newType, Function.identity());
    }
    
    protected <A, B> TypeRewriteRule writeFixAndRead(final String name, final Type<A> type, final Type<B> newType, final Function<Dynamic<?>, Dynamic<?>> fix) {
        final AtomicReference<Type<A>> patchedType = new AtomicReference<Type<A>>();
        final RewriteResult<A, B> view = unchecked(name, type, newType, ops -> input -> {
            patchedType.getPlain().writeDynamic((DynamicOps<Object>)ops, input);
            final Logger logger = DataFix.LOGGER;
            Objects.requireNonNull(logger);
            final DataResult<Dynamic<Object>> dataResult;
            final Optional<? extends Dynamic<?>> written = dataResult.resultOrPartial(logger::error);
            if (written.isEmpty()) {
                throw new RuntimeException("Could not write the object in " + name);
            }
            else {
                final Dynamic<?> fixed = fix.apply(written.get());
                newType.readTyped(fixed);
                final Logger logger2 = DataFix.LOGGER;
                Objects.requireNonNull(logger2);
                final DataResult<Pair<com.mojang.datafixers.Typed<Object>, ?>> dataResult2;
                final Optional<? extends Pair<Typed<Object>, ?>> read = dataResult2.resultOrPartial(logger2::error);
                if (read.isEmpty()) {
                    throw new RuntimeException("Could not read the new object in " + name);
                }
                else {
                    return ((Pair)read.get()).getFirst().getValue();
                }
            }
        }, new BitSet());
        final TypeRewriteRule rule = this.fixTypeEverywhere(type, view);
        patchedType.setPlain(type.all(rule, true, false).view().newType());
        return rule;
    }
    
    protected <A, B> TypeRewriteRule fixTypeEverywhere(final String name, final Type<A> type, final Type<B> newType, final Function<DynamicOps<?>, Function<A, B>> function) {
        return this.fixTypeEverywhere(name, type, newType, function, new BitSet());
    }
    
    protected <A, B> TypeRewriteRule fixTypeEverywhere(final String name, final Type<A> type, final Type<B> newType, final Function<DynamicOps<?>, Function<A, B>> function, final BitSet bitSet) {
        return this.fixTypeEverywhere(type, (com.mojang.datafixers.RewriteResult<A, Object>)unchecked(name, (Type<A>)type, (Type<B>)newType, (Function<DynamicOps<?>, Function<A, B>>)function, bitSet));
    }
    
    protected <A> TypeRewriteRule fixTypeEverywhereTyped(final String name, final Type<A> type, final Function<Typed<?>, Typed<?>> function) {
        return this.fixTypeEverywhereTyped(name, type, function, new BitSet());
    }
    
    protected <A> TypeRewriteRule fixTypeEverywhereTyped(final String name, final Type<A> type, final Function<Typed<?>, Typed<?>> function, final BitSet bitSet) {
        return this.fixTypeEverywhereTyped(name, type, type, function, bitSet);
    }
    
    protected <A, B> TypeRewriteRule fixTypeEverywhereTyped(final String name, final Type<A> type, final Type<B> newType, final Function<Typed<?>, Typed<?>> function) {
        return this.fixTypeEverywhereTyped(name, type, newType, function, new BitSet());
    }
    
    protected <A, B> TypeRewriteRule fixTypeEverywhereTyped(final String name, final Type<A> type, final Type<B> newType, final Function<Typed<?>, Typed<?>> function, final BitSet bitSet) {
        return this.fixTypeEverywhere(type, (com.mojang.datafixers.RewriteResult<A, Object>)checked(name, (Type<A>)type, (Type<B>)newType, function, bitSet));
    }
    
    private static <A, B> RewriteResult<A, B> unchecked(final String name, final Type<A> type, final Type<B> newType, final Function<DynamicOps<?>, Function<A, B>> function, final BitSet bitSet) {
        return (RewriteResult<A, B>)RewriteResult.create(View.create(name, (Type)type, (Type)newType, (Function)new DataFix.NamedFunctionWrapper(name, (Function)function)), bitSet);
    }
    
    public static <A, B> RewriteResult<A, B> checked(final String name, final Type<A> type, final Type<B> newType, final Function<Typed<?>, Typed<?>> function, final BitSet bitSet) {
        return (RewriteResult<A, B>)RewriteResult.create(View.create(name, (Type)type, (Type)newType, (Function)new DataFix.NamedFunctionWrapper(name, ops -> a -> {
            final Typed<?> result = (Typed<?>)function.apply(new Typed(type, ops, a));
            if (!newType.equals(result.type, true, false)) {
                new IllegalStateException(String.format("Dynamic type check failed: %s not equal to %s", newType, result.type));
                throw;
            }
            else {
                return result.value;
            }
        })), bitSet);
    }
    
    protected <A, B> TypeRewriteRule fixTypeEverywhere(final Type<A> type, final RewriteResult<A, B> view) {
        return TypeRewriteRule.checkOnce(TypeRewriteRule.everywhere(TypeRewriteRule.ifSame((Type)type, (RewriteResult)view), DataFixerUpper.OPTIMIZATION_RULE, true, true), (Consumer)this::onFail);
    }
    
    protected void onFail(final Type<?> type) {
        DataFix.LOGGER.info("Not matched: " + String.valueOf(this) + " " + String.valueOf(type));
    }
    
    public final int getVersionKey() {
        return this.getOutputSchema().getVersionKey();
    }
    
    public TypeRewriteRule getRule() {
        if (this.rule == null) {
            this.rule = this.makeRule();
        }
        return this.rule;
    }
    
    protected abstract TypeRewriteRule makeRule();
    
    protected Schema getInputSchema() {
        if (this.changesType) {
            return this.outputSchema.getParent();
        }
        return this.getOutputSchema();
    }
    
    protected Schema getOutputSchema() {
        return this.outputSchema;
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DataFix.class);
    }
}
