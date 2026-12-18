// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.UUID;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.nbt.Tag;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import org.slf4j.Logger;

public final class TypedEntityData<IdType> implements TooltipProvider
{
    private static final Logger LOGGER;
    private static final String TYPE_TAG = "id";
    final IdType type;
    final CompoundTag tag;
    
    public static <T> Codec<TypedEntityData<T>> codec(final Codec<T> idCodec) {
        return new Codec<TypedEntityData<T>>() {
            @Override
            public <V> DataResult<Pair<TypedEntityData<T>, V>> decode(final DynamicOps<V> ops, final V input) {
                return CustomData.COMPOUND_TAG_CODEC.decode(ops, input).flatMap(pair -> {
                    final Object val$idCodec = idCodec;
                    final CompoundTag compoundTag = pair.getFirst().copy();
                    final Tag tag = compoundTag.remove("id");
                    return (tag == null) ? DataResult.error(() -> "Expected 'id' field in " + String.valueOf(input)) : idCodec.parse(asNbtOps((DynamicOps<Object>)ops), tag).map(object1 -> Pair.of(new TypedEntityData(object1, compoundTag), pair.getSecond()));
                });
            }
            
            @Override
            public <V> DataResult<V> encode(final TypedEntityData<T> input, final DynamicOps<V> ops, final V prefix) {
                return idCodec.encodeStart(asNbtOps(ops), input.type).flatMap(tag -> {
                    final CompoundTag compoundTag = input.tag.copy();
                    compoundTag.put("id", tag);
                    return CustomData.COMPOUND_TAG_CODEC.encode(compoundTag, ops, prefix);
                });
            }
            
            private static <T> DynamicOps<Tag> asNbtOps(final DynamicOps<T> ops) {
                Object o;
                if (ops instanceof final RegistryOps registryOps2) {
                    final RegistryOps<T> registryOps = registryOps2;
                    o = registryOps.withParent((DynamicOps<Object>)NbtOps.INSTANCE);
                }
                else {
                    o = NbtOps.INSTANCE;
                }
                return (DynamicOps<Tag>)o;
            }
        };
    }
    
    public static <B extends ByteBuf, T> StreamCodec<B, TypedEntityData<T>> streamCodec(final StreamCodec<B, T> idCodec) {
        return (StreamCodec<B, TypedEntityData<T>>)StreamCodec.composite((StreamCodec<? super B, T>)idCodec, TypedEntityData::type, (StreamCodec<? super B, CompoundTag>)ByteBufCodecs.COMPOUND_TAG, TypedEntityData::tag, TypedEntityData::new);
    }
    
    TypedEntityData(final IdType type, final CompoundTag tag) {
        this.type = type;
        this.tag = stripId(tag);
    }
    
    public static <IdType> TypedEntityData<IdType> decode(final Codec<IdType> idTypeCodec, final CompoundTag tag) {
        return (TypedEntityData)codec(idTypeCodec).decode((DynamicOps<CompoundTag>)NbtOps.INSTANCE, tag).result().orElseThrow().getFirst();
    }
    
    public static TypedEntityData<EntityType<?>> decodeEntity(final CompoundTag tag) {
        return decode(EntityType.CODEC, tag);
    }
    
    public static TypedEntityData<BlockEntityType<?>> decodeBlockEntity(final CompoundTag tag) {
        return decode(BuiltInRegistries.BLOCK_ENTITY_TYPE.byNameCodec(), tag);
    }
    
    public CompoundTag copyTagWithEntityId() {
        final CompoundTag tag = this.tag.copy();
        tag.putString("id", EntityType.getKey((EntityType<?>)this.type).toString());
        return tag;
    }
    
    public CompoundTag copyTagWithBlockEntityId() {
        final CompoundTag tag = this.tag.copy();
        tag.putString("id", BlockEntityType.getKey((BlockEntityType<?>)this.type).toString());
        return tag;
    }
    
    public static <T> TypedEntityData<T> of(final T type, final CompoundTag tag) {
        return new TypedEntityData<T>(type, tag);
    }
    
    private static CompoundTag stripId(final CompoundTag tag) {
        if (tag.contains("id")) {
            final CompoundTag compoundTag = tag.copy();
            compoundTag.remove("id");
            return compoundTag;
        }
        return tag;
    }
    
    public IdType type() {
        return this.type;
    }
    
    public boolean contains(final String key) {
        return this.tag.contains(key);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other != this) {
            if (other instanceof TypedEntityData) {
                final TypedEntityData<?> typedEntityData = (TypedEntityData<?>)other;
                if (this.type == typedEntityData.type && this.tag.equals(typedEntityData.tag)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return 31 * this.type.hashCode() + this.tag.hashCode();
    }
    
    @Override
    public String toString() {
        return String.valueOf(this.type) + " " + String.valueOf(this.tag);
    }
    
    public void loadInto(final Entity entity) {
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(entity.problemPath(), TypedEntityData.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, entity.registryAccess());
            entity.saveWithoutId(tagValueOutput);
            final CompoundTag compoundTag = tagValueOutput.buildResult();
            final UUID uuid = entity.getUUID();
            compoundTag.merge(this.getUnsafe());
            entity.load(TagValueInput.create(scopedCollector, entity.registryAccess(), compoundTag));
            entity.setUUID(uuid);
        }
    }
    
    public boolean loadInto(final BlockEntity blockEntity, final HolderLookup.Provider registries) {
        boolean exception;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(blockEntity.problemPath(), TypedEntityData.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, registries);
            blockEntity.saveCustomOnly(tagValueOutput);
            final CompoundTag compoundTag = tagValueOutput.buildResult();
            final CompoundTag compoundTag2 = compoundTag.copy();
            compoundTag.merge(this.getUnsafe());
            if (!compoundTag.equals(compoundTag2)) {
                try {
                    blockEntity.loadCustomOnly(TagValueInput.create(scopedCollector, registries, compoundTag));
                    blockEntity.setChanged();
                    final boolean b = true;
                    scopedCollector.close();
                    return b;
                }
                catch (final Exception var11) {
                    TypedEntityData.LOGGER.warn("Failed to apply custom data to block entity at {}", blockEntity.getBlockPos(), var11);
                    try {
                        blockEntity.loadCustomOnly(TagValueInput.create(scopedCollector.forChild(() -> "(rollback)"), registries, compoundTag2));
                    }
                    catch (final Exception var12) {
                        TypedEntityData.LOGGER.warn("Failed to rollback block entity at {} after failure", blockEntity.getBlockPos(), var12);
                    }
                }
            }
            exception = false;
        }
        return exception;
    }
    
    private CompoundTag tag() {
        return this.tag;
    }
    
    @Deprecated
    public CompoundTag getUnsafe() {
        return this.tag;
    }
    
    public CompoundTag copyTagWithoutId() {
        return this.tag.copy();
    }
    
    @Override
    public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
        if (this.type.getClass() == EntityType.class) {
            final EntityType<?> entityType = (EntityType<?>)this.type;
            if (context.isPeaceful() && !entityType.isTypeAllowedInPeaceful()) {
                tooltipAdder.accept(Component.translatable("item.spawn_egg.peaceful").withStyle(ChatFormatting.RED));
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
