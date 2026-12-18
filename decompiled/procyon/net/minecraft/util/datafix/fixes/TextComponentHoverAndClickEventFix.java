// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.net.URISyntaxException;
import java.util.Locale;
import java.net.URI;
import java.util.function.Function;
import java.util.Optional;
import com.mojang.datafixers.Typed;
import net.minecraft.util.Util;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.datafix.ExtraDataFixUtils;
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

public class TextComponentHoverAndClickEventFix extends DataFix
{
    public TextComponentHoverAndClickEventFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<? extends Pair<String, ?>> type = (Type<? extends Pair<String, ?>>)this.getInputSchema().getType(References.TEXT_COMPONENT).findFieldType("hoverEvent");
        return this.createFixer(this.getInputSchema().getTypeRaw(References.TEXT_COMPONENT), this.getOutputSchema().getType(References.TEXT_COMPONENT), type);
    }
    
    private <C1, C2, H extends Pair<String, ?>> TypeRewriteRule createFixer(final Type<C1> inputComponentType, final Type<C2> outputComponentType, final Type<H> hoverEventType) {
        final Type<Pair<String, Either<Either<String, List<C1>>, Pair<Either<List<C1>, Unit>, Pair<Either<C1, Unit>, Pair<Either<H, Unit>, Dynamic<?>>>>>>> type = DSL.named(References.TEXT_COMPONENT.typeName(), (Type<Either<Either<String, List<C1>>, Pair<Either<List<C1>, Unit>, Pair<Either<C1, Unit>, Pair<Either<H, Unit>, Dynamic<?>>>>>>)DSL.or((Type<Either<String, List<C1>>>)DSL.or(DSL.string(), DSL.list(inputComponentType)), DSL.and(DSL.optional(DSL.field("extra", DSL.list(inputComponentType))), DSL.optional(DSL.field("separator", inputComponentType)), DSL.optional(DSL.field("hoverEvent", hoverEventType)), DSL.remainderType())));
        if (!type.equals(this.getInputSchema().getType(References.TEXT_COMPONENT))) {
            throw new IllegalStateException("Text component type did not match, expected " + String.valueOf(type) + " but got " + String.valueOf(this.getInputSchema().getType(References.TEXT_COMPONENT)));
        }
        final Type<?> type2 = ExtraDataFixUtils.patchSubType(type, type, outputComponentType);
        return this.fixTypeEverywhere("TextComponentHoverAndClickEventFix", type, outputComponentType, dynamicOps -> pair -> {
            final boolean flag = pair.getSecond().map(either -> false, pair1 -> {
                final Pair<Either<Object, Unit>, Dynamic<?>> pair2 = (Pair<Either<Object, Unit>, Dynamic<?>>)pair1.getSecond().getSecond();
                final boolean isPresent = pair2.getFirst().left().isPresent();
                final boolean isPresent2 = pair2.getSecond().get("clickEvent").result().isPresent();
                return Boolean.valueOf(isPresent || isPresent2);
            });
            return flag ? Util.writeAndReadTypedOrThrow((com.mojang.datafixers.Typed<Object>)ExtraDataFixUtils.cast((Type<A>)type1, pair, dynamicOps), (Type<Object>)outputComponentType, TextComponentHoverAndClickEventFix::fixTextComponent).getValue() : pair;
        });
    }
    
    private static Dynamic<?> fixTextComponent(final Dynamic<?> data) {
        return data.renameAndFixField("hoverEvent", "hover_event", TextComponentHoverAndClickEventFix::fixHoverEvent).renameAndFixField("clickEvent", "click_event", TextComponentHoverAndClickEventFix::fixClickEvent);
    }
    
    private static Dynamic<?> copyFields(Dynamic<?> newData, final Dynamic<?> oldData, final String... fields) {
        for (final String string : fields) {
            newData = Dynamic.copyField(oldData, string, newData, string);
        }
        return newData;
    }
    
    private static Dynamic<?> fixHoverEvent(final Dynamic<?> data) {
        final String string2;
        final String string = string2 = data.get("action").asString("");
        return switch (string2) {
            case "show_text" -> data.renameField("contents", "value");
            case "show_item" -> {
                final Dynamic<?> dynamic = data.get("contents").orElseEmptyMap();
                final Optional<String> optional = dynamic.asString().result();
                yield optional.isPresent() ? data.renameField("contents", "id") : copyFields(data.remove("contents"), dynamic, "id", "count", "components");
            }
            case "show_entity" -> {
                final Dynamic<?> dynamic = data.get("contents").orElseEmptyMap();
                yield copyFields(data.remove("contents"), dynamic, "id", "type", "name").renameField("id", "uuid").renameField("type", "id");
            }
            default -> data;
        };
    }
    
    private static <T> Dynamic<T> fixClickEvent(final Dynamic<T> data) {
        final String string = data.get("action").asString("");
        final String string2 = data.get("value").asString("");
        final String s = string;
        return switch (s) {
            case "open_url" -> validateUri(string2) ? data.renameField("value", "url") : null;
            case "open_file" -> data.renameField("value", "path");
            case "run_command",  "suggest_command" -> validateChat(string2) ? data.renameField("value", "command") : null;
            case "change_page" -> {
                final Integer integer = data.get("value").result().map((Function<? super Dynamic<T>, ? extends Integer>)TextComponentHoverAndClickEventFix::parseOldPage).orElse(null);
                if (integer == null) {
                    yield null;
                }
                final int max = Math.max(integer, 1);
                yield data.remove("value").set("page", data.createInt(max));
            }
            default -> data;
        };
    }
    
    private static Integer parseOldPage(final Dynamic<?> data) {
        final Optional<Number> optional = data.asNumber().result();
        if (optional.isPresent()) {
            return optional.get().intValue();
        }
        try {
            return Integer.parseInt(data.asString(""));
        }
        catch (final Exception var3) {
            return null;
        }
    }
    
    private static boolean validateUri(final String uri) {
        try {
            final URI uri2 = new URI(uri);
            final String scheme = uri2.getScheme();
            if (scheme == null) {
                return false;
            }
            final String string = scheme.toLowerCase(Locale.ROOT);
            return "http".equals(string) || "https".equals(string);
        }
        catch (final URISyntaxException var4) {
            return false;
        }
    }
    
    private static boolean validateChat(final String chat) {
        for (int i = 0; i < chat.length(); ++i) {
            final char c = chat.charAt(i);
            if (c == '§' || c < ' ' || c == '\u007f') {
                return false;
            }
        }
        return true;
    }
}
