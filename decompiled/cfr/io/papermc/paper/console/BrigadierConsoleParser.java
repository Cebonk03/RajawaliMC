/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.console;

import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.context.StringRange;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.dedicated.DedicatedServer;
import org.jline.reader.ParsedLine;
import org.jline.reader.Parser;
import org.jline.reader.SyntaxError;

public class BrigadierConsoleParser
implements Parser {
    private final DedicatedServer server;
    private static transient /* synthetic */ String WAvepGmqyl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BrigadierConsoleParser(DedicatedServer server) {
        this.server = server;
    }

    @Override
    public ParsedLine parse(String line, int cursor, Parser.ParseContext context) throws SyntaxError {
        String leftovers;
        ParseResults<CommandSourceStack> results = this.server.getCommands().getDispatcher().parse(new StringReader(line), this.server.createCommandSourceStack());
        ImmutableStringReader reader = results.getReader();
        ArrayList<String> words = new ArrayList<String>();
        CommandContextBuilder<CommandSourceStack> currentContext = results.getContext();
        int currentWordIdx = -1;
        int wordIdx = -1;
        int inWordCursor = -1;
        if (currentContext.getRange().getLength() > 0) {
            do {
                for (ParsedCommandNode<CommandSourceStack> node : currentContext.getNodes()) {
                    StringRange nodeRange = node.getRange();
                    String current = nodeRange.get(reader);
                    words.add(current);
                    ++currentWordIdx;
                    if (wordIdx != -1 || nodeRange.getStart() > cursor || nodeRange.getEnd() < cursor) continue;
                    wordIdx = currentWordIdx;
                    inWordCursor = cursor - nodeRange.getStart();
                }
            } while ((currentContext = currentContext.getChild()) != null);
        }
        if (!(leftovers = reader.getRemaining()).isEmpty() && leftovers.isBlank()) {
            ++currentWordIdx;
            words.add("");
            if (wordIdx == -1) {
                wordIdx = currentWordIdx;
                inWordCursor = 0;
            }
        } else if (!leftovers.isEmpty()) {
            ++currentWordIdx;
            words.add(leftovers);
            if (wordIdx == -1) {
                wordIdx = currentWordIdx;
                inWordCursor = cursor - reader.getCursor();
            }
        }
        if (wordIdx == -1) {
            words.add("");
            wordIdx = ++currentWordIdx;
            inWordCursor = 0;
        }
        return new BrigadierParsedLine((String)words.get(wordIdx), inWordCursor, wordIdx, words, line, cursor);
    }

    record BrigadierParsedLine(String word, int wordCursor, int wordIndex, List<String> words, String line, int cursor) implements ParsedLine
    {
        private static transient /* synthetic */ String qnedBDxGFv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

