// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

record WorldCoordinate(boolean relative, double value) {
    private static final char PREFIX_RELATIVE = '~';
    public static final SimpleCommandExceptionType ERROR_EXPECTED_DOUBLE;
    public static final SimpleCommandExceptionType ERROR_EXPECTED_INT;
    
    public double get(final double coord) {
        return this.relative ? (this.value + coord) : this.value;
    }
    
    public static WorldCoordinate parseDouble(final StringReader reader, final boolean centerCorrect) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '^') {
            throw Vec3Argument.ERROR_MIXED_TYPE.createWithContext(reader);
        }
        if (!reader.canRead()) {
            throw WorldCoordinate.ERROR_EXPECTED_DOUBLE.createWithContext(reader);
        }
        final boolean isRelative = isRelative(reader);
        final int cursor = reader.getCursor();
        double d = (reader.canRead() && reader.peek() != ' ') ? reader.readDouble() : 0.0;
        final String sub = reader.getString().substring(cursor, reader.getCursor());
        if (isRelative && sub.isEmpty()) {
            return new WorldCoordinate(true, 0.0);
        }
        if (!sub.contains(".") && !isRelative && centerCorrect) {
            d += 0.5;
        }
        return new WorldCoordinate(isRelative, d);
    }
    
    public static WorldCoordinate parseInt(final StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '^') {
            throw Vec3Argument.ERROR_MIXED_TYPE.createWithContext(reader);
        }
        if (!reader.canRead()) {
            throw WorldCoordinate.ERROR_EXPECTED_INT.createWithContext(reader);
        }
        final boolean isRelative = isRelative(reader);
        double d;
        if (reader.canRead() && reader.peek() != ' ') {
            d = (isRelative ? reader.readDouble() : reader.readInt());
        }
        else {
            d = 0.0;
        }
        return new WorldCoordinate(isRelative, d);
    }
    
    public static boolean isRelative(final StringReader reader) {
        boolean flag;
        if (reader.peek() == '~') {
            flag = true;
            reader.skip();
        }
        else {
            flag = false;
        }
        return flag;
    }
    
    public boolean isRelative() {
        return this.relative;
    }
    
    static {
        ERROR_EXPECTED_DOUBLE = new SimpleCommandExceptionType(Component.translatable("argument.pos.missing.double"));
        ERROR_EXPECTED_INT = new SimpleCommandExceptionType(Component.translatable("argument.pos.missing.int"));
    }
}
