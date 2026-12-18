// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import net.kyori.adventure.text.ComponentLike;
import net.minecraft.network.chat.numbers.BlankFormat;
import io.papermc.paper.scoreboard.numbers.FixedFormat;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.scoreboard.numbers.StyledFormat;
import io.papermc.paper.scoreboard.numbers.NumberFormat;

public final class PaperScoreboardFormat
{
    private PaperScoreboardFormat() {
    }
    
    public static net.minecraft.network.chat.numbers.NumberFormat asVanilla(final NumberFormat format) {
        net.minecraft.network.chat.numbers.NumberFormat vanilla;
        if (format instanceof final StyledFormat styled) {
            vanilla = new net.minecraft.network.chat.numbers.StyledFormat(PaperAdventure.asVanilla(styled.style()));
        }
        else if (format instanceof final FixedFormat fixed) {
            vanilla = new net.minecraft.network.chat.numbers.FixedFormat(PaperAdventure.asVanilla(fixed.component()));
        }
        else {
            if (!format.equals(NumberFormat.blank())) {
                throw new IllegalArgumentException("Unknown format type " + String.valueOf(format.getClass()));
            }
            vanilla = BlankFormat.INSTANCE;
        }
        return vanilla;
    }
    
    public static NumberFormat asPaper(final net.minecraft.network.chat.numbers.NumberFormat vanilla) {
        if (vanilla instanceof final net.minecraft.network.chat.numbers.StyledFormat styled) {
            return NumberFormat.styled(PaperAdventure.asAdventure(styled.style()));
        }
        if (vanilla instanceof final net.minecraft.network.chat.numbers.FixedFormat fixed) {
            return NumberFormat.fixed(PaperAdventure.asAdventure(fixed.value()));
        }
        if (vanilla instanceof BlankFormat) {
            return NumberFormat.blank();
        }
        throw new IllegalArgumentException("Unknown format type " + String.valueOf(vanilla.getClass()));
    }
}
