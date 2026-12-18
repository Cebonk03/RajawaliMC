// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.datafixers.util.Either;
import java.util.function.Function;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ChunkRenamesFix extends DataFix
{
    public ChunkRenamesFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final OpticFinder<?> opticFinder = type.findField("Level");
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("Structures");
        final Type<?> type2 = this.getOutputSchema().getType(References.CHUNK);
        final Type<?> type3 = type2.findFieldType("structures");
        return this.fixTypeEverywhereTyped("Chunk Renames; purge Level-tag", type, type2, typed -> {
            final Typed<?> typed2 = (Typed<?>)typed.getTyped(opticFinder);
            final Typed<?> typed3 = appendChunkName(typed2);
            final Typed<?> typed4 = (Typed<?>)typed3.set((OpticFinder)DSL.remainderFinder(), (Object)mergeRemainders((Typed<?>)typed, (Dynamic<Object>)typed2.get((OpticFinder)DSL.remainderFinder())));
            final Typed<?> typed5 = renameField(typed4, "TileEntities", "block_entities");
            final Typed<?> typed6 = renameField(typed5, "TileTicks", "block_ticks");
            final Typed<?> typed7 = renameField(typed6, "Entities", "entities");
            final Typed<?> typed8 = renameField(typed7, "Sections", "sections");
            final Typed<?> typed9 = (Typed<?>)typed8.updateTyped(opticFinder1, type2, typed3 -> renameField((Typed<?>)typed3, "Starts", "starts"));
            final Typed<?> typed10 = renameField(typed9, "Structures", "structures");
            return typed10.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.remove("Level"));
        });
    }
    
    private static Typed<?> renameField(final Typed<?> typed, final String oldName, final String newName) {
        return (Typed<?>)renameFieldHelper(typed, oldName, newName, typed.getType().findFieldType(oldName)).update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.remove(oldName));
    }
    
    private static <A> Typed<?> renameFieldHelper(final Typed<?> typed, final String oldName, final String newName, final Type<A> type) {
        final Type<Either<A, Unit>> type2 = DSL.optional(DSL.field(oldName, type));
        final Type<Either<A, Unit>> type3 = DSL.optional(DSL.field(newName, type));
        return (Typed<?>)typed.update((OpticFinder)type2.finder(), (Type)type3, (Function)Function.identity());
    }
    
    private static <A> Typed<Pair<String, A>> appendChunkName(final Typed<A> typed) {
        return (Typed<Pair<String, A>>)new Typed((Type)DSL.named("chunk", (Type<Object>)typed.getType()), typed.getOps(), (Object)Pair.of("chunk", typed.getValue()));
    }
    
    private static <T> Dynamic<T> mergeRemainders(final Typed<?> typed, final Dynamic<T> dynamic) {
        final DynamicOps<T> ops = dynamic.getOps();
        final Dynamic<T> dynamic2 = ((Dynamic)typed.get((OpticFinder)DSL.remainderFinder())).convert(ops);
        final DataResult<T> dataResult = ops.getMap(dynamic.getValue()).flatMap(mapLike -> ops.mergeToMap(dynamic1.getValue(), mapLike));
        return dataResult.result().map(object -> new Dynamic(ops, object)).orElse(dynamic);
    }
}
