/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ObjectComponent;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.minimessage.internal.serializer.Emitable;
import net.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.SpriteObjectContents;
import org.jetbrains.annotations.Nullable;

final class SpriteTag {
    private static final String SPRITE = "sprite";
    static final TagResolver RESOLVER = SerializableResolver.claimingComponent("sprite", SpriteTag::create, SpriteTag::claimComponent);
    private static transient /* synthetic */ String MYUOVKYQWQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SpriteTag() {
    }

    static Tag create(ArgumentQueue args, Context ctx) throws ParsingException {
        String secondArg;
        String firstArg = args.popOr("An atlas id and or a sprite id is required to produce a sprite object component").value();
        String string = secondArg = args.hasNext() ? args.pop().value() : null;
        if (secondArg == null) {
            return Tag.selfClosingInserting(Component.object(ObjectContents.sprite(Key.key(firstArg))));
        }
        return Tag.selfClosingInserting(Component.object(ObjectContents.sprite(Key.key(firstArg), Key.key(secondArg))));
    }

    @Nullable
    static Emitable claimComponent(Component input) {
        if (!(input instanceof ObjectComponent)) {
            return null;
        }
        ObjectContents contents = ((ObjectComponent)input).contents();
        if (!(contents instanceof SpriteObjectContents)) {
            return null;
        }
        SpriteObjectContents sprite = (SpriteObjectContents)contents;
        Key atlas = sprite.atlas();
        Key key = sprite.sprite();
        if (atlas == SpriteObjectContents.DEFAULT_ATLAS) {
            return emit -> emit.tag(SPRITE).argument(key.asString());
        }
        return emit -> emit.tag(SPRITE).argument(atlas.asString()).argument(key.asString());
    }
}

