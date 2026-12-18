// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;

public class EntityZombifiedPiglinRenameFix extends SimplestEntityRenameFix
{
    public static final Map<String, String> RENAMED_IDS;
    
    public EntityZombifiedPiglinRenameFix(final Schema outputSchema) {
        super("EntityZombifiedPiglinRenameFix", outputSchema, true);
    }
    
    @Override
    protected String rename(final String name) {
        return Objects.equals("minecraft:zombie_pigman", name) ? "minecraft:zombified_piglin" : name;
    }
    
    static {
        RENAMED_IDS = ImmutableMap.builder().put("minecraft:zombie_pigman_spawn_egg", "minecraft:zombified_piglin_spawn_egg").build();
    }
}
