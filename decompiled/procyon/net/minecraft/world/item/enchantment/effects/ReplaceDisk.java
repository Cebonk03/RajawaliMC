// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import java.util.function.BiPredicate;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.Mth;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.enchantment.LevelBasedValue;

record ReplaceDisk(LevelBasedValue radius, LevelBasedValue height, Vec3i offset, Optional<BlockPredicate> predicate, BlockStateProvider blockState, Optional<Holder<GameEvent>> triggerGameEvent) implements EnchantmentEntityEffect {
    public static final MapCodec<ReplaceDisk> CODEC;
    
    @Override
    public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 origin) {
        final BlockPos blockPos = BlockPos.containing(origin).offset(this.offset);
        final RandomSource random = entity.getRandom();
        final int i = (int)this.radius.calculate(enchantmentLevel);
        final int i2 = (int)this.height.calculate(enchantmentLevel);
        for (final BlockPos blockPos2 : BlockPos.betweenClosed(blockPos.offset(-i, 0, -i), blockPos.offset(i, Math.min(i2 - 1, 0), i))) {
            if (blockPos2.distToCenterSqr(origin.x(), blockPos2.getY() + 0.5, origin.z()) < Mth.square(i) && this.predicate.map(predicate -> ((BiPredicate<ServerLevel, BlockPos>)predicate).test(level, blockPos1)).orElse(true) && CraftEventFactory.handleBlockFormEvent(level, blockPos2, this.blockState.getState(random, blockPos2), 3, entity, true)) {
                this.triggerGameEvent.ifPresent(event -> level.gameEvent(entity, event, blockPos1));
            }
        }
    }
    
    @Override
    public MapCodec<ReplaceDisk> codec() {
        return ReplaceDisk.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(LevelBasedValue.CODEC.fieldOf("radius").forGetter(ReplaceDisk::radius), LevelBasedValue.CODEC.fieldOf("height").forGetter(ReplaceDisk::height), Vec3i.CODEC.optionalFieldOf("offset", Vec3i.ZERO).forGetter(ReplaceDisk::offset), BlockPredicate.CODEC.optionalFieldOf("predicate").forGetter(ReplaceDisk::predicate), BlockStateProvider.CODEC.fieldOf("block_state").forGetter(ReplaceDisk::blockState), GameEvent.CODEC.optionalFieldOf("trigger_game_event").forGetter(ReplaceDisk::triggerGameEvent)).apply(instance, ReplaceDisk::new));
    }
}
