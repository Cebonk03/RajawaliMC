// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.commands.CommandSourceStack;

record LocalCoordinates(double left, double up, double forwards) implements Coordinates {
    public static final char PREFIX_LOCAL_COORDINATE = '^';
    
    @Override
    public Vec3 getPosition(final CommandSourceStack source) {
        final Vec3 vec3 = source.getAnchor().apply(source);
        return Vec3.applyLocalCoordinatesToRotation(source.getRotation(), new Vec3(this.left, this.up, this.forwards)).add(vec3.x, vec3.y, vec3.z);
    }
    
    @Override
    public Vec2 getRotation(final CommandSourceStack source) {
        return Vec2.ZERO;
    }
    
    @Override
    public boolean isXRelative() {
        return true;
    }
    
    @Override
    public boolean isYRelative() {
        return true;
    }
    
    @Override
    public boolean isZRelative() {
        return true;
    }
    
    public static LocalCoordinates parse(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        final double _double = readDouble(reader, cursor);
        if (!reader.canRead() || reader.peek() != ' ') {
            reader.setCursor(cursor);
            throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        reader.skip();
        final double _double2 = readDouble(reader, cursor);
        if (reader.canRead() && reader.peek() == ' ') {
            reader.skip();
            final double _double3 = readDouble(reader, cursor);
            return new LocalCoordinates(_double, _double2, _double3);
        }
        reader.setCursor(cursor);
        throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(reader);
    }
    
    private static double readDouble(final StringReader reader, final int start) throws CommandSyntaxException {
        if (!reader.canRead()) {
            throw WorldCoordinate.ERROR_EXPECTED_DOUBLE.createWithContext(reader);
        }
        if (reader.peek() != '^') {
            reader.setCursor(start);
            throw Vec3Argument.ERROR_MIXED_TYPE.createWithContext(reader);
        }
        reader.skip();
        return (reader.canRead() && reader.peek() != ' ') ? reader.readDouble() : 0.0;
    }
}
