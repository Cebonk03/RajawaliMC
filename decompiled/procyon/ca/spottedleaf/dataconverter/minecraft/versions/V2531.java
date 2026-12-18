// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2531
{
    private static final int VERSION = 2531;
    
    private static boolean isConnected(final String facing) {
        return !"none".equals(facing);
    }
    
    public static void register() {
        MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(2531) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!"minecraft:redstone_wire".equals(data.getString("Name"))) {
                    return null;
                }
                final MapType properties = data.getMap("Properties");
                if (properties == null) {
                    return null;
                }
                final String east = properties.getString("east", "none");
                final String west = properties.getString("west", "none");
                final String north = properties.getString("north", "none");
                final String south = properties.getString("south", "none");
                final boolean connectedX = V2531.isConnected(east) || V2531.isConnected(west);
                final boolean connectedZ = V2531.isConnected(north) || V2531.isConnected(south);
                final String newEast = (!V2531.isConnected(east) && !connectedZ) ? "side" : east;
                final String newWest = (!V2531.isConnected(west) && !connectedZ) ? "side" : west;
                final String newNorth = (!V2531.isConnected(north) && !connectedX) ? "side" : north;
                final String newSouth = (!V2531.isConnected(south) && !connectedX) ? "side" : south;
                if (properties.hasKey("east")) {
                    properties.setString("east", newEast);
                }
                if (properties.hasKey("west")) {
                    properties.setString("west", newWest);
                }
                if (properties.hasKey("north")) {
                    properties.setString("north", newNorth);
                }
                if (properties.hasKey("south")) {
                    properties.setString("south", newSouth);
                }
                return null;
            }
        });
    }
    
    private V2531() {
    }
}
