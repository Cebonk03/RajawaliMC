// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.Collection;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.protocol.Packet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ContainerLevelAccess;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import com.destroystokyo.paper.event.block.BeaconEffectEvent;
import net.minecraft.world.entity.EntitySelector;
import java.util.Objects;
import net.minecraft.world.entity.player.Player;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.tags.BlockTags;
import java.util.Iterator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerPlayer;
import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.event.block.BeaconDeactivatedEvent;
import io.papermc.paper.event.block.BeaconActivatedEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import com.google.common.collect.Lists;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.BeaconMenu;
import java.util.ArrayList;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.potion.PotionEffect;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.LockCode;
import net.minecraft.network.chat.Component;
import java.util.Set;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.Holder;
import java.util.List;
import net.minecraft.world.Nameable;
import net.minecraft.world.MenuProvider;

public class BeaconBlockEntity extends BlockEntity implements MenuProvider, Nameable, BeaconBeamOwner
{
    private static final int MAX_LEVELS = 4;
    public static final List<List<Holder<MobEffect>>> BEACON_EFFECTS;
    private static final Set<Holder<MobEffect>> VALID_EFFECTS;
    public static final int DATA_LEVELS = 0;
    public static final int DATA_PRIMARY = 1;
    public static final int DATA_SECONDARY = 2;
    public static final int NUM_DATA_VALUES = 3;
    private static final int BLOCKS_CHECK_PER_TICK = 10;
    private static final Component DEFAULT_NAME;
    private static final String TAG_PRIMARY = "primary_effect";
    private static final String TAG_SECONDARY = "secondary_effect";
    List<Section> beamSections;
    private List<Section> checkingBeamSections;
    public int levels;
    private int lastCheckY;
    public Holder<MobEffect> primaryPower;
    public Holder<MobEffect> secondaryPower;
    public Component name;
    public LockCode lockKey;
    private final ContainerData dataAccess;
    private final String PAPER_RANGE_TAG = "Paper.Range";
    private double effectRange;
    
    public PotionEffect getPrimaryEffect() {
        return (this.primaryPower != null) ? CraftPotionUtil.toBukkit(new MobEffectInstance(this.primaryPower, computeEffectDuration(this.levels), computeEffectAmplifier(this.levels, this.primaryPower, this.secondaryPower), true, true)) : null;
    }
    
    public PotionEffect getSecondaryEffect() {
        return hasSecondaryEffect(this.levels, this.primaryPower, this.secondaryPower) ? CraftPotionUtil.toBukkit(new MobEffectInstance(this.secondaryPower, computeEffectDuration(this.levels), computeEffectAmplifier(this.levels, this.primaryPower, this.secondaryPower), true, true)) : null;
    }
    
    public double getEffectRange() {
        if (this.effectRange < 0.0) {
            return this.levels * 10 + 10;
        }
        return this.effectRange;
    }
    
    public void setEffectRange(final double range) {
        this.effectRange = range;
    }
    
    public void resetEffectRange() {
        this.effectRange = -1.0;
    }
    
    static Holder<MobEffect> filterEffect(final Holder<MobEffect> effect) {
        return BeaconBlockEntity.VALID_EFFECTS.contains(effect) ? effect : null;
    }
    
