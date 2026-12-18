// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

import net.minecraft.CharPredicate;
import com.mojang.brigadier.StringReader;

public class ParserUtils
{
    public static String readWhile(final StringReader reader, final CharPredicate predicate) {
        final int cursor = reader.getCursor();
        while (reader.canRead() && predicate.test(reader.peek())) {
            reader.skip();
        }
        return reader.getString().substring(cursor, reader.getCursor());
    }
}
