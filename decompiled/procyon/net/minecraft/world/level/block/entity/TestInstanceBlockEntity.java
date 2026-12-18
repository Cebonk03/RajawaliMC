// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;
import java.util.function.BiFunction;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.protocol.Packet;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.gametest.framework.TestCommand;
import net.minecraft.gametest.framework.GameTestRunner;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.RetryOptions;
import net.minecraft.gametest.framework.FailedTestTracker;
import net.minecraft.gametest.framework.GameTestTicker;
import java.nio.file.Path;
import java.io.IOException;
import net.minecraft.util.FileUtil;
import net.minecraft.data.structures.NbtToSnbt;
import net.minecraft.data.CachedOutput;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.world.level.Level;
import net.minecraft.resources.Identifier;
import net.minecraft.ChatFormatting;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Collection;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.RegistryAccess;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import java.util.Optional;
import java.util.ArrayList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import java.util.List;
import net.minecraft.network.chat.Component;

public class TestInstanceBlockEntity extends BlockEntity implements BeaconBeamOwner, BoundingBoxRenderable
{
    private static final Component INVALID_TEST_NAME;
    private static final List<Section> BEAM_CLEARED;
    private static final List<Section> BEAM_RUNNING;
    private static final List<Section> BEAM_SUCCESS;
    private static final List<Section> BEAM_REQUIRED_FAILED;
    private static final List<Section> BEAM_OPTIONAL_FAILED;
    private static final Vec3i STRUCTURE_OFFSET;
    private Data data;
    private final List<ErrorMarker> errorMarkers;
    