    public BeaconBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.BEACON, pos, blockState);
        this.beamSections = new ArrayList<Section>();
        this.checkingBeamSections = new ArrayList<Section>();
        this.lockKey = LockCode.NO_LOCK;
        this.dataAccess = new ContainerData() {
            @Override
            public int get(final int index) {
                return switch (index) {
                    case 0 -> BeaconBlockEntity.this.levels;
                    case 1 -> BeaconMenu.encodeEffect(BeaconBlockEntity.this.primaryPower);
                    case 2 -> BeaconMenu.encodeEffect(BeaconBlockEntity.this.secondaryPower);
                    default -> 0;
                };
            }
            
            @Override
            public void set(final int index, final int value) {
                switch (index) {
                    case 0: {
                        BeaconBlockEntity.this.levels = value;
                        break;
                    }
                    case 1: {
                        if (!BeaconBlockEntity.this.level.isClientSide() && !BeaconBlockEntity.this.beamSections.isEmpty()) {
                            BeaconBlockEntity.playSound(BeaconBlockEntity.this.level, BeaconBlockEntity.this.worldPosition, SoundEvents.BEACON_POWER_SELECT);
                        }
                        BeaconBlockEntity.this.primaryPower = BeaconBlockEntity.filterEffect(BeaconMenu.decodeEffect(value));
                        break;
                    }
                    case 2: {
                        BeaconBlockEntity.this.secondaryPower = BeaconBlockEntity.filterEffect(BeaconMenu.decodeEffect(value));
                        break;
                    }
                }
            }
            
            @Override
            public int getCount() {
                return 3;
            }
        };
        this.effectRange = -1.0;
    }
    
    public static void tick(final Level level, final BlockPos pos, final BlockState state, final BeaconBlockEntity blockEntity) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        BlockPos blockPos;
        if (blockEntity.lastCheckY < y) {
            blockPos = pos;
            blockEntity.checkingBeamSections = (List<Section>)Lists.newArrayList();
            blockEntity.lastCheckY = pos.getY() - 1;
        }
        else {
            blockPos = new BlockPos(x, blockEntity.lastCheckY + 1, z);
        }
        Section section = blockEntity.checkingBeamSections.isEmpty() ? null : blockEntity.checkingBeamSections.get(blockEntity.checkingBeamSections.size() - 1);
        final int height = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
        final ChunkAccess chunk = level.getChunk(x >> 4, z >> 4, ChunkStatus.FULL, true);
        if (chunk != null) {
            for (int i = 0; i < 10 && blockPos.getY() <= height; blockPos = blockPos.above(), ++blockEntity.lastCheckY, ++i) {
                final BlockState blockState = chunk.getBlockState(blockPos);
                final Block block2 = blockState.getBlock();
                if (block2 instanceof final BeaconBeamBlock beaconBeamBlock) {
                    final int textureDiffuseColor = beaconBeamBlock.getColor().getTextureDiffuseColor();
                    if (blockEntity.checkingBeamSections.size() <= 1) {
                        section = new Section(textureDiffuseColor);
                        blockEntity.checkingBeamSections.add(section);
                    }
                    else if (section != null) {
                        if (textureDiffuseColor == section.getColor()) {
                            section.increaseHeight();
                        }
                        else {
                            section = new Section(ARGB.average(section.getColor(), textureDiffuseColor));
                            blockEntity.checkingBeamSections.add(section);
                        }
                    }
                }
                else {
                    if (section == null || (blockState.getLightBlock() >= 15 && !blockState.is(Blocks.BEDROCK))) {
                        blockEntity.checkingBeamSections.clear();
                        blockEntity.lastCheckY = height;
                        break;
                    }
                    section.increaseHeight();
                }
            }
        }
        final int originalLevels;
        int i = originalLevels = blockEntity.levels;
        if (level.getGameTime() % 80L == 0L) {
            if (!blockEntity.beamSections.isEmpty()) {
                blockEntity.levels = updateBase(level, x, y, z);
            }
            if (blockEntity.levels > 0 && !blockEntity.beamSections.isEmpty()) {
                applyEffects(level, pos, blockEntity.levels, blockEntity.primaryPower, blockEntity.secondaryPower, blockEntity);
                playSound(level, pos, SoundEvents.BEACON_AMBIENT);
            }
        }
        if (originalLevels <= 0 && blockEntity.levels > 0) {
            final org.bukkit.block.Block block = CraftBlock.at(level, pos);
            new BeaconActivatedEvent(block).callEvent();
        }
        else if (originalLevels > 0 && blockEntity.levels <= 0) {
            final org.bukkit.block.Block block = CraftBlock.at(level, pos);
            new BeaconDeactivatedEvent(block).callEvent();
        }
        if (blockEntity.lastCheckY >= height) {
            blockEntity.lastCheckY = level.getMinY() - 1;
            final boolean flag = i > 0;
            blockEntity.beamSections = blockEntity.checkingBeamSections;
            if (!level.isClientSide()) {
                final boolean flag2 = blockEntity.levels > 0;
                if (!flag && flag2) {
                    playSound(level, pos, SoundEvents.BEACON_ACTIVATE);
                    if (!UniverseConfig.disableCriterionTrigger) {
                        for (final ServerPlayer serverPlayer : level.getEntitiesOfClass(ServerPlayer.class, new AABB(x, y, z, x, y - 4, z).inflate(10.0, 5.0, 10.0))) {
                            CriteriaTriggers.CONSTRUCT_BEACON.trigger(serverPlayer, blockEntity.levels);
                        }
                    }
                }
                else if (flag && !flag2) {
                    playSound(level, pos, SoundEvents.BEACON_DEACTIVATE);
                }
            }
        }
    }
    
    private static int updateBase(final Level level, final int x, final int y, final int z) {
        int i = 0;
        for (int i2 = 1; i2 <= 4; i = i2++) {
            final int i3 = y - i2;
            if (i3 < level.getMinY()) {
                break;
            }
            boolean flag = true;
            for (int i4 = x - i2; i4 <= x + i2 && flag; ++i4) {
                for (int i5 = z - i2; i5 <= z + i2; ++i5) {
                    if (!level.getBlockState(new BlockPos(i4, i3, i5)).is(BlockTags.BEACON_BASE_BLOCKS)) {
                        flag = false;
                        break;
                    }
                }
            }
            if (!flag) {
                break;
            }
        }
        return i;
    }
    
    @Override
    public void setRemoved() {
        final org.bukkit.block.Block block = CraftBlock.at(super.level, super.worldPosition);
        new BeaconDeactivatedEvent(block).callEvent();
        if (this.levels > 0 && !this.beamSections.isEmpty()) {
            playSound(super.level, super.worldPosition, SoundEvents.BEACON_DEACTIVATE);
        }
        super.setRemoved();
    }
    
    @Deprecated
    @DoNotUse
    private static void applyEffects(final Level level, final BlockPos pos, final int beaconLevel, final Holder<MobEffect> primaryEffect, final Holder<MobEffect> secondaryEffect) {
        applyEffects(level, pos, beaconLevel, primaryEffect, secondaryEffect, null);
    }
    
    private static void applyEffects(final Level level, final BlockPos pos, final int beaconLevel, final Holder<MobEffect> primaryEffect, final Holder<MobEffect> secondaryEffect, final BeaconBlockEntity blockEntity) {
        if (!level.isClientSide() && primaryEffect != null) {
            final double d = computeBeaconRange(beaconLevel);
            final int i = computeEffectAmplifier(beaconLevel, primaryEffect, secondaryEffect);
            final int i2 = computeEffectDuration(beaconLevel);
            final List<Player> entitiesOfClass = getHumansInRange(level, pos, beaconLevel, blockEntity);
            applyEffectsAndCallEvent(level, pos, entitiesOfClass, new MobEffectInstance(primaryEffect, i2, i, true, true), true);
            if (hasSecondaryEffect(beaconLevel, primaryEffect, secondaryEffect)) {
                applyEffectsAndCallEvent(level, pos, entitiesOfClass, new MobEffectInstance(secondaryEffect, i2, 0, true, true), false);
            }
        }
    }
    
    private static int computeEffectDuration(final int beaconLevel) {
        return (9 + beaconLevel * 2) * 20;
    }
    
    private static int computeEffectAmplifier(final int beaconLevel, final Holder<MobEffect> primaryEffect, final Holder<MobEffect> secondaryEffect) {
        int i = 0;
        if (beaconLevel >= 4 && Objects.equals(primaryEffect, secondaryEffect)) {
            i = 1;
        }
        return i;
    }
    
    private static double computeBeaconRange(final int beaconLevel) {
        return beaconLevel * 10 + 10;
    }
    
    public static List<Player> getHumansInRange(final Level level, final BlockPos pos, final int beaconLevel, final BeaconBlockEntity blockEntity) {
        final double d = (blockEntity != null) ? blockEntity.getEffectRange() : computeBeaconRange(beaconLevel);
        final AABB aabb = new AABB(pos).inflate(d).expandTowards(0.0, level.getHeight(), 0.0);
        List<Player> list;
        if (d <= 128.0) {
            list = level.getEntitiesOfClass(Player.class, aabb);
        }
        else {
            list = new ArrayList<Player>();
            for (final Player player : level.players()) {
                if (!EntitySelector.NO_SPECTATORS.test(player)) {
                    continue;
                }
                if (!player.getBoundingBox().intersects(aabb)) {
                    continue;
                }
                list.add(player);
            }
        }
        return list;
    }
    
    private static boolean hasSecondaryEffect(final int beaconLevel, final Holder<MobEffect> primaryEffect, final Holder<MobEffect> secondaryEffect) {
        return beaconLevel >= 4 && !Objects.equals(primaryEffect, secondaryEffect) && secondaryEffect != null;
    }
    
    private static void applyEffectsAndCallEvent(final Level level, final BlockPos position, final List<Player> players, final MobEffectInstance mobEffectInstance, final boolean isPrimary) {
        final PotionEffect apiEffect = CraftPotionUtil.toBukkit(mobEffectInstance);
        final CraftBlock apiBlock = CraftBlock.at(level, position);
        for (final Player player : players) {
            final BeaconEffectEvent event = new BeaconEffectEvent(apiBlock, apiEffect, (org.bukkit.entity.Player)player.getBukkitEntity(), isPrimary);
            if (!event.callEvent()) {
                continue;
            }
            player.addEffect(CraftPotionUtil.fromBukkit(event.getEffect()), EntityPotionEffectEvent.Cause.BEACON);
        }
    }
    
    public static void playSound(final Level level, final BlockPos pos, final SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
    
    @Override
    public List<Section> getBeamSections() {
        return (List<Section>)((this.levels == 0) ? ImmutableList.of() : this.beamSections);
    }
    
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    
    @Override
    public CompoundTag getUpdateTag(final HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }
    
    private static void storeEffect(final ValueOutput output, final String key, final Holder<MobEffect> effect) {
        if (effect != null) {
            effect.unwrapKey().ifPresent(resourceKey -> output.putString(key, resourceKey.identifier().toString()));
        }
    }
    
    private static Holder<MobEffect> loadEffect(final ValueInput input, final String key) {
        return input.read(key, BuiltInRegistries.MOB_EFFECT.holderByNameCodec()).orElse(null);
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.primaryPower = loadEffect(input, "primary_effect");
        this.secondaryPower = loadEffect(input, "secondary_effect");
        this.levels = input.getIntOr("Levels", 0);
        this.name = BlockEntity.parseCustomNameSafe(input, "CustomName");
        this.lockKey = LockCode.fromTag(input);
        this.effectRange = input.getDoubleOr("Paper.Range", -1.0);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        storeEffect(output, "primary_effect", this.primaryPower);
        storeEffect(output, "secondary_effect", this.secondaryPower);
        output.putInt("Levels", this.levels);
        output.storeNullable("CustomName", ComponentSerialization.CODEC, this.name);
        this.lockKey.addToTag(output);
        output.putDouble("Paper.Range", this.effectRange);
    }
    
    public void setCustomName(final Component name) {
        this.name = name;
    }
    
    @Override
    public Component getCustomName() {
        return this.name;
    }
    
    @Override
    public AbstractContainerMenu createMenu(final int containerId, final Inventory playerInventory, final Player player) {
        if (CraftEventFactory.callBlockLockCheckEvent(this, this.lockKey, this.getDisplayName(), player)) {
            return new BeaconMenu(containerId, playerInventory, this.dataAccess, ContainerLevelAccess.create(super.level, this.getBlockPos()));
        }
        BaseContainerBlockEntity.sendChestLockedNotifications(this.getBlockPos().getCenter(), player, this.getDisplayName());
        return null;
    }
    
    @Override
    public Component getDisplayName() {
        return this.getName();
    }
    
    @Override
    public Component getName() {
        return (this.name != null) ? this.name : BeaconBlockEntity.DEFAULT_NAME;
    }
    
    @Override
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        super.applyImplicitComponents(componentGetter);
        this.name = componentGetter.get((DataComponentType<? extends Component>)DataComponents.CUSTOM_NAME);
        this.lockKey = componentGetter.getOrDefault(DataComponents.LOCK, LockCode.NO_LOCK);
    }
    
    @Override
    protected void collectImplicitComponents(final DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, this.name);
        if (!this.lockKey.equals(LockCode.NO_LOCK)) {
            components.set(DataComponents.LOCK, this.lockKey);
        }
    }
    
    @Override
    public void removeComponentsFromTag(final ValueOutput output) {
        output.discard("CustomName");
        output.discard("lock");
    }
    
    @Override
    public void setLevel(final Level level) {
        super.setLevel(level);
        this.lastCheckY = level.getMinY() - 1;
    }
    
    static {
        BEACON_EFFECTS = List.of(List.of(MobEffects.SPEED, MobEffects.HASTE), List.of(MobEffects.RESISTANCE, MobEffects.JUMP_BOOST), List.of(MobEffects.STRENGTH), List.of(MobEffects.REGENERATION));
        VALID_EFFECTS = BeaconBlockEntity.BEACON_EFFECTS.stream().flatMap((Function<? super Object, ? extends Stream<?>>)Collection::stream).collect((Collector<? super Object, ?, Set<Holder<MobEffect>>>)Collectors.toSet());
        DEFAULT_NAME = Component.translatable("container.beacon");
    }
}
