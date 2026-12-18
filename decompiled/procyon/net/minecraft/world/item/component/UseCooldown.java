// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import java.util.Optional;

record UseCooldown(float seconds, Optional<Identifier> cooldownGroup) {
    public static final Codec<UseCooldown> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, UseCooldown> STREAM_CODEC;
    
    public UseCooldown(final float seconds) {
        this(seconds, Optional.empty());
    }
    
    public int ticks() {
        return (int)(this.seconds * 20.0f);
    }
    
    public void apply(final ItemStack stack, final LivingEntity entity) {
        if (entity instanceof final Player player) {
            player.getCooldowns().addCooldown(stack, this.ticks());
        }
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.POSITIVE_FLOAT.fieldOf("seconds").forGetter(UseCooldown::seconds), Identifier.CODEC.optionalFieldOf("cooldown_group").forGetter(UseCooldown::cooldownGroup)).apply(instance, UseCooldown::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, UseCooldown::seconds, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)Identifier.STREAM_CODEC.apply(ByteBufCodecs::optional), UseCooldown::cooldownGroup, UseCooldown::new);
    }
}
