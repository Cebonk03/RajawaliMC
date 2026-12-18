// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.internal.serializer;

import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.minimessage.ParsingException;
import net.kyori.adventure.text.Component;
import java.util.function.Function;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import java.util.function.BiFunction;
import org.jetbrains.annotations.NotNull;
import java.util.Set;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

class ComponentClaimingResolverImpl implements TagResolver, SerializableResolver.Single
{
    @NotNull
    private final Set<String> names;
    @NotNull
    private final BiFunction<ArgumentQueue, Context, Tag> handler;
    @NotNull
    private final Function<Component, Emitable> componentClaim;
    
    ComponentClaimingResolverImpl(final Set<String> names, final BiFunction<ArgumentQueue, Context, Tag> handler, final Function<Component, Emitable> componentClaim) {
        this.names = names;
        this.handler = handler;
        this.componentClaim = componentClaim;
    }
    
    @Nullable
    @Override
    public Tag resolve(@NotNull final String name, @NotNull final ArgumentQueue arguments, @NotNull final Context ctx) throws ParsingException {
        if (!this.names.contains(name)) {
            return null;
        }
        return this.handler.apply(arguments, ctx);
    }
    
    @Override
    public boolean has(@NotNull final String name) {
        return this.names.contains(name);
    }
    
    @Nullable
    @Override
    public Emitable claimComponent(@NotNull final Component component) {
        return this.componentClaim.apply(component);
    }
}
