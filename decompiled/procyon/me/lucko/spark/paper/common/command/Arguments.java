// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.command;

import java.util.Set;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.ArrayList;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.SetMultimap;
import java.util.List;
import java.util.regex.Pattern;

public class Arguments
{
    private static final Pattern FLAG_REGEX;
    private final List<String> rawArgs;
    private final SetMultimap<String, String> parsedArgs;
    private String parsedSubCommand;
    
    public Arguments(final List<String> rawArgs, final boolean allowSubCommand) {
        this.parsedSubCommand = null;
        this.rawArgs = rawArgs;
        this.parsedArgs = (SetMultimap<String, String>)HashMultimap.create();
        String flag = null;
        List<String> value = null;
        for (int i = 0; i < this.rawArgs.size(); ++i) {
            final String arg = this.rawArgs.get(i);
            final Matcher matcher = Arguments.FLAG_REGEX.matcher(arg);
            final boolean matches = matcher.matches();
            if (i == 0 && allowSubCommand && !matches) {
                this.parsedSubCommand = arg;
            }
            else if (flag == null || matches) {
                if (!matches) {
                    throw new ParseException("Expected flag at position " + i + " but got '" + arg + "' instead!");
                }
                if (flag != null) {
                    this.parsedArgs.put(flag, String.join(" ", value));
                }
                flag = matcher.group(1).toLowerCase();
                value = new ArrayList<String>();
            }
            else {
                value.add(arg);
            }
        }
        if (flag != null) {
            this.parsedArgs.put(flag, String.join(" ", value));
        }
    }
    
    public List<String> raw() {
        return this.rawArgs;
    }
    
    public String subCommand() {
        return this.parsedSubCommand;
    }
    
    public int intFlag(final String key) {
        final Iterator<String> it = this.parsedArgs.get(key).iterator();
        if (it.hasNext()) {
            try {
                return Math.abs(Integer.parseInt(it.next()));
            }
            catch (final NumberFormatException e) {
                throw new ParseException("Invalid input for '" + key + "' argument. Please specify a number!");
            }
        }
        return -1;
    }
    
    public double doubleFlag(final String key) {
        final Iterator<String> it = this.parsedArgs.get(key).iterator();
        if (it.hasNext()) {
            try {
                return Math.abs(Double.parseDouble(it.next()));
            }
            catch (final NumberFormatException e) {
                throw new ParseException("Invalid input for '" + key + "' argument. Please specify a number!");
            }
        }
        return -1.0;
    }
    
    public Set<String> stringFlag(final String key) {
        return this.parsedArgs.get(key);
    }
    
    public boolean boolFlag(final String key) {
        return this.parsedArgs.containsKey(key);
    }
    
    static {
        FLAG_REGEX = Pattern.compile("^--(.+)$");
    }
    
    public static final class ParseException extends IllegalArgumentException
    {
        public ParseException(final String s) {
            super(s);
        }
    }
}
