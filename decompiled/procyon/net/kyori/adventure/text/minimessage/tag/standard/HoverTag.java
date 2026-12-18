// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import net.kyori.adventure.text.minimessage.internal.serializer.StyleClaim;
import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

final class HoverTag
{
    private static final String HOVER = "hover";
    static final TagResolver RESOLVER;
    
    private HoverTag() {
    }
    
    static Tag create(final ArgumentQueue args, final Context ctx) throws ParsingException {
        final String actionName = args.popOr("Hover event requires an action as its first argument").value();
        final HoverEvent.Action<Object> action = HoverEvent.Action.NAMES.value(actionName);
        final ActionHandler<Object> value = actionHandler(action);
        if (value == null) {
            throw ctx.newException("Don't know how to turn '" + args + "' into a hover event", args);
        }
        return Tag.styling(HoverEvent.hoverEvent(action, value.parse(args, ctx)));
    }
    
    static void emit(final HoverEvent<?> event, final TokenEmitter emitter) {
        final ActionHandler<Object> handler = actionHandler(event.action());
        emitter.tag("hover").argument(HoverEvent.Action.NAMES.key(event.action()));
        handler.emit(event.value(), emitter);
    }
    
    @Nullable
    static <V> ActionHandler<V> actionHandler(final HoverEvent.Action<V> action) {
        ActionHandler<?> ret = null;
        if (action == HoverEvent.Action.SHOW_TEXT) {
            ret = (ActionHandler<?>)HoverTag.ShowText.access$000();
        }
        else if (action == HoverEvent.Action.SHOW_ITEM) {
            ret = (ActionHandler<?>)HoverTag.ShowItem.access$100();
        }
        else if (action == HoverEvent.Action.SHOW_ENTITY) {
            ret = (ActionHandler<?>)HoverTag.ShowEntity.INSTANCE;
        }
        return (ActionHandler<V>)ret;
    }
    
    @NotNull
    static String compactAsString(@NotNull final Key key) {
        if (key.namespace().equals("minecraft")) {
            return key.value();
        }
        return key.asString();
    }
    
    static {
        RESOLVER = SerializableResolver.claimingStyle("hover", HoverTag::create, StyleClaim.claim("hover", Style::hoverEvent, HoverTag::emit));
    }
    
    interface ActionHandler<V>
    {
        @NotNull
        V parse(@NotNull final ArgumentQueue args, @NotNull final Context ctx) throws ParsingException;
        
        void emit(final V event, final TokenEmitter emit);
    }
}
