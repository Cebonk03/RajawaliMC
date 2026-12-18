/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.scoreboard.numbers;

import io.papermc.paper.scoreboard.numbers.BlankFormatImpl;
import io.papermc.paper.scoreboard.numbers.FixedFormat;
import io.papermc.paper.scoreboard.numbers.FixedFormatImpl;
import io.papermc.paper.scoreboard.numbers.StyledFormat;
import io.papermc.paper.scoreboard.numbers.StyledFormatImpl;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface NumberFormat {
    public static NumberFormat blank() {
        return BlankFormatImpl.INSTANCE;
    }

    public static StyledFormat noStyle() {
        return StyledFormatImpl.NO_STYLE;
    }

    public static StyledFormat styled(Style style) {
        return new StyledFormatImpl(style);
    }

    public static StyledFormat styled(StyleBuilderApplicable ... styleBuilderApplicables) {
        return NumberFormat.styled(Style.style(styleBuilderApplicables));
    }

    public static FixedFormat fixed(ComponentLike component) {
        return new FixedFormatImpl(component.asComponent());
    }
}

