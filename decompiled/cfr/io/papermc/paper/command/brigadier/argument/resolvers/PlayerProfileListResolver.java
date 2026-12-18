/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.argument.resolvers;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.command.brigadier.argument.resolvers.ArgumentResolver;
import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface PlayerProfileListResolver
extends ArgumentResolver<Collection<PlayerProfile>> {
}

