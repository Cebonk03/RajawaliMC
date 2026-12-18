// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.Nullable;
import org.apache.commons.lang3.math.NumberUtils;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public abstract class NumericPrompt extends ValidatingPrompt
{
    @Override
    protected boolean isInputValid(@NotNull final ConversationContext context, @NotNull final String input) {
        return NumberUtils.isNumber(input) && this.isNumberValid(context, NumberUtils.createNumber(input));
    }
    
    protected boolean isNumberValid(@NotNull final ConversationContext context, @NotNull final Number input) {
        return true;
    }
    
    @Nullable
    @Override
    protected Prompt acceptValidatedInput(@NotNull final ConversationContext context, @NotNull final String input) {
        try {
            return this.acceptValidatedInput(context, NumberUtils.createNumber(input));
        }
        catch (final NumberFormatException e) {
            return this.acceptValidatedInput(context, NumberUtils.INTEGER_ZERO);
        }
    }
    
    @Nullable
    protected abstract Prompt acceptValidatedInput(@NotNull final ConversationContext p0, @NotNull final Number p1);
    
    @Nullable
    @Override
    protected String getFailedValidationText(@NotNull final ConversationContext context, @NotNull final String invalidInput) {
        if (NumberUtils.isNumber(invalidInput)) {
            return this.getFailedValidationText(context, NumberUtils.createNumber(invalidInput));
        }
        return this.getInputNotNumericText(context, invalidInput);
    }
    
    @Nullable
    protected String getInputNotNumericText(@NotNull final ConversationContext context, @NotNull final String invalidInput) {
        return null;
    }
    
    @Nullable
    protected String getFailedValidationText(@NotNull final ConversationContext context, @NotNull final Number invalidInput) {
        return null;
    }
}
