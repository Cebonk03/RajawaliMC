// 
// Decompiled by Procyon v0.6.0
// 

package org.jline.reader.impl;

import java.util.List;
import org.jline.reader.EOFError;
import java.util.LinkedList;
import org.jline.reader.ParsedLine;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Iterator;
import java.util.Set;
import java.util.Collection;
import java.util.HashSet;
import java.util.Arrays;
import org.jline.reader.Parser;

public class DefaultParser implements Parser
{
    private char[] quoteChars;
    private char[] escapeChars;
    private boolean eofOnUnclosedQuote;
    private boolean eofOnEscapedNewLine;
    private char[] openingBrackets;
    private char[] closingBrackets;
    private String regexVariable;
    private String regexCommand;
    private int commandGroup;
    
    public DefaultParser() {
        this.quoteChars = new char[] { '\'', '\"' };
        this.escapeChars = new char[] { '\\' };
        this.openingBrackets = null;
        this.closingBrackets = null;
        this.regexVariable = "[a-zA-Z_]+[a-zA-Z0-9_-]*((\\.|\\['|\\[\"|\\[)[a-zA-Z0-9_-]*(|']|\"]|]))?";
        this.regexCommand = "[:]?[a-zA-Z]+[a-zA-Z0-9_-]*";
        this.commandGroup = 4;
    }
    
    public DefaultParser quoteChars(final char[] chars) {
        this.quoteChars = chars;
        return this;
    }
    
    public DefaultParser escapeChars(final char[] chars) {
        this.escapeChars = chars;
        return this;
    }
    
    public DefaultParser eofOnUnclosedQuote(final boolean eofOnUnclosedQuote) {
        this.eofOnUnclosedQuote = eofOnUnclosedQuote;
        return this;
    }
    
    public DefaultParser eofOnUnclosedBracket(final DefaultParser.Bracket... brackets) {
        this.setEofOnUnclosedBracket(brackets);
        return this;
    }
    
    public DefaultParser eofOnEscapedNewLine(final boolean eofOnEscapedNewLine) {
        this.eofOnEscapedNewLine = eofOnEscapedNewLine;
        return this;
    }
    
    public DefaultParser regexVariable(final String regexVariable) {
        this.regexVariable = regexVariable;
        return this;
    }
    
    public DefaultParser regexCommand(final String regexCommand) {
        this.regexCommand = regexCommand;
        return this;
    }
    
    public DefaultParser commandGroup(final int commandGroup) {
        this.commandGroup = commandGroup;
        return this;
    }
    
    public void setQuoteChars(final char[] chars) {
        this.quoteChars = chars;
    }
    
    public char[] getQuoteChars() {
        return this.quoteChars;
    }
    
    public void setEscapeChars(final char[] chars) {
        this.escapeChars = chars;
    }
    
    public char[] getEscapeChars() {
        return this.escapeChars;
    }
    
    public void setEofOnUnclosedQuote(final boolean eofOnUnclosedQuote) {
        this.eofOnUnclosedQuote = eofOnUnclosedQuote;
    }
    
    public boolean isEofOnUnclosedQuote() {
        return this.eofOnUnclosedQuote;
    }
    
    public void setEofOnEscapedNewLine(final boolean eofOnEscapedNewLine) {
        this.eofOnEscapedNewLine = eofOnEscapedNewLine;
    }
    
    public boolean isEofOnEscapedNewLine() {
        return this.eofOnEscapedNewLine;
    }
    
