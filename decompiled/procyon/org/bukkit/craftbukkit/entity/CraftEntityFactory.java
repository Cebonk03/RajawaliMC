// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.ProblemReporter;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.TagParser;
import com.google.common.base.Preconditions;
import org.bukkit.entity.EntitySnapshot;
import org.slf4j.Logger;
import org.bukkit.entity.EntityFactory;

public class CraftEntityFactory implements EntityFactory
{
    private static final Logger LOGGER;
    private static final CraftEntityFactory instance;
    
    private CraftEntityFactory() {
    }
    
    @Override
    public EntitySnapshot createEntitySnapshot(final String input) {
        Preconditions.checkArgument(input != null, (Object)"Input string cannot be null");
        CompoundTag tag;
        try {
            tag = TagParser.parseCompoundFully(input);
        }
        catch (final CommandSyntaxException e) {
            throw new IllegalArgumentException("Could not parse Entity: " + input, (Throwable)e);
        }
        EntityType<?> type;
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "createEntitySnapshot", CraftEntityFactory.LOGGER)) {
            type = EntityType.by(TagValueInput.createGlobal(problemReporter, tag)).orElse(null);
        }
        if (type == null) {
            throw new IllegalArgumentException("Could not parse Entity: " + input);
        }
        return CraftEntitySnapshot.create(tag, CraftEntityType.minecraftToBukkit(type));
    }
    
    public static CraftEntityFactory instance() {
        return CraftEntityFactory.instance;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        instance = new CraftEntityFactory();
    }
}
