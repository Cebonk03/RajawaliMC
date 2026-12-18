package net.minecraft.world.level.block.entity;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.ticks.ContainerSingleItem;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.entity.HumanEntity;
import org.jspecify.annotations.Nullable;

public class DecoratedPotBlockEntity extends BlockEntity implements RandomizableContainer, ContainerSingleItem.BlockContainerSingleItem {
   public List<HumanEntity> transaction = new ArrayList<>();
   private int maxStack = 99;
   public static final String TAG_SHERDS = "sherds";
   public static final String TAG_ITEM = "item";
   public static final int EVENT_POT_WOBBLES = 1;
   public long wobbleStartedAtTick;
   public DecoratedPotBlockEntity.@Nullable WobbleStyle lastWobbleStyle;
   public PotDecorations decorations;
   private ItemStack item = ItemStack.EMPTY;
   protected @Nullable ResourceKey<LootTable> lootTable;
   protected long lootTableSeed;

   @Override
   public List<ItemStack> getContents() {
      return List.of(this.item);
   }

   @Override
   public void onOpen(CraftHumanEntity player) {
      this.transaction.add(player);
   }

   @Override
   public void onClose(CraftHumanEntity player) {
      this.transaction.remove(player);
   }

   @Override
   public List<HumanEntity> getViewers() {
      return this.transaction;
   }

   @Override
   public int getMaxStackSize() {
      return this.maxStack;
   }

   @Override
   public void setMaxStackSize(int size) {
      this.maxStack = size;
   }

   @Override
   public @Nullable Location getLocation() {
      return super.level == null ? null : CraftLocation.toBukkit(super.worldPosition, super.level);
   }

   public DecoratedPotBlockEntity(BlockPos pos, BlockState blockState) {
      super(BlockEntityType.DECORATED_POT, pos, blockState);
      this.decorations = PotDecorations.EMPTY;
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      if (!this.decorations.equals(PotDecorations.EMPTY)) {
         output.store("sherds", PotDecorations.CODEC, this.decorations);
      }

      if (!this.trySaveLootTable(output) && !this.item.isEmpty()) {
         output.store("item", ItemStack.CODEC, this.item);
      }
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.decorations = input.read("sherds", PotDecorations.CODEC).orElse(PotDecorations.EMPTY);
      if (!this.tryLoadLootTable(input)) {
         this.item = input.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
      } else {
         this.item = ItemStack.EMPTY;
      }
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      CompoundTag compoundTag = new CompoundTag();
      if (!this.decorations.equals(PotDecorations.EMPTY)) {
         compoundTag.store("sherds", PotDecorations.CODEC, this.decorations);
      }

      return compoundTag;
   }

   public Direction getDirection() {
      return this.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
   }

   public PotDecorations getDecorations() {
      return this.decorations;
   }

   public static ItemStack createDecoratedPotItem(PotDecorations decorations) {
      ItemStack defaultInstance = Items.DECORATED_POT.getDefaultInstance();
      defaultInstance.set(DataComponents.POT_DECORATIONS, decorations);
      return defaultInstance;
   }

   @Override
   public @Nullable ResourceKey<LootTable> getLootTable() {
      return this.lootTable;
   }

   @Override
   public void setLootTable(@Nullable ResourceKey<LootTable> lootTable) {
      this.lootTable = lootTable;
   }

   @Override
   public long getLootTableSeed() {
      return this.lootTableSeed;
   }

   @Override
   public void setLootTableSeed(long seed) {
      this.lootTableSeed = seed;
   }

   @Override
   protected void collectImplicitComponents(DataComponentMap.Builder components) {
      super.collectImplicitComponents(components);
      components.set(DataComponents.POT_DECORATIONS, this.decorations);
      components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(this.item)));
   }

   @Override
   protected void applyImplicitComponents(DataComponentGetter componentGetter) {
      super.applyImplicitComponents(componentGetter);
      this.decorations = componentGetter.getOrDefault(DataComponents.POT_DECORATIONS, PotDecorations.EMPTY);
      this.item = componentGetter.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyOne();
   }

   @Override
   public void removeComponentsFromTag(ValueOutput output) {
      super.removeComponentsFromTag(output);
      output.discard("sherds");
      output.discard("item");
   }

   @Override
   public ItemStack getTheItem() {
      this.unpackLootTable(null);
      return this.item;
   }

   @Override
   public ItemStack splitTheItem(int amount) {
      this.unpackLootTable(null);
      ItemStack itemStack = this.item.split(amount);
      if (this.item.isEmpty()) {
         this.item = ItemStack.EMPTY;
      }

      return itemStack;
   }

   @Override
   public void setTheItem(ItemStack item) {
      this.unpackLootTable(null);
      this.item = item;
   }

   @Override
   public BlockEntity getContainerBlockEntity() {
      return this;
   }

   public void wobble(DecoratedPotBlockEntity.WobbleStyle style) {
      if (super.level != null && !super.level.isClientSide()) {
         super.level.blockEvent(this.getBlockPos(), this.getBlockState().getBlock(), 1, style.ordinal());
      }
   }

   @Override
   public boolean triggerEvent(int id, int type) {
      if (super.level != null && id == 1 && type >= 0 && type < DecoratedPotBlockEntity.WobbleStyle.values().length) {
         this.wobbleStartedAtTick = super.level.getGameTime();
         this.lastWobbleStyle = DecoratedPotBlockEntity.WobbleStyle.values()[type];
         return true;
      } else {
         return super.triggerEvent(id, type);
      }
   }

   public enum WobbleStyle {
      POSITIVE(7),
      NEGATIVE(10);

      public final int duration;

      WobbleStyle(final int duration) {
         this.duration = duration;
      }
   }
}
