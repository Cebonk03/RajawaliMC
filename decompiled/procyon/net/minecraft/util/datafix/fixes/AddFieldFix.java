// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import java.util.Locale;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.function.Function;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;

public class AddFieldFix extends DataFix
{
    private final String name;
    private final DSL.TypeReference type;
    private final String fieldName;
    private final String[] path;
    private final Function<Dynamic<?>, Dynamic<?>> fieldGenerator;
    
    public AddFieldFix(final Schema outputSchema, final DSL.TypeReference type, final String fieldName, final Function<Dynamic<?>, Dynamic<?>> fieldGenerator, final String... path) {
        super(outputSchema, false);
        this.name = "Adding field `" + fieldName + "` to type `" + type.typeName().toLowerCase(Locale.ROOT);
        this.type = type;
        this.fieldName = fieldName;
        this.path = path;
        this.fieldGenerator = fieldGenerator;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped(this.name, this.getInputSchema().getType(this.type), this.getOutputSchema().getType(this.type), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> this.addField(dynamic, 0)));
    }
    
    private Dynamic<?> addField(final Dynamic<?> dynamic, final int depth) {
        if (depth >= this.path.length) {
            return dynamic.set(this.fieldName, this.fieldGenerator.apply(dynamic));
        }
        final Optional<? extends Dynamic<?>> optional = dynamic.get(this.path[depth]).result();
        return optional.isEmpty() ? dynamic : this.addField((Dynamic<?>)optional.get(), depth + 1);
    }
}
