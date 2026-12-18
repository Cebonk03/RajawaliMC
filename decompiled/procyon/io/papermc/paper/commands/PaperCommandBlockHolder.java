// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.commands;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.world.level.BaseCommandBlock;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.command.CommandBlockHolder;

@NullMarked
public interface PaperCommandBlockHolder extends CommandBlockHolder
{
    BaseCommandBlock getCommandBlockHandle();
    
    default Component lastOutput() {
        return PaperAdventure.asAdventure(this.getCommandBlockHandle().getLastOutput());
    }
    
    default void lastOutput(final Component lastOutput) {
        this.getCommandBlockHandle().setLastOutput(PaperAdventure.asVanilla(lastOutput));
    }
    
    default int getSuccessCount() {
        return this.getCommandBlockHandle().getSuccessCount();
    }
    
    default void setSuccessCount(final int successCount) {
        this.getCommandBlockHandle().setSuccessCount(successCount);
    }
}
