/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.chat.numbers.BlankFormat;
import net.minecraft.network.chat.numbers.FixedFormat;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;

public final class PaperScoreboardFormat {
    private static transient /* synthetic */ String ddAtDTFrsx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperScoreboardFormat() {
    }

    public static NumberFormat asVanilla(io.papermc.paper.scoreboard.numbers.NumberFormat format) {
        NumberFormat vanilla;
        if (format instanceof io.papermc.paper.scoreboard.numbers.StyledFormat) {
            io.papermc.paper.scoreboard.numbers.StyledFormat styled = (io.papermc.paper.scoreboard.numbers.StyledFormat)format;
            vanilla = new StyledFormat(PaperAdventure.asVanilla(styled.style()));
        } else if (format instanceof io.papermc.paper.scoreboard.numbers.FixedFormat) {
            io.papermc.paper.scoreboard.numbers.FixedFormat fixed = (io.papermc.paper.scoreboard.numbers.FixedFormat)format;
            vanilla = new FixedFormat(PaperAdventure.asVanilla(fixed.component()));
        } else if (format.equals(io.papermc.paper.scoreboard.numbers.NumberFormat.blank())) {
            vanilla = BlankFormat.INSTANCE;
        } else {
            throw new IllegalArgumentException("Unknown format type " + String.valueOf(format.getClass()));
        }
        return vanilla;
    }

    public static io.papermc.paper.scoreboard.numbers.NumberFormat asPaper(NumberFormat vanilla) {
        if (vanilla instanceof StyledFormat) {
            StyledFormat styled = (StyledFormat)vanilla;
            return io.papermc.paper.scoreboard.numbers.NumberFormat.styled(PaperAdventure.asAdventure(styled.style()));
        }
        if (vanilla instanceof FixedFormat) {
            FixedFormat fixed = (FixedFormat)vanilla;
            return io.papermc.paper.scoreboard.numbers.NumberFormat.fixed(PaperAdventure.asAdventure(fixed.value()));
        }
        if (vanilla instanceof BlankFormat) {
            return io.papermc.paper.scoreboard.numbers.NumberFormat.blank();
        }
        throw new IllegalArgumentException("Unknown format type " + String.valueOf(vanilla.getClass()));
    }
}

