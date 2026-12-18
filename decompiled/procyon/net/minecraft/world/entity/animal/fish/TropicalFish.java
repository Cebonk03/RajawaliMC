// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.fish;

import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.util.StringRepresentable;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import java.util.List;
import net.minecraft.network.syncher.EntityDataAccessor;

public class TropicalFish extends AbstractSchoolingFish
{
    public static final Variant DEFAULT_VARIANT;
    public static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT;
    public static final List<Variant> COMMON_VARIANTS;
    private boolean isSchool;
    
    public TropicalFish(final EntityType<? extends TropicalFish> type, final Level level) {
        super(type, level);
        this.isSchool = true;
    }
    
    public static String getPredefinedName(final int variantId) {
        return "entity.minecraft.tropical_fish.predefined." + variantId;
    }
    
    static int packVariant(final Pattern pattern, final DyeColor baseColor, final DyeColor patternColor) {
        return (pattern.getPackedId() & 0xFFFF) | (baseColor.getId() & 0xFF) << 16 | (patternColor.getId() & 0xFF) << 24;
    }
    
    public static DyeColor getBaseColor(final int variantId) {
        return DyeColor.byId(variantId >> 16 & 0xFF);
    }
    
    public static DyeColor getPatternColor(final int variantId) {
        return DyeColor.byId(variantId >> 24 & 0xFF);
    }
    
