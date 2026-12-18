// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.Map;
import net.minecraft.util.GsonHelper;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonElement;
import net.minecraft.util.Util;
import java.util.Optional;
import java.util.function.Function;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Unit;
import java.util.List;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class LegacyHoverEventFix extends DataFix
{
    public LegacyHoverEventFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<? extends Pair<String, ?>> type = (Type<? extends Pair<String, ?>>)this.getInputSchema().getType(References.TEXT_COMPONENT).findFieldType("hoverEvent");
        return this.createFixer(this.getInputSchema().getTypeRaw(References.TEXT_COMPONENT), type);
    }
    
    private <C, H extends Pair<String, ?>> TypeRewriteRule createFixer(final Type<C> componentType, final Type<H> hoverEventType) {
        final Type<Pair<String, Either<Either<String, List<C>>, Pair<Either<List<C>, Unit>, Pair<Either<C, Unit>, Pair<Either<H, Unit>, Dynamic<?>>>>>>> type = DSL.named(References.TEXT_COMPONENT.typeName(), (Type<Either<Either<String, List<C>>, Pair<Either<List<C>, Unit>, Pair<Either<C, Unit>, Pair<Either<H, Unit>, Dynamic<?>>>>>>)DSL.or((Type<Either<String, List<C>>>)DSL.or(DSL.string(), DSL.list(componentType)), DSL.and(DSL.optional(DSL.field("extra", DSL.list(componentType))), DSL.optional(DSL.field("separator", componentType)), DSL.optional(DSL.field("hoverEvent", hoverEventType)), DSL.remainderType())));
        if (!type.equals(this.getInputSchema().getType(References.TEXT_COMPONENT))) {
            throw new IllegalStateException("Text component type did not match, expected " + String.valueOf(type) + " but got " + String.valueOf(this.getInputSchema().getType(References.TEXT_COMPONENT)));
        }
        return this.fixTypeEverywhere("LegacyHoverEventFix", type, dynamicOps -> pair -> pair.mapSecond(either -> either.mapRight(pair1 -> pair1.mapSecond(pair2 -> pair2.mapSecond(pair3 -> {
            final Dynamic<?> dynamic = pair3.getSecond();
            final Optional<? extends Dynamic<?>> optional = dynamic.get("hoverEvent").result();
            if (optional.isEmpty()) {
                return pair3;
            }
            else {
                final Optional<? extends Dynamic<?>> optional2 = ((Dynamic)optional.get()).get("value").result();
                if (optional2.isEmpty()) {
                    return pair3;
                }
                else {
                    final String string = pair3.getFirst().left().map((Function<? super Object, ? extends String>)Pair::getFirst).orElse("");
                    final Pair pair4 = this.fixHoverEvent((Type<Pair>)hoverEventType, string, (Dynamic<?>)optional.get());
                    return pair3.mapFirst(either1 -> Either.left(pair4));
                }
            }
        })))));
    }
    
    private <H> H fixHoverEvent(final Type<H> type, final String action, final Dynamic<?> data) {
        return "show_text".equals(action) ? fixShowTextHover(type, data) : createPlaceholderHover(type, data);
    }
    
    private static <H> H fixShowTextHover(final Type<H> type, final Dynamic<?> data) {
        final Dynamic<?> dynamic = data.renameField("value", "contents");
        return (H)Util.readTypedOrThrow(type, dynamic).getValue();
    }
    
    private static <H> H createPlaceholderHover(final Type<H> type, final Dynamic<?> data) {
        final JsonElement jsonElement = data.convert((DynamicOps<JsonElement>)JsonOps.INSTANCE).getValue();
        final Dynamic<?> dynamic = new Dynamic<Object>(JavaOps.INSTANCE, Map.of("action", "show_text", "contents", Map.of("text", "Legacy hoverEvent: " + GsonHelper.toStableString(jsonElement))));
        return (H)Util.readTypedOrThrow(type, dynamic).getValue();
    }
}
