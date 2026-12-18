package org.bukkit.craftbukkit.block;

import com.google.common.base.Preconditions;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import io.papermc.paper.registry.HolderableBase;
import io.papermc.paper.world.flag.PaperFeatureDependent;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.block.BlockType;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.inventory.ItemType;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class CraftBlockType<B extends BlockData> extends HolderableBase<Block> implements BlockType.Typed<B>, PaperFeatureDependent<Block> {
   private static final Class<?>[] USE_WITHOUT_ITEM_ARGS = new Class[]{BlockState.class, Level.class, BlockPos.class, Player.class, BlockHitResult.class};
   private static final Class<?>[] USE_ITEM_ON_ARGS = new Class[]{
      ItemStack.class, BlockState.class, Level.class, BlockPos.class, Player.class, InteractionHand.class, BlockHitResult.class
   };
   private final Supplier<Class<B>> blockDataClass = Suppliers.memoize(
      () -> (Class<B>)CraftBlockData.fromData(this.getHandle().defaultBlockState()).getClass().getInterfaces()[0]
   );
   private final Supplier<Boolean> interactable = Suppliers.memoize(() -> isInteractable(this.getHandle()));

   public static Material minecraftToBukkit(Block block) {
      return CraftMagicNumbers.getMaterial(block);
   }

   public static Block bukkitToMinecraft(Material material) {
      return CraftMagicNumbers.getBlock(material);
   }

   public static BlockType minecraftToBukkitNew(Block minecraft) {
      return CraftRegistry.minecraftToBukkit(minecraft, Registries.BLOCK);
   }

   public static Block bukkitToMinecraftNew(BlockType bukkit) {
      return CraftRegistry.bukkitToMinecraft(bukkit);
   }

   private static boolean hasMethod(Class<?> clazz, Class<?>... params) {
      boolean hasMethod = false;

      for (Method method : clazz.getDeclaredMethods()) {
         if (Arrays.equals(method.getParameterTypes(), params)) {
            Preconditions.checkArgument(!hasMethod, "More than one matching method for %s, args %s", clazz, Arrays.toString(params));
            hasMethod = true;
         }
      }

      return hasMethod;
   }

   private static boolean isInteractable(Block block) {
      Class<?> clazz = block.getClass();

      boolean hasMethod;
      for (hasMethod = false; !hasMethod && clazz != BlockBehaviour.class && clazz != null; clazz = clazz.getSuperclass()) {
         hasMethod = hasMethod(clazz, USE_WITHOUT_ITEM_ARGS) || hasMethod(clazz, USE_ITEM_ON_ARGS);
      }

      return hasMethod;
   }

   public CraftBlockType(Holder<Block> holder) {
      super(holder);
   }

   @Override
   public BlockType.Typed<BlockData> typed() {
      return this.typed(BlockData.class);
   }

   @Override
   public <Other extends BlockData> BlockType.Typed<Other> typed(Class<Other> blockDataType) {
      if (blockDataType.isAssignableFrom(this.blockDataClass.get())) {
         return this;
      } else {
         throw new IllegalArgumentException("Cannot type block type " + this + " to blockdata type " + blockDataType.getSimpleName());
      }
   }

   @Override
   public boolean hasItemType() {
      return this == AIR ? true : this.getHandle().asItem() != Items.AIR;
   }

   @Override
   public ItemType getItemType() {
      if (this == AIR) {
         return ItemType.AIR;
      }

      Item item = this.getHandle().asItem();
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
      ImmutableList<BlockState> possibleStates = this.getHandle().getStateDefinition().getPossibleStates();
      ImmutableList.Builder<B> builder = ImmutableList.builderWithExpectedSize(possibleStates.size());

      for (BlockState possibleState : possibleStates) {
         builder.add(this.blockDataClass.get().cast(possibleState.createCraftBlockData()));
      }

      return builder.build();
   }

   @Override
   public B createBlockData(@Nullable Consumer<? super B> consumer) {
      B data = this.createBlockData();
      if (consumer != null) {
         consumer.accept(data);
      }

      return data;
   }

   @Override
   public B createBlockData(@Nullable String data) {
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
   public boolean isEnabledByFeature(World world) {
      Preconditions.checkNotNull(world, "World cannot be null");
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
      return this.getHandle().defaultBlockState().destroySpeed;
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
   public @Nullable Material asMaterial() {
      return Registry.MATERIAL.get(this.getKey());
   }

   @Override
   public String translationKey() {
      return this.getHandle().getDescriptionId();
   }

   @Override
   public boolean hasCollision() {
      return this.getHandle().hasCollision;
   }
}
