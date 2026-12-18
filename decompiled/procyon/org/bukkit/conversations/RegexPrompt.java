// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.NotNull;
import java.util.regex.Pattern;

@Deprecated(forRemoval = true)
public abstract class RegexPrompt extends ValidatingPrompt
{
    private Pattern pattern;
    
    public RegexPrompt(@NotNull final String regex) {
        this(Pattern.compile(regex));
    }
    
    public RegexPrompt(@NotNull final Pattern pattern) {
        this.pattern = pattern;
    }
    
    private RegexPrompt() {
    }
    
    @Override
    protected boolean isInputValid(@NotNull final ConversationContext context, @NotNull final String input) {
        return this.pattern.matcher(input).matches();
    }
}
