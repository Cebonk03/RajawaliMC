// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import org.bukkit.command.CommandSender;
import java.util.Collections;
import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;

@FunctionalInterface
public interface BasicCommand
{
    @ApiStatus.OverrideOnly
    void execute(final CommandSourceStack p0, final String[] p1);
    
    @ApiStatus.OverrideOnly
    default Collection<String> suggest(final CommandSourceStack commandSourceStack, final String[] args) {
        return (Collection<String>)Collections.emptyList();
    }
    
    @ApiStatus.OverrideOnly
    default boolean canUse(final CommandSender sender) {
        final String permission = this.permission();
        return permission == null || sender.hasPermission(permission);
    }
    
    @ApiStatus.OverrideOnly
    default String permission() {
        return null;
    }
}
