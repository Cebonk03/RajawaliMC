// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import net.kyori.adventure.text.ObjectComponent;
import net.kyori.adventure.text.minimessage.internal.serializer.Emitable;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.key.Key;
import java.util.UUID;
import net.kyori.adventure.util.TriState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import java.util.regex.Pattern;

final class SequentialHeadTag
{
    private static final String HEAD = "head";
    private static final Pattern UUIDv4_PATTERN;
    static final TagResolver RESOLVER;
    
    private SequentialHeadTag() {
    }
    
    static Tag create(final ArgumentQueue args, final Context ctx) throws ParsingException {
        if (!args.hasNext()) {
            return Tag.selfClosingInserting(Component.object(ObjectContents.playerHead().build()));
        }
        final Tag.Argument rawArgument = args.pop();
        final String argument = rawArgument.value();
        TriState outerLayer;
        if (!args.hasNext()) {
            outerLayer = argumentToTriState(rawArgument);
            if (outerLayer != TriState.NOT_SET) {
                return Tag.selfClosingInserting(Component.object(ObjectContents.playerHead().hat(outerLayer.toBooleanOrElse(true)).build()));
            }
        }
        else {
            outerLayer = argumentToTriState(args.pop());
        }
        if (args.hasNext()) {
            throw ctx.newException("Too many arguments present", args);
        }
        if (SequentialHeadTag.UUIDv4_PATTERN.matcher(argument).matches()) {
            return Tag.selfClosingInserting(Component.object(ObjectContents.playerHead().id(UUID.fromString(argument)).hat(outerLayer.toBooleanOrElse(true)).build()));
        }
        if (argument.contains("/") && Key.parseable(argument)) {
            return Tag.selfClosingInserting(Component.object(ObjectContents.playerHead().texture(Key.key(argument)).hat(outerLayer.toBooleanOrElse(true)).build()));
        }
        return Tag.selfClosingInserting(Component.object(ObjectContents.playerHead().name(argument).hat(outerLayer.toBooleanOrElse(true)).build()));
    }
    
    @Nullable
    static Emitable claimComponent(final Component input) {
        if (!(input instanceof ObjectComponent)) {
            return null;
        }
        final ObjectContents contents = ((ObjectComponent)input).contents();
        if (!(contents instanceof PlayerHeadObjectContents)) {
            return null;
        }
        final PlayerHeadObjectContents playerHead = (PlayerHeadObjectContents)contents;
        SequentialHeadTag.PresentType present = null;
        if (playerHead.name() != null) {
            present = SequentialHeadTag.PresentType.NAME;
        }
        if (playerHead.id() != null) {
            if (present != null) {
                return null;
            }
            present = SequentialHeadTag.PresentType.ID;
        }
        if (playerHead.texture() != null) {
            if (present != null) {
                return null;
            }
            present = SequentialHeadTag.PresentType.TEXTURE;
        }
        if (present == null) {
            return emit -> {
                emit.tag("head");
                if (!playerHead.hat()) {
                    emit.argument(Boolean.toString(playerHead.hat()));
                }
                return;
            };
        }
        final SequentialHeadTag.PresentType finalPresent = present;
        return emit -> {
            emit.tag("head");
            final String value = finalPresent.map(playerHead);
            emit.argument(value);
            if (!playerHead.hat()) {
                emit.argument(Boolean.toString(playerHead.hat()));
            }
        };
    }
    
    private static TriState argumentToTriState(final Tag.Argument argument) {
        if (argument.isTrue()) {
            return TriState.TRUE;
        }
        if (argument.isFalse()) {
            return TriState.FALSE;
        }
        return TriState.NOT_SET;
    }
    
    static {
        UUIDv4_PATTERN = Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ABCD][0-9a-f]{3}-[0-9a-f]{12}", 2);
        RESOLVER = SerializableResolver.claimingComponent("head", SequentialHeadTag::create, SequentialHeadTag::claimComponent);
    }
}
