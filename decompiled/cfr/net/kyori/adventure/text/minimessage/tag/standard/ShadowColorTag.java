/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.ShadowColor;
import net.kyori.adventure.text.format.StyleGetter;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import net.kyori.adventure.text.minimessage.internal.serializer.StyleClaim;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.ColorTagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class ShadowColorTag {
    private static final String SHADOW_COLOR = "shadow";
    private static final String SHADOW_NONE = "!shadow";
    private static final float DEFAULT_ALPHA = 0.25f;
    static final TagResolver RESOLVER = TagResolver.resolver(SerializableResolver.claimingStyle("shadow", ShadowColorTag::create, StyleClaim.claim("shadow", StyleGetter::shadowColor, ShadowColorTag::emit)), TagResolver.resolver("!shadow", Tag.styling(ShadowColor.none())));
    private static transient /* synthetic */ String lAmLKdKwrl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    static Tag create(@NotNull ArgumentQueue args, @NotNull Context ctx) throws ParsingException {
        ShadowColor color;
        String colorString = args.popOr("Expected to find a color parameter: #RRGGBBAA").lowerValue();
        if (colorString.startsWith("#") && colorString.length() == 9) {
            color = ShadowColor.fromHexString(colorString);
            if (color == null) {
                throw ctx.newException(String.format("Unable to parse a shadow color from '%s'. Please use #RRGGBBAA formatting.", colorString));
            }
        } else {
            TextColor text = ColorTagResolver.resolveColor(colorString, ctx);
            float alpha = args.hasNext() ? (float)args.pop().asDouble().orElseThrow(() -> ctx.newException("Number was expected to be a double")) : 0.25f;
            color = ShadowColor.shadowColor(text, (int)(alpha * 255.0f));
        }
        return Tag.styling(color);
    }

    static void emit(@NotNull ShadowColor color, @NotNull TokenEmitter emitter) {
        if (ShadowColor.none().equals(color)) {
            emitter.tag(SHADOW_NONE);
            return;
        }
        emitter.tag(SHADOW_COLOR);
        @Nullable NamedTextColor possibleMatch = NamedTextColor.namedColor(TextColor.color(color).value());
        if (possibleMatch != null) {
            emitter.argument(NamedTextColor.NAMES.key(possibleMatch)).argument(Float.toString((float)color.alpha() / 255.0f));
        } else {
            emitter.argument(color.asHexString());
        }
    }

    private ShadowColorTag() {
    }
}

