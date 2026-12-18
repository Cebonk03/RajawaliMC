// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.input;

import java.util.List;
import io.papermc.paper.registry.data.dialog.DialogInstancesProvider;
import org.jetbrains.annotations.Contract;
import net.kyori.adventure.text.Component;

public sealed interface DialogInput permits BooleanDialogInput, NumberRangeDialogInput, SingleOptionDialogInput, TextDialogInput
{
    @Contract(pure = true, value = "_, _, _, _, _ -> new")
    default BooleanDialogInput bool(final String key, final Component label, final boolean initial, final String onTrue, final String onFalse) {
        return bool(key, label).initial(initial).onTrue(onTrue).onFalse(onFalse).build();
    }
    
    @Contract(pure = true, value = "_, _ -> new")
    default BooleanDialogInput.Builder bool(final String key, final Component label) {
        return DialogInstancesProvider.instance().booleanBuilder(key, label);
    }
    
    @Contract(pure = true, value = "_, _, _, _, _, _, _, _ -> new")
    default NumberRangeDialogInput numberRange(final String key, final int width, final Component label, final String labelFormat, final float start, final float end, final Float initial, final Float step) {
        return numberRange(key, label, start, end).width(width).labelFormat(labelFormat).initial(initial).step(step).build();
    }
    
    @Contract(pure = true, value = "_, _, _, _ -> new")
    default NumberRangeDialogInput.Builder numberRange(final String key, final Component label, final float start, final float end) {
        return DialogInstancesProvider.instance().numberRangeBuilder(key, label, start, end);
    }
    
    @Contract(pure = true, value = "_, _, _, _, _ -> new")
    default SingleOptionDialogInput singleOption(final String key, final int width, final List<SingleOptionDialogInput.OptionEntry> entries, final Component label, final boolean labelVisible) {
        return singleOption(key, label, entries).width(width).labelVisible(labelVisible).build();
    }
    
    @Contract(pure = true, value = "_, _, _ -> new")
    default SingleOptionDialogInput.Builder singleOption(final String key, final Component label, final List<SingleOptionDialogInput.OptionEntry> entries) {
        return DialogInstancesProvider.instance().singleOptionBuilder(key, label, entries);
    }
    
    @Contract(pure = true, value = "_, _, _, _, _, _, _ -> new")
    default TextDialogInput text(final String key, final int width, final Component label, final boolean labelVisible, final String initial, final int maxLength, final TextDialogInput.MultilineOptions multilineOptions) {
        return text(key, label).width(width).labelVisible(labelVisible).initial(initial).maxLength(maxLength).multiline(multilineOptions).build();
    }
    
    @Contract(value = "_, _ -> new", pure = true)
    default TextDialogInput.Builder text(final String key, final Component label) {
        return DialogInstancesProvider.instance().textBuilder(key, label);
    }
    
    @Contract(pure = true)
    String key();
}
