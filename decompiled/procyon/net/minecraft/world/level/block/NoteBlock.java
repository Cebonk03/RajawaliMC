// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.resources.Identifier;
import org.bukkit.event.block.NotePlayEvent;
import net.minecraft.sounds.SoundSource;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class NoteBlock extends Block
{
    public static final MapCodec<NoteBlock> CODEC;
    public static final EnumProperty<NoteBlockInstrument> INSTRUMENT;
    public static final BooleanProperty POWERED;
    public static final IntegerProperty NOTE;
    public static final int NOTE_VOLUME = 3;
    
    public MapCodec<NoteBlock> codec() {
        return NoteBlock.CODEC;
    }
    
    public NoteBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(NoteBlock.INSTRUMENT, NoteBlockInstrument.HARP)).setValue((Property<Comparable>)NoteBlock.NOTE, 0)).setValue((Property<Comparable>)NoteBlock.POWERED, false));
    }
    
    private BlockState setInstrument(final LevelReader level, final BlockPos pos, final BlockState state) {
        final NoteBlockInstrument noteBlockInstrument = level.getBlockState(pos.above()).instrument();
        if (noteBlockInstrument.worksAboveNoteBlock()) {
            return ((StateHolder<O, BlockState>)state).setValue(NoteBlock.INSTRUMENT, noteBlockInstrument);
        }
        final NoteBlockInstrument noteBlockInstrument2 = level.getBlockState(pos.below()).instrument();
        final NoteBlockInstrument noteBlockInstrument3 = noteBlockInstrument2.worksAboveNoteBlock() ? NoteBlockInstrument.HARP : noteBlockInstrument2;
        return ((StateHolder<O, BlockState>)state).setValue(NoteBlock.INSTRUMENT, noteBlockInstrument3);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        if (GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) {
            return this.defaultBlockState();
        }
        return this.setInstrument(context.getLevel(), context.getClickedPos(), this.defaultBlockState());
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) {
            return state;
        }
        final boolean flag = direction.getAxis() == Direction.Axis.Y;
        return flag ? this.setInstrument(level, pos, state) : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected void neighborChanged(BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) {
            return;
        }
        final boolean hasNeighborSignal = level.hasNeighborSignal(pos);
        if (hasNeighborSignal != state.getValue((Property<Boolean>)NoteBlock.POWERED)) {
            if (hasNeighborSignal) {
                this.playNote(null, state, level, pos);
                state = level.getBlockState(pos);
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)NoteBlock.POWERED, hasNeighborSignal), 3);
        }
    }
    
    private void playNote(final Entity entity, final BlockState state, final Level level, final BlockPos pos) {
        if (state.getValue(NoteBlock.INSTRUMENT).worksAboveNoteBlock() || level.getBlockState(pos.above()).isAir()) {
            level.blockEvent(pos, this, 0, 0);
            level.gameEvent(entity, GameEvent.NOTE_BLOCK_PLAY, pos);
        }
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        return (stack.is(ItemTags.NOTE_BLOCK_TOP_INSTRUMENTS) && hitResult.getDirection() == Direction.UP) ? InteractionResult.PASS : super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
    
    @Override
    protected InteractionResult useWithoutItem(BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            if (!GlobalConfiguration.get().blockUpdates.disableNoteblockUpdates) {
                state = ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)NoteBlock.NOTE);
            }
            level.setBlock(pos, state, 3);
            this.playNote(player, state, level, pos);
            player.awardStat(Stats.TUNE_NOTEBLOCK);
        }
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void attack(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        if (!level.isClientSide()) {
            this.playNote(player, state, level, pos);
            player.awardStat(Stats.PLAY_NOTEBLOCK);
        }
    }
    
    public static float getPitchFromNote(final int note) {
        return (float)Math.pow(2.0, (note - 12) / 12.0);
    }
    
    @Override
    protected boolean triggerEvent(final BlockState state, final Level level, final BlockPos pos, final int id, final int param) {
        final NoteBlockInstrument noteBlockInstrument = state.getValue(NoteBlock.INSTRUMENT);
        final NotePlayEvent event = CraftEventFactory.callNotePlayEvent(level, pos, noteBlockInstrument, state.getValue((Property<Integer>)NoteBlock.NOTE));
        if (event.isCancelled()) {
            return false;
        }
        float pitchFromNote;
        if (noteBlockInstrument.isTunable()) {
            final int noteValue = event.getNote().getId();
            pitchFromNote = getPitchFromNote(noteValue);
            level.addParticle(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, noteValue / 24.0, 0.0, 0.0);
        }
        else {
            pitchFromNote = 1.0f;
        }
        Holder<SoundEvent> holder;
        if (noteBlockInstrument.hasCustomSound()) {
            final Identifier customSoundId = this.getCustomSoundId(level, pos);
            if (customSoundId == null) {
                return false;
            }
            holder = Holder.direct(SoundEvent.createVariableRangeEvent(customSoundId));
        }
        else {
            holder = CraftBlockData.toNMS(event.getInstrument(), NoteBlockInstrument.class).getSoundEvent();
        }
        level.playSeededSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, holder, SoundSource.RECORDS, 3.0f, pitchFromNote, level.random.nextLong());
        return true;
    }
    
    private Identifier getCustomSoundId(final Level level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos.above());
        Identifier noteBlockSound;
        if (blockEntity instanceof final SkullBlockEntity skullBlockEntity) {
            noteBlockSound = skullBlockEntity.getNoteBlockSound();
        }
        else {
            noteBlockSound = null;
        }
        return noteBlockSound;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NoteBlock.INSTRUMENT, NoteBlock.POWERED, NoteBlock.NOTE);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(NoteBlock::new);
        INSTRUMENT = BlockStateProperties.NOTEBLOCK_INSTRUMENT;
        POWERED = BlockStateProperties.POWERED;
        NOTE = BlockStateProperties.NOTE;
    }
}
