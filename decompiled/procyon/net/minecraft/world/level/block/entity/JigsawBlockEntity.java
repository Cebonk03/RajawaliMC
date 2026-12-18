// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.core.FrontAndTop;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.data.worldgen.Pools;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.resources.ResourceKey;
import com.mojang.serialization.Codec;

public class JigsawBlockEntity extends BlockEntity
{
    public static final Codec<ResourceKey<StructureTemplatePool>> POOL_CODEC;
    public static final Identifier EMPTY_ID;
    private static final int DEFAULT_PLACEMENT_PRIORITY = 0;
    private static final int DEFAULT_SELECTION_PRIORITY = 0;
    public static final String TARGET = "target";
    public static final String POOL = "pool";
    public static final String JOINT = "joint";
    public static final String PLACEMENT_PRIORITY = "placement_priority";
    public static final String SELECTION_PRIORITY = "selection_priority";
    public static final String NAME = "name";
    public static final String FINAL_STATE = "final_state";
    public static final String DEFAULT_FINAL_STATE = "minecraft:air";
    private Identifier name;
    private Identifier target;
    private ResourceKey<StructureTemplatePool> pool;
    private JointType joint;
    private String finalState;
    private int placementPriority;
    private int selectionPriority;
    
    public JigsawBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.JIGSAW, pos, blockState);
        this.name = JigsawBlockEntity.EMPTY_ID;
        this.target = JigsawBlockEntity.EMPTY_ID;
        this.pool = Pools.EMPTY;
        this.joint = JointType.ROLLABLE;
        this.finalState = "minecraft:air";
        this.placementPriority = 0;
        this.selectionPriority = 0;
    }
    
    public Identifier getName() {
        return this.name;
    }
    
    public Identifier getTarget() {
        return this.target;
    }
    
    public ResourceKey<StructureTemplatePool> getPool() {
        return this.pool;
    }
    
    public String getFinalState() {
        return this.finalState;
    }
    
    public JointType getJoint() {
        return this.joint;
    }
    
    public int getPlacementPriority() {
        return this.placementPriority;
    }
    
    public int getSelectionPriority() {
        return this.selectionPriority;
    }
    
    public void setName(final Identifier name) {
        this.name = name;
    }
    
    public void setTarget(final Identifier target) {
        this.target = target;
    }
    
    public void setPool(final ResourceKey<StructureTemplatePool> pool) {
        this.pool = pool;
    }
    
    public void setFinalState(final String finalState) {
        this.finalState = finalState;
    }
    
    public void setJoint(final JointType joint) {
        this.joint = joint;
    }
    
    public void setPlacementPriority(final int placementPriority) {
        this.placementPriority = placementPriority;
    }
    
    public void setSelectionPriority(final int selectionPriority) {
        this.selectionPriority = selectionPriority;
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.store("name", Identifier.CODEC, this.name);
        output.store("target", Identifier.CODEC, this.target);
        output.store("pool", JigsawBlockEntity.POOL_CODEC, this.pool);
        output.putString("final_state", this.finalState);
        output.store("joint", JointType.CODEC, this.joint);
        output.putInt("placement_priority", this.placementPriority);
        output.putInt("selection_priority", this.selectionPriority);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.name = input.read("name", Identifier.CODEC).orElse(JigsawBlockEntity.EMPTY_ID);
        this.target = input.read("target", Identifier.CODEC).orElse(JigsawBlockEntity.EMPTY_ID);
        this.pool = input.read("pool", JigsawBlockEntity.POOL_CODEC).orElse(Pools.EMPTY);
        this.finalState = input.getStringOr("final_state", "minecraft:air");
        this.joint = input.read("joint", JointType.CODEC).orElseGet(() -> StructureTemplate.getDefaultJointType(this.getBlockState()));
        this.placementPriority = input.getIntOr("placement_priority", 0);
        this.selectionPriority = input.getIntOr("selection_priority", 0);
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    public void generate(final ServerLevel level, final int maxDepth, final boolean keepJigsaws) {
        final BlockPos blockPos = this.getBlockPos().relative(this.getBlockState().getValue(JigsawBlock.ORIENTATION).front());
        final Registry<StructureTemplatePool> registry = level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends StructureTemplatePool>>)Registries.TEMPLATE_POOL);
        final Holder<StructureTemplatePool> orThrow = registry.get(this.pool).orElse(null);
        if (orThrow == null) {
            return;
        }
        JigsawPlacement.generateJigsaw(level, orThrow, this.target, maxDepth, blockPos, keepJigsaws);
    }
    
    static {
        POOL_CODEC = ResourceKey.codec((ResourceKey<? extends Registry<StructureTemplatePool>>)Registries.TEMPLATE_POOL);
        EMPTY_ID = Identifier.withDefaultNamespace("empty");
    }
    
    public enum JointType implements StringRepresentable
    {
        ROLLABLE("rollable"), 
        ALIGNED("aligned");
        
        public static final EnumCodec<JointType> CODEC;
        private final String name;
        
        private JointType(final String name) {
            this.name = name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public Component getTranslatedName() {
            return Component.translatable("jigsaw_block.joint." + this.name);
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(JointType::values);
        }
    }
}
