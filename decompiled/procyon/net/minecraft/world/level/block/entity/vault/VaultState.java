// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.vault;

import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Position;
import net.minecraft.world.level.Level;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;

public enum VaultState implements StringRepresentable permits VaultState$1, VaultState$2, VaultState$3, VaultState$4
{
    INACTIVE("inactive", LightLevel.HALF_LIT) {
        @Override
        protected void onEnter(final ServerLevel level, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
            sharedData.setDisplayItem(ItemStack.EMPTY);
            level.levelEvent(3016, pos, isOminous ? 1 : 0);
        }
    }, 
    ACTIVE("active", LightLevel.LIT) {
        @Override
        protected void onEnter(final ServerLevel level, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
            if (!sharedData.hasDisplayItem()) {
                VaultBlockEntity.Server.cycleDisplayItemFromLootTable(level, this, config, sharedData, pos);
            }
            level.levelEvent(3015, pos, isOminous ? 1 : 0);
        }
    }, 
    UNLOCKING("unlocking", LightLevel.LIT) {
        @Override
        protected void onEnter(final ServerLevel level, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
            level.playSound(null, pos, SoundEvents.VAULT_INSERT_ITEM, SoundSource.BLOCKS);
        }
    }, 
    EJECTING("ejecting", LightLevel.LIT) {
        @Override
        protected void onEnter(final ServerLevel level, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
            level.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS);
        }
        
        @Override
        protected void onExit(final ServerLevel level, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData) {
            level.playSound(null, pos, SoundEvents.VAULT_CLOSE_SHUTTER, SoundSource.BLOCKS);
        }
    };
    
    private static final int UPDATE_CONNECTED_PLAYERS_TICK_RATE = 20;
    private static final int DELAY_BETWEEN_EJECTIONS_TICKS = 20;
    private static final int DELAY_AFTER_LAST_EJECTION_TICKS = 20;
    private static final int DELAY_BEFORE_FIRST_EJECTION_TICKS = 20;
    private final String stateName;
    private final LightLevel lightLevel;
    
    private VaultState(final String stateName, final LightLevel lightLevel) {
        this.stateName = stateName;
        this.lightLevel = lightLevel;
    }
    
    @Override
    public String getSerializedName() {
        return this.stateName;
    }
    
    public int lightLevel() {
        return this.lightLevel.value;
    }
    
    public VaultState tickAndGetNext(final ServerLevel level, final BlockPos pos, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData) {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> updateStateForConnectedPlayers(level, pos, config, serverData, sharedData, config.activationRange());
            case 1 -> updateStateForConnectedPlayers(level, pos, config, serverData, sharedData, config.deactivationRange());
            case 2 -> {
                serverData.pauseStateUpdatingUntil(level.getGameTime() + 20L);
                yield VaultState.EJECTING;
            }
            case 3 -> {
                if (serverData.getItemsToEject().isEmpty()) {
                    serverData.markEjectionFinished();
                    yield updateStateForConnectedPlayers(level, pos, config, serverData, sharedData, config.deactivationRange());
                }
                final float f = serverData.ejectionProgress();
                this.ejectResultItem(level, pos, serverData.popNextItemToEject(), f);
                sharedData.setDisplayItem(serverData.getNextItemToEject());
                final boolean isEmpty = serverData.getItemsToEject().isEmpty();
                final int i = isEmpty ? 20 : 20;
                serverData.pauseStateUpdatingUntil(level.getGameTime() + i);
                yield VaultState.EJECTING;
            }
        };
    }
    
    private static VaultState updateStateForConnectedPlayers(final ServerLevel level, final BlockPos pos, final VaultConfig config, final VaultServerData serverData, final VaultSharedData sharedData, final double deactivationRange) {
        sharedData.updateConnectedPlayersWithinRange(level, pos, serverData, config, deactivationRange);
        serverData.pauseStateUpdatingUntil(level.getGameTime() + 20L);
        return sharedData.hasConnectedPlayers() ? VaultState.ACTIVE : VaultState.INACTIVE;
    }
    
    public void onTransition(final ServerLevel level, final BlockPos pos, final VaultState state, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
        this.onExit(level, pos, config, sharedData);
        state.onEnter(level, pos, config, sharedData, isOminous);
    }
    
    protected void onEnter(final ServerLevel level, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData, final boolean isOminous) {
    }
    
    protected void onExit(final ServerLevel level, final BlockPos pos, final VaultConfig config, final VaultSharedData sharedData) {
    }
    
    private void ejectResultItem(final ServerLevel level, final BlockPos pos, final ItemStack stack, final float ejectionProgress) {
        DefaultDispenseItemBehavior.spawnItem(level, stack, 2, Direction.UP, Vec3.atBottomCenterOf(pos).relative(Direction.UP, 1.2));
        level.levelEvent(3017, pos, 0);
        level.playSound(null, pos, SoundEvents.VAULT_EJECT_ITEM, SoundSource.BLOCKS, 1.0f, 0.8f + 0.4f * ejectionProgress);
    }
    
    enum LightLevel
    {
        HALF_LIT(6), 
        LIT(12);
        
        final int value;
        
        private LightLevel(final int value) {
            this.value = value;
        }
    }
}
