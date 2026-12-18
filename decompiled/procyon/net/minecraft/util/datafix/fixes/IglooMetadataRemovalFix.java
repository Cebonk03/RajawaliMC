// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.stream.Stream;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import java.util.function.Predicate;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class IglooMetadataRemovalFix extends DataFix
{
    public IglooMetadataRemovalFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.STRUCTURE_FEATURE);
        return this.fixTypeEverywhereTyped("IglooMetadataRemovalFix", type, typed -> typed.update((OpticFinder)DSL.remainderFinder(), (Function)IglooMetadataRemovalFix::fixTag));
    }
    
    private static <T> Dynamic<T> fixTag(final Dynamic<T> tag) {
        final boolean flag = tag.get("Children").asStreamOpt().map(stream -> stream.allMatch(IglooMetadataRemovalFix::isIglooPiece)).result().orElse(false);
        return flag ? tag.set("id", tag.createString("Igloo")).remove("Children") : tag.update("Children", IglooMetadataRemovalFix::removeIglooPieces);
    }
    
    private static <T> Dynamic<T> removeIglooPieces(final Dynamic<T> dynamic) {
        final DataResult<Object> map = dynamic.asStreamOpt().map(stream -> stream.filter(dynamic1 -> !isIglooPiece(dynamic1)));
        Objects.requireNonNull(dynamic);
        return map.map((Function<? super Object, ?>)dynamic::createList).result().orElse(dynamic);
    }
    
    private static boolean isIglooPiece(final Dynamic<?> dynamic) {
        return dynamic.get("id").asString("").equals("Iglu");
    }
}
