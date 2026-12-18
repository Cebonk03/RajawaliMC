// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.object.SpriteObjectContents;
import net.kyori.adventure.text.ObjectComponent;
import net.kyori.adventure.text.minimessage.internal.serializer.Emitable;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

final class SpriteTag
{
    private static final String SPRITE = "sprite";
    static final TagResolver RESOLVER;
    
    private SpriteTag() {
    }
    
    static Tag create(final ArgumentQueue args, final Context ctx) throws ParsingException {
        final String firstArg = args.popOr("An atlas id and or a sprite id is required to produce a sprite object component").value();
        final String secondArg = args.hasNext() ? args.pop().value() : null;
        if (secondArg == null) {
            return Tag.selfClosingInserting(Component.object(ObjectContents.sprite(Key.key(firstArg))));
        }
        return Tag.selfClosingInserting(Component.object(ObjectContents.sprite(Key.key(firstArg), Key.key(secondArg))));
    }
    
    @Nullable
    static Emitable claimComponent(final Component input) {
        if (!(input instanceof ObjectComponent)) {
            return null;
        }
        final ObjectContents contents = ((ObjectComponent)input).contents();
        if (!(contents instanceof SpriteObjectContents)) {
            return null;
        }
        final SpriteObjectContents sprite = (SpriteObjectContents)contents;
        final Key atlas = sprite.atlas();
        final Key key = sprite.sprite();
        if (atlas == SpriteObjectContents.DEFAULT_ATLAS) {
            return emit -> emit.tag("sprite").argument(key.asString());
        }
        return emit -> emit.tag("sprite").argument(atlas.asString()).argument(key.asString());
    }
    
    static {
        RESOLVER = SerializableResolver.claimingComponent("sprite", SpriteTag::create, SpriteTag::claimComponent);
    }
}
