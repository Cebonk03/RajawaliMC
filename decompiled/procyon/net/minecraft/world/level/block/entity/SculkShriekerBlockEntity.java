// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.tags.GameEventTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.util.Util;
import net.minecraft.sounds.SoundEvents;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.Difficulty;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import java.util.OptionalInt;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.gameevent.GameEventListener;

public class SculkShriekerBlockEntity extends BlockEntity implements GameEventListener.Provider<Listener>, VibrationSystem
{
    private static final int WARNING_SOUND_RADIUS = 10;
    private static final int WARDEN_SPAWN_ATTEMPTS = 20;
    private static final int WARDEN_SPAWN_RANGE_XZ = 5;
    private static final int WARDEN_SPAWN_RANGE_Y = 6;
    private static final int DARKNESS_RADIUS = 40;
    private static final int SHRIEKING_TICKS = 90;
    private static final Int2ObjectMap<SoundEvent> SOUND_BY_LEVEL;
    private static final int DEFAULT_WARNING_LEVEL = 0;
    public int warningLevel;
    private final User vibrationUser;
    private Data vibrationData;
    private final Listener vibrationListener;
    
    public SculkShriekerBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.SCULK_SHRIEKER, pos, blockState);
        this.warningLevel = 0;
        this.vibrationUser = new VibrationUser();
        this.vibrationData = new Data();
        this.vibrationListener = new Listener(this);
    }
    
    @Override
    public Data getVibrationData() {
        return this.vibrationData;
    }
    
    @Override
    public User getVibrationUser() {
        return this.vibrationUser;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.warningLevel = input.getIntOr("warning_level", 0);
        this.vibrationData = input.read("listener", Data.CODEC).orElseGet(Data::new);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("warning_level", this.warningLevel);
        output.store("listener", Data.CODEC, this.vibrationData);
    }
    
    public static ServerPlayer tryGetPlayer(final Entity entity) {
        final ServerPlayer player = tryGetPlayer0(entity);
        return (player != null && player.level() == entity.level()) ? player : null;
    }
    
    private static ServerPlayer tryGetPlayer0(final Entity entity) {
        if (entity instanceof final ServerPlayer serverPlayer) {
            return serverPlayer;
        }
        if (entity != null) {
            final LivingEntity controllingPassenger = entity.getControllingPassenger();
            if (controllingPassenger instanceof final ServerPlayer serverPlayer2) {
                return serverPlayer2;
            }
        }
        if (entity instanceof final Projectile projectile) {
            final Entity owner = projectile.getOwner();
            if (owner instanceof final ServerPlayer serverPlayer3) {
                return serverPlayer3;
            }
        }
        if (entity instanceof final ItemEntity itemEntity) {
            final Entity owner2 = itemEntity.getOwner();
            if (owner2 instanceof ServerPlayer) {
                final ServerPlayer serverPlayer5;
                final ServerPlayer serverPlayer4 = serverPlayer5 = (ServerPlayer)owner2;
                return serverPlayer5;
            }
        }
        return null;
    }
    
    public void tryShriek(final ServerLevel level, final ServerPlayer player) {
        if (player != null) {
            final BlockState blockState = this.getBlockState();
            if (!blockState.getValue((Property<Boolean>)SculkShriekerBlock.SHRIEKING)) {
                this.warningLevel = 0;
                if (!this.canRespond(level) || this.tryToWarn(level, player)) {
                    this.shriek(level, player);
                }
            }
        }
    }
    
    private boolean tryToWarn(final ServerLevel level, final ServerPlayer player) {
        final OptionalInt optionalInt = WardenSpawnTracker.tryWarn(level, this.getBlockPos(), player);
        optionalInt.ifPresent(i -> this.warningLevel = i);
        return optionalInt.isPresent();
    }
    
    private void shriek(final ServerLevel level, final Entity sourceEntity) {
        final BlockPos blockPos = this.getBlockPos();
        final BlockState blockState = this.getBlockState();
        level.setBlock(blockPos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)SculkShriekerBlock.SHRIEKING, true), 2);
        level.scheduleTick(blockPos, blockState.getBlock(), 90);
        level.levelEvent(3007, blockPos, 0);
        level.gameEvent(GameEvent.SHRIEK, blockPos, GameEvent.Context.of(sourceEntity));
    }
    
    private boolean canRespond(final ServerLevel level) {
        return this.getBlockState().getValue((Property<Boolean>)SculkShriekerBlock.CAN_SUMMON) && level.getDifficulty() != Difficulty.PEACEFUL && level.getGameRules().get(GameRules.SPAWN_WARDENS);
    }
    
    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        if (state.getValue((Property<Boolean>)SculkShriekerBlock.SHRIEKING)) {
            final Level level = super.level;
            if (level instanceof final ServerLevel serverLevel) {
                this.tryRespond(serverLevel);
            }
        }
    }
    
    public void tryRespond(final ServerLevel level) {
        if (this.canRespond(level) && this.warningLevel > 0) {
            if (!this.trySummonWarden(level)) {
                this.playWardenReplySound(level);
            }
            Warden.applyDarknessAround(level, Vec3.atCenterOf(this.getBlockPos()), null, 40);
        }
    }
    
    private void playWardenReplySound(final Level level) {
        final SoundEvent soundEvent = SculkShriekerBlockEntity.SOUND_BY_LEVEL.get(this.warningLevel);
        if (soundEvent != null) {
            final BlockPos blockPos = this.getBlockPos();
            final int i = blockPos.getX() + Mth.randomBetweenInclusive(level.random, -10, 10);
            final int i2 = blockPos.getY() + Mth.randomBetweenInclusive(level.random, -10, 10);
            final int i3 = blockPos.getZ() + Mth.randomBetweenInclusive(level.random, -10, 10);
            level.playSound(null, i, i2, i3, soundEvent, SoundSource.HOSTILE, 5.0f, 1.0f);
        }
    }
    
    private boolean trySummonWarden(final ServerLevel level) {
        return this.warningLevel >= 4 && SpawnUtil.trySpawnMob(EntityType.WARDEN, EntitySpawnReason.TRIGGERED, level, this.getBlockPos(), 20, 5, 6, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER, false, CreatureSpawnEvent.SpawnReason.NATURAL, null).isPresent();
    }
    
    @Override
    public Listener getListener() {
        return this.vibrationListener;
    }
    
    static {
        SOUND_BY_LEVEL = Util.make(new Int2ObjectOpenHashMap(), map -> {
            map.put(1, SoundEvents.WARDEN_NEARBY_CLOSE);
            map.put(2, SoundEvents.WARDEN_NEARBY_CLOSER);
            map.put(3, SoundEvents.WARDEN_NEARBY_CLOSEST);
            map.put(4, SoundEvents.WARDEN_LISTENING_ANGRY);
        });
    }
    
    class VibrationUser implements User
    {
        private static final int LISTENER_RADIUS = 8;
        private final PositionSource positionSource;
        
        public VibrationUser() {
            this.positionSource = new BlockPositionSource(SculkShriekerBlockEntity.this.worldPosition);
        }
        
        @Override
        public int getListenerRadius() {
            return 8;
        }
        
        @Override
        public PositionSource getPositionSource() {
            return this.positionSource;
        }
        
        @Override
        public TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.SHRIEKER_CAN_LISTEN;
        }
        
        @Override
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> gameEvent, final GameEvent.Context context) {
            return !SculkShriekerBlockEntity.this.getBlockState().getValue((Property<Boolean>)SculkShriekerBlock.SHRIEKING) && SculkShriekerBlockEntity.tryGetPlayer(context.sourceEntity()) != null;
        }
        
        @Override
        public void onReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> gameEvent, final Entity entity, final Entity playerEntity, final float distance) {
            SculkShriekerBlockEntity.this.tryShriek(level, SculkShriekerBlockEntity.tryGetPlayer((playerEntity != null) ? playerEntity : entity));
        }
        
        @Override
        public void onDataChanged() {
            SculkShriekerBlockEntity.this.setChanged();
        }
        
        @Override
        public boolean requiresAdjacentChunksToBeTicking() {
            return true;
        }
    }
}
