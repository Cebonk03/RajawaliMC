// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.action;

import java.util.function.Function;
import java.util.List;
import java.util.Map;
import com.mojang.serialization.DataResult;
import net.minecraft.commands.functions.StringTemplate;
import com.mojang.serialization.Codec;

public class ParsedTemplate
{
    public static final Codec<ParsedTemplate> CODEC;
    public static final Codec<String> VARIABLE_CODEC;
    private final String raw;
    private final StringTemplate parsed;
    
    private ParsedTemplate(final String raw, final StringTemplate parsed) {
        this.raw = raw;
        this.parsed = parsed;
    }
    
    private static DataResult<ParsedTemplate> parse(final String input) {
        StringTemplate stringTemplate;
        try {
            stringTemplate = StringTemplate.fromString(input);
        }
        catch (final Exception var3) {
            return DataResult.error(() -> "Failed to parse template " + input + ": " + var3.getMessage());
        }
        return DataResult.success(new ParsedTemplate(input, stringTemplate));
    }
    
    public String instantiate(final Map<String, String> variables) {
        final List<String> list = this.parsed.variables().stream().map(string -> variables.getOrDefault(string, "")).toList();
        return this.parsed.substitute(list);
    }
    
    static {
        CODEC = Codec.STRING.comapFlatMap((Function<? super Object, ? extends DataResult<? extends ParsedTemplate>>)ParsedTemplate::parse, parsedTemplate -> parsedTemplate.raw);
        VARIABLE_CODEC = Codec.STRING.validate(string -> StringTemplate.isValidVariableName(string) ? DataResult.success(string) : DataResult.error(() -> string + " is not a valid input name"));
    }
}
