// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.syncher;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.VarInt;
import net.minecraft.core.IdMap;
import net.minecraft.world.level.block.Block;
import io.papermc.paper.util.SafeAutoClosable;
import io.papermc.paper.util.sanitizer.ItemObfuscationSession;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.component.ResolvableProfile;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import net.minecraft.world.entity.animal.golem.CopperGolemState;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.animal.nautilus.ZombieNautilusVariant;
import net.minecraft.world.entity.animal.pig.PigVariant;
import net.minecraft.world.entity.animal.frog.FrogVariant;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import net.minecraft.world.entity.animal.cow.CowVariant;
import net.minecraft.world.entity.animal.chicken.ChickenVariant;
import net.minecraft.world.entity.animal.feline.CatVariant;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Pose;
import java.util.OptionalInt;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Rotations;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CrudeIncrementalIntIdentityHashBiMap;

public class EntityDataSerializers
{
    private static final CrudeIncrementalIntIdentityHashBiMap<EntityDataSerializer<?>> SERIALIZERS;
    public static final EntityDataSerializer<Byte> BYTE;
    public static final EntityDataSerializer<Integer> INT;
    public static final EntityDataSerializer<Long> LONG;
    public static final EntityDataSerializer<Float> FLOAT;
    public static final EntityDataSerializer<String> STRING;
    public static final EntityDataSerializer<Component> COMPONENT;
    public static final EntityDataSerializer<Optional<Component>> OPTIONAL_COMPONENT;
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStack> OVERSIZED_ITEM_CODEC;
    public static final EntityDataSerializer<ItemStack> ITEM_STACK;
    public static final EntityDataSerializer<BlockState> BLOCK_STATE;
    private static final StreamCodec<ByteBuf, Optional<BlockState>> OPTIONAL_BLOCK_STATE_CODEC;
    public static final EntityDataSerializer<Optional<BlockState>> OPTIONAL_BLOCK_STATE;
    public static final EntityDataSerializer<Boolean> BOOLEAN;
    public static final EntityDataSerializer<ParticleOptions> PARTICLE;
    public static final EntityDataSerializer<List<ParticleOptions>> PARTICLES;
    public static final EntityDataSerializer<Rotations> ROTATIONS;
    public static final EntityDataSerializer<BlockPos> BLOCK_POS;
    public static final EntityDataSerializer<Optional<BlockPos>> OPTIONAL_BLOCK_POS;
    public static final EntityDataSerializer<Direction> DIRECTION;
    public static final EntityDataSerializer<Optional<EntityReference<LivingEntity>>> OPTIONAL_LIVING_ENTITY_REFERENCE;
    public static final EntityDataSerializer<Optional<GlobalPos>> OPTIONAL_GLOBAL_POS;
    public static final EntityDataSerializer<VillagerData> VILLAGER_DATA;
    private static final StreamCodec<ByteBuf, OptionalInt> OPTIONAL_UNSIGNED_INT_CODEC;
    public static final EntityDataSerializer<OptionalInt> OPTIONAL_UNSIGNED_INT;
    public static final EntityDataSerializer<Pose> POSE;
    public static final EntityDataSerializer<Holder<CatVariant>> CAT_VARIANT;
    public static final EntityDataSerializer<Holder<ChickenVariant>> CHICKEN_VARIANT;
    public static final EntityDataSerializer<Holder<CowVariant>> COW_VARIANT;
    public static final EntityDataSerializer<Holder<WolfVariant>> WOLF_VARIANT;
    public static final EntityDataSerializer<Holder<WolfSoundVariant>> WOLF_SOUND_VARIANT;
    public static final EntityDataSerializer<Holder<FrogVariant>> FROG_VARIANT;
    public static final EntityDataSerializer<Holder<PigVariant>> PIG_VARIANT;
    public static final EntityDataSerializer<Holder<ZombieNautilusVariant>> ZOMBIE_NAUTILUS_VARIANT;
    public static final EntityDataSerializer<Holder<PaintingVariant>> PAINTING_VARIANT;
    public static final EntityDataSerializer<Armadillo.ArmadilloState> ARMADILLO_STATE;
    public static final EntityDataSerializer<Sniffer.State> SNIFFER_STATE;
    public static final EntityDataSerializer<WeatheringCopper.WeatherState> WEATHERING_COPPER_STATE;
    public static final EntityDataSerializer<CopperGolemState> COPPER_GOLEM_STATE;
    public static final EntityDataSerializer<Vector3fc> VECTOR3;
    public static final EntityDataSerializer<Quaternionfc> QUATERNION;
    public static final EntityDataSerializer<ResolvableProfile> RESOLVABLE_PROFILE;
    public static final EntityDataSerializer<HumanoidArm> HUMANOID_ARM;
    
    public static void registerSerializer(final EntityDataSerializer<?> serializer) {
        EntityDataSerializers.SERIALIZERS.add(serializer);
    }
    
    public static EntityDataSerializer<?> getSerializer(final int id) {
        return EntityDataSerializers.SERIALIZERS.byId(id);
    }
    
