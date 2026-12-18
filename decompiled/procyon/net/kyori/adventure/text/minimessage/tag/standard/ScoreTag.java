// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.tag.standard;

import net.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.ScoreComponent;
import net.kyori.adventure.text.minimessage.internal.serializer.Emitable;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

final class ScoreTag
{
    public static final String SCORE = "score";
    static final TagResolver RESOLVER;
    
    private ScoreTag() {
    }
    
    static Tag create(final ArgumentQueue args, final Context ctx) throws ParsingException {
        final String name = args.popOr("A scoreboard member name is required").value();
        final String objective = args.popOr("An objective name is required").value();
        return Tag.inserting(Component.score(name, objective));
    }
    
    @Nullable
    static Emitable emit(final Component component) {
        if (!(component instanceof ScoreComponent)) {
            return null;
        }
        final ScoreComponent score = (ScoreComponent)component;
        return emit -> emit.tag("score").argument(score.name()).argument(score.objective());
    }
    
    static {
        RESOLVER = SerializableResolver.claimingComponent("score", ScoreTag::create, ScoreTag::emit);
    }
}
