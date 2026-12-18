// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.functions;

import com.google.common.collect.ImmutableList;
import java.util.List;

record StringTemplate(List<String> segments, List<String> variables) {
    public static StringTemplate fromString(final String input) {
        final ImmutableList.Builder<String> builder = ImmutableList.builder();
        final ImmutableList.Builder<String> builder2 = ImmutableList.builder();
        final int len = input.length();
        int i = 0;
        int index = input.indexOf(36);
        while (index != -1) {
            if (index != len - 1 && input.charAt(index + 1) == '(') {
                builder.add(input.substring(i, index));
                final int index2 = input.indexOf(41, index + 1);
                if (index2 == -1) {
                    throw new IllegalArgumentException("Unterminated macro variable");
                }
                final String sub = input.substring(index + 2, index2);
                if (!isValidVariableName(sub)) {
                    throw new IllegalArgumentException("Invalid macro variable name '" + sub);
                }
                builder2.add(sub);
                i = index2 + 1;
                index = input.indexOf(36, i);
            }
            else {
                index = input.indexOf(36, index + 1);
            }
        }
        if (i == 0) {
            throw new IllegalArgumentException("No variables in macro");
        }
        if (i != len) {
            builder.add(input.substring(i));
        }
        return new StringTemplate(builder.build(), builder2.build());
    }
    
    public static boolean isValidVariableName(final String variableName) {
        for (int i = 0; i < variableName.length(); ++i) {
            final char c = variableName.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_') {
                return false;
            }
        }
        return true;
    }
    
    public String substitute(final List<String> arguments) {
        final StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < this.variables.size(); ++i) {
            stringBuilder.append(this.segments.get(i)).append(arguments.get(i));
            CommandFunction.checkCommandLineLength(stringBuilder);
        }
        if (this.segments.size() > this.variables.size()) {
            stringBuilder.append(this.segments.getLast());
        }
        CommandFunction.checkCommandLineLength(stringBuilder);
        return stringBuilder.toString();
    }
}
