// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data;

import net.minecraft.util.StringUtil;
import java.util.Optional;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.world.level.block.Block;

public class BlockFamily
{
    private final Block baseBlock;
    final Map<Variant, Block> variants;
    boolean generateModel;
    boolean generateRecipe;
    String recipeGroupPrefix;
    String recipeUnlockedBy;
    
    BlockFamily(final Block baseBlock) {
        this.variants = (Map<Variant, Block>)Maps.newHashMap();
        this.generateModel = true;
        this.generateRecipe = true;
        this.baseBlock = baseBlock;
    }
    
    public Block getBaseBlock() {
        return this.baseBlock;
    }
    
    public Map<Variant, Block> getVariants() {
        return this.variants;
    }
    
    public Block get(final Variant variant) {
        return this.variants.get(variant);
    }
    
    public boolean shouldGenerateModel() {
        return this.generateModel;
    }
    
    public boolean shouldGenerateRecipe() {
        return this.generateRecipe;
    }
    
    public Optional<String> getRecipeGroupPrefix() {
        return StringUtil.isBlank(this.recipeGroupPrefix) ? Optional.empty() : Optional.of(this.recipeGroupPrefix);
    }
    
    public Optional<String> getRecipeUnlockedBy() {
        return StringUtil.isBlank(this.recipeUnlockedBy) ? Optional.empty() : Optional.of(this.recipeUnlockedBy);
    }
    
    public static class Builder
    {
        private final BlockFamily family;
        
        public Builder(final Block baseBlock) {
            this.family = new BlockFamily(baseBlock);
        }
        
        public BlockFamily getFamily() {
            return this.family;
        }
        
        public Builder button(final Block buttonBlock) {
            this.family.variants.put(Variant.BUTTON, buttonBlock);
            return this;
        }
        
        public Builder chiseled(final Block chiseledBlock) {
            this.family.variants.put(Variant.CHISELED, chiseledBlock);
            return this;
        }
        
        public Builder mosaic(final Block mosaicBlock) {
            this.family.variants.put(Variant.MOSAIC, mosaicBlock);
            return this;
        }
        
        public Builder cracked(final Block crackedBlock) {
            this.family.variants.put(Variant.CRACKED, crackedBlock);
            return this;
        }
        
        public Builder cut(final Block cutBlock) {
            this.family.variants.put(Variant.CUT, cutBlock);
            return this;
        }
        
        public Builder door(final Block doorBlock) {
            this.family.variants.put(Variant.DOOR, doorBlock);
            return this;
        }
        
        public Builder customFence(final Block customFenceBlock) {
            this.family.variants.put(Variant.CUSTOM_FENCE, customFenceBlock);
            return this;
        }
        
        public Builder fence(final Block fenceBlock) {
            this.family.variants.put(Variant.FENCE, fenceBlock);
            return this;
        }
        
        public Builder customFenceGate(final Block customFenceGateBlock) {
            this.family.variants.put(Variant.CUSTOM_FENCE_GATE, customFenceGateBlock);
            return this;
        }
        
        public Builder fenceGate(final Block fenceGateBlock) {
            this.family.variants.put(Variant.FENCE_GATE, fenceGateBlock);
            return this;
        }
        
        public Builder sign(final Block signBlock, final Block wallSignBlock) {
            this.family.variants.put(Variant.SIGN, signBlock);
            this.family.variants.put(Variant.WALL_SIGN, wallSignBlock);
            return this;
        }
        
        public Builder slab(final Block slabBlock) {
            this.family.variants.put(Variant.SLAB, slabBlock);
            return this;
        }
        
        public Builder stairs(final Block stairsBlock) {
            this.family.variants.put(Variant.STAIRS, stairsBlock);
            return this;
        }
        
        public Builder pressurePlate(final Block pressurePlateBlock) {
            this.family.variants.put(Variant.PRESSURE_PLATE, pressurePlateBlock);
            return this;
        }
        
        public Builder polished(final Block polishedBlock) {
            this.family.variants.put(Variant.POLISHED, polishedBlock);
            return this;
        }
        
        public Builder trapdoor(final Block trapdoorBlock) {
            this.family.variants.put(Variant.TRAPDOOR, trapdoorBlock);
            return this;
        }
        
        public Builder wall(final Block wallBlock) {
            this.family.variants.put(Variant.WALL, wallBlock);
            return this;
        }
        
        public Builder dontGenerateModel() {
            this.family.generateModel = false;
            return this;
        }
        
        public Builder dontGenerateRecipe() {
            this.family.generateRecipe = false;
            return this;
        }
        
        public Builder recipeGroupPrefix(final String recipeGroupPrefix) {
            this.family.recipeGroupPrefix = recipeGroupPrefix;
            return this;
        }
        
        public Builder recipeUnlockedBy(final String recipeUnlockedBy) {
            this.family.recipeUnlockedBy = recipeUnlockedBy;
            return this;
        }
    }
    
    public enum Variant
    {
        BUTTON("button"), 
        CHISELED("chiseled"), 
        CRACKED("cracked"), 
        CUT("cut"), 
        DOOR("door"), 
        CUSTOM_FENCE("fence"), 
        FENCE("fence"), 
        CUSTOM_FENCE_GATE("fence_gate"), 
        FENCE_GATE("fence_gate"), 
        MOSAIC("mosaic"), 
        SIGN("sign"), 
        SLAB("slab"), 
        STAIRS("stairs"), 
        PRESSURE_PLATE("pressure_plate"), 
        POLISHED("polished"), 
        TRAPDOOR("trapdoor"), 
        WALL("wall"), 
        WALL_SIGN("wall_sign");
        
        private final String recipeGroup;
        
        private Variant(final String recipeGroup) {
            this.recipeGroup = recipeGroup;
        }
        
        public String getRecipeGroup() {
            return this.recipeGroup;
        }
    }
}
