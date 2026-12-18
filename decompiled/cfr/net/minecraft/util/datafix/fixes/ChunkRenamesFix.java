/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import java.util.function.Function;
import net.minecraft.util.datafix.fixes.References;

public class ChunkRenamesFix
extends DataFix {
    private static transient /* synthetic */ String zPIgAFOAtv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ChunkRenamesFix(Schema outputSchema) {
        super(outputSchema, true);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        Type<?> type = this.getInputSchema().getType(References.CHUNK);
        OpticFinder<?> opticFinder = type.findField("Level");
        OpticFinder<?> opticFinder1 = opticFinder.type().findField("Structures");
        Type<?> type1 = this.getOutputSchema().getType(References.CHUNK);
        Type<?> type2 = type1.findFieldType("structures");
        return this.fixTypeEverywhereTyped("Chunk Renames; purge Level-tag", type, type1, (Typed<?> typed) -> {
            Typed<Dynamic<?>> typed1 = typed.getTyped(opticFinder);
            Typed<Pair<String, Object>> typed2 = ChunkRenamesFix.appendChunkName(typed1);
            typed2 = typed2.set(DSL.remainderFinder(), ChunkRenamesFix.mergeRemainders(typed, typed1.get(DSL.remainderFinder())));
            typed2 = ChunkRenamesFix.renameField(typed2, "TileEntities", "block_entities");
            typed2 = ChunkRenamesFix.renameField(typed2, "TileTicks", "block_ticks");
            typed2 = ChunkRenamesFix.renameField(typed2, "Entities", "entities");
            typed2 = ChunkRenamesFix.renameField(typed2, "Sections", "sections");
            typed2 = typed2.updateTyped(opticFinder1, type2, typed3 -> ChunkRenamesFix.renameField(typed3, "Starts", "starts"));
            typed2 = ChunkRenamesFix.renameField(typed2, "Structures", "structures");
            return typed2.update(DSL.remainderFinder(), dynamic -> dynamic.remove("Level"));
        });
    }

    private static Typed<?> renameField(Typed<?> typed, String oldName, String newName) {
        return ChunkRenamesFix.renameFieldHelper(typed, oldName, newName, typed.getType().findFieldType(oldName)).update(DSL.remainderFinder(), dynamic -> dynamic.remove(oldName));
    }

    private static <A> Typed<?> renameFieldHelper(Typed<?> typed, String oldName, String newName, Type<A> type) {
        Type<Either<A, Unit>> type1 = DSL.optional(DSL.field(oldName, type));
        Type<Either<A, Unit>> type2 = DSL.optional(DSL.field(newName, type));
        return typed.update(type1.finder(), type2, Function.identity());
    }

    private static <A> Typed<Pair<String, A>> appendChunkName(Typed<A> typed) {
        return new Typed<Pair<String, A>>(DSL.named("chunk", typed.getType()), typed.getOps(), Pair.of("chunk", typed.getValue()));
    }

    private static <T> Dynamic<T> mergeRemainders(Typed<?> typed, Dynamic<T> dynamic) {
        DynamicOps ops = dynamic.getOps();
        Dynamic dynamic1 = typed.get(DSL.remainderFinder()).convert(ops);
        DataResult dataResult = ops.getMap(dynamic.getValue()).flatMap(mapLike -> ops.mergeToMap(dynamic1.getValue(), (MapLike)mapLike));
        return dataResult.result().map(object -> new Dynamic<Object>(ops, object)).orElse(dynamic);
    }
}

