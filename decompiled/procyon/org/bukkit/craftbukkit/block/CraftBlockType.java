// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.World;
import java.util.function.Consumer;
import com.google.common.collect.UnmodifiableIterator;
import net.minecraft.world.level.block.state.BlockState;
import com.google.common.collect.ImmutableList;
import java.util.Collection;
import net.minecraft.world.item.Item;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.inventory.ItemType;
import net.minecraft.world.item.Items;
import com.google.common.base.Suppliers;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.lang.reflect.Method;
import com.google.common.base.Preconditions;
import java.util.Arrays;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.Material;
import java.util.function.Supplier;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.world.flag.PaperFeatureDependent;
import org.bukkit.block.BlockType;
import net.minecraft.world.level.block.Block;
import io.papermc.paper.registry.HolderableBase;
import org.bukkit.block.data.BlockData;

@NullMarked
public class CraftBlockType<B extends BlockData> extends HolderableBase<Block> implements BlockType.Typed<B>, PaperFeatureDependent<Block>
{
    private static final Class<?>[] USE_WITHOUT_ITEM_ARGS;
    private static final Class<?>[] USE_ITEM_ON_ARGS;
    private final Supplier<Class<B>> blockDataClass;
    private final Supplier<Boolean> interactable;
    
    public static Material minecraftToBukkit(final Block block) {
        return CraftMagicNumbers.getMaterial(block);
    }
    
    public static Block bukkitToMinecraft(final Material material) {
        return CraftMagicNumbers.getBlock(material);
    }
    
    public static BlockType minecraftToBukkitNew(final Block minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, Registries.BLOCK);
    }
    
    public static Block bukkitToMinecraftNew(final BlockType bukkit) {
        return CraftRegistry.bukkitToMinecraft(bukkit);
    }
    
    private static boolean hasMethod(final Class<?> clazz, final Class<?>... params) {
        boolean hasMethod = false;
        for (final Method method : clazz.getDeclaredMethods()) {
            if (Arrays.equals(method.getParameterTypes(), params)) {
                Preconditions.checkArgument(!hasMethod, "More than one matching method for %s, args %s", clazz, Arrays.toString(params));
                hasMethod = true;
            }
        }
        return hasMethod;
    }
    
    private static boolean isInteractable(final Block block) {
        Class<?> clazz;
        boolean hasMethod;
        for (clazz = block.getClass(), hasMethod = false; !hasMethod && clazz != BlockBehaviour.class && clazz != null; hasMethod = (hasMethod(clazz, CraftBlockType.USE_WITHOUT_ITEM_ARGS) || hasMethod(clazz, CraftBlockType.USE_ITEM_ON_ARGS)), clazz = clazz.getSuperclass()) {}
        return hasMethod;
    }
    
    public CraftBlockType(final Holder<Block> holder) {
        super(holder);
        this.blockDataClass = (Supplier<Class<B>>)Suppliers.memoize(() -> CraftBlockData.fromData(this.getHandle().defaultBlockState()).getClass().getInterfaces()[0]);
        this.interactable = Suppliers.memoize(() -> isInteractable(this.getHandle()));
    }
    
    @Override
    public BlockType.Typed<BlockData> typed() {
        return this.typed(BlockData.class);
    }
    
    @Override
    public <Other extends BlockData> BlockType.Typed<Other> typed(final Class<Other> blockDataType) {
        if (blockDataType.isAssignableFrom(this.blockDataClass.get())) {
            return (BlockType.Typed<Other>)this;
        }
        throw new IllegalArgumentException("Cannot type block type " + String.valueOf(this) + " to blockdata type " + blockDataType.getSimpleName());
    }
    
    @Override
    public boolean hasItemType() {
        return this == CraftBlockType.AIR || this.getHandle().asItem() != Items.AIR;
    }
    
    @Override
    public ItemType getItemType() {
        if (this == CraftBlockType.AIR) {
            return ItemType.AIR;
        }
        final Item item = this.getHandle().asItem();
        Preconditions.checkArgument(item != Items.AIR, "The block type %s has no corresponding item type", this.getKey());
        return CraftItemType.minecraftToBukkitNew(item);
    }
    
    @Override
    public Class<B> getBlockDataClass() {
        return this.blockDataClass.get();
    }
    
    @Override
    public B createBlockData() {
        return this.createBlockData((String)null);
    }
    
    @Override
    public Collection<B> createBlockDataStates() {
        final ImmutableList<BlockState> possibleStates = this.getHandle().getStateDefinition().getPossibleStates();
        final ImmutableList.Builder<B> builder = ImmutableList.builderWithExpectedSize(possibleStates.size());
        for (final BlockState possibleState : possibleStates) {
            builder.add(this.blockDataClass.get().cast(possibleState.createCraftBlockData()));
        }
        return builder.build();
    }
    
    @Override
    public B createBlockData(final Consumer<? super B> consumer) {
        final B data = this.createBlockData();
        if (consumer != null) {
            consumer.accept(data);
        }
        return data;
    }
    
    @Override
    public B createBlockData(final String data) {
        return (B)CraftBlockData.newData(this, data);
    }
    
    @Override
    public boolean isSolid() {
        return this.getHandle().defaultBlockState().blocksMotion();
    }
    
    @Override
    public boolean isAir() {
        return this.getHandle().defaultBlockState().isAir();
    }
    
    @Override
    public boolean isEnabledByFeature(final World world) {
        Preconditions.checkNotNull(world, (Object)"World cannot be null");
        return this.getHandle().isEnabled(((CraftWorld)world).getHandle().enabledFeatures());
    }
    
    @Override
    public boolean isFlammable() {
        return this.getHandle().defaultBlockState().ignitedByLava();
    }
    
    @Override
    public boolean isBurnable() {
        return ((FireBlock)Blocks.FIRE).igniteOdds.getOrDefault(this.getHandle(), 0) > 0;
    }
    
    @Override
    public boolean isOccluding() {
        return this.getHandle().defaultBlockState().isRedstoneConductor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }
    
    @Override
    public boolean hasGravity() {
        return this.getHandle() instanceof Fallable;
    }
    
    @Override
    public boolean isInteractable() {
        return this.interactable.get();
    }
    
    @Override
    public float getHardness() {
        return ((BlockBehaviour.BlockStateBase)this.getHandle().defaultBlockState()).destroySpeed;
    }
    
    @Override
    public float getBlastResistance() {
        return this.getHandle().getExplosionResistance();
    }
    
    @Override
    public float getSlipperiness() {
        return this.getHandle().getFriction();
    }
    
    @Override
    public String getTranslationKey() {
        return this.getHandle().getDescriptionId();
    }
    
    @Override
    public Material asMaterial() {
        return org.bukkit.Registry.MATERIAL.get(this.getKey());
    }
    
    @Override
    public String translationKey() {
        return this.getHandle().getDescriptionId();
    }
    
    @Override
    public boolean hasCollision() {
        return this.getHandle().hasCollision;
    }
    
    static {
        USE_WITHOUT_ITEM_ARGS = new Class[] { BlockState.class, Level.class, BlockPos.class, Player.class, BlockHitResult.class };
        USE_ITEM_ON_ARGS = new Class[] { ItemStack.class, BlockState.class, Level.class, BlockPos.class, Player.class, InteractionHand.class, BlockHitResult.class };
    }
}
