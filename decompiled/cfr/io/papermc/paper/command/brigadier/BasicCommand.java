/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Collection;
import java.util.Collections;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface BasicCommand {
    @ApiStatus.OverrideOnly
    public void execute(CommandSourceStack var1, String[] var2);

    @ApiStatus.OverrideOnly
    default public Collection<String> suggest(CommandSourceStack commandSourceStack, String[] args) {
        return Collections.emptyList();
    }

    @ApiStatus.OverrideOnly
    default public boolean canUse(CommandSender sender) {
        String permission = this.permission();
        return permission == null || sender.hasPermission(permission);
    }

    @ApiStatus.OverrideOnly
    default public @Nullable String permission() {
        return null;
    }
}