    public static Pattern getPattern(final int variantId) {
        return Pattern.byId(variantId & 0xFFFF);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TropicalFish.DATA_ID_TYPE_VARIANT, TropicalFish.DEFAULT_VARIANT.getPackedId());
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Variant", Variant.CODEC, new Variant(this.getPackedVariant()));
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        final Variant variant = input.read("Variant", Variant.CODEC).orElse(TropicalFish.DEFAULT_VARIANT);
        this.setPackedVariant(variant.getPackedId());
    }
    
    public void setPackedVariant(final int packedVariant) {
        super.entityData.set(TropicalFish.DATA_ID_TYPE_VARIANT, packedVariant);
    }
    
    @Override
    public boolean isMaxGroupSizeReached(final int size) {
        return !this.isSchool;
    }
    
    public int getPackedVariant() {
        return super.entityData.get(TropicalFish.DATA_ID_TYPE_VARIANT);
    }
    
    public DyeColor getBaseColor() {
        return getBaseColor(this.getPackedVariant());
    }
    
    public DyeColor getPatternColor() {
        return getPatternColor(this.getPackedVariant());
    }
    
    public Pattern getPattern() {
        return getPattern(this.getPackedVariant());
    }
    
    private void setPattern(final Pattern pattern) {
        final int packedVariant = this.getPackedVariant();
        final DyeColor baseColor = getBaseColor(packedVariant);
        final DyeColor patternColor = getPatternColor(packedVariant);
        this.setPackedVariant(packVariant(pattern, baseColor, patternColor));
    }
    
    private void setBaseColor(final DyeColor baseColor) {
        final int packedVariant = this.getPackedVariant();
        final Pattern pattern = getPattern(packedVariant);
        final DyeColor patternColor = getPatternColor(packedVariant);
        this.setPackedVariant(packVariant(pattern, baseColor, patternColor));
    }
    
    private void setPatternColor(final DyeColor patternColor) {
        final int packedVariant = this.getPackedVariant();
        final Pattern pattern = getPattern(packedVariant);
        final DyeColor baseColor = getBaseColor(packedVariant);
        this.setPackedVariant(packVariant(pattern, baseColor, patternColor));
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        if (component == DataComponents.TROPICAL_FISH_PATTERN) {
            return Entity.castComponentValue((DataComponentType<T>)component, this.getPattern());
        }
        if (component == DataComponents.TROPICAL_FISH_BASE_COLOR) {
            return Entity.castComponentValue((DataComponentType<T>)component, this.getBaseColor());
        }
        return (component == DataComponents.TROPICAL_FISH_PATTERN_COLOR) ? Entity.castComponentValue((DataComponentType<T>)component, this.getPatternColor()) : super.get(component);
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.TROPICAL_FISH_PATTERN);
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.TROPICAL_FISH_BASE_COLOR);
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.TROPICAL_FISH_PATTERN_COLOR);
        super.applyImplicitComponents(componentGetter);
    }
    
    @Override
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.TROPICAL_FISH_PATTERN) {
            this.setPattern(Entity.castComponentValue(DataComponents.TROPICAL_FISH_PATTERN, value));
            return true;
        }
        if (component == DataComponents.TROPICAL_FISH_BASE_COLOR) {
            this.setBaseColor(Entity.castComponentValue(DataComponents.TROPICAL_FISH_BASE_COLOR, value));
            return true;
        }
        if (component == DataComponents.TROPICAL_FISH_PATTERN_COLOR) {
            this.setPatternColor(Entity.castComponentValue(DataComponents.TROPICAL_FISH_PATTERN_COLOR, value));
            return true;
        }
        return super.applyImplicitComponent(component, value);
    }
    
    @Override
    public void saveToBucketTag(final ItemStack stack) {
        super.saveToBucketTag(stack);
        stack.copyFrom(DataComponents.TROPICAL_FISH_PATTERN, this);
        stack.copyFrom(DataComponents.TROPICAL_FISH_BASE_COLOR, this);
        stack.copyFrom(DataComponents.TROPICAL_FISH_PATTERN_COLOR, this);
    }
    
    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(Items.TROPICAL_FISH_BUCKET);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.TROPICAL_FISH_AMBIENT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.TROPICAL_FISH_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.TROPICAL_FISH_HURT;
    }
    
    @Override
    protected SoundEvent getFlopSound() {
        return SoundEvents.TROPICAL_FISH_FLOP;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        spawnGroupData = super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
        final RandomSource random = level.getRandom();
        Variant variant;
        if (spawnGroupData instanceof final TropicalFishGroupData tropicalFishGroupData) {
            variant = tropicalFishGroupData.variant;
        }
        else if (random.nextFloat() < 0.9) {
            variant = Util.getRandom(TropicalFish.COMMON_VARIANTS, random);
            spawnGroupData = new TropicalFishGroupData(this, variant);
        }
        else {
            this.isSchool = false;
            final Pattern[] patterns = Pattern.values();
            final DyeColor[] dyeColors = DyeColor.values();
            final Pattern pattern = Util.getRandom(patterns, random);
            final DyeColor dyeColor = Util.getRandom(dyeColors, random);
            final DyeColor dyeColor2 = Util.getRandom(dyeColors, random);
            variant = new Variant(pattern, dyeColor, dyeColor2);
        }
        this.setPackedVariant(variant.getPackedId());
        return spawnGroupData;
    }
    
    public static boolean checkTropicalFishSpawnRules(final EntityType<TropicalFish> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return level.getFluidState(pos.below()).is(FluidTags.WATER) && level.getBlockState(pos.above()).is(Blocks.WATER) && (level.getBiome(pos).is(BiomeTags.ALLOWS_TROPICAL_FISH_SPAWNS_AT_ANY_HEIGHT) || WaterAnimal.checkSurfaceWaterAnimalSpawnRules(entityType, level, spawnReason, pos, random));
    }
    
    static {
        DEFAULT_VARIANT = new Variant(Pattern.KOB, DyeColor.WHITE, DyeColor.WHITE);
        DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(TropicalFish.class, EntityDataSerializers.INT);
        COMMON_VARIANTS = List.of(new Variant[] { new Variant(Pattern.STRIPEY, DyeColor.ORANGE, DyeColor.GRAY), new Variant(Pattern.FLOPPER, DyeColor.GRAY, DyeColor.GRAY), new Variant(Pattern.FLOPPER, DyeColor.GRAY, DyeColor.BLUE), new Variant(Pattern.CLAYFISH, DyeColor.WHITE, DyeColor.GRAY), new Variant(Pattern.SUNSTREAK, DyeColor.BLUE, DyeColor.GRAY), new Variant(Pattern.KOB, DyeColor.ORANGE, DyeColor.WHITE), new Variant(Pattern.SPOTTY, DyeColor.PINK, DyeColor.LIGHT_BLUE), new Variant(Pattern.BLOCKFISH, DyeColor.PURPLE, DyeColor.YELLOW), new Variant(Pattern.CLAYFISH, DyeColor.WHITE, DyeColor.RED), new Variant(Pattern.SPOTTY, DyeColor.WHITE, DyeColor.YELLOW), new Variant(Pattern.GLITTER, DyeColor.WHITE, DyeColor.GRAY), new Variant(Pattern.CLAYFISH, DyeColor.WHITE, DyeColor.ORANGE), new Variant(Pattern.DASHER, DyeColor.CYAN, DyeColor.PINK), new Variant(Pattern.BRINELY, DyeColor.LIME, DyeColor.LIGHT_BLUE), new Variant(Pattern.BETTY, DyeColor.RED, DyeColor.WHITE), new Variant(Pattern.SNOOPER, DyeColor.GRAY, DyeColor.RED), new Variant(Pattern.BLOCKFISH, DyeColor.RED, DyeColor.WHITE), new Variant(Pattern.FLOPPER, DyeColor.WHITE, DyeColor.YELLOW), new Variant(Pattern.KOB, DyeColor.RED, DyeColor.WHITE), new Variant(Pattern.SUNSTREAK, DyeColor.GRAY, DyeColor.WHITE), new Variant(Pattern.DASHER, DyeColor.CYAN, DyeColor.YELLOW), new Variant(Pattern.FLOPPER, DyeColor.YELLOW, DyeColor.YELLOW) });
    }
    
    public enum Base
    {
        SMALL(0), 
        LARGE(1);
        
        final int id;
        
        private Base(final int id) {
            this.id = id;
        }
    }
    
    public enum Pattern implements StringRepresentable, TooltipProvider
    {
        KOB("kob", Base.SMALL, 0), 
        SUNSTREAK("sunstreak", Base.SMALL, 1), 
        SNOOPER("snooper", Base.SMALL, 2), 
        DASHER("dasher", Base.SMALL, 3), 
        BRINELY("brinely", Base.SMALL, 4), 
        SPOTTY("spotty", Base.SMALL, 5), 
        FLOPPER("flopper", Base.LARGE, 0), 
        STRIPEY("stripey", Base.LARGE, 1), 
        GLITTER("glitter", Base.LARGE, 2), 
        BLOCKFISH("blockfish", Base.LARGE, 3), 
        BETTY("betty", Base.LARGE, 4), 
        CLAYFISH("clayfish", Base.LARGE, 5);
        
        public static final Codec<Pattern> CODEC;
        private static final IntFunction<Pattern> BY_ID;
        public static final StreamCodec<ByteBuf, Pattern> STREAM_CODEC;
        private final String name;
        private final Component displayName;
        private final Base base;
        private final int packedId;
        
        private Pattern(final String name, final Base base, final int id) {
            this.name = name;
            this.base = base;
            this.packedId = (base.id | id << 8);
            this.displayName = Component.translatable("entity.minecraft.tropical_fish.type." + this.name);
        }
        
        public static Pattern byId(final int packedId) {
            return Pattern.BY_ID.apply(packedId);
        }
        
        public Base base() {
            return this.base;
        }
        
        public int getPackedId() {
            return this.packedId;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        public Component displayName() {
            return this.displayName;
        }
        
        @Override
        public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> tooltipAdder, final TooltipFlag flag, final DataComponentGetter componentGetter) {
            final DyeColor dyeColor = componentGetter.getOrDefault(DataComponents.TROPICAL_FISH_BASE_COLOR, TropicalFish.DEFAULT_VARIANT.baseColor());
            final DyeColor dyeColor2 = componentGetter.getOrDefault(DataComponents.TROPICAL_FISH_PATTERN_COLOR, TropicalFish.DEFAULT_VARIANT.patternColor());
            final ChatFormatting[] chatFormattings = { ChatFormatting.ITALIC, ChatFormatting.GRAY };
            final int index = TropicalFish.COMMON_VARIANTS.indexOf(new Variant(this, dyeColor, dyeColor2));
            if (index != -1) {
                tooltipAdder.accept(Component.translatable(TropicalFish.getPredefinedName(index)).withStyle(chatFormattings));
            }
            else {
                tooltipAdder.accept(this.displayName.plainCopy().withStyle(chatFormattings));
                final MutableComponent mutableComponent = Component.translatable("color.minecraft." + dyeColor.getName());
                if (dyeColor != dyeColor2) {
                    mutableComponent.append(", ").append(Component.translatable("color.minecraft." + dyeColor2.getName()));
                }
                mutableComponent.withStyle(chatFormattings);
                tooltipAdder.accept(mutableComponent);
            }
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Pattern::values);
            BY_ID = ByIdMap.sparse(Pattern::getPackedId, values(), Pattern.KOB);
            STREAM_CODEC = ByteBufCodecs.idMapper(Pattern.BY_ID, Pattern::getPackedId);
        }
    }
    
    static class TropicalFishGroupData extends SchoolSpawnGroupData
    {
        final Variant variant;
        
        TropicalFishGroupData(final TropicalFish leader, final Variant variant) {
            super(leader);
            this.variant = variant;
        }
    }
    
    record Variant(Pattern pattern, DyeColor baseColor, DyeColor patternColor) {
        public static final Codec<Variant> CODEC;
        
        public Variant(final int id) {
            this(TropicalFish.getPattern(id), TropicalFish.getBaseColor(id), TropicalFish.getPatternColor(id));
        }
        
        public int getPackedId() {
            return TropicalFish.packVariant(this.pattern, this.baseColor, this.patternColor);
        }
        
        static {
            CODEC = Codec.INT.xmap((Function<? super Object, ? extends Variant>)Variant::new, (Function<? super Variant, ?>)Variant::getPackedId);
        }
    }
}
