// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.network.protocol.Packet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.ResolvableProfile;

public class SkullBlockEntity extends BlockEntity
{
    private static final String TAG_PROFILE = "profile";
    private static final String TAG_NOTE_BLOCK_SOUND = "note_block_sound";
    private static final String TAG_CUSTOM_NAME = "custom_name";
    public ResolvableProfile owner;
    public Identifier noteBlockSound;
    private int animationTickCount;
    private boolean isAnimating;
    public Component customName;
    
    public SkullBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.SKULL, pos, blockState);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("profile", ResolvableProfile.CODEC, this.owner);
        output.storeNullable("note_block_sound", Identifier.CODEC, this.noteBlockSound);
        output.storeNullable("custom_name", ComponentSerialization.CODEC, this.customName);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.owner = input.read("profile", ResolvableProfile.CODEC).orElse(null);
        this.noteBlockSound = input.read("note_block_sound", Identifier.CODEC).orElse(null);
        this.customName = BlockEntity.parseCustomNameSafe(input, "custom_name");
    }
    
    public static void animation(final Level level, final BlockPos pos, final BlockState state, final SkullBlockEntity blockEntity) {
        if (state.hasProperty(AbstractSkullBlock.POWERED) && state.getValue((Property<Boolean>)AbstractSkullBlock.POWERED)) {
            blockEntity.isAnimating = true;
            ++blockEntity.animationTickCount;
        }
        else {
            blockEntity.isAnimating = false;
        }
    }
    
    public float getAnimation(final float partialTick) {
        return this.isAnimating ? (this.animationTickCount + partialTick) : ((float)this.animationTickCount);
    }
    
    public ResolvableProfile getOwnerProfile() {
        return this.owner;
    }
    
    public Identifier getNoteBlockSound() {
        return this.noteBlockSound;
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
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        this.owner = componentGetter.get((DataComponentType<? extends ResolvableProfile>)DataComponents.PROFILE);
        this.noteBlockSound = componentGetter.get((DataComponentType<? extends Identifier>)DataComponents.NOTE_BLOCK_SOUND);
        this.customName = componentGetter.get((DataComponentType<? extends Component>)DataComponents.CUSTOM_NAME);
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.PROFILE, this.owner);
        components.set(DataComponents.NOTE_BLOCK_SOUND, this.noteBlockSound);
        components.set(DataComponents.CUSTOM_NAME, this.customName);
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("profile");
        output.discard("note_block_sound");
        output.discard("custom_name");
    }
}
