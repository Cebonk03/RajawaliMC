// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.console;

import java.util.regex.Pattern;
import java.util.Iterator;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.StringReader;
import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;
import org.jline.utils.AttributedString;
import org.jline.reader.LineReader;
import com.google.common.base.Suppliers;
import java.util.Objects;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.commands.CommandSourceStack;
import java.util.function.Supplier;
import org.jline.reader.Highlighter;

public final class BrigadierCommandHighlighter implements Highlighter
{
    private static final int[] COLORS;
    private final Supplier<CommandSourceStack> commandSourceStack;
    private final DedicatedServer server;
    
    public BrigadierCommandHighlighter(final DedicatedServer server) {
        this.server = server;
        final DedicatedServer server2 = this.server;
        Objects.requireNonNull(server2);
        this.commandSourceStack = Suppliers.memoize(server2::createCommandSourceStack);
    }
    
    @Override
    public AttributedString highlight(final LineReader reader, final String buffer) {
        if (this.server.overworld() == null) {
            return new AttributedString(buffer, AttributedStyle.DEFAULT.foreground(1));
        }
        final AttributedStringBuilder builder = new AttributedStringBuilder();
        final ParseResults<CommandSourceStack> results = this.server.getCommands().getDispatcher().parse(new StringReader(buffer), this.commandSourceStack.get());
        int pos = 0;
        int component = -1;
        for (final ParsedCommandNode<CommandSourceStack> node : results.getContext().getLastChild().getNodes()) {
            if (node.getRange().getStart() >= buffer.length()) {
                break;
            }
            final int start = node.getRange().getStart();
            final int end = Math.min(node.getRange().getEnd(), buffer.length());
            builder.append(buffer.substring(pos, start), AttributedStyle.DEFAULT);
            if (node.getNode() instanceof LiteralCommandNode) {
                builder.append(buffer.substring(start, end), AttributedStyle.DEFAULT);
            }
            else {
                if (++component >= BrigadierCommandHighlighter.COLORS.length) {
                    component = 0;
                }
                builder.append(buffer.substring(start, end), AttributedStyle.DEFAULT.foreground(BrigadierCommandHighlighter.COLORS[component]));
            }
            pos = end;
        }
        if (pos < buffer.length()) {
            builder.append(buffer.substring(pos), AttributedStyle.DEFAULT.foreground(1));
        }
        return builder.toAttributedString();
    }
    
    @Override
    public void setErrorPattern(final Pattern errorPattern) {
    }
    
    @Override
    public void setErrorIndex(final int errorIndex) {
    }
    
    static {
        COLORS = new int[] { 6, 3, 2, 5, 4 };
    }
}
