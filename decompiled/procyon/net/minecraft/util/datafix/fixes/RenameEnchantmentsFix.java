// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.stream.Stream;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import net.minecraft.util.datafix.schemas.NamespacedSchema;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import com.mojang.datafixers.DataFix;

public class RenameEnchantmentsFix extends DataFix
{
    final String name;
    final Map<String, String> renames;
    
    public RenameEnchantmentsFix(final Schema outputSchema, final String name, final Map<String, String> renames) {
        super(outputSchema, false);
        this.name = name;
        this.renames = renames;
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final OpticFinder<?> opticFinder = type.findField("tag");
        return this.fixTypeEverywhereTyped(this.name, type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag)));
    }
    
    private Dynamic<?> fixTag(Dynamic<?> tag) {
        tag = this.fixEnchantmentList(tag, "Enchantments");
        return this.fixEnchantmentList(tag, "StoredEnchantments");
    }
    
    private Dynamic<?> fixEnchantmentList(final Dynamic<?> tag, final String key) {
        return tag.update(key, dynamic -> {
            dynamic.asStreamOpt().map(stream -> stream.map(dynamic1 -> dynamic1.update("id", dynamic2 -> dynamic2.asString().map(string -> dynamic1.createString(this.renames.getOrDefault(NamespacedSchema.ensureNamespaced(string), string))).mapOrElse(Function.identity(), error -> dynamic2))));
            Objects.requireNonNull(dynamic);
            final DataResult dataResult;
            return (Object)dataResult.map(dynamic::createList).mapOrElse(Function.identity(), error -> dynamic);
        });
    }
}
