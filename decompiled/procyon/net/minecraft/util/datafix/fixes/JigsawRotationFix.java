// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;

public class JigsawRotationFix extends AbstractBlockPropertyFix
{
    private static final Map<String, String> RENAMES;
    
    public JigsawRotationFix(final Schema outputSchema) {
        super(outputSchema, "jigsaw_rotation_fix");
    }
    
    @Override
    protected boolean shouldFix(final String name) {
        return name.equals("minecraft:jigsaw");
    }
    
    @Override
    protected <T> Dynamic<T> fixProperties(final String name, final Dynamic<T> properties) {
        final String string = properties.get("facing").asString("north");
        return properties.remove("facing").set("orientation", properties.createString(JigsawRotationFix.RENAMES.getOrDefault(string, string)));
    }
    
    static {
        RENAMES = ImmutableMap.builder().put("down", "down_south").put("up", "up_north").put("north", "north_up").put("south", "south_up").put("west", "west_up").put("east", "east_up").build();
    }
}
