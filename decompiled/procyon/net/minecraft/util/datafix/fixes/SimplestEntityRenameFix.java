// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.templates.TaggedChoice;
import java.util.function.Function;
import java.util.Locale;
import com.mojang.datafixers.types.Type;
import java.util.Objects;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public abstract class SimplestEntityRenameFix extends DataFix
{
    private final String name;
    
    public SimplestEntityRenameFix(final String name, final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
        this.name = name;
    }
    
    public TypeRewriteRule makeRule() {
        final TaggedChoice.TaggedChoiceType<String> taggedChoiceType = (TaggedChoice.TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.ENTITY);
        final TaggedChoice.TaggedChoiceType<String> taggedChoiceType2 = (TaggedChoice.TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(References.ENTITY);
        final Type<Pair<String, String>> type = DSL.named(References.ENTITY_NAME.typeName(), NamespacedSchema.namespacedString());
        if (!Objects.equals(this.getOutputSchema().getType(References.ENTITY_NAME), type)) {
            throw new IllegalStateException("Entity name type is not what was expected.");
        }
        return TypeRewriteRule.seq(this.fixTypeEverywhere(this.name, (Type<String>)taggedChoiceType, (Type<String>)taggedChoiceType2, dynamicOps -> pair -> pair.mapFirst(string -> {
            final String string2 = this.rename(string);
            final Type<?> type2 = taggedChoiceType.types().get(string);
            final Type<?> type3 = taggedChoiceType1.types().get(string2);
            if (!type3.equals(type2, true, true)) {
                new IllegalStateException(String.format(Locale.ROOT, "Dynamic type check failed: %s not equal to %s", type3, type2));
                throw;
            }
            else {
                return string2;
            }
        })), this.fixTypeEverywhere(this.name + " for entity name", type, dynamicOps -> pair -> pair.mapSecond(this::rename)));
    }
    
    protected abstract String rename(final String p0);
}
