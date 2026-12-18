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

record WorldCoordinates(WorldCoordinate x, WorldCoordinate y, WorldCoordinate z) implements Coordinates {
    public static final WorldCoordinates ZERO_ROTATION;
    
    @Override
    public Vec3 getPosition(final CommandSourceStack source) {
        final Vec3 position = source.getPosition();
        return new Vec3(this.x.get(position.x), this.y.get(position.y), this.z.get(position.z));
    }
    
    @Override
    public Vec2 getRotation(final CommandSourceStack source) {
        final Vec2 rotation = source.getRotation();
        return new Vec2((float)this.x.get(rotation.x), (float)this.y.get(rotation.y));
    }
    
    @Override
    public boolean isXRelative() {
        return this.x.isRelative();
    }
    
    @Override
    public boolean isYRelative() {
        return this.y.isRelative();
    }
    
    @Override
    public boolean isZRelative() {
        return this.z.isRelative();
    }
    
    public static WorldCoordinates parseInt(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        final WorldCoordinate worldCoordinate = WorldCoordinate.parseInt(reader);
        if (!reader.canRead() || reader.peek() != ' ') {
            reader.setCursor(cursor);
            throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        reader.skip();
        final WorldCoordinate worldCoordinate2 = WorldCoordinate.parseInt(reader);
        if (reader.canRead() && reader.peek() == ' ') {
            reader.skip();
            final WorldCoordinate worldCoordinate3 = WorldCoordinate.parseInt(reader);
            return new WorldCoordinates(worldCoordinate, worldCoordinate2, worldCoordinate3);
        }
        reader.setCursor(cursor);
        throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(reader);
    }
    
    public static WorldCoordinates parseDouble(final StringReader reader, final boolean centerCorrect) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        final WorldCoordinate worldCoordinate = WorldCoordinate.parseDouble(reader, centerCorrect);
        if (!reader.canRead() || reader.peek() != ' ') {
            reader.setCursor(cursor);
            throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(reader);
        }
        reader.skip();
        final WorldCoordinate worldCoordinate2 = WorldCoordinate.parseDouble(reader, false);
        if (reader.canRead() && reader.peek() == ' ') {
            reader.skip();
            final WorldCoordinate worldCoordinate3 = WorldCoordinate.parseDouble(reader, centerCorrect);
            return new WorldCoordinates(worldCoordinate, worldCoordinate2, worldCoordinate3);
        }
        reader.setCursor(cursor);
        throw Vec3Argument.ERROR_NOT_COMPLETE.createWithContext(reader);
    }
    
    public static WorldCoordinates absolute(final double x, final double y, final double z) {
        return new WorldCoordinates(new WorldCoordinate(false, x), new WorldCoordinate(false, y), new WorldCoordinate(false, z));
    }
    
    public static WorldCoordinates absolute(final Vec2 vector) {
        return new WorldCoordinates(new WorldCoordinate(false, vector.x), new WorldCoordinate(false, vector.y), new WorldCoordinate(true, 0.0));
    }
    
    static {
        ZERO_ROTATION = absolute(new Vec2(0.0f, 0.0f));
    }
}
