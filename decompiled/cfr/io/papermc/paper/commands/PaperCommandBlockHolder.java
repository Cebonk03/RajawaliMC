/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.commands;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.command.CommandBlockHolder;
import net.kyori.adventure.text.Component;
import net.minecraft.world.level.BaseCommandBlock;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface PaperCommandBlockHolder
extends CommandBlockHolder {
    public BaseCommandBlock getCommandBlockHandle();

    @Override
    default public Component lastOutput() {
        return PaperAdventure.asAdventure(this.getCommandBlockHandle().getLastOutput());
    }

    @Override
    default public void lastOutput(@Nullable Component lastOutput) {
        this.getCommandBlockHandle().setLastOutput(PaperAdventure.asVanilla(lastOutput));
    }

    @Override
    default public int getSuccessCount() {
        return this.getCommandBlockHandle().getSuccessCount();
    }

    @Override
    default public void setSuccessCount(int successCount) {
        this.getCommandBlockHandle().setSuccessCount(successCount);
    }
}

