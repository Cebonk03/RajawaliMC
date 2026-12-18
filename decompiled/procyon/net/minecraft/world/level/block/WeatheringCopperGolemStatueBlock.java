// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.item.Items;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;

public class WeatheringCopperGolemStatueBlock extends CopperGolemStatueBlock implements WeatheringCopper
{
    public static final MapCodec<WeatheringCopperGolemStatueBlock> CODEC;
    
    @Override
    public MapCodec<WeatheringCopperGolemStatueBlock> codec() {
        return WeatheringCopperGolemStatueBlock.CODEC;
    }
    
    public WeatheringCopperGolemStatueBlock(final WeatherState weatheringState, final Properties properties) {
        super(weatheringState, properties);
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return WeatheringCopper.getNext(state.getBlock()).isPresent();
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        this.changeOverTime(state, level, pos, random);
    }
    
    @Override
    public WeatherState getAge() {
        return this.getWeatheringState();
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final CopperGolemStatueBlockEntity copperGolemStatueBlockEntity) {
            if (!stack.is(ItemTags.AXES)) {
                if (stack.is(Items.HONEYCOMB)) {
                    return InteractionResult.PASS;
                }
                return this.updatePose(level, state, pos, player);
            }
            else if (this.getAge().equals(WeatherState.UNAFFECTED)) {
                final CopperGolem copperGolem = copperGolemStatueBlockEntity.removeStatue(state);
                if (copperGolem != null) {
                    final BlockState newState = level.getFluidState(pos).createLegacyBlock();
                    if (!CraftEventFactory.callEntityChangeBlockEvent(player, pos, newState)) {
                        return InteractionResult.PASS;
                    }
                    stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                    level.addFreshEntity(copperGolem, CreatureSpawnEvent.SpawnReason.REANIMATE);
                    level.setBlock(pos, newState, 3);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(WeatherState.CODEC.fieldOf("weathering_state").forGetter(ChangeOverTimeBlock::getAge), BlockBehaviour.propertiesCodec()).apply(instance, WeatheringCopperGolemStatueBlock::new));
    }
}
