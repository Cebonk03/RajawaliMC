// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V111
{
    private static final int VERSION = 111;
    
    public static void register() {
        final EntityRotationFix rotationFix = new EntityRotationFix(111);
        MCTypeRegistry.ENTITY.addConverterForId("Painting", rotationFix);
        MCTypeRegistry.ENTITY.addConverterForId("ItemFrame", rotationFix);
    }
    
    private V111() {
    }
    
    protected static final class EntityRotationFix extends DataConverter<MapType, MapType>
    {
        private static final int[][] DIRECTIONS;
        
        public EntityRotationFix(final int version) {
            super(version);
        }
        
        @Override
        public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
            if (data.getNumber("Facing") != null) {
                return null;
            }
            final Number direction = data.getNumber("Direction");
            int facing;
            if (direction != null) {
                data.remove("Direction");
                facing = direction.intValue() % EntityRotationFix.DIRECTIONS.length;
                final int[] offsets = EntityRotationFix.DIRECTIONS[facing];
                data.setInt("TileX", data.getInt("TileX") + offsets[0]);
                data.setInt("TileY", data.getInt("TileY") + offsets[1]);
                data.setInt("TileZ", data.getInt("TileZ") + offsets[2]);
                if ("ItemFrame".equals(data.getString("id"))) {
                    final Number rotation = data.getNumber("ItemRotation");
                    if (rotation != null) {
                        data.setByte("ItemRotation", (byte)(rotation.byteValue() * 2));
                    }
                }
            }
            else {
                facing = data.getByte("Dir") % EntityRotationFix.DIRECTIONS.length;
                data.remove("Dir");
            }
            data.setByte("Facing", (byte)facing);
            return null;
        }
        
        static {
            DIRECTIONS = new int[][] { { 0, 0, 1 }, { -1, 0, 0 }, { 0, 0, -1 }, { 1, 0, 0 } };
        }
    }
}
