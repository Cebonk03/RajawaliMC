// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import javax.annotation.Nullable;
import org.bukkit.craftbukkit.inventory.CraftBlockInventoryHolder;
import org.bukkit.inventory.BlockInventoryHolder;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import java.util.function.BiConsumer;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface ContainerLevelAccess
{
    public static final ContainerLevelAccess NULL = new ContainerLevelAccess() {
        @Override
        public <T> Optional<T> evaluate(final BiFunction<Level, BlockPos, T> levelPosConsumer) {
            return Optional.empty();
        }
        
        @Override
        public Location getLocation() {
            return null;
        }
    };
    
    default ContainerLevelAccess create(final Level level, final BlockPos pos) {
        return new ContainerLevelAccess() {
            @Override
            public <T> Optional<T> evaluate(final BiFunction<Level, BlockPos, T> levelPosConsumer) {
                return Optional.of(levelPosConsumer.apply(level, pos));
            }
            
            @Override
            public Level getWorld() {
                return level;
            }
            
            @Override
            public BlockPos getPosition() {
                return pos;
            }
            
            @Override
            public boolean isBlock() {
                return true;
            }
        };
    }
    
     <T> Optional<T> evaluate(final BiFunction<Level, BlockPos, T> p0);
    
    default <T> T evaluate(final BiFunction<Level, BlockPos, T> levelPosConsumer, final T defaultValue) {
        return this.evaluate(levelPosConsumer).orElse(defaultValue);
    }
    
    default void execute(final BiConsumer<Level, BlockPos> levelPosConsumer) {
        this.evaluate((level, pos) -> {
            levelPosConsumer.accept(level, pos);
            return Optional.empty();
        });
    }
    
    default Level getWorld() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    default BlockPos getPosition() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    default Location getLocation() {
        return CraftLocation.toBukkit(this.getPosition(), this.getWorld());
    }
    
    default boolean isBlock() {
        return false;
    }
    
    @Nullable
    default BlockInventoryHolder createBlockHolder(final AbstractContainerMenu menu) {
        if (!this.isBlock()) {
            return null;
        }
        return new CraftBlockInventoryHolder(this, menu.getBukkitView().getTopInventory());
    }
}
