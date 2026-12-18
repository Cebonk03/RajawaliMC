// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import com.google.common.collect.ImmutableSet;
import org.jetbrains.annotations.Nullable;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import java.util.Set;

@Deprecated(forRemoval = true)
public abstract class BooleanPrompt extends ValidatingPrompt
{
    private static final Set<String> TRUE_INPUTS;
    private static final Set<String> FALSE_INPUTS;
    private static final Set<String> VALID_INPUTS;
    
    @Override
    protected boolean isInputValid(@NotNull final ConversationContext context, @NotNull final String input) {
        return BooleanPrompt.VALID_INPUTS.contains(input.toLowerCase(Locale.ROOT));
    }
    
    @Nullable
    @Override
    protected Prompt acceptValidatedInput(@NotNull final ConversationContext context, @NotNull final String input) {
        return this.acceptValidatedInput(context, BooleanPrompt.TRUE_INPUTS.contains(input.toLowerCase(Locale.ROOT)));
    }
    
    @Nullable
    protected abstract Prompt acceptValidatedInput(@NotNull final ConversationContext p0, final boolean p1);
    
    static {
        TRUE_INPUTS = ImmutableSet.of("true", "on", "yes", "y", "1", "right", new String[] { "correct", "valid" });
        FALSE_INPUTS = ImmutableSet.of("false", "off", "no", "n", "0", "wrong", new String[] { "incorrect", "invalid" });
        VALID_INPUTS = ImmutableSet.builder().addAll(BooleanPrompt.TRUE_INPUTS).addAll(BooleanPrompt.FALSE_INPUTS).build();
    }
}
