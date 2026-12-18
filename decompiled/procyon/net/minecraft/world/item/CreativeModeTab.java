// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.ItemLike;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import java.util.function.Supplier;
import java.util.Set;
import java.util.Collection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class CreativeModeTab
{
    static final Identifier DEFAULT_BACKGROUND;
    private final Component displayName;
    Identifier backgroundTexture;
    boolean canScroll;
    boolean showTitle;
    boolean alignedRight;
    private final Row row;
    private final int column;
    private final Type type;
    private ItemStack iconItemStack;
    private Collection<ItemStack> displayItems;
    private Set<ItemStack> displayItemsSearchTab;
    private final Supplier<ItemStack> iconGenerator;
    private final DisplayItemsGenerator displayItemsGenerator;
    
    CreativeModeTab(final Row row, final int column, final Type type, final Component displayName, final Supplier<ItemStack> iconGenerator, final DisplayItemsGenerator displayItemsGenerator) {
        this.backgroundTexture = CreativeModeTab.DEFAULT_BACKGROUND;
        this.canScroll = true;
        this.showTitle = true;
        this.alignedRight = false;
        this.displayItems = ItemStackLinkedSet.createTypeAndComponentsSet();
        this.displayItemsSearchTab = ItemStackLinkedSet.createTypeAndComponentsSet();
        this.row = row;
        this.column = column;
        this.displayName = displayName;
        this.iconGenerator = iconGenerator;
        this.displayItemsGenerator = displayItemsGenerator;
        this.type = type;
    }
    
    public static Identifier createTextureLocation(final String name) {
        return Identifier.withDefaultNamespace("textures/gui/container/creative_inventory/tab_" + name + ".png");
    }
    
    public static Builder builder(final Row row, final int column) {
        return new Builder(row, column);
    }
    
    public Component getDisplayName() {
        return this.displayName;
    }
    
    public ItemStack getIconItem() {
        if (this.iconItemStack == null) {
            this.iconItemStack = this.iconGenerator.get();
        }
        return this.iconItemStack;
    }
    
    public Identifier getBackgroundTexture() {
        return this.backgroundTexture;
    }
    
    public boolean showTitle() {
        return this.showTitle;
    }
    
    public boolean canScroll() {
        return this.canScroll;
    }
    
    public int column() {
        return this.column;
    }
    
    public Row row() {
        return this.row;
    }
    
    public boolean hasAnyItems() {
        return !this.displayItems.isEmpty();
    }
    
    public boolean shouldDisplay() {
        return this.type != Type.CATEGORY || this.hasAnyItems();
    }
    
    public boolean isAlignedRight() {
        return this.alignedRight;
    }
    
    public Type getType() {
        return this.type;
    }
    
    public void buildContents(final ItemDisplayParameters parameters) {
        final ItemDisplayBuilder itemDisplayBuilder = new ItemDisplayBuilder(this, parameters.enabledFeatures);
        final ResourceKey<CreativeModeTab> resourceKey = BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(this).orElseThrow(() -> new IllegalStateException("Unregistered creative tab: " + String.valueOf(this)));
        this.displayItemsGenerator.accept(parameters, itemDisplayBuilder);
        this.displayItems = itemDisplayBuilder.tabContents;
        this.displayItemsSearchTab = itemDisplayBuilder.searchTabContents;
    }
    
    public Collection<ItemStack> getDisplayItems() {
        return this.displayItems;
    }
    
    public Collection<ItemStack> getSearchTabDisplayItems() {
        return this.displayItemsSearchTab;
    }
    
    public boolean contains(final ItemStack stack) {
        return this.displayItemsSearchTab.contains(stack);
    }
    
    static {
        DEFAULT_BACKGROUND = createTextureLocation("items");
    }
    
    public static class Builder
    {
        private static final DisplayItemsGenerator EMPTY_GENERATOR;
        private final Row row;
        private final int column;
        private Component displayName;
        private Supplier<ItemStack> iconGenerator;
        private DisplayItemsGenerator displayItemsGenerator;
        private boolean canScroll;
        private boolean showTitle;
        private boolean alignedRight;
        private Type type;
        private Identifier backgroundTexture;
        
        public Builder(final Row row, final int column) {
            this.displayName = Component.empty();
            this.iconGenerator = (() -> ItemStack.EMPTY);
            this.displayItemsGenerator = Builder.EMPTY_GENERATOR;
            this.canScroll = true;
            this.showTitle = true;
            this.alignedRight = false;
            this.type = Type.CATEGORY;
            this.backgroundTexture = CreativeModeTab.DEFAULT_BACKGROUND;
            this.row = row;
            this.column = column;
        }
        
        public Builder title(final Component title) {
            this.displayName = title;
            return this;
        }
        
        public Builder icon(final Supplier<ItemStack> icon) {
            this.iconGenerator = icon;
            return this;
        }
        
        public Builder displayItems(final DisplayItemsGenerator displayItemsGenerator) {
            this.displayItemsGenerator = displayItemsGenerator;
            return this;
        }
        
        public Builder alignedRight() {
            this.alignedRight = true;
            return this;
        }
        
        public Builder hideTitle() {
            this.showTitle = false;
            return this;
        }
        
        public Builder noScrollBar() {
            this.canScroll = false;
            return this;
        }
        
        protected Builder type(final Type type) {
            this.type = type;
            return this;
        }
        
        public Builder backgroundTexture(final Identifier backgroundTexture) {
            this.backgroundTexture = backgroundTexture;
            return this;
        }
        
        public CreativeModeTab build() {
            if ((this.type == Type.HOTBAR || this.type == Type.INVENTORY) && this.displayItemsGenerator != Builder.EMPTY_GENERATOR) {
                throw new IllegalStateException("Special tabs can't have display items");
            }
            final CreativeModeTab creativeModeTab = new CreativeModeTab(this.row, this.column, this.type, this.displayName, this.iconGenerator, this.displayItemsGenerator);
            creativeModeTab.alignedRight = this.alignedRight;
            creativeModeTab.showTitle = this.showTitle;
            creativeModeTab.canScroll = this.canScroll;
            creativeModeTab.backgroundTexture = this.backgroundTexture;
            return creativeModeTab;
        }
        
        static {
            EMPTY_GENERATOR = ((parameters, output) -> {});
        }
    }
    
    static class ItemDisplayBuilder implements Output
    {
        public final Collection<ItemStack> tabContents;
        public final Set<ItemStack> searchTabContents;
        private final CreativeModeTab tab;
        private final FeatureFlagSet featureFlagSet;
        
        public ItemDisplayBuilder(final CreativeModeTab tab, final FeatureFlagSet featureFlagSet) {
            this.tabContents = ItemStackLinkedSet.createTypeAndComponentsSet();
            this.searchTabContents = ItemStackLinkedSet.createTypeAndComponentsSet();
            this.tab = tab;
            this.featureFlagSet = featureFlagSet;
        }
        
        @Override
        public void accept(final ItemStack stack, final TabVisibility tabVisibility) {
            if (stack.getCount() != 1) {
                throw new IllegalArgumentException("Stack size must be exactly 1");
            }
            final boolean flag = this.tabContents.contains(stack) && tabVisibility != TabVisibility.SEARCH_TAB_ONLY;
            if (flag) {
                throw new IllegalStateException("Accidentally adding the same item stack twice " + stack.getDisplayName().getString() + " to a Creative Mode Tab: " + this.tab.getDisplayName().getString());
            }
            if (stack.getItem().isEnabled(this.featureFlagSet)) {
                switch (tabVisibility.ordinal()) {
                    case 0: {
                        this.tabContents.add(stack);
                        this.searchTabContents.add(stack);
                        break;
                    }
                    case 1: {
                        this.tabContents.add(stack);
                        break;
                    }
                    case 2: {
                        this.searchTabContents.add(stack);
                        break;
                    }
                }
            }
        }
    }
    
    record ItemDisplayParameters(FeatureFlagSet enabledFeatures, boolean hasPermissions, HolderLookup.Provider holders) {
        public boolean needsUpdate(final FeatureFlagSet enabledFeatures, final boolean hasPermissions, final HolderLookup.Provider holders) {
            return !this.enabledFeatures.equals(enabledFeatures) || this.hasPermissions != hasPermissions || this.holders != holders;
        }
    }
    
    public interface Output
    {
        void accept(final ItemStack p0, final TabVisibility p1);
        
        default void accept(final ItemStack stack) {
            this.accept(stack, TabVisibility.PARENT_AND_SEARCH_TABS);
        }
        
        default void accept(final ItemLike item, final TabVisibility tabVisibility) {
            this.accept(new ItemStack(item), tabVisibility);
        }
        
        default void accept(final ItemLike item) {
            this.accept(new ItemStack(item), TabVisibility.PARENT_AND_SEARCH_TABS);
        }
        
        default void acceptAll(final Collection<ItemStack> stacks, final TabVisibility tabVisibility) {
            stacks.forEach(stack -> this.accept(stack, tabVisibility));
        }
        
        default void acceptAll(final Collection<ItemStack> stacks) {
            this.acceptAll(stacks, TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }
    
    public enum Row
    {
        TOP, 
        BOTTOM;
    }
    
    protected enum TabVisibility
    {
        PARENT_AND_SEARCH_TABS, 
        PARENT_TAB_ONLY, 
        SEARCH_TAB_ONLY;
    }
    
    public enum Type
    {
        CATEGORY, 
        INVENTORY, 
        HOTBAR, 
        SEARCH;
    }
    
    @FunctionalInterface
    public interface DisplayItemsGenerator
    {
        void accept(final ItemDisplayParameters p0, final Output p1);
    }
}
