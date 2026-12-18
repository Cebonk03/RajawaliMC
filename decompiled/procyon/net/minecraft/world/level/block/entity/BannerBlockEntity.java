// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.network.protocol.Packet;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;

public class BannerBlockEntity extends BlockEntity implements Nameable
{
    public static final int MAX_PATTERNS = 6;
    private static final String TAG_PATTERNS = "patterns";
    private static final Component DEFAULT_NAME;
    public Component name;
    public DyeColor baseColor;
    private BannerPatternLayers patterns;
    ThreadLocal<Boolean> serialisingForNetwork;
    
    public BannerBlockEntity(final BlockPos pos, final BlockState blockState) {
        this(pos, blockState, ((AbstractBannerBlock)blockState.getBlock()).getColor());
    }
    
    public BannerBlockEntity(final BlockPos pos, final BlockState blockState, final DyeColor baseColor) {
        super(BlockEntityType.BANNER, pos, blockState);
        this.patterns = BannerPatternLayers.EMPTY;
        this.serialisingForNetwork = ThreadLocal.withInitial(() -> Boolean.FALSE);
        this.baseColor = baseColor;
    }
    
    @Override
    public Component getName() {
        return (this.name != null) ? this.name : BannerBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    public Component getCustomName() {
        return this.name;
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!this.patterns.equals(BannerPatternLayers.EMPTY) || this.serialisingForNetwork.get()) {
            output.store("patterns", BannerPatternLayers.CODEC, this.patterns);
        }
        output.storeNullable("CustomName", ComponentSerialization.CODEC, this.name);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.name = BlockEntity.parseCustomNameSafe(input, "CustomName");
        this.setPatterns(input.read("patterns", BannerPatternLayers.CODEC).orElse(BannerPatternLayers.EMPTY));
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        final Boolean wasSerialisingForNetwork = this.serialisingForNetwork.get();
        try {
            this.serialisingForNetwork.set(Boolean.TRUE);
            return this.saveWithoutMetadata(registries);
        }
        finally {
            this.serialisingForNetwork.set(wasSerialisingForNetwork);
        }
    }
    
    public BannerPatternLayers getPatterns() {
        return this.patterns;
    }
    
    public ItemStack getItem() {
        final ItemStack itemStack = new ItemStack(BannerBlock.byColor(this.baseColor));
        itemStack.applyComponents(this.collectComponents());
        return itemStack;
    }
    
    public DyeColor getBaseColor() {
        return this.baseColor;
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        this.setPatterns(componentGetter.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
        this.name = componentGetter.get((DataComponentType<? extends Component>)DataComponents.CUSTOM_NAME);
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.BANNER_PATTERNS, this.patterns);
        components.set(DataComponents.CUSTOM_NAME, this.name);
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard("patterns");
        output.discard("CustomName");
    }
    
    public void setPatterns(BannerPatternLayers bannerPatternLayers) {
        if (bannerPatternLayers.layers().size() > 20) {
            bannerPatternLayers = new BannerPatternLayers(List.copyOf((Collection<? extends BannerPatternLayers.Layer>)bannerPatternLayers.layers().subList(0, 20)));
        }
        this.patterns = bannerPatternLayers;
    }
    
    static {
        DEFAULT_NAME = Component.translatable("block.minecraft.banner");
    }
}
