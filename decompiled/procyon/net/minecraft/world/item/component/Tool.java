// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import com.mojang.datafixers.util.Function3;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderSet;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.List;

record Tool(List<Rule> rules, float defaultMiningSpeed, int damagePerBlock, boolean canDestroyBlocksInCreative) {
    public static final Codec<Tool> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Tool> STREAM_CODEC;
    
    public float getMiningSpeed(final BlockState state) {
        for (final Rule rule : this.rules) {
            if (rule.speed.isPresent() && state.is(rule.blocks)) {
                return rule.speed.get();
            }
        }
        return this.defaultMiningSpeed;
    }
    
    public boolean isCorrectForDrops(final BlockState state) {
        for (final Rule rule : this.rules) {
            if (rule.correctForDrops.isPresent() && state.is(rule.blocks)) {
                return rule.correctForDrops.get();
            }
        }
        return false;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Rule.CODEC.listOf().fieldOf("rules").forGetter(Tool::rules), Codec.FLOAT.optionalFieldOf("default_mining_speed", 1.0f).forGetter(Tool::defaultMiningSpeed), ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("damage_per_block", 1).forGetter(Tool::damagePerBlock), Codec.BOOL.optionalFieldOf("can_destroy_blocks_in_creative", true).forGetter(Tool::canDestroyBlocksInCreative)).apply(instance, Tool::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, List>)Rule.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, Rule, T1>)ByteBufCodecs.list()), Tool::rules, (StreamCodec<? super RegistryFriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, Tool::defaultMiningSpeed, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, Tool::damagePerBlock, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, Tool::canDestroyBlocksInCreative, Tool::new);
    }
    
    record Rule(HolderSet<Block> blocks, Optional<Float> speed, Optional<Boolean> correctForDrops) {
        public static final Codec<Rule> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, Rule> STREAM_CODEC;
        
        public static Rule minesAndDrops(final HolderSet<Block> blocks, final float speed) {
            return new Rule(blocks, Optional.of(speed), Optional.of(true));
        }
        
        public static Rule deniesDrops(final HolderSet<Block> blocks) {
            return new Rule(blocks, Optional.empty(), Optional.of(false));
        }
        
        public static Rule overrideSpeed(final HolderSet<Block> blocks, final float speed) {
            return new Rule(blocks, Optional.of(speed), Optional.empty());
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.BLOCK).fieldOf("blocks").forGetter(Rule::blocks), ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("speed").forGetter(Rule::speed), Codec.BOOL.optionalFieldOf("correct_for_drops").forGetter(Rule::correctForDrops)).apply(instance, Rule::new));
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, HolderSet<Object>>)ByteBufCodecs.holderSet((ResourceKey<? extends Registry<Object>>)Registries.BLOCK), Rule::blocks, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)ByteBufCodecs.FLOAT.apply(ByteBufCodecs::optional), Rule::speed, (StreamCodec<? super RegistryFriendlyByteBuf, Optional>)ByteBufCodecs.BOOL.apply(ByteBufCodecs::optional), Rule::correctForDrops, Rule::new);
        }
    }
}
