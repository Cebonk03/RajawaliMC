// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.internal.parser.match;

import java.util.Objects;
import net.kyori.adventure.text.minimessage.tag.PreProcess;
import net.kyori.adventure.text.minimessage.tag.Tag;
import java.util.List;
import net.kyori.adventure.text.minimessage.internal.parser.Token;
import net.kyori.adventure.text.minimessage.internal.parser.node.TagPart;
import java.util.ArrayList;
import net.kyori.adventure.text.minimessage.internal.TagInternals;
import net.kyori.adventure.text.minimessage.internal.parser.TokenType;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.minimessage.internal.parser.TokenParser;

public final class StringResolvingMatchedTokenConsumer extends MatchedTokenConsumer<String>
{
    private final StringBuilder builder;
    private final TokenParser.TagProvider tagProvider;
    
    public StringResolvingMatchedTokenConsumer(@NotNull final String input, @NotNull final TokenParser.TagProvider tagProvider) {
        super(input);
        this.builder = new StringBuilder(input.length());
        this.tagProvider = tagProvider;
    }
    
    @Override
    public void accept(final int start, final int end, @NotNull final TokenType tokenType) {
        super.accept(start, end, tokenType);
        if (tokenType != TokenType.OPEN_TAG) {
            this.builder.append(this.input, start, end);
        }
        else {
            final String match = this.input.substring(start, end);
            final String cleanup = this.input.substring(start + 1, end - 1);
            final int index = cleanup.indexOf(58);
            final String tag = (index == -1) ? cleanup : cleanup.substring(0, index);
            if (TagInternals.sanitizeAndCheckValidTagName(tag)) {
                final List<Token> tokens = TokenParser.tokenize(match, false);
                final List<TagPart> parts = new ArrayList<TagPart>();
                final List<Token> childs = tokens.isEmpty() ? null : tokens.get(0).childTokens();
                if (childs != null) {
                    for (int i = 1; i < childs.size(); ++i) {
                        parts.add(new TagPart(match, childs.get(i), this.tagProvider));
                    }
                }
                final Tag replacement = this.tagProvider.resolve(TokenParser.TagProvider.sanitizePlaceholderName(tag), parts, tokens.get(0));
                if (replacement instanceof PreProcess) {
                    this.builder.append(Objects.requireNonNull(((PreProcess)replacement).value(), "PreProcess replacements cannot return null"));
                    return;
                }
            }
            this.builder.append(match);
        }
    }
    
    @NotNull
    @Override
    public String result() {
        return this.builder.toString();
    }
}