    public void setEofOnUnclosedBracket(final DefaultParser.Bracket... brackets) {
        if (brackets == null) {
            this.openingBrackets = null;
            this.closingBrackets = null;
        }
        else {
            final Set<DefaultParser.Bracket> bs = new HashSet<DefaultParser.Bracket>(Arrays.asList(brackets));
            this.openingBrackets = new char[bs.size()];
            this.closingBrackets = new char[bs.size()];
            int i = 0;
            for (final DefaultParser.Bracket b : bs) {
                switch (DefaultParser.DefaultParser$1.$SwitchMap$org$jline$reader$impl$DefaultParser$Bracket[b.ordinal()]) {
                    case 1: {
                        this.openingBrackets[i] = '(';
                        this.closingBrackets[i] = ')';
                        break;
                    }
                    case 2: {
                        this.openingBrackets[i] = '{';
                        this.closingBrackets[i] = '}';
                        break;
                    }
                    case 3: {
                        this.openingBrackets[i] = '[';
                        this.closingBrackets[i] = ']';
                        break;
                    }
                    case 4: {
                        this.openingBrackets[i] = '<';
                        this.closingBrackets[i] = '>';
                        break;
                    }
                }
                ++i;
            }
        }
    }
    
    public void setRegexVariable(final String regexVariable) {
        this.regexVariable = regexVariable;
    }
    
    public void setRegexCommand(final String regexCommand) {
        this.regexCommand = regexCommand;
    }
    
    public void setCommandGroup(final int commandGroup) {
        this.commandGroup = commandGroup;
    }
    
    @Override
    public boolean validCommandName(final String name) {
        return name != null && name.matches(this.regexCommand);
    }
    
    @Override
    public boolean validVariableName(final String name) {
        return name != null && this.regexVariable != null && name.matches(this.regexVariable);
    }
    
    @Override
    public String getCommand(final String line) {
        String out = "";
        boolean checkCommandOnly = this.regexVariable == null;
        if (!checkCommandOnly) {
            final Pattern patternCommand = Pattern.compile("^\\s*" + this.regexVariable + "=(" + this.regexCommand + ")(\\s+|$)");
            final Matcher matcher = patternCommand.matcher(line);
            if (matcher.find()) {
                out = matcher.group(this.commandGroup);
            }
            else {
                checkCommandOnly = true;
            }
        }
        if (checkCommandOnly) {
            out = line.trim().split("\\s+")[0];
            if (!out.matches(this.regexCommand)) {
                out = "";
            }
        }
        return out;
    }
    
    @Override
    public String getVariable(final String line) {
        String out = null;
        if (this.regexVariable != null) {
            final Pattern patternCommand = Pattern.compile("^\\s*(" + this.regexVariable + ")\\s*=[^=~].*");
            final Matcher matcher = patternCommand.matcher(line);
            if (matcher.find()) {
                out = matcher.group(1);
            }
        }
        return out;
    }
    
