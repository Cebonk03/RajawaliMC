// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.UUID;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.player.PlayerSignOpenEvent;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.craftbukkit.block.CraftSign;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.chat.CommonComponents;
import java.util.Arrays;
import io.papermc.paper.event.player.PlayerOpenSignEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class SignBlock extends BaseEntityBlock implements SimpleWaterloggedBlock
{
    public static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE;
    private final WoodType type;
    
    protected SignBlock(final WoodType type, final Properties properties) {
        super(properties);
        this.type = type;
    }
    
    @Override
    protected abstract MapCodec<? extends SignBlock> codec();
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)SignBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SignBlock.SHAPE;
    }
    
    @Override
    public boolean isPossibleToRespawnInThis(final BlockState state) {
        return true;
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new SignBlockEntity(pos, state);
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SignBlockEntity)) {
            return InteractionResult.PASS;
        }
        final SignBlockEntity signBlockEntity = (SignBlockEntity)blockEntity;
        final Item item = stack.getItem();
        SignApplicator signApplicator3;
        if (item instanceof final SignApplicator signApplicator4) {
            final SignApplicator signApplicator = signApplicator3 = signApplicator4;
        }
        else {
            signApplicator3 = null;
        }
        final SignApplicator signApplicator2 = signApplicator3;
        final boolean flag = signApplicator2 != null && player.mayBuild();
        if (!(level instanceof ServerLevel)) {
            return (!flag && !signBlockEntity.isWaxed()) ? InteractionResult.CONSUME : InteractionResult.SUCCESS;
        }
        final ServerLevel serverLevel = (ServerLevel)level;
        if (!flag || signBlockEntity.isWaxed() || this.otherPlayerIsEditingSign(player, signBlockEntity)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        final boolean isFacingFrontText = signBlockEntity.isFacingFrontText(player);
        if (signApplicator2.canApplyToSign(signBlockEntity.getText(isFacingFrontText), player) && signApplicator2.tryApplyToSign(serverLevel, signBlockEntity, isFacingFrontText, player)) {
            signBlockEntity.executeClickCommandsIfPresent(serverLevel, player, pos, isFacingFrontText);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, signBlockEntity.getBlockPos(), GameEvent.Context.of(player, signBlockEntity.getBlockState()));
            stack.consume(1, player);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SignBlockEntity)) {
            return InteractionResult.PASS;
        }
        final SignBlockEntity signBlockEntity = (SignBlockEntity)blockEntity;
        if (!(level instanceof ServerLevel)) {
            Util.pauseInIde(new IllegalStateException("Expected to only call this on server"));
            return InteractionResult.CONSUME;
        }
        final ServerLevel serverLevel = (ServerLevel)level;
        final boolean isFacingFrontText = signBlockEntity.isFacingFrontText(player);
        final boolean flag = signBlockEntity.executeClickCommandsIfPresent(serverLevel, player, pos, isFacingFrontText);
        if (signBlockEntity.isWaxed()) {
            serverLevel.playSound(null, signBlockEntity.getBlockPos(), signBlockEntity.getSignInteractionFailedSoundEvent(), SoundSource.BLOCKS);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (flag) {
            return InteractionResult.SUCCESS_SERVER;
        }
        if (!this.otherPlayerIsEditingSign(player, signBlockEntity) && player.mayBuild() && this.hasEditableText(player, signBlockEntity, isFacingFrontText)) {
            this.openTextEdit(player, signBlockEntity, isFacingFrontText, PlayerOpenSignEvent.Cause.INTERACT);
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }
    
    private boolean hasEditableText(final Player player, final SignBlockEntity signEntity, final boolean isFrontText) {
        final SignText text = signEntity.getText(isFrontText);
        return Arrays.stream(text.getMessages(player.isTextFilteringEnabled())).allMatch(line -> line.equals(CommonComponents.EMPTY) || line.getContents() instanceof PlainTextContents);
    }
    
    public abstract float getYRotationDegrees(final BlockState p0);
    
    public Vec3 getSignHitboxCenterPosition(final BlockState state) {
        return new Vec3(0.5, 0.5, 0.5);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)SignBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    public WoodType type() {
        return this.type;
    }
    
    public static WoodType getWoodType(final Block block) {
        WoodType woodType;
        if (block instanceof final SignBlock signBlock) {
            woodType = signBlock.type();
        }
        else {
            woodType = WoodType.OAK;
        }
        return woodType;
    }
    
    @Deprecated
    @DoNotUse
    public void openTextEdit(final Player player, final SignBlockEntity signEntity, final boolean isFrontText) {
        this.openTextEdit(player, signEntity, isFrontText, PlayerOpenSignEvent.Cause.UNKNOWN);
    }
    
    public void openTextEdit(final Player player, final SignBlockEntity signEntity, final boolean isFrontText, final PlayerOpenSignEvent.Cause cause) {
        final org.bukkit.entity.Player bukkitPlayer = (org.bukkit.entity.Player)player.getBukkitEntity();
        final org.bukkit.block.Block bukkitBlock = CraftBlock.at(signEntity.getLevel(), signEntity.getBlockPos());
        final CraftSign<?> bukkitSign = (CraftSign<?>)CraftBlockStates.getBlockState(bukkitBlock);
        final PlayerOpenSignEvent event = new PlayerOpenSignEvent(bukkitPlayer, bukkitSign, isFrontText ? Side.FRONT : Side.BACK, cause);
        if (!event.callEvent()) {
            return;
        }
        if (PlayerSignOpenEvent.getHandlerList().getRegisteredListeners().length > 0) {
            final PlayerSignOpenEvent.Cause legacyCause = switch (cause) {
                default -> throw new MatchException(null, null);
                case PLACE -> PlayerSignOpenEvent.Cause.PLACE;
                case PLUGIN -> PlayerSignOpenEvent.Cause.PLUGIN;
                case INTERACT -> PlayerSignOpenEvent.Cause.INTERACT;
                case UNKNOWN -> PlayerSignOpenEvent.Cause.UNKNOWN;
            };
            if (!CraftEventFactory.callPlayerSignOpenEvent(player, signEntity, isFrontText, legacyCause)) {
                return;
            }
        }
        signEntity.setAllowedPlayerEditor(player.getUUID());
        player.openTextEdit(signEntity, isFrontText);
    }
    
    private boolean otherPlayerIsEditingSign(final Player player, final SignBlockEntity signEntity) {
        final UUID playerWhoMayEdit = signEntity.getPlayerWhoMayEdit();
        return playerWhoMayEdit != null && !playerWhoMayEdit.equals(player.getUUID());
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return null;
    }
    
    static {
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE = Block.column(8.0, 0.0, 16.0);
    }
}