    public static int getSerializedId(final EntityDataSerializer<?> serializer) {
        return EntityDataSerializers.SERIALIZERS.getId(serializer);
    }
    
    private EntityDataSerializers() {
    }
    
    static {
        SERIALIZERS = CrudeIncrementalIntIdentityHashBiMap.create(16);
        BYTE = EntityDataSerializer.forValueType(ByteBufCodecs.BYTE);
        INT = EntityDataSerializer.forValueType(ByteBufCodecs.VAR_INT);
        LONG = EntityDataSerializer.forValueType(ByteBufCodecs.VAR_LONG);
        FLOAT = EntityDataSerializer.forValueType(ByteBufCodecs.FLOAT);
        STRING = EntityDataSerializer.forValueType(ByteBufCodecs.STRING_UTF8);
        COMPONENT = EntityDataSerializer.forValueType(ComponentSerialization.TRUSTED_STREAM_CODEC);
        OPTIONAL_COMPONENT = EntityDataSerializer.forValueType(ComponentSerialization.TRUSTED_OPTIONAL_STREAM_CODEC);
        OVERSIZED_ITEM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, ItemStack>() {
            @Override
            public ItemStack decode(final RegistryFriendlyByteBuf buffer) {
                return ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final ItemStack value) {
                try (final SafeAutoClosable ignored = ItemObfuscationSession.withContext(c -> c.level(ItemObfuscationSession.ObfuscationLevel.OVERSIZED))) {
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, value);
                }
            }
        };
        ITEM_STACK = new EntityDataSerializer<ItemStack>() {
            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, ItemStack> codec() {
                return EntityDataSerializers.OVERSIZED_ITEM_CODEC;
            }
            
            @Override
            public ItemStack copy(final ItemStack value) {
                return value.copy();
            }
        };
        BLOCK_STATE = EntityDataSerializer.forValueType((StreamCodec<? super RegistryFriendlyByteBuf, BlockState>)ByteBufCodecs.idMapper((IdMap<T>)Block.BLOCK_STATE_REGISTRY));
        OPTIONAL_BLOCK_STATE_CODEC = new StreamCodec<ByteBuf, Optional<BlockState>>() {
            @Override
            public void encode(final ByteBuf buffer, final Optional<BlockState> value) {
                if (value.isPresent()) {
                    VarInt.write(buffer, Block.getId(value.get()));
                }
                else {
                    VarInt.write(buffer, 0);
                }
            }
            
            @Override
            public Optional<BlockState> decode(final ByteBuf buffer) {
                final int i = VarInt.read(buffer);
                return (i == 0) ? Optional.empty() : Optional.of(Block.stateById(i));
            }
        };
        OPTIONAL_BLOCK_STATE = EntityDataSerializer.forValueType(EntityDataSerializers.OPTIONAL_BLOCK_STATE_CODEC);
        BOOLEAN = EntityDataSerializer.forValueType(ByteBufCodecs.BOOL);
        PARTICLE = EntityDataSerializer.forValueType(ParticleTypes.STREAM_CODEC);
        PARTICLES = EntityDataSerializer.forValueType((StreamCodec<? super RegistryFriendlyByteBuf, List<ParticleOptions>>)ParticleTypes.STREAM_CODEC.apply((StreamCodec.CodecOperation<RegistryFriendlyByteBuf, ParticleOptions, T>)ByteBufCodecs.list()));
        ROTATIONS = EntityDataSerializer.forValueType(Rotations.STREAM_CODEC);
        BLOCK_POS = EntityDataSerializer.forValueType(BlockPos.STREAM_CODEC);
        OPTIONAL_BLOCK_POS = EntityDataSerializer.forValueType((StreamCodec<? super RegistryFriendlyByteBuf, Optional<BlockPos>>)BlockPos.STREAM_CODEC.apply(ByteBufCodecs::optional));
        DIRECTION = EntityDataSerializer.forValueType(Direction.STREAM_CODEC);
        OPTIONAL_LIVING_ENTITY_REFERENCE = EntityDataSerializer.forValueType((StreamCodec<? super RegistryFriendlyByteBuf, Optional<EntityReference<LivingEntity>>>)EntityReference.streamCodec().apply(ByteBufCodecs::optional));
        OPTIONAL_GLOBAL_POS = EntityDataSerializer.forValueType((StreamCodec<? super RegistryFriendlyByteBuf, Optional<GlobalPos>>)GlobalPos.STREAM_CODEC.apply(ByteBufCodecs::optional));
        VILLAGER_DATA = EntityDataSerializer.forValueType(VillagerData.STREAM_CODEC);
        OPTIONAL_UNSIGNED_INT_CODEC = new StreamCodec<ByteBuf, OptionalInt>() {
            @Override
            public OptionalInt decode(final ByteBuf buffer) {
                final int i = VarInt.read(buffer);
                return (i == 0) ? OptionalInt.empty() : OptionalInt.of(i - 1);
            }
            
            @Override
            public void encode(final ByteBuf buffer, final OptionalInt value) {
                VarInt.write(buffer, value.orElse(-1) + 1);
            }
        };
        OPTIONAL_UNSIGNED_INT = EntityDataSerializer.forValueType(EntityDataSerializers.OPTIONAL_UNSIGNED_INT_CODEC);
        POSE = EntityDataSerializer.forValueType(Pose.STREAM_CODEC);
        CAT_VARIANT = EntityDataSerializer.forValueType(CatVariant.STREAM_CODEC);
        CHICKEN_VARIANT = EntityDataSerializer.forValueType(ChickenVariant.STREAM_CODEC);
        COW_VARIANT = EntityDataSerializer.forValueType(CowVariant.STREAM_CODEC);
        WOLF_VARIANT = EntityDataSerializer.forValueType(WolfVariant.STREAM_CODEC);
        WOLF_SOUND_VARIANT = EntityDataSerializer.forValueType(WolfSoundVariant.STREAM_CODEC);
        FROG_VARIANT = EntityDataSerializer.forValueType(FrogVariant.STREAM_CODEC);
        PIG_VARIANT = EntityDataSerializer.forValueType(PigVariant.STREAM_CODEC);
        ZOMBIE_NAUTILUS_VARIANT = EntityDataSerializer.forValueType(ZombieNautilusVariant.STREAM_CODEC);
        PAINTING_VARIANT = EntityDataSerializer.forValueType(PaintingVariant.STREAM_CODEC);
        ARMADILLO_STATE = EntityDataSerializer.forValueType(Armadillo.ArmadilloState.STREAM_CODEC);
        SNIFFER_STATE = EntityDataSerializer.forValueType(Sniffer.State.STREAM_CODEC);
        WEATHERING_COPPER_STATE = EntityDataSerializer.forValueType(WeatheringCopper.WeatherState.STREAM_CODEC);
        COPPER_GOLEM_STATE = EntityDataSerializer.forValueType(CopperGolemState.STREAM_CODEC);
        VECTOR3 = EntityDataSerializer.forValueType(ByteBufCodecs.VECTOR3F);
        QUATERNION = EntityDataSerializer.forValueType(ByteBufCodecs.QUATERNIONF);
        RESOLVABLE_PROFILE = EntityDataSerializer.forValueType(ResolvableProfile.STREAM_CODEC);
        HUMANOID_ARM = EntityDataSerializer.forValueType(HumanoidArm.STREAM_CODEC);
        registerSerializer(EntityDataSerializers.BYTE);
        registerSerializer(EntityDataSerializers.INT);
        registerSerializer(EntityDataSerializers.LONG);
        registerSerializer(EntityDataSerializers.FLOAT);
        registerSerializer(EntityDataSerializers.STRING);
        registerSerializer(EntityDataSerializers.COMPONENT);
        registerSerializer(EntityDataSerializers.OPTIONAL_COMPONENT);
        registerSerializer(EntityDataSerializers.ITEM_STACK);
        registerSerializer(EntityDataSerializers.BOOLEAN);
        registerSerializer(EntityDataSerializers.ROTATIONS);
        registerSerializer(EntityDataSerializers.BLOCK_POS);
        registerSerializer(EntityDataSerializers.OPTIONAL_BLOCK_POS);
        registerSerializer(EntityDataSerializers.DIRECTION);
        registerSerializer(EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
        registerSerializer(EntityDataSerializers.BLOCK_STATE);
        registerSerializer(EntityDataSerializers.OPTIONAL_BLOCK_STATE);
        registerSerializer(EntityDataSerializers.PARTICLE);
        registerSerializer(EntityDataSerializers.PARTICLES);
        registerSerializer(EntityDataSerializers.VILLAGER_DATA);
        registerSerializer(EntityDataSerializers.OPTIONAL_UNSIGNED_INT);
        registerSerializer(EntityDataSerializers.POSE);
        registerSerializer(EntityDataSerializers.CAT_VARIANT);
        registerSerializer(EntityDataSerializers.COW_VARIANT);
        registerSerializer(EntityDataSerializers.WOLF_VARIANT);
        registerSerializer(EntityDataSerializers.WOLF_SOUND_VARIANT);
        registerSerializer(EntityDataSerializers.FROG_VARIANT);
        registerSerializer(EntityDataSerializers.PIG_VARIANT);
        registerSerializer(EntityDataSerializers.CHICKEN_VARIANT);
        registerSerializer(EntityDataSerializers.ZOMBIE_NAUTILUS_VARIANT);
        registerSerializer(EntityDataSerializers.OPTIONAL_GLOBAL_POS);
        registerSerializer(EntityDataSerializers.PAINTING_VARIANT);
        registerSerializer(EntityDataSerializers.SNIFFER_STATE);
        registerSerializer(EntityDataSerializers.ARMADILLO_STATE);
        registerSerializer(EntityDataSerializers.COPPER_GOLEM_STATE);
        registerSerializer(EntityDataSerializers.WEATHERING_COPPER_STATE);
        registerSerializer(EntityDataSerializers.VECTOR3);
        registerSerializer(EntityDataSerializers.QUATERNION);
        registerSerializer(EntityDataSerializers.RESOLVABLE_PROFILE);
        registerSerializer(EntityDataSerializers.HUMANOID_ARM);
    }
}
