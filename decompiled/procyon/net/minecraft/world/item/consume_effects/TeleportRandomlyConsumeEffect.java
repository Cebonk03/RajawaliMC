// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.consume_effects;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.sounds.SoundEvent;
import java.util.Optional;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

record TeleportRandomlyConsumeEffect(float diameter) implements ConsumeEffect {
    private static final float DEFAULT_DIAMETER = 16.0f;
    public static final MapCodec<TeleportRandomlyConsumeEffect> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, TeleportRandomlyConsumeEffect> STREAM_CODEC;
    
    public TeleportRandomlyConsumeEffect {
        this(16.0f);
    }
    
    @Override
    public Type<TeleportRandomlyConsumeEffect> getType() {
        return Type.TELEPORT_RANDOMLY;
    }
    
    @Override
    public boolean apply(final Level level, final ItemStack stack, final LivingEntity entity) {
        boolean flag = false;
        for (int i = 0; i < 16; ++i) {
            final double d = entity.getX() + (entity.getRandom().nextDouble() - 0.5) * this.diameter;
            final double d2 = Mth.clamp(entity.getY() + (entity.getRandom().nextDouble() - 0.5) * this.diameter, level.getMinY(), level.getMinY() + ((ServerLevel)level).getLogicalHeight() - 1);
            final double d3 = entity.getZ() + (entity.getRandom().nextDouble() - 0.5) * this.diameter;
            if (entity.isPassenger()) {
                entity.stopRiding();
            }
            final Vec3 vec3 = entity.position();
            final Optional<Boolean> status = entity.randomTeleport(d, d2, d3, true, PlayerTeleportEvent.TeleportCause.CONSUMABLE_EFFECT);
            if (status.isEmpty()) {
                break;
            }
            if (status.get()) {
                level.gameEvent(GameEvent.TELEPORT, vec3, GameEvent.Context.of(entity));
                SoundEvent soundEvent;
                SoundSource soundSource;
                if (entity instanceof Fox) {
                    soundEvent = SoundEvents.FOX_TELEPORT;
                    soundSource = SoundSource.NEUTRAL;
                }
                else {
                    soundEvent = SoundEvents.CHORUS_FRUIT_TELEPORT;
                    soundSource = SoundSource.PLAYERS;
                }
                level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), soundEvent, soundSource);
                entity.resetFallDistance();
                flag = true;
                break;
            }
        }
        if (flag && entity instanceof Player) {
            final Player player = (Player)entity;
            player.resetCurrentImpulseContext();
        }
        return flag;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("diameter", 16.0f).forGetter(TeleportRandomlyConsumeEffect::diameter)).apply(instance, TeleportRandomlyConsumeEffect::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, TeleportRandomlyConsumeEffect::diameter, TeleportRandomlyConsumeEffect::new);
    }
}
