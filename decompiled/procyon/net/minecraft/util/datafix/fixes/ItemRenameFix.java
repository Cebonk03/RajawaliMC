// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public abstract class ItemRenameFix extends DataFix
{
    private final String name;
    
    public ItemRenameFix(final Schema outputSchema, final String name) {
        super(outputSchema, false);
        this.name = name;
    }
    
    public TypeRewriteRule makeRule() {
        final Type<Pair<String, String>> type = DSL.named(References.ITEM_NAME.typeName(), NamespacedSchema.namespacedString());
        if (!Objects.equals(this.getInputSchema().getType(References.ITEM_NAME), type)) {
            throw new IllegalStateException("item name type is not what was expected.");
        }
        return this.fixTypeEverywhere(this.name, type, dynamicOps -> pair -> pair.mapSecond(this::fixItem));
    }
    
    protected abstract String fixItem(final String p0);
    
    public static DataFix create(final Schema outputSchema, final String name, final Function<String, String> fixer) {
        return new ItemRenameFix(outputSchema, name) {
            @Override
            protected String fixItem(final String item) {
                return fixer.apply(item);
            }
        };
    }
}
