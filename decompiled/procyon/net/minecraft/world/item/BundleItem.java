// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.util.ARGB;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import java.util.stream.Stream;
import java.util.List;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.function.Function;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.math.Fraction;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BundleContents;

public class BundleItem extends Item
{
    public static final int MAX_SHOWN_GRID_ITEMS_X = 4;
    public static final int MAX_SHOWN_GRID_ITEMS_Y = 3;
    public static final int MAX_SHOWN_GRID_ITEMS = 12;
    public static final int OVERFLOWING_MAX_SHOWN_GRID_ITEMS = 11;
    private static final int FULL_BAR_COLOR;
    private static final int BAR_COLOR;
    private static final int TICKS_AFTER_FIRST_THROW = 10;
    private static final int TICKS_BETWEEN_THROWS = 2;
    private static final int TICKS_MAX_THROW_DURATION = 200;
    
    public BundleItem(final Properties properties) {
        super(properties);
    }
    
    public static float getFullnessDisplay(final ItemStack stack) {
        final BundleContents bundleContents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return bundleContents.weight().floatValue();
    }
    
    @Override
    public boolean overrideStackedOnOther(final ItemStack stack, final Slot slot, final ClickAction action, final Player player) {
        final BundleContents bundleContents = stack.get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS);
        if (bundleContents == null) {
            return false;
        }
        final ItemStack item = slot.getItem();
        final BundleContents.Mutable mutable = new BundleContents.Mutable(bundleContents);
        if (action == ClickAction.PRIMARY && !item.isEmpty()) {
            if (mutable.tryTransfer(slot, player) > 0) {
                playInsertSound(player);
            }
            else {
                playInsertFailSound(player);
            }
            stack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
            this.broadcastChangesOnContainerMenu(player);
            return true;
        }
        if (action == ClickAction.SECONDARY && item.isEmpty()) {
            final ItemStack itemStack = mutable.removeOne();
            if (itemStack != null) {
                final ItemStack itemStack2 = slot.safeInsert(itemStack);
                if (itemStack2.getCount() > 0) {
                    mutable.tryInsert(itemStack2);
                }
                else {
                    playRemoveOneSound(player);
                }
            }
            stack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
            this.broadcastChangesOnContainerMenu(player);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean overrideOtherStackedOnMe(final ItemStack stack, final ItemStack other, final Slot slot, final ClickAction action, final Player player, final SlotAccess access) {
        if (action == ClickAction.PRIMARY && other.isEmpty()) {
            toggleSelectedItem(stack, -1);
            return false;
        }
        final BundleContents bundleContents = stack.get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS);
        if (bundleContents == null) {
            return false;
        }
        final BundleContents.Mutable mutable = new BundleContents.Mutable(bundleContents);
        if (action == ClickAction.PRIMARY && !other.isEmpty()) {
            if (slot.allowModification(player) && mutable.tryInsert(other) > 0) {
                playInsertSound(player);
            }
            else {
                playInsertFailSound(player);
            }
            stack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
            this.broadcastChangesOnContainerMenu(player);
            return true;
        }
        if (action == ClickAction.SECONDARY && other.isEmpty()) {
            if (slot.allowModification(player)) {
                final ItemStack itemStack = mutable.removeOne();
                if (itemStack != null) {
                    playRemoveOneSound(player);
                    access.set(itemStack);
                }
            }
            stack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
            this.broadcastChangesOnContainerMenu(player);
            return true;
        }
        toggleSelectedItem(stack, -1);
        return false;
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.SUCCESS;
    }
    
    private void dropContent(final Level level, final Player player, final ItemStack stack) {
        if (this.dropContent(stack, player)) {
            playDropContentsSound(level, player);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
    }
    
    @Override
    public boolean isBarVisible(final ItemStack stack) {
        final BundleContents bundleContents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return bundleContents.weight().compareTo(Fraction.ZERO) > 0;
    }
    
    @Override
    public int getBarWidth(final ItemStack stack) {
        final BundleContents bundleContents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return Math.min(1 + Mth.mulAndTruncate(bundleContents.weight(), 12), 13);
    }
    
    @Override
    public int getBarColor(final ItemStack stack) {
        final BundleContents bundleContents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return (bundleContents.weight().compareTo(Fraction.ONE) >= 0) ? BundleItem.FULL_BAR_COLOR : BundleItem.BAR_COLOR;
    }
    
    public static void toggleSelectedItem(final ItemStack bundle, final int selectedItem) {
        final BundleContents bundleContents = bundle.get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS);
        if (bundleContents != null) {
            final BundleContents.Mutable mutable = new BundleContents.Mutable(bundleContents);
            mutable.toggleSelectedItem(selectedItem);
            bundle.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
        }
    }
    
