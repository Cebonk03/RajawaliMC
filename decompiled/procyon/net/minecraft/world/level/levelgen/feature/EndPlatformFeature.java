// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.World;
import net.minecraft.world.level.block.Block;
import org.bukkit.event.Event;
import org.bukkit.block.BlockState;
import java.util.List;
import org.bukkit.event.world.PortalCreateEvent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.util.BlockStateListPopulator;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndPlatformFeature extends Feature<NoneFeatureConfiguration>
{
    public EndPlatformFeature(final Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<NoneFeatureConfiguration> context) {
        createEndPlatform(context.level(), context.origin(), false);
        return true;
    }
    
    public static void createEndPlatform(final ServerLevelAccessor level, final BlockPos pos, final boolean dropBlocks) {
        createEndPlatform(level, pos, dropBlocks, null);
    }
    
    public static void createEndPlatform(final ServerLevelAccessor level, final BlockPos pos, final boolean dropBlocks, @Nullable final Entity entity) {
        final BlockStateListPopulator blockList = new BlockStateListPopulator(level);
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (int i = -2; i <= 2; ++i) {
            for (int i2 = -2; i2 <= 2; ++i2) {
                for (int i3 = -1; i3 < 3; ++i3) {
                    final BlockPos blockPos = mutableBlockPos.set(pos).move(i2, i3, i);
                    final Block block = (i3 == -1) ? Blocks.OBSIDIAN : Blocks.AIR;
                    if (!blockList.getBlockState(blockPos).is(block)) {
                        if (dropBlocks) {
                            blockList.destroyBlock(blockPos, true, null);
                        }
                        blockList.setBlock(blockPos, block.defaultBlockState(), 3);
                    }
                }
            }
        }
        if (entity != null) {
            final World bworld = level.getLevel().getWorld();
            final PortalCreateEvent portalEvent = new PortalCreateEvent((List<BlockState>)blockList.getSnapshotBlocks(), bworld, entity.getBukkitEntity(), PortalCreateEvent.CreateReason.END_PLATFORM);
            level.getLevel().getCraftServer().getPluginManager().callEvent(portalEvent);
            if (portalEvent.isCancelled()) {
                return;
            }
        }
        if (dropBlocks) {
            blockList.placeBlocks(state -> level.destroyBlock(state.getPosition(), true, null));
        }
        else {
            blockList.placeBlocks();
        }
    }
}
