// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.component.BlockItemStateProperties;

record SetBlockProperties(BlockItemStateProperties properties, Vec3i offset, Optional<Holder<GameEvent>> triggerGameEvent) implements EnchantmentEntityEffect {
    public static final MapCodec<SetBlockProperties> CODEC;
    
    public SetBlockProperties(final BlockItemStateProperties properties) {
        this(properties, Vec3i.ZERO, (Optional<Holder<GameEvent>>)Optional.of(GameEvent.BLOCK_CHANGE));
    }
    
    @Override
    public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 origin) {
        final BlockPos blockPos = BlockPos.containing(origin).offset(this.offset);
        final BlockState blockState = entity.level().getBlockState(blockPos);
        final BlockState blockState2 = this.properties.apply(blockState);
        if (blockState != blockState2 && entity.level().setBlock(blockPos, blockState2, 3)) {
            this.triggerGameEvent.ifPresent(gameEvent -> level.gameEvent(entity, gameEvent, blockPos));
        }
    }
    
    @Override
    public MapCodec<SetBlockProperties> codec() {
        return SetBlockProperties.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockItemStateProperties.CODEC.fieldOf("properties").forGetter(SetBlockProperties::properties), Vec3i.CODEC.optionalFieldOf("offset", Vec3i.ZERO).forGetter(SetBlockProperties::offset), GameEvent.CODEC.optionalFieldOf("trigger_game_event").forGetter(SetBlockProperties::triggerGameEvent)).apply(instance, SetBlockProperties::new));
    }
}
