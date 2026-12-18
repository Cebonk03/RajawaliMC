// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;

public class EntityRavagerRenameFix extends SimplestEntityRenameFix
{
    public static final Map<String, String> RENAMED_IDS;
    
    public EntityRavagerRenameFix(final Schema outputSchema, final boolean changesType) {
        super("EntityRavagerRenameFix", outputSchema, changesType);
    }
    
    @Override
    protected String rename(final String name) {
        return Objects.equals("minecraft:illager_beast", name) ? "minecraft:ravager" : name;
    }
    
    static {
        RENAMED_IDS = ImmutableMap.builder().put("minecraft:illager_beast_spawn_egg", "minecraft:ravager_spawn_egg").build();
    }
}
