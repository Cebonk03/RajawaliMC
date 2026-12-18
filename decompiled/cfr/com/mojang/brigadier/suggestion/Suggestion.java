/*
 * Decompiled with CFR 0.152.
 */
package com.mojang.brigadier.suggestion;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.IntegerSuggestion;
import java.util.Comparator;
import java.util.Objects;

public class Suggestion
implements Comparable<Suggestion> {
    private final StringRange range;
    private final String text;
    private final Message tooltip;
    private static transient /* synthetic */ String uSFSgxLdiC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Suggestion(StringRange range, String text) {
        this(range, text, null);
    }

    public Suggestion(StringRange range, String text, Message tooltip) {
        this.range = range;
        this.text = text;
        this.tooltip = tooltip;
    }

    public StringRange getRange() {
        return this.range;
    }

    public String getText() {
        return this.text;
    }

    public Message getTooltip() {
        return this.tooltip;
    }

    public String apply(String input) {
        if (this.range.getStart() == 0 && this.range.getEnd() == input.length()) {
            return this.text;
        }
        StringBuilder result = new StringBuilder();
        if (this.range.getStart() > 0) {
            result.append(input.substring(0, this.range.getStart()));
        }
        result.append(this.text);
        if (this.range.getEnd() < input.length()) {
            result.append(input.substring(this.range.getEnd()));
        }
        return result.toString();
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Suggestion)) {
            return false;
        }
        Suggestion that = (Suggestion)o;
        return Objects.equals(this.range, that.range) && Objects.equals(this.text, that.text) && Objects.equals(this.tooltip, that.tooltip);
    }

    public int hashCode() {
        return Objects.hash(this.range, this.text, this.tooltip);
    }

    public String toString() {
        return "Suggestion{range=" + String.valueOf(this.range) + ", text='" + this.text + "', tooltip='" + String.valueOf(this.tooltip) + "'}";
    }

    private static int compare0(Suggestion lhs, Suggestion rhs, Comparator<String> textComparator) {
        if (lhs instanceof IntegerSuggestion) {
            IntegerSuggestion lis = (IntegerSuggestion)lhs;
            if (rhs instanceof IntegerSuggestion) {
                IntegerSuggestion ris = (IntegerSuggestion)rhs;
                return Integer.compare(lis.getValue(), ris.getValue());
            }
        }
        if (lhs instanceof IntegerSuggestion) {
            return -1;
        }
        if (rhs instanceof IntegerSuggestion) {
            return 1;
        }
        return textComparator.compare(lhs.text, rhs.text);
    }

    @Override
    public int compareTo(Suggestion o) {
        return Suggestion.compare0(this, o, Comparator.naturalOrder());
    }

    public int compareToIgnoreCase(Suggestion b) {
        return Suggestion.compare0(this, b, String.CASE_INSENSITIVE_ORDER);
    }

    public Suggestion expand(String command, StringRange range) {
        if (range.equals(this.range)) {
            return this;
        }
        StringBuilder result = new StringBuilder();
        if (range.getStart() < this.range.getStart()) {
            result.append(command.substring(range.getStart(), this.range.getStart()));
        }
        result.append(this.text);
        if (range.getEnd() > this.range.getEnd()) {
            result.append(command.substring(this.range.getEnd(), range.getEnd()));
        }
        return new Suggestion(range, result.toString(), this.tooltip);
    }
}