    public static boolean hasSelectedItem(final ItemStack bundle) {
        final BundleContents bundleContents = bundle.get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS);
        return bundleContents != null && bundleContents.getSelectedItem() != -1;
    }
    
    public static int getSelectedItem(final ItemStack bundle) {
        final BundleContents bundleContents = bundle.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return bundleContents.getSelectedItem();
    }
    
    public static ItemStack getSelectedItemStack(final ItemStack bundle) {
        final BundleContents bundleContents = bundle.get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS);
        return (bundleContents != null && bundleContents.getSelectedItem() != -1) ? bundleContents.getItemUnsafe(bundleContents.getSelectedItem()) : ItemStack.EMPTY;
    }
    
    public static int getNumberOfItemsToShow(final ItemStack bundle) {
        final BundleContents bundleContents = bundle.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        return bundleContents.getNumberOfItemsToShow();
    }
    
    private boolean dropContent(final ItemStack stack, final Player player) {
        final BundleContents bundleContents = stack.get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS);
        if (bundleContents == null || bundleContents.isEmpty()) {
            return false;
        }
        final Optional<ItemStack> optional = removeOneItemFromBundle(stack, player, bundleContents);
        if (optional.isPresent()) {
            player.drop(optional.get(), true);
            return true;
        }
        return false;
    }
    
    private static Optional<ItemStack> removeOneItemFromBundle(final ItemStack stack, final Player player, final BundleContents bundleContents) {
        final BundleContents.Mutable mutable = new BundleContents.Mutable(bundleContents);
        final ItemStack itemStack = mutable.removeOne();
        if (itemStack != null) {
            playRemoveOneSound(player);
            stack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
            return Optional.of(itemStack);
        }
        return Optional.empty();
    }
    
    @Override
    public void onUseTick(final Level level, final LivingEntity livingEntity, final ItemStack stack, final int remainingUseDuration) {
        if (livingEntity instanceof final Player player) {
            final int useDuration = this.getUseDuration(stack, livingEntity);
            final boolean flag = remainingUseDuration == useDuration;
            if (flag || (remainingUseDuration < useDuration - 10 && remainingUseDuration % 2 == 0)) {
                this.dropContent(level, player, stack);
            }
        }
    }
    
    @Override
    public int getUseDuration(final ItemStack stack, final LivingEntity entity) {
        return 200;
    }
    
    @Override
    public ItemUseAnimation getUseAnimation(final ItemStack stack) {
        return ItemUseAnimation.BUNDLE;
    }
    
    @Override
    public Optional<TooltipComponent> getTooltipImage(final ItemStack stack) {
        final TooltipDisplay tooltipDisplay = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        return tooltipDisplay.shows(DataComponents.BUNDLE_CONTENTS) ? Optional.ofNullable((Object)stack.get((DataComponentType<? extends T>)DataComponents.BUNDLE_CONTENTS)).map((Function<? super Object, ? extends TooltipComponent>)BundleTooltip::new) : Optional.empty();
    }
    
    @Override
    public void onDestroyed(final ItemEntity itemEntity) {
        final BundleContents bundleContents = itemEntity.getItem().get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS);
        if (bundleContents != null) {
            itemEntity.getItem().set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
            ItemUtils.onContainerDestroyed(itemEntity, bundleContents.itemsCopy());
        }
    }
    
    public static List<BundleItem> getAllBundleItemColors() {
        return Stream.of(new Item[] { Items.BUNDLE, Items.WHITE_BUNDLE, Items.ORANGE_BUNDLE, Items.MAGENTA_BUNDLE, Items.LIGHT_BLUE_BUNDLE, Items.YELLOW_BUNDLE, Items.LIME_BUNDLE, Items.PINK_BUNDLE, Items.GRAY_BUNDLE, Items.LIGHT_GRAY_BUNDLE, Items.CYAN_BUNDLE, Items.BLACK_BUNDLE, Items.BROWN_BUNDLE, Items.GREEN_BUNDLE, Items.RED_BUNDLE, Items.BLUE_BUNDLE, Items.PURPLE_BUNDLE }).map(item -> item).toList();
    }
    
    public static Item getByColor(final DyeColor color) {
        return switch (color) {
            default -> throw new MatchException(null, null);
            case WHITE -> Items.WHITE_BUNDLE;
            case ORANGE -> Items.ORANGE_BUNDLE;
            case MAGENTA -> Items.MAGENTA_BUNDLE;
            case LIGHT_BLUE -> Items.LIGHT_BLUE_BUNDLE;
            case YELLOW -> Items.YELLOW_BUNDLE;
            case LIME -> Items.LIME_BUNDLE;
            case PINK -> Items.PINK_BUNDLE;
            case GRAY -> Items.GRAY_BUNDLE;
            case LIGHT_GRAY -> Items.LIGHT_GRAY_BUNDLE;
            case CYAN -> Items.CYAN_BUNDLE;
            case BLUE -> Items.BLUE_BUNDLE;
            case BROWN -> Items.BROWN_BUNDLE;
            case GREEN -> Items.GREEN_BUNDLE;
            case RED -> Items.RED_BUNDLE;
            case BLACK -> Items.BLACK_BUNDLE;
            case PURPLE -> Items.PURPLE_BUNDLE;
        };
    }
    
    private static void playRemoveOneSound(final Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8f, 0.8f + entity.level().getRandom().nextFloat() * 0.4f);
    }
    
    private static void playInsertSound(final Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8f, 0.8f + entity.level().getRandom().nextFloat() * 0.4f);
    }
    
    private static void playInsertFailSound(final Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0f, 1.0f);
    }
    
    private static void playDropContentsSound(final Level level, final Entity entity) {
        level.playSound(null, entity.blockPosition(), SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.PLAYERS, 0.8f, 0.8f + entity.level().getRandom().nextFloat() * 0.4f);
    }
    
    private void broadcastChangesOnContainerMenu(final Player player) {
        final AbstractContainerMenu abstractContainerMenu = player.containerMenu;
        if (abstractContainerMenu != null) {
            abstractContainerMenu.slotsChanged(player.getInventory());
        }
    }
    
    static {
        FULL_BAR_COLOR = ARGB.colorFromFloat(1.0f, 1.0f, 0.33f, 0.33f);
        BAR_COLOR = ARGB.colorFromFloat(1.0f, 0.44f, 0.53f, 1.0f);
    }
}