    @Override
    public ParsedLine parse(final String line, final int cursor, final ParseContext context) {
        final List<String> words = new LinkedList<String>();
        final StringBuilder current = new StringBuilder();
        int wordCursor = -1;
        int wordIndex = -1;
        int quoteStart = -1;
        int rawWordCursor = -1;
        int rawWordLength = -1;
        int rawWordStart = 0;
        final DefaultParser.BracketChecker bracketChecker = new DefaultParser.BracketChecker(this, cursor);
        boolean quotedWord = false;
        for (int i = 0; line != null && i < line.length(); ++i) {
            if (i == cursor) {
                wordIndex = words.size();
                wordCursor = current.length();
                rawWordCursor = i - rawWordStart;
            }
            if (quoteStart < 0 && this.isQuoteChar(line, i)) {
                quoteStart = i;
                if (current.length() == 0) {
                    quotedWord = true;
                    if (context == ParseContext.SPLIT_LINE) {
                        current.append(line.charAt(i));
                    }
                }
                else {
                    current.append(line.charAt(i));
                }
            }
            else if (quoteStart >= 0 && line.charAt(quoteStart) == line.charAt(i) && !this.isEscaped(line, i)) {
                if (!quotedWord || context == ParseContext.SPLIT_LINE) {
                    current.append(line.charAt(i));
                }
                else if (rawWordCursor >= 0 && rawWordLength < 0) {
                    rawWordLength = i - rawWordStart + 1;
                }
                quoteStart = -1;
                quotedWord = false;
            }
            else if (quoteStart < 0 && this.isDelimiter(line, i)) {
                if (current.length() > 0) {
                    words.add(current.toString());
                    current.setLength();
                    if (rawWordCursor >= 0 && rawWordLength < 0) {
                        rawWordLength = i - rawWordStart;
                    }
                }
                rawWordStart = i + 1;
            }
            else if (!this.isEscapeChar(line, i)) {
                current.append(line.charAt(i));
                if (quoteStart < 0) {
                    bracketChecker.check((CharSequence)line, i);
                }
            }
            else if (context == ParseContext.SPLIT_LINE) {
                current.append(line.charAt(i));
            }
        }
        if (current.length() > 0 || cursor == line.length()) {
            words.add(current.toString());
            if (rawWordCursor >= 0 && rawWordLength < 0) {
                rawWordLength = line.length() - rawWordStart;
            }
        }
        if (cursor == line.length()) {
            wordIndex = words.size() - 1;
            wordCursor = words.get(words.size() - 1).length();
            rawWordCursor = (rawWordLength = cursor - rawWordStart);
        }
        if (context != ParseContext.COMPLETE && context != ParseContext.SPLIT_LINE) {
            if (this.eofOnEscapedNewLine && this.isEscapeChar(line, line.length() - 1)) {
                throw new EOFError(-1, -1, "Escaped new line", "newline");
            }
            if (this.eofOnUnclosedQuote && quoteStart >= 0) {
                throw new EOFError(-1, -1, "Missing closing quote", (line.charAt(quoteStart) == '\'') ? "quote" : "dquote");
            }
            if (bracketChecker.isClosingBracketMissing() || bracketChecker.isOpeningBracketMissing()) {
                String message = null;
                String missing = null;
                if (bracketChecker.isClosingBracketMissing()) {
                    message = "Missing closing brackets";
                    missing = "add: " + bracketChecker.getMissingClosingBrackets();
                }
                else {
                    message = "Missing opening bracket";
                    missing = "missing: " + bracketChecker.getMissingOpeningBracket();
                }
                throw new EOFError(-1, -1, message, missing, bracketChecker.getOpenBrackets(), bracketChecker.getNextClosingBracket());
            }
        }
        final String openingQuote = quotedWord ? line.substring(quoteStart, quoteStart + 1) : null;
        return (ParsedLine)new DefaultParser.ArgumentList(this, line, (List)words, wordIndex, wordCursor, cursor, openingQuote, rawWordCursor, rawWordLength);
    }
    
    public boolean isDelimiter(final CharSequence buffer, final int pos) {
        return !this.isQuoted(buffer, pos) && !this.isEscaped(buffer, pos) && this.isDelimiterChar(buffer, pos);
    }
    
    public boolean isQuoted(final CharSequence buffer, final int pos) {
        return false;
    }
    
    public boolean isQuoteChar(final CharSequence buffer, final int pos) {
        if (pos < 0) {
            return false;
        }
        if (this.quoteChars != null) {
            for (final char e : this.quoteChars) {
                if (e == buffer.charAt(pos)) {
                    return !this.isEscaped(buffer, pos);
                }
            }
        }
        return false;
    }
    
    @Override
    public boolean isEscapeChar(final char ch) {
        if (this.escapeChars != null) {
            for (final char e : this.escapeChars) {
                if (e == ch) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public boolean isEscapeChar(final CharSequence buffer, final int pos) {
        if (pos < 0) {
            return false;
        }
        final char ch = buffer.charAt(pos);
        return this.isEscapeChar(ch) && !this.isEscaped(buffer, pos);
    }
    
    public boolean isEscaped(final CharSequence buffer, final int pos) {
        return pos > 0 && this.isEscapeChar(buffer, pos - 1);
    }
    
    public boolean isDelimiterChar(final CharSequence buffer, final int pos) {
        return Character.isWhitespace(buffer.charAt(pos));
    }
    
    private boolean isRawEscapeChar(final char key) {
        if (this.escapeChars != null) {
            for (final char e : this.escapeChars) {
                if (e == key) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private boolean isRawQuoteChar(final char key) {
        if (this.quoteChars != null) {
            for (final char e : this.quoteChars) {
                if (e == key) {
                    return true;
                }
            }
        }
        return false;
    }
}
