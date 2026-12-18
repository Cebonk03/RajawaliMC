// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.commands.CommandSourceStack;

@FunctionalInterface
public interface LookAt
{
    void perform(final CommandSourceStack p0, final Entity p1);
    
    record LookAtEntity(Entity entity, EntityAnchorArgument.Anchor anchor) implements LookAt {
        @Override
        public void perform(final CommandSourceStack source, final Entity entity) {
            if (entity instanceof final ServerPlayer serverPlayer) {
                serverPlayer.lookAt(source.getAnchor(), this.entity, this.anchor);
            }
            else {
                entity.lookAt(source.getAnchor(), this.anchor.apply(this.entity));
            }
        }
    }
    
    record LookAtPosition(Vec3 position) implements LookAt {
        @Override
        public void perform(final CommandSourceStack source, final Entity entity) {
            entity.lookAt(source.getAnchor(), this.position);
        }
    }
}
