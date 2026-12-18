// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.scoreboard.numbers;

import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import net.kyori.adventure.text.format.Style;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface NumberFormat
{
    default NumberFormat blank() {
        return BlankFormatImpl.INSTANCE;
    }
    
    default StyledFormat noStyle() {
        return StyledFormatImpl.NO_STYLE;
    }
    
    default StyledFormat styled(final Style style) {
        return new StyledFormatImpl(style);
    }
    
    default StyledFormat styled(final StyleBuilderApplicable... styleBuilderApplicables) {
        return styled(Style.style(styleBuilderApplicables));
    }
    
    default FixedFormat fixed(final ComponentLike component) {
        return new FixedFormatImpl(component.asComponent());
    }
}
