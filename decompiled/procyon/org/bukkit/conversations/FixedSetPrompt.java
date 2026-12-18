// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import com.google.common.base.Joiner;
import java.util.Arrays;
import org.jetbrains.annotations.NotNull;
import java.util.List;

@Deprecated(forRemoval = true)
public abstract class FixedSetPrompt extends ValidatingPrompt
{
    protected List<String> fixedSet;
    
    public FixedSetPrompt(@NotNull final String... fixedSet) {
        this.fixedSet = Arrays.asList(fixedSet);
    }
    
    private FixedSetPrompt() {
    }
    
    @Override
    protected boolean isInputValid(@NotNull final ConversationContext context, @NotNull final String input) {
        return this.fixedSet.contains(input);
    }
    
    @NotNull
    protected String formatFixedSet() {
        return "[" + Joiner.on(", ").join(this.fixedSet);
    }
}
