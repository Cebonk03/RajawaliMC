// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.Packet;
import java.util.List;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.Containers;
import org.bukkit.event.Event;
import org.bukkit.event.block.CampfireStartEvent;
import org.bukkit.inventory.CampfireRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.storage.ValueOutput;
import java.nio.ByteBuffer;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.util.Mth;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.item.ItemEntity;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockCookEvent;
import java.util.function.Function;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.inventory.CookingRecipe;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.server.level.ServerLevel;
import com.universeprojects.util.collection.lists.InternalBackedNonNullList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import org.slf4j.Logger;
import net.minecraft.world.Clearable;

public class CampfireBlockEntity extends BlockEntity implements Clearable
{
    private static final Logger LOGGER;
    private static final int BURN_COOL_SPEED = 2;
    private static final int NUM_SLOTS = 4;
    private final NonNullList<ItemStack> items;
    public final int[] cookingProgress;
    public final int[] cookingTime;
    public final boolean[] stopCooking;
    
    public CampfireBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.CAMPFIRE, pos, blockState);
        this.items = new InternalBackedNonNullList(4);
        this.cookingProgress = new int[4];
        this.cookingTime = new int[4];
        this.stopCooking = new boolean[4];
    }
    
    public static void cookTick(final ServerLevel level, final BlockPos pos, final BlockState state, final CampfireBlockEntity campfire, final RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> check) {
        boolean flag = false;
        for (int i = 0; i < campfire.items.size(); ++i) {
            final ItemStack itemStack = campfire.items.get(i);
            if (!itemStack.isEmpty()) {
                flag = true;
                if (!campfire.stopCooking[i]) {
                    final int[] cookingProgress = campfire.cookingProgress;
                    final int n = i;
                    ++cookingProgress[n];
                }
                if (campfire.cookingProgress[i] >= campfire.cookingTime[i]) {
                    final SingleRecipeInput singleRecipeInput = new SingleRecipeInput(itemStack);
                    final Optional<RecipeHolder<CampfireCookingRecipe>> optionalCookingRecipe = check.getRecipeFor(singleRecipeInput, level);
                    ItemStack itemStack2 = optionalCookingRecipe.map(recipe -> recipe.value().assemble(singleRecipeInput, (HolderLookup.Provider)level.registryAccess())).orElse(itemStack);
                    if (itemStack2.isItemEnabled(level.enabledFeatures())) {
                        final CraftItemStack source = CraftItemStack.asCraftMirror(itemStack);
                        org.bukkit.inventory.ItemStack result = CraftItemStack.asBukkitCopy(itemStack2);
                        final BlockCookEvent blockCookEvent = new BlockCookEvent(CraftBlock.at(level, pos), source, result, optionalCookingRecipe.map((Function<? super RecipeHolder<CampfireCookingRecipe>, ? extends CookingRecipe>)RecipeHolder::toBukkitRecipe).orElse(null));
                        if (!blockCookEvent.callEvent()) {
                            return;
                        }
                        result = blockCookEvent.getResult();
                        itemStack2 = CraftItemStack.asNMSCopy(result);
                        final double deviation = 0.11485000171139836;
                        while (!itemStack2.isEmpty()) {
                            final ItemEntity droppedItem = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, itemStack2.split(level.random.nextInt(21) + 10));
                            droppedItem.setDeltaMovement(level.random.triangle(0.0, deviation), level.random.triangle(0.2, deviation), level.random.triangle(0.0, deviation));
                            level.addFreshEntity(droppedItem);
                        }
                        campfire.items.set(i, ItemStack.EMPTY);
                        level.sendBlockUpdated(pos, state, state, 3);
                        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
                    }
                }
            }
        }
        if (flag) {
            BlockEntity.setChanged(level, pos, state);
        }
    }
    
    public static void cooldownTick(final Level level, final BlockPos pos, final BlockState state, final CampfireBlockEntity blockEntity) {
        boolean flag = false;
        for (int i = 0; i < blockEntity.items.size(); ++i) {
            if (blockEntity.cookingProgress[i] > 0) {
                flag = true;
                blockEntity.cookingProgress[i] = Mth.clamp(blockEntity.cookingProgress[i] - 2, 0, blockEntity.cookingTime[i]);
            }
        }
        if (flag) {
            BlockEntity.setChanged(level, pos, state);
        }
    }
    
    public static void particleTick(final Level level, final BlockPos pos, final BlockState state, final CampfireBlockEntity blockEntity) {
        final RandomSource randomSource = level.random;
        if (randomSource.nextFloat() < 0.11f) {
            for (int i = 0; i < randomSource.nextInt(2) + 2; ++i) {
                CampfireBlock.makeParticles(level, pos, state.getValue((Property<Boolean>)CampfireBlock.SIGNAL_FIRE), false);
            }
        }
        int i = state.getValue(CampfireBlock.FACING).get2DDataValue();
        for (int i2 = 0; i2 < blockEntity.items.size(); ++i2) {
            if (!blockEntity.items.get(i2).isEmpty() && randomSource.nextFloat() < 0.2f) {
                final Direction direction = Direction.from2DDataValue(Math.floorMod(i2 + i, 4));
                final float f = 0.3125f;
                final double d = pos.getX() + 0.5 - direction.getStepX() * 0.3125f + direction.getClockWise().getStepX() * 0.3125f;
                final double d2 = pos.getY() + 0.5;
                final double d3 = pos.getZ() + 0.5 - direction.getStepZ() * 0.3125f + direction.getClockWise().getStepZ() * 0.3125f;
                for (int i3 = 0; i3 < 4; ++i3) {
                    level.addParticle(ParticleTypes.SMOKE, d, d2, d3, 0.0, 5.0E-4, 0.0);
                }
            }
        }
    }
    
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
        input.getIntArray("CookingTimes").ifPresentOrElse(ints -> System.arraycopy(ints, 0, this.cookingProgress, 0, Math.min(this.cookingTime.length, ints.length)), () -> Arrays.fill(this.cookingProgress, 0));
        input.getIntArray("CookingTotalTimes").ifPresentOrElse(ints -> System.arraycopy(ints, 0, this.cookingTime, 0, Math.min(this.cookingTime.length, ints.length)), () -> Arrays.fill(this.cookingTime, 0));
        input.read("Paper.StopCooking", Codec.BYTE_BUFFER).ifPresent(bytes -> {
            final boolean[] cookingState = new boolean[4];
            for (int index = 0; bytes.hasRemaining() && index < cookingState.length; ++index) {
                cookingState[index] = (bytes.get() == 1);
            }
            System.arraycopy(cookingState, 0, this.stopCooking, 0, Math.min(this.stopCooking.length, bytes.capacity()));
        });
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items, true);
        output.putIntArray("CookingTimes", this.cookingProgress);
        output.putIntArray("CookingTotalTimes", this.cookingTime);
        final byte[] cookingState = new byte[4];
        for (int index = 0; index < cookingState.length; ++index) {
            cookingState[index] = (byte)(this.stopCooking[index] ? 1 : 0);
        }
        output.store("Paper.StopCooking", Codec.BYTE_BUFFER, ByteBuffer.wrap(cookingState));
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        CompoundTag var4;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), CampfireBlockEntity.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, registries);
            ContainerHelper.saveAllItems(tagValueOutput, this.items, true);
            var4 = tagValueOutput.buildResult();
        }
        return var4;
    }
    
    public boolean placeFood(final ServerLevel level, final LivingEntity entity, final ItemStack stack) {
        int i = 0;
        while (i < this.items.size()) {
            final ItemStack itemStack = this.items.get(i);
            if (itemStack.isEmpty()) {
                final Optional<RecipeHolder<CampfireCookingRecipe>> recipeFor = level.recipeAccess().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(stack), level);
                if (recipeFor.isEmpty()) {
                    return false;
                }
                final CampfireStartEvent event = new CampfireStartEvent(CraftBlock.at(super.level, super.worldPosition), CraftItemStack.asCraftMirror(stack), (CampfireRecipe)recipeFor.get().toBukkitRecipe());
                super.level.getCraftServer().getPluginManager().callEvent(event);
                this.cookingTime[i] = event.getTotalCookTime();
                this.cookingProgress[i] = 0;
                this.items.set(i, stack.consumeAndReturn(1, entity));
                level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(entity, this.getBlockState()));
                this.markUpdated();
                return true;
            }
            else {
                ++i;
            }
        }
        return false;
    }
    
    private void markUpdated() {
        this.setChanged();
        this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }
    
    @Override
    public void clearContent() {
        this.items.clear();
    }
    
    @Override
    public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
        if (super.level != null) {
            Containers.dropContents(super.level, pos, this.getItems());
        }
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        componentGetter.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.getItems());
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard("Items");
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
