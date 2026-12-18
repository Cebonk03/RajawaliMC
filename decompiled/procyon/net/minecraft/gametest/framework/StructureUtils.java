// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import java.nio.file.Paths;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.commands.arguments.blocks.BlockInput;
import java.util.Collections;
import net.minecraft.world.phys.Vec3;
import java.util.Objects;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.function.Function;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import java.util.stream.Stream;
import java.util.Comparator;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.block.Mirror;
import java.util.List;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Rotation;
import java.nio.file.Path;

public class StructureUtils
{
    public static final int DEFAULT_Y_SEARCH_RADIUS = 10;
    public static final String DEFAULT_TEST_STRUCTURES_DIR = "Minecraft.Server/src/test/convertables/data";
    public static Path testStructuresDir;
    
    public static Rotation getRotationForRotationSteps(final int rotationSteps) {
        switch (rotationSteps) {
            case 0: {
                return Rotation.NONE;
            }
            case 1: {
                return Rotation.CLOCKWISE_90;
            }
            case 2: {
                return Rotation.CLOCKWISE_180;
            }
            case 3: {
                return Rotation.COUNTERCLOCKWISE_90;
            }
            default: {
                throw new IllegalArgumentException("rotationSteps must be a value from 0-3. Got value " + rotationSteps);
            }
        }
    }
    
    public static int getRotationStepsForRotation(final Rotation rotation) {
        switch (rotation) {
            case NONE: {
                return 0;
            }
            case CLOCKWISE_90: {
                return 1;
            }
            case CLOCKWISE_180: {
                return 2;
            }
            case COUNTERCLOCKWISE_90: {
                return 3;
            }
            default: {
                throw new IllegalArgumentException("Unknown rotation value, don't know how many steps it represents: " + String.valueOf(rotation));
            }
        }
    }
    
    public static TestInstanceBlockEntity createNewEmptyTest(final Identifier id, final BlockPos pos, final Vec3i size, final Rotation rotation, final ServerLevel level) {
        final BoundingBox structureBoundingBox = getStructureBoundingBox(TestInstanceBlockEntity.getStructurePos(pos), size, rotation);
        clearSpaceForStructure(structureBoundingBox, level);
        level.setBlockAndUpdate(pos, Blocks.TEST_INSTANCE_BLOCK.defaultBlockState());
        final TestInstanceBlockEntity testInstanceBlockEntity = (TestInstanceBlockEntity)level.getBlockEntity(pos);
        final ResourceKey<GameTestInstance> resourceKey = ResourceKey.create((ResourceKey<? extends Registry<GameTestInstance>>)Registries.TEST_INSTANCE, id);
        testInstanceBlockEntity.set(new TestInstanceBlockEntity.Data(Optional.of(resourceKey), size, rotation, false, TestInstanceBlockEntity.Status.CLEARED, Optional.empty()));
        return testInstanceBlockEntity;
    }
    
    public static void clearSpaceForStructure(final BoundingBox boundingBox, final ServerLevel level) {
        final int i = boundingBox.minY() - 1;
        BlockPos.betweenClosedStream(boundingBox).forEach(pos -> clearBlock(i, pos, level));
        level.getBlockTicks().clearArea(boundingBox);
        level.clearBlockEvents(boundingBox);
        final AABB aabb = AABB.of(boundingBox);
        final List<Entity> entitiesOfClass = level.getEntitiesOfClass(Entity.class, aabb, entity -> !(entity instanceof Player));
        entitiesOfClass.forEach(entity -> entity.discard(EntityRemoveEvent.Cause.DISCARD));
    }
    
    public static BlockPos getTransformedFarCorner(final BlockPos pos, final Vec3i offset, final Rotation rotation) {
        final BlockPos blockPos = pos.offset(offset).offset(-1, -1, -1);
        return StructureTemplate.transform(blockPos, Mirror.NONE, rotation, pos);
    }
    
    public static BoundingBox getStructureBoundingBox(final BlockPos pos, final Vec3i offset, final Rotation rotation) {
        final BlockPos transformedFarCorner = getTransformedFarCorner(pos, offset, rotation);
        final BoundingBox boundingBox = BoundingBox.fromCorners(pos, transformedFarCorner);
        final int min = Math.min(boundingBox.minX(), boundingBox.maxX());
        final int min2 = Math.min(boundingBox.minZ(), boundingBox.maxZ());
        return boundingBox.move(pos.getX() - min, 0, pos.getZ() - min2);
    }
    
    public static Optional<BlockPos> findTestContainingPos(final BlockPos pos, final int radius, final ServerLevel level) {
        return findTestBlocks(pos, radius, level).filter(pos1 -> doesStructureContain(pos1, pos, level)).findFirst();
    }
    
    public static Optional<BlockPos> findNearestTest(final BlockPos pos, final int radius, final ServerLevel level) {
        final Comparator<BlockPos> comparator = Comparator.comparingInt(pos1 -> pos1.distManhattan(pos));
        return findTestBlocks(pos, radius, level).min(comparator);
    }
    
    public static Stream<BlockPos> findTestBlocks(final BlockPos pos, final int radius, final ServerLevel level) {
        return level.getPoiManager().findAll(holder -> holder.is(PoiTypes.TEST_INSTANCE), blockPos -> true, pos, radius, PoiManager.Occupancy.ANY).map((Function<? super BlockPos, ? extends BlockPos>)BlockPos::immutable);
    }
    
    public static Stream<BlockPos> lookedAtTestPos(final BlockPos pos, final Entity entity, final ServerLevel level) {
        final int i = 250;
        final Vec3 eyePosition = entity.getEyePosition();
        final Vec3 vec3 = eyePosition.add(entity.getLookAngle().scale(250.0));
        final Stream<Object> map = findTestBlocks(pos, 250, level).map(blockPos -> level.getBlockEntity(blockPos, BlockEntityType.TEST_INSTANCE_BLOCK)).flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).filter(testInstanceBlockEntity -> testInstanceBlockEntity.getStructureBounds().clip(eyePosition, vec3).isPresent()).map((Function<? super Object, ?>)BlockEntity::getBlockPos);
        Objects.requireNonNull(pos);
        return map.sorted(Comparator.comparing((Function<? super Object, ? extends Comparable>)pos::distSqr)).limit(1L);
    }
    
    private static void clearBlock(final int structureBlockY, final BlockPos pos, final ServerLevel level) {
        BlockState blockState;
        if (pos.getY() < structureBlockY) {
            blockState = Blocks.STONE.defaultBlockState();
        }
        else {
            blockState = Blocks.AIR.defaultBlockState();
        }
        final BlockInput blockInput = new BlockInput(blockState, Collections.emptySet(), null);
        blockInput.place(level, pos, 818);
        level.updateNeighborsAt(pos, blockState.getBlock());
    }
    
    private static boolean doesStructureContain(final BlockPos structureBlockPos, final BlockPos posToTest, final ServerLevel level) {
        final BlockEntity blockEntity = level.getBlockEntity(structureBlockPos);
        if (blockEntity instanceof final TestInstanceBlockEntity testInstanceBlockEntity) {
            if (testInstanceBlockEntity.getStructureBoundingBox().isInside(posToTest)) {
                return true;
            }
        }
        return false;
    }
    
    static {
        StructureUtils.testStructuresDir = Paths.get("Minecraft.Server/src/test/convertables/data", new String[0]);
    }
}
