// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.Typed;
import net.minecraft.util.Util;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import java.util.List;
import java.util.Optional;
import com.google.common.collect.Streams;
import java.util.stream.Stream;
import net.minecraft.util.datafix.LegacyComponentDataFixUtils;
import java.util.Iterator;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class DropInvalidSignDataFix extends DataFix
{
    private final String entityName;
    
    public DropInvalidSignDataFix(final Schema outputSchema, final String entityName) {
        super(outputSchema, false);
        this.entityName = entityName;
    }
    
    private <T> Dynamic<T> fix(Dynamic<T> data) {
        data = data.update("front_text", DropInvalidSignDataFix::fixText);
        data = data.update("back_text", DropInvalidSignDataFix::fixText);
        for (final String string : BlockEntitySignDoubleSidedEditableTextFix.FIELDS_TO_DROP) {
            data = data.remove(string);
        }
        return data;
    }
    
    private static <T> Dynamic<T> fixText(final Dynamic<T> textDynamic) {
        final Optional<Stream<Dynamic<T>>> optional = textDynamic.get("filtered_messages").asStreamOpt().result();
        if (optional.isEmpty()) {
            return textDynamic;
        }
        final Dynamic<T> dynamic = LegacyComponentDataFixUtils.createEmptyComponent(textDynamic.getOps());
        final List<Dynamic<T>> list = textDynamic.get("messages").asStreamOpt().result().orElse((Stream<Dynamic<T>>)Stream.of((Dynamic[])new Dynamic[0])).toList();
        final List<Dynamic<T>> list2 = Streams.mapWithIndex((Stream)optional.get(), (dynamic1, l) -> {
            final Dynamic<Object> dynamic2 = (Dynamic<Object>)((l < list.size()) ? list.get((int)l) : dynamic);
            return dynamic1.equals(dynamic) ? dynamic2 : dynamic1;
        }).toList();
        return list2.equals(list) ? textDynamic.remove("filtered_messages") : textDynamic.set("filtered_messages", textDynamic.createList(list2.stream()));
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.BLOCK_ENTITY);
        final Type<?> choiceType = this.getInputSchema().getChoiceType(References.BLOCK_ENTITY, this.entityName);
        final OpticFinder<?> opticFinder = DSL.namedChoice(this.entityName, choiceType);
        return this.fixTypeEverywhereTyped("DropInvalidSignDataFix for " + this.entityName, type, typed -> typed.updateTyped(opticFinder, choiceType, typed1 -> {
            final boolean _boolean = ((Dynamic)typed1.get((OpticFinder)DSL.remainderFinder())).get("_filtered_correct").asBoolean(false);
            return _boolean ? typed1.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.remove("_filtered_correct")) : Util.writeAndReadTypedOrThrow((com.mojang.datafixers.Typed<Object>)typed1, (Type<Object>)choiceType, this::fix);
        }));
    }
}
