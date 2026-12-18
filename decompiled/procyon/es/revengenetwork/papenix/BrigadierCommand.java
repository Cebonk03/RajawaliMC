// 
// Decompiled by Procyon v0.6.0
// 

package es.revengenetwork.papenix;

import org.jetbrains.annotations.NotNull;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource;

public interface BrigadierCommand
{
    @NotNull
     <SourceType extends BukkitBrigadierCommandSource> LiteralArgumentBuilder<SourceType> create();
}