    public TestInstanceBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.TEST_INSTANCE_BLOCK, pos, blockState);
        this.errorMarkers = new ArrayList<ErrorMarker>();
        this.data = new Data(Optional.empty(), Vec3i.ZERO, Rotation.NONE, false, Status.CLEARED, Optional.empty());
    }
    
    public void set(final Data data) {
        this.data = data;
        this.setChanged();
    }
    
    public static Optional<Vec3i> getStructureSize(final ServerLevel level, final ResourceKey<GameTestInstance> testKey) {
        return getStructureTemplate(level, testKey).map((Function<? super StructureTemplate, ? extends Vec3i>)StructureTemplate::getSize);
    }
    
    public BoundingBox getStructureBoundingBox() {
        final BlockPos structurePos = this.getStructurePos();
        final BlockPos blockPos = structurePos.offset(this.getTransformedSize()).offset(-1, -1, -1);
        return BoundingBox.fromCorners(structurePos, blockPos);
    }
    
    public AABB getStructureBounds() {
        return AABB.of(this.getStructureBoundingBox());
    }
    
    private static Optional<StructureTemplate> getStructureTemplate(final ServerLevel level, final ResourceKey<GameTestInstance> testKey) {
        return level.registryAccess().get(testKey).map(reference -> reference.value().structure()).flatMap(identifier -> level.getStructureManager().get(identifier));
    }
    
    public Optional<ResourceKey<GameTestInstance>> test() {
        return this.data.test();
    }
    
    public Component getTestName() {
        return this.test().map(resourceKey -> Component.literal(resourceKey.identifier().toString())).orElse(TestInstanceBlockEntity.INVALID_TEST_NAME);
    }
    
    private Optional<Holder.Reference<GameTestInstance>> getTestHolder() {
        final Optional<ResourceKey<GameTestInstance>> test = this.test();
        final RegistryAccess registryAccess = super.level.registryAccess();
        Objects.requireNonNull(registryAccess);
        return (Optional<Holder.Reference<GameTestInstance>>)test.flatMap((Function<? super ResourceKey<GameTestInstance>, ? extends Optional<?>>)registryAccess::get);
    }
    
    public boolean ignoreEntities() {
        return this.data.ignoreEntities();
    }
    
    public Vec3i getSize() {
        return this.data.size();
    }
    
    public Rotation getRotation() {
        return this.getTestHolder().map((Function<? super Holder.Reference<GameTestInstance>, ?>)Holder::value).map((Function<? super Object, ? extends Rotation>)GameTestInstance::rotation).orElse(Rotation.NONE).getRotated(this.data.rotation());
    }
    
    public Optional<Component> errorMessage() {
        return this.data.errorMessage();
    }
    
    public void setErrorMessage(final Component errorMessage) {
        this.set(this.data.withError(errorMessage));
    }
    
    public void setSuccess() {
        this.set(this.data.withStatus(Status.FINISHED));
    }
    
    public void setRunning() {
        this.set(this.data.withStatus(Status.RUNNING));
    }
    
    @Override
    public void setChanged() {
        super.setChanged();
        if (super.level instanceof ServerLevel) {
            super.level.sendBlockUpdated(this.getBlockPos(), Blocks.AIR.defaultBlockState(), this.getBlockState(), 3);
        }
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        input.read("data", Data.CODEC).ifPresent(this::set);
        this.errorMarkers.clear();
        this.errorMarkers.addAll(input.read("errors", ErrorMarker.LIST_CODEC).orElse(List.of()));
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        output.store("data", Data.CODEC, this.data);
        if (!this.errorMarkers.isEmpty()) {
            output.store("errors", ErrorMarker.LIST_CODEC, this.errorMarkers);
        }
    }
    
    @Override
    public Mode renderMode() {
        return Mode.BOX;
    }
    
    public BlockPos getStructurePos() {
        return getStructurePos(this.getBlockPos());
    }
    
    public static BlockPos getStructurePos(final BlockPos pos) {
        return pos.offset(TestInstanceBlockEntity.STRUCTURE_OFFSET);
    }
    
    @Override
    public RenderableBox getRenderableBox() {
        return new RenderableBox(new BlockPos(TestInstanceBlockEntity.STRUCTURE_OFFSET), this.getTransformedSize());
    }
    
    @Override
    public List<Section> getBeamSections() {
        return switch (this.data.status().ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> TestInstanceBlockEntity.BEAM_CLEARED;
            case 1 -> TestInstanceBlockEntity.BEAM_RUNNING;
            case 2 -> this.errorMessage().isEmpty() ? TestInstanceBlockEntity.BEAM_SUCCESS : (this.getTestHolder().map((Function<? super Holder.Reference<GameTestInstance>, ?>)Holder::value).map((Function<? super Object, ? extends Boolean>)GameTestInstance::required).orElse(true) ? TestInstanceBlockEntity.BEAM_REQUIRED_FAILED : TestInstanceBlockEntity.BEAM_OPTIONAL_FAILED);
        };
    }
    
    private Vec3i getTransformedSize() {
        final Vec3i size = this.getSize();
        final Rotation rotation = this.getRotation();
        final boolean flag = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        final int i = flag ? size.getZ() : size.getX();
        final int i2 = flag ? size.getX() : size.getZ();
        return new Vec3i(i, size.getY(), i2);
    }
    
    public void resetTest(final Consumer<Component> messageSender) {
        this.removeBarriers();
        this.clearErrorMarkers();
        final boolean flag = this.placeStructure();
        if (flag) {
            messageSender.accept(Component.translatable("test_instance_block.reset_success", this.getTestName()).withStyle(ChatFormatting.GREEN));
        }
        this.set(this.data.withStatus(Status.CLEARED));
    }
    
    public Optional<Identifier> saveTest(final Consumer<Component> messageSender) {
        final Optional<Holder.Reference<GameTestInstance>> testHolder = this.getTestHolder();
        Optional<Identifier> optional;
        if (testHolder.isPresent()) {
            optional = Optional.of(testHolder.get().value().structure());
        }
        else {
            optional = this.test().map((Function<? super ResourceKey<GameTestInstance>, ? extends Identifier>)ResourceKey::identifier);
        }
        if (optional.isEmpty()) {
            final BlockPos blockPos = this.getBlockPos();
            messageSender.accept(Component.translatable("test_instance_block.error.unable_to_save", blockPos.getX(), blockPos.getY(), blockPos.getZ()).withStyle(ChatFormatting.RED));
            return optional;
        }
        final Level level = super.level;
        if (level instanceof final ServerLevel serverLevel) {
            StructureBlockEntity.saveStructure(serverLevel, optional.get(), this.getStructurePos(), this.getSize(), this.ignoreEntities(), "", true, List.of(Blocks.AIR));
        }
        return optional;
    }
    
    public boolean exportTest(final Consumer<Component> messageSender) {
        final Optional<Identifier> optional = this.saveTest(messageSender);
        if (!optional.isEmpty()) {
            final Level level = super.level;
            if (level instanceof final ServerLevel serverLevel) {
                if (export(serverLevel, optional.get(), messageSender)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    public static boolean export(final ServerLevel level, final Identifier test, final Consumer<Component> messageSender) {
        final Path path = StructureUtils.testStructuresDir;
        final Path path2 = level.getStructureManager().createAndValidatePathToGeneratedStructure(test, ".nbt");
        final Path path3 = NbtToSnbt.convertStructure(CachedOutput.NO_CACHE, path2, test.getPath(), path.resolve(test.getNamespace()).resolve("structure"));
        if (path3 == null) {
            messageSender.accept(Component.literal("Failed to export " + String.valueOf(path2)).withStyle(ChatFormatting.RED));
            return true;
        }
        try {
            FileUtil.createDirectoriesSafe(path3.getParent());
        }
        catch (final IOException var7) {
            messageSender.accept(Component.literal("Could not create folder " + String.valueOf(path3.getParent())).withStyle(ChatFormatting.RED));
            return true;
        }
        messageSender.accept(Component.literal("Exported " + String.valueOf(test) + " to " + String.valueOf(path3.toAbsolutePath())));
        return false;
    }
    
    public void runTest(final Consumer<Component> messageSender) {
        final Level level = super.level;
        if (level instanceof final ServerLevel serverLevel) {
            final Optional var7 = this.getTestHolder();
            final BlockPos blockPos = this.getBlockPos();
            if (var7.isEmpty()) {
                messageSender.accept(Component.translatable("test_instance_block.error.no_test", blockPos.getX(), blockPos.getY(), blockPos.getZ()).withStyle(ChatFormatting.RED));
            }
            else if (!this.placeStructure()) {
                messageSender.accept(Component.translatable("test_instance_block.error.no_test_structure", blockPos.getX(), blockPos.getY(), blockPos.getZ()).withStyle(ChatFormatting.RED));
            }
            else {
                this.clearErrorMarkers();
                GameTestTicker.SINGLETON.clear();
                FailedTestTracker.forgetFailedTests();
                messageSender.accept(Component.translatable("test_instance_block.starting", var7.get().getRegisteredName()));
                final GameTestInfo gameTestInfo = new GameTestInfo(var7.get(), this.data.rotation(), serverLevel, RetryOptions.noRetries());
                gameTestInfo.setTestBlockPos(blockPos);
                final GameTestRunner gameTestRunner = GameTestRunner.Builder.fromInfo(List.of(gameTestInfo), serverLevel).build();
                TestCommand.trackAndStartRunner(serverLevel.getServer().createCommandSourceStack(), gameTestRunner);
            }
        }
    }
    
    public boolean placeStructure() {
        final Level level = super.level;
        if (level instanceof final ServerLevel serverLevel) {
            final Optional<StructureTemplate> optional = this.data.test().flatMap(resourceKey -> getStructureTemplate(serverLevel, resourceKey));
            if (optional.isPresent()) {
                this.placeStructure(serverLevel, optional.get());
                return true;
            }
        }
        return false;
    }
    
    private void placeStructure(final ServerLevel level, final StructureTemplate structureTemplate) {
        final StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings().setRotation(this.getRotation()).setIgnoreEntities(this.data.ignoreEntities()).setKnownShape(true);
        final BlockPos startCorner = this.getStartCorner();
        this.forceLoadChunks();
        StructureUtils.clearSpaceForStructure(this.getStructureBoundingBox(), level);
        this.removeEntities();
        structureTemplate.placeInWorld(level, startCorner, startCorner, structurePlaceSettings, level.getRandom(), 818);
    }
    
    private void removeEntities() {
        super.level.getEntities(null, this.getStructureBounds()).stream().filter(entity -> !(entity instanceof Player)).forEach(entity -> entity.discard(EntityRemoveEvent.Cause.DISCARD));
    }
    
    private void forceLoadChunks() {
        final Level level = super.level;
        if (level instanceof final ServerLevel serverLevel) {
            this.getStructureBoundingBox().intersectingChunks().forEach(pos -> serverLevel.setChunkForced(pos.x, pos.z, true));
        }
    }
    
    public BlockPos getStartCorner() {
        final Vec3i size = this.getSize();
        final Rotation rotation = this.getRotation();
        final BlockPos structurePos = this.getStructurePos();
        return switch (rotation) {
            default -> throw new MatchException(null, null);
            case NONE -> structurePos;
            case CLOCKWISE_90 -> structurePos.offset(size.getZ() - 1, 0, 0);
            case CLOCKWISE_180 -> structurePos.offset(size.getX() - 1, 0, size.getZ() - 1);
            case COUNTERCLOCKWISE_90 -> structurePos.offset(0, 0, size.getX() - 1);
        };
    }
    
    public void encaseStructure() {
        this.processStructureBoundary(pos -> {
            if (!super.level.getBlockState(pos).is(Blocks.TEST_INSTANCE_BLOCK)) {
                super.level.setBlockAndUpdate(pos, Blocks.BARRIER.defaultBlockState());
            }
        });
    }
    
    public void removeBarriers() {
        this.processStructureBoundary(pos -> {
            if (super.level.getBlockState(pos).is(Blocks.BARRIER)) {
                super.level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        });
    }
    
    public void processStructureBoundary(final Consumer<BlockPos> processor) {
        final AABB structureBounds = this.getStructureBounds();
        final boolean flag = !this.getTestHolder().map(reference -> reference.value().skyAccess()).orElse(false);
        final BlockPos blockPos = BlockPos.containing(structureBounds.minX, structureBounds.minY, structureBounds.minZ).offset(-1, -1, -1);
        final BlockPos blockPos2 = BlockPos.containing(structureBounds.maxX, structureBounds.maxY, structureBounds.maxZ);
        BlockPos.betweenClosedStream(blockPos, blockPos2).forEach(blockPos2 -> {
            final boolean flag2 = blockPos2.getX() == blockPos.getX() || blockPos2.getX() == blockPos1.getX() || blockPos2.getZ() == blockPos.getZ() || blockPos2.getZ() == blockPos1.getZ() || blockPos2.getY() == blockPos.getY();
            final boolean flag3 = blockPos2.getY() == blockPos1.getY();
            if (flag2 || (flag3 && flag)) {
                processor.accept(blockPos2);
            }
        });
    }
    
    public void markError(final BlockPos pos, final Component text) {
        this.errorMarkers.add(new ErrorMarker(pos, text));
        this.setChanged();
    }
    
    public void clearErrorMarkers() {
        if (!this.errorMarkers.isEmpty()) {
            this.errorMarkers.clear();
            this.setChanged();
        }
    }
    
    public List<ErrorMarker> getErrorMarkers() {
        return this.errorMarkers;
    }
    
    static {
        INVALID_TEST_NAME = Component.translatable("test_instance_block.invalid_test");
        BEAM_CLEARED = List.of();
        BEAM_RUNNING = List.of(new Section(ARGB.color(128, 128, 128)));
        BEAM_SUCCESS = List.of(new Section(ARGB.color(0, 255, 0)));
        BEAM_REQUIRED_FAILED = List.of(new Section(ARGB.color(255, 0, 0)));
        BEAM_OPTIONAL_FAILED = List.of(new Section(ARGB.color(255, 128, 0)));
        STRUCTURE_OFFSET = new Vec3i(0, 1, 1);
    }
    
    record Data(Optional<ResourceKey<GameTestInstance>> test, Vec3i size, Rotation rotation, boolean ignoreEntities, Status status, Optional<Component> errorMessage) {
        public static final Codec<Data> CODEC;
        public static final StreamCodec<RegistryFriendlyByteBuf, Data> STREAM_CODEC;
        
        public Data withSize(final Vec3i size) {
            return new Data(this.test, size, this.rotation, this.ignoreEntities, this.status, this.errorMessage);
        }
        
        public Data withStatus(final Status status) {
            return new Data(this.test, this.size, this.rotation, this.ignoreEntities, status, Optional.empty());
        }
        
        public Data withError(final Component error) {
            return new Data(this.test, this.size, this.rotation, this.ignoreEntities, Status.FINISHED, Optional.of(error));
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(ResourceKey.codec((ResourceKey<? extends Registry<Object>>)Registries.TEST_INSTANCE).optionalFieldOf("test").forGetter(Data::test), Vec3i.CODEC.fieldOf("size").forGetter(Data::size), Rotation.CODEC.fieldOf("rotation").forGetter(Data::rotation), Codec.BOOL.fieldOf("ignore_entities").forGetter(Data::ignoreEntities), Status.CODEC.fieldOf("status").forGetter(Data::status), ComponentSerialization.CODEC.optionalFieldOf("error_message").forGetter(Data::errorMessage)).apply(instance, Data::new));
            STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.optional((StreamCodec<? super RegistryFriendlyByteBuf, ResourceKey<Object>>)ResourceKey.streamCodec((ResourceKey<? extends Registry<Object>>)Registries.TEST_INSTANCE)), Data::test, (StreamCodec<? super RegistryFriendlyByteBuf, Vec3i>)Vec3i.STREAM_CODEC, Data::size, (StreamCodec<? super RegistryFriendlyByteBuf, Rotation>)Rotation.STREAM_CODEC, Data::rotation, (StreamCodec<? super RegistryFriendlyByteBuf, Boolean>)ByteBufCodecs.BOOL, Data::ignoreEntities, (StreamCodec<? super RegistryFriendlyByteBuf, Status>)Status.STREAM_CODEC, Data::status, ByteBufCodecs.optional((StreamCodec<? super RegistryFriendlyByteBuf, Component>)ComponentSerialization.STREAM_CODEC), Data::errorMessage, Data::new);
        }
    }
    
    record ErrorMarker(BlockPos pos, Component text) {
        public static final Codec<ErrorMarker> CODEC;
        public static final Codec<List<ErrorMarker>> LIST_CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(BlockPos.CODEC.fieldOf("pos").forGetter(ErrorMarker::pos), ComponentSerialization.CODEC.fieldOf("text").forGetter(ErrorMarker::text)).apply(instance, ErrorMarker::new));
            LIST_CODEC = ErrorMarker.CODEC.listOf();
        }
    }
    
    public enum Status implements StringRepresentable
    {
        CLEARED("cleared", 0), 
        RUNNING("running", 1), 
        FINISHED("finished", 2);
        
        private static final IntFunction<Status> ID_MAP;
        public static final Codec<Status> CODEC;
        public static final StreamCodec<ByteBuf, Status> STREAM_CODEC;
        private final String id;
        private final int index;
        
        private Status(final String id, final int index) {
            this.id = id;
            this.index = index;
        }
        
        @Override
        public String getSerializedName() {
            return this.id;
        }
        
        public static Status byIndex(final int index) {
            return Status.ID_MAP.apply(index);
        }
        
        static {
            ID_MAP = ByIdMap.continuous(status -> status.index, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            CODEC = StringRepresentable.fromEnum(Status::values);
            STREAM_CODEC = ByteBufCodecs.idMapper(Status::byIndex, status -> status.index);
        }
    }
}
