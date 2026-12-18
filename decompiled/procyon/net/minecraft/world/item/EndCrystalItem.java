// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.dimension.end.EndDragonFight;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class EndCrystalItem extends Item
{
    public EndCrystalItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = level.getBlockState(clickedPos);
        if (!blockState.is(Blocks.OBSIDIAN) && !blockState.is(Blocks.BEDROCK)) {
            return InteractionResult.FAIL;
        }
        final BlockPos aboveBlockPos;
        final BlockPos blockPos = aboveBlockPos = clickedPos.above();
        if (!level.isEmptyBlock(blockPos)) {
            return InteractionResult.FAIL;
        }
        final double d = blockPos.getX();
        final double d2 = blockPos.getY();
        final double d3 = blockPos.getZ();
        final List<Entity> entities = level.getEntities(null, new AABB(d, d2, d3, d + 1.0, d2 + 2.0, d3 + 1.0));
        if (!entities.isEmpty()) {
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel) {
            final EndCrystal endCrystal = new EndCrystal(level, d + 0.5, d2, d3 + 0.5);
            endCrystal.setShowBottom(false);
            if (CraftEventFactory.callEntityPlaceEvent(context, endCrystal).isCancelled()) {
                if (context.getPlayer() != null) {
                    context.getPlayer().containerMenu.sendAllDataToRemote();
                }
                return InteractionResult.FAIL;
            }
            level.addFreshEntity(endCrystal);
            level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, blockPos);
            final EndDragonFight dragonFight = ((ServerLevel)level).getDragonFight();
            if (dragonFight != null && !UniverseConfig.disableEndCrystalRespawn) {
                dragonFight.tryRespawn(aboveBlockPos);
            }
        }
        context.getItemInHand().shrink(1);
        return InteractionResult.SUCCESS;
    }
}
