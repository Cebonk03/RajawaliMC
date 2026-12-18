// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.types.Type;
import java.util.Locale;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;

public class AddNewChoices extends DataFix
{
    private final String name;
    private final DSL.TypeReference type;
    
    public AddNewChoices(final Schema outputSchema, final String name, final DSL.TypeReference type) {
        super(outputSchema, true);
        this.name = name;
        this.type = type;
    }
    
    public TypeRewriteRule makeRule() {
        final TaggedChoice.TaggedChoiceType<?> taggedChoiceType = this.getInputSchema().findChoiceType(this.type);
        final TaggedChoice.TaggedChoiceType<?> taggedChoiceType2 = this.getOutputSchema().findChoiceType(this.type);
        return this.cap(taggedChoiceType, taggedChoiceType2);
    }
    
    private <K> TypeRewriteRule cap(final TaggedChoice.TaggedChoiceType<K> inputChoiceType, final TaggedChoice.TaggedChoiceType<?> outputChoiceType) {
        if (inputChoiceType.getKeyType() != outputChoiceType.getKeyType()) {
            throw new IllegalStateException("Could not inject: key type is not the same");
        }
        return this.fixTypeEverywhere(this.name, (Type<?>)inputChoiceType, (Type<?>)outputChoiceType, dynamicOps -> pair -> {
            if (!outputChoiceType.hasType(pair.getFirst())) {
                new IllegalArgumentException(String.format(Locale.ROOT, "%s: Unknown type %s in '%s'", this.name, pair.getFirst(), this.type.typeName()));
                throw;
            }
            else {
                return pair;
            }
        });
    }
}
