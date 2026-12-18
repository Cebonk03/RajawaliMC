// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.parrot;

import com.mojang.logging.LogUtils;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import org.slf4j.Logger;
import net.minecraft.world.entity.TamableAnimal;

public abstract class ShoulderRidingEntity extends TamableAnimal
{
    private static final Logger LOGGER;
    private static final int RIDE_COOLDOWN = 100;
    private int rideCooldownCounter;
    
    protected ShoulderRidingEntity(final EntityType<? extends ShoulderRidingEntity> type, final Level level) {
        super(type, level);
    }
    
    public boolean setEntityOnShoulder(final ServerPlayer player) {
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), ShoulderRidingEntity.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, this.registryAccess());
            this.saveWithoutId(tagValueOutput);
            tagValueOutput.putString("id", this.getEncodeId());
            if (player.setEntityOnShoulder(tagValueOutput.buildResult())) {
                this.discard(EntityRemoveEvent.Cause.PICKUP);
                final boolean b = true;
                scopedCollector.close();
                return b;
            }
        }
        return false;
    }
    
    @Override
    public void tick() {
        ++this.rideCooldownCounter;
        super.tick();
    }
    
    public boolean canSitOnShoulder() {
        return this.rideCooldownCounter > 100;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
