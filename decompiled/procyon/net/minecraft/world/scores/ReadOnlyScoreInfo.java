// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import java.util.Objects;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;

public interface ReadOnlyScoreInfo
{
    int value();
    
    boolean isLocked();
    
    NumberFormat numberFormat();
    
    default MutableComponent formatValue(final NumberFormat format) {
        return Objects.requireNonNullElse(this.numberFormat(), format).format(this.value());
    }
    
    default MutableComponent safeFormatValue(final ReadOnlyScoreInfo scoreInfo, final NumberFormat format) {
        return (scoreInfo != null) ? scoreInfo.formatValue(format) : format.format(0);
    }
}
