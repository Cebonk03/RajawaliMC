// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.block.bed;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NullMarked;

@NullMarked
record BedEnterProblemImpl(Player.BedSleepingProblem vanillaProblem, Component errorMessage) implements BedEnterProblem {
    BedEnterProblemImpl(final Player.BedSleepingProblem vanillaProblem) {
        this(vanillaProblem, (vanillaProblem.message() == null) ? null : PaperAdventure.asAdventure(vanillaProblem.message()));
    }
}
