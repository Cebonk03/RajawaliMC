/*
 * Decompiled with CFR 0.152.
 */
package es.revengenetwork.papenix;

import com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import org.jetbrains.annotations.NotNull;

public interface BrigadierCommand {
    @NotNull
    public <SourceType extends BukkitBrigadierCommandSource> LiteralArgumentBuilder<SourceType> create();
}

