// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import java.util.function.Function;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.stream.Stream;
import net.minecraft.sounds.SoundEvents;
import com.mojang.serialization.Codec;
import java.util.Map;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;

record WoodType(String name, BlockSetType setType, SoundType soundType, SoundType hangingSignSoundType, SoundEvent fenceGateClose, SoundEvent fenceGateOpen) {
    private static final Map<String, WoodType> TYPES;
    public static final Codec<WoodType> CODEC;
    public static final WoodType OAK;
    public static final WoodType SPRUCE;
    public static final WoodType BIRCH;
    public static final WoodType ACACIA;
    public static final WoodType CHERRY;
    public static final WoodType JUNGLE;
    public static final WoodType DARK_OAK;
    public static final WoodType PALE_OAK;
    public static final WoodType CRIMSON;
    public static final WoodType WARPED;
    public static final WoodType MANGROVE;
    public static final WoodType BAMBOO;
    
    public WoodType(final String name, final BlockSetType setType) {
        this(name, setType, SoundType.WOOD, SoundType.HANGING_SIGN, SoundEvents.FENCE_GATE_CLOSE, SoundEvents.FENCE_GATE_OPEN);
    }
    
    private static WoodType register(final WoodType woodType) {
        WoodType.TYPES.put(woodType.name(), woodType);
        return woodType;
    }
    
    public static Stream<WoodType> values() {
        return WoodType.TYPES.values().stream();
    }
    
    static {
        TYPES = new Object2ObjectArrayMap<String, WoodType>();
        final Function<E, String> toString = WoodType::name;
        final Map<String, WoodType> types = WoodType.TYPES;
        Objects.requireNonNull(types);
        CODEC = Codec.stringResolver((Function<WoodType, String>)toString, (Function<String, WoodType>)types::get);
        OAK = register(new WoodType("oak", BlockSetType.OAK));
        SPRUCE = register(new WoodType("spruce", BlockSetType.SPRUCE));
        BIRCH = register(new WoodType("birch", BlockSetType.BIRCH));
        ACACIA = register(new WoodType("acacia", BlockSetType.ACACIA));
        CHERRY = register(new WoodType("cherry", BlockSetType.CHERRY, SoundType.CHERRY_WOOD, SoundType.CHERRY_WOOD_HANGING_SIGN, SoundEvents.CHERRY_WOOD_FENCE_GATE_CLOSE, SoundEvents.CHERRY_WOOD_FENCE_GATE_OPEN));
        JUNGLE = register(new WoodType("jungle", BlockSetType.JUNGLE));
        DARK_OAK = register(new WoodType("dark_oak", BlockSetType.DARK_OAK));
        PALE_OAK = register(new WoodType("pale_oak", BlockSetType.PALE_OAK));
        CRIMSON = register(new WoodType("crimson", BlockSetType.CRIMSON, SoundType.NETHER_WOOD, SoundType.NETHER_WOOD_HANGING_SIGN, SoundEvents.NETHER_WOOD_FENCE_GATE_CLOSE, SoundEvents.NETHER_WOOD_FENCE_GATE_OPEN));
        WARPED = register(new WoodType("warped", BlockSetType.WARPED, SoundType.NETHER_WOOD, SoundType.NETHER_WOOD_HANGING_SIGN, SoundEvents.NETHER_WOOD_FENCE_GATE_CLOSE, SoundEvents.NETHER_WOOD_FENCE_GATE_OPEN));
        MANGROVE = register(new WoodType("mangrove", BlockSetType.MANGROVE));
        BAMBOO = register(new WoodType("bamboo", BlockSetType.BAMBOO, SoundType.BAMBOO_WOOD, SoundType.BAMBOO_WOOD_HANGING_SIGN, SoundEvents.BAMBOO_WOOD_FENCE_GATE_CLOSE, SoundEvents.BAMBOO_WOOD_FENCE_GATE_OPEN));
    }
}
