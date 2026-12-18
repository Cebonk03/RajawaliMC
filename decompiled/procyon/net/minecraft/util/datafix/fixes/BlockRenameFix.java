// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.OpticFinder;
import java.util.function.Function;
import java.util.Objects;
import com.mojang.datafixers.DSL;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public abstract class BlockRenameFix extends DataFix
{
    private final String name;
    
    public BlockRenameFix(final Schema outputSchema, final String name) {
        super(outputSchema, false);
        this.name = name;
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.BLOCK_NAME);
        final Type<Pair<String, String>> type2 = DSL.named(References.BLOCK_NAME.typeName(), NamespacedSchema.namespacedString());
        if (!Objects.equals(type, type2)) {
            throw new IllegalStateException("block type is not what was expected.");
        }
        final TypeRewriteRule typeRewriteRule = this.fixTypeEverywhere(this.name + " for block", type2, dynamicOps -> pair -> pair.mapSecond(this::renameBlock));
        final TypeRewriteRule typeRewriteRule2 = this.fixTypeEverywhereTyped(this.name + " for block_state", this.getInputSchema().getType(References.BLOCK_STATE), typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixBlockState));
        final TypeRewriteRule typeRewriteRule3 = this.fixTypeEverywhereTyped(this.name + " for flat_block_state", this.getInputSchema().getType(References.FLAT_BLOCK_STATE), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            dynamic.asString().result().map(this::fixFlatBlockState);
            Objects.requireNonNull(dynamic);
            final Optional optional;
            return (Dynamic)DataFixUtils.orElse(optional.map(dynamic::createString), dynamic);
        }));
        return TypeRewriteRule.seq(typeRewriteRule, new TypeRewriteRule[] { typeRewriteRule2, typeRewriteRule3 });
    }
    
    private Dynamic<?> fixBlockState(final Dynamic<?> dynamic) {
        final Optional<String> optional = dynamic.get("Name").asString().result();
        return optional.isPresent() ? dynamic.set("Name", dynamic.createString(this.renameBlock(optional.get()))) : dynamic;
    }
    
    private String fixFlatBlockState(final String name) {
        final int index = name.indexOf(91);
        final int index2 = name.indexOf(123);
        int len = name.length();
        if (index > 0) {
            len = index;
        }
        if (index2 > 0) {
            len = Math.min(len, index2);
        }
        final String sub = name.substring(0, len);
        final String string = this.renameBlock(sub);
        return string + name.substring(len);
    }
    
    protected abstract String renameBlock(final String p0);
    
    public static DataFix create(final Schema outputSchema, final String name, final Function<String, String> renamer) {
        return new BlockRenameFix(outputSchema, name) {
            @Override
            protected String renameBlock(final String name1) {
                return renamer.apply(name1);
            }
        };
    }
}
