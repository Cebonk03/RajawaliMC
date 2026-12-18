// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.util.Pair;
import java.util.Locale;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public abstract class EntityRenameFix extends DataFix
{
    protected final String name;
    
    public EntityRenameFix(final String name, final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
        this.name = name;
    }
    
    public TypeRewriteRule makeRule() {
        final TaggedChoice.TaggedChoiceType<String> taggedChoiceType = (TaggedChoice.TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.ENTITY);
        final TaggedChoice.TaggedChoiceType<String> taggedChoiceType2 = (TaggedChoice.TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(References.ENTITY);
        final Function<String, Type<?>> function = Util.memoize(string -> {
            final Type<?> type = taggedChoiceType.types().get(string);
            return ExtraDataFixUtils.patchSubType(type, taggedChoiceType, taggedChoiceType1);
        });
        return this.fixTypeEverywhere(this.name, (Type<String>)taggedChoiceType, (Type<String>)taggedChoiceType2, dynamicOps -> pair -> {
            final String string2 = pair.getFirst();
            final Type<?> type2 = function.apply(string2);
            final Pair<String, Typed<?>> pair2 = this.fix(string2, this.getEntity(pair.getSecond(), dynamicOps, type2));
            final Type<?> type3 = taggedChoiceType1.types().get(pair2.getFirst());
            if (!type3.equals(pair2.getSecond().getType(), true, true)) {
                new IllegalStateException(String.format(Locale.ROOT, "Dynamic type check failed: %s not equal to %s", type3, pair2.getSecond().getType()));
                throw;
            }
            else {
                return Pair.of(pair2.getFirst(), pair2.getSecond().getValue());
            }
        });
    }
    
    private <A> Typed<A> getEntity(final Object value, final DynamicOps<?> ops, final Type<A> type) {
        return (Typed<A>)new Typed((Type)type, (DynamicOps)ops, value);
    }
    
    protected abstract Pair<String, Typed<?>> fix(final String p0, final Typed<?> p1);
}
