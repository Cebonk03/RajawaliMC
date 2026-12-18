// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import com.mojang.logging.LogUtils;
import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.block.BlockState;
import org.jetbrains.annotations.Nullable;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import org.jetbrains.annotations.NotNull;
import org.bukkit.persistence.PersistentDataContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.RegistryAccess;
import org.bukkit.Location;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.World;
import org.slf4j.Logger;
import org.bukkit.block.TileState;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class CraftBlockEntityState<T extends BlockEntity> extends CraftBlockState implements TileState
{
    private static final Logger LOGGER;
    private final T blockEntity;
    private final T snapshot;
    public boolean snapshotDisabled;
    public static boolean DISABLE_SNAPSHOT;
    public static ThreadLocal<Boolean> DISABLE_SNAPSHOT_LOCAL;
    
    public CraftBlockEntityState(final World world, final T blockEntity) {
        super(world, blockEntity.getBlockPos(), blockEntity.getBlockState());
        this.blockEntity = blockEntity;
        try {
            this.snapshotDisabled = (UniverseConfig.enableParallelWorldTicking ? CraftBlockEntityState.DISABLE_SNAPSHOT_LOCAL.get() : CraftBlockEntityState.DISABLE_SNAPSHOT);
            Label_0096: {
                Label_0087: {
                    if (UniverseConfig.enableParallelWorldTicking) {
                        if (!CraftBlockEntityState.DISABLE_SNAPSHOT_LOCAL.get()) {
                            break Label_0087;
                        }
                    }
                    else if (!CraftBlockEntityState.DISABLE_SNAPSHOT) {
                        break Label_0087;
                    }
                    this.snapshot = this.blockEntity;
                    break Label_0096;
                }
                this.snapshot = this.createSnapshot(blockEntity);
            }
            if (this.snapshot != null) {
                this.load(this.snapshot);
            }
        }
        catch (final Throwable thr) {
            if (thr instanceof ThreadDeath) {
                throw (ThreadDeath)thr;
            }
            throw new RuntimeException((world == null) ? "Failed to read non-placed BlockState" : ("Failed to read BlockState at: world: " + world.getName() + " location: (" + this.getX() + ", " + this.getY() + ", " + this.getZ()), thr);
        }
    }
    
    protected CraftBlockEntityState(final CraftBlockEntityState<T> state, final Location location) {
        super(state, location);
        this.blockEntity = this.createSnapshot(state.snapshot);
        this.snapshot = this.blockEntity;
        this.loadData(state.getSnapshotNBT());
    }
    
    public RegistryAccess getRegistryAccess() {
        final LevelAccessor worldHandle = this.getWorldHandle();
        return (worldHandle != null) ? worldHandle.registryAccess() : CraftRegistry.getMinecraftRegistry();
    }
    
    private T createSnapshot(final T from) {
        if (from == null) {
            return null;
        }
        final CompoundTag tag = from.saveWithFullMetadata(this.getRegistryAccess());
        return (T)BlockEntity.loadStatic(this.getPosition(), this.getHandle(), tag, this.getRegistryAccess());
    }
    
    public Set<DataComponentType<?>> applyComponents(final DataComponentMap datacomponentmap, final DataComponentPatch datacomponentpatch) {
        final Set<DataComponentType<?>> result = this.snapshot.applyComponentsSet(datacomponentmap, datacomponentpatch);
        this.load(this.snapshot);
        return result;
    }
    
    public DataComponentMap collectComponents() {
        return this.snapshot.collectComponents();
    }
    
    public void loadData(final CompoundTag tag) {
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "CraftBlockEntityState@" + this.getPosition().toShortString(), CraftBlockEntityState.LOGGER)) {
            this.snapshot.loadWithComponents(TagValueInput.create(problemReporter, this.getRegistryAccess(), tag));
        }
        this.load(this.snapshot);
    }
    
    private void copyData(final T from, final T to) {
        final CompoundTag tag = from.saveWithFullMetadata(this.getRegistryAccess());
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "CraftBlockEntityState@" + this.getPosition().toShortString(), CraftBlockEntityState.LOGGER)) {
            to.loadWithComponents(TagValueInput.create(problemReporter, this.getRegistryAccess(), tag));
        }
    }
    
    public T getBlockEntity() {
        return this.blockEntity;
    }
    
    protected T getSnapshot() {
        return this.snapshot;
    }
    
    protected BlockEntity getBlockEntityFromWorld() {
        this.requirePlaced();
        return this.getWorldHandle().getBlockEntity(this.getPosition());
    }
    
    public CompoundTag getSnapshotNBT() {
        this.applyTo(this.snapshot);
        return this.snapshot.saveWithFullMetadata(this.getRegistryAccess());
    }
    
    public CompoundTag getUpdateNBT() {
        this.applyTo(this.snapshot);
        return this.snapshot.getUpdateTag(this.getRegistryAccess());
    }
    
    public CompoundTag getSnapshotCustomNbtOnly() {
        this.applyTo(this.snapshot);
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "CraftBlockEntityState@" + this.getPosition().toShortString(), CraftBlockEntityState.LOGGER)) {
            final TagValueOutput output = TagValueOutput.createWrappingWithContext(problemReporter, this.getRegistryAccess(), this.snapshot.saveCustomOnly(this.getRegistryAccess()));
            this.snapshot.removeComponentsFromTag(output);
            if (!output.isEmpty()) {
                this.snapshot.saveId(output);
            }
            return output.buildResult();
        }
    }
    
    protected void load(final T blockEntity) {
        if (blockEntity != null && blockEntity != this.snapshot) {
            this.copyData(blockEntity, this.snapshot);
        }
    }
    
    protected void applyTo(final T blockEntity) {
        if (blockEntity != null && blockEntity != this.snapshot) {
            this.copyData(this.snapshot, blockEntity);
        }
    }
    
    @Override
    public boolean update(final boolean force, final boolean applyPhysics) {
        final boolean result = super.update(force, applyPhysics);
        if (result && this.isPlaced()) {
            this.getWorldHandle().getBlockEntity(this.getPosition(), this.blockEntity.getType()).ifPresent(blockEntity -> {
                this.applyTo(blockEntity);
                blockEntity.setChanged();
                return;
            });
        }
        return result;
    }
    
    @Override
    public boolean place(@Block.UpdateFlags final int flags) {
        final boolean result = super.place(flags);
        this.getWorldHandle().getBlockEntity(this.getPosition(), this.blockEntity.getType()).ifPresent(blockEntity -> {
            this.applyTo(blockEntity);
            blockEntity.setChanged();
            return;
        });
        return result;
    }
    
    @Override
    public PersistentDataContainer getPersistentDataContainer() {
        return this.getSnapshot().persistentDataContainer;
    }
    
    @Nullable
    public Packet<ClientGamePacketListener> getUpdatePacket(@NotNull final Location location) {
        return new ClientboundBlockEntityDataPacket(CraftLocation.toBlockPosition(location), this.snapshot.getType(), this.getUpdateNBT());
    }
    
    @Override
    public abstract CraftBlockEntityState<T> copy();
    
    @Override
    public abstract CraftBlockEntityState<T> copy(final Location p0);
    
    @Override
    public boolean isSnapshot() {
        return !this.snapshotDisabled;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CraftBlockEntityState.DISABLE_SNAPSHOT = false;
        CraftBlockEntityState.DISABLE_SNAPSHOT_LOCAL = ThreadLocal.withInitial(() -> Boolean.FALSE);
    }
}
