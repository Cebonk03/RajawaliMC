// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.Map;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.item.crafting.RecipeHolder;
import java.util.List;
import net.minecraft.world.level.ItemLike;
import java.util.Optional;
import net.minecraft.world.item.crafting.CraftingInput;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Contract;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.material.MapColor;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;

public enum DyeColor implements StringRepresentable
{
    WHITE(0, "white", 16383998, MapColor.SNOW, 15790320, 16777215), 
    ORANGE(1, "orange", 16351261, MapColor.COLOR_ORANGE, 15435844, 16738335), 
    MAGENTA(2, "magenta", 13061821, MapColor.COLOR_MAGENTA, 12801229, 16711935), 
    LIGHT_BLUE(3, "light_blue", 3847130, MapColor.COLOR_LIGHT_BLUE, 6719955, 10141901), 
    YELLOW(4, "yellow", 16701501, MapColor.COLOR_YELLOW, 14602026, 16776960), 
    LIME(5, "lime", 8439583, MapColor.COLOR_LIGHT_GREEN, 4312372, 12582656), 
    PINK(6, "pink", 15961002, MapColor.COLOR_PINK, 14188952, 16738740), 
    GRAY(7, "gray", 4673362, MapColor.COLOR_GRAY, 4408131, 8421504), 
    LIGHT_GRAY(8, "light_gray", 10329495, MapColor.COLOR_LIGHT_GRAY, 11250603, 13882323), 
    CYAN(9, "cyan", 1481884, MapColor.COLOR_CYAN, 2651799, 65535), 
    PURPLE(10, "purple", 8991416, MapColor.COLOR_PURPLE, 8073150, 10494192), 
    BLUE(11, "blue", 3949738, MapColor.COLOR_BLUE, 2437522, 255), 
    BROWN(12, "brown", 8606770, MapColor.COLOR_BROWN, 5320730, 9127187), 
    GREEN(13, "green", 6192150, MapColor.COLOR_GREEN, 3887386, 65280), 
    RED(14, "red", 11546150, MapColor.COLOR_RED, 11743532, 16711680), 
    BLACK(15, "black", 1908001, MapColor.COLOR_BLACK, 1973019, 0);
    
    private static final IntFunction<DyeColor> BY_ID;
    private static final Int2ObjectOpenHashMap<DyeColor> BY_FIREWORK_COLOR;
    public static final EnumCodec<DyeColor> CODEC;
    public static final StreamCodec<ByteBuf, DyeColor> STREAM_CODEC;
    @Deprecated
    public static final Codec<DyeColor> LEGACY_ID_CODEC;
    private final int id;
    private final String name;
    private final MapColor mapColor;
    private final int textureDiffuseColor;
    private final int fireworkColor;
    private final int textColor;
    
    private DyeColor(final int id, final String name, final int textureDefuseColor, final MapColor mapColor, final int fireworkColor, final int textColor) {
        this.id = id;
        this.name = name;
        this.mapColor = mapColor;
        this.textColor = ARGB.opaque(textColor);
        this.textureDiffuseColor = ARGB.opaque(textureDefuseColor);
        this.fireworkColor = fireworkColor;
    }
    
    public int getId() {
        return this.id;
    }
    
    public String getName() {
        return this.name;
    }
    
    public int getTextureDiffuseColor() {
        return this.textureDiffuseColor;
    }
    
    public MapColor getMapColor() {
        return this.mapColor;
    }
    
    public int getFireworkColor() {
        return this.fireworkColor;
    }
    
    public int getTextColor() {
        return this.textColor;
    }
    
    public static DyeColor byId(final int id) {
        return DyeColor.BY_ID.apply(id);
    }
    
    @Contract("_,!null->!null;_,null->_")
    public static DyeColor byName(final String name, final DyeColor fallback) {
        final DyeColor dyeColor = DyeColor.CODEC.byName(name);
        return (dyeColor != null) ? dyeColor : fallback;
    }
    
    public static DyeColor byFireworkColor(final int fireworkColor) {
        return DyeColor.BY_FIREWORK_COLOR.get(fireworkColor);
    }
    
    @Override
    public String toString() {
        return this.name;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    public static DyeColor getMixedColor(final ServerLevel level, final DyeColor first, final DyeColor second) {
        final CraftingInput craftingInput = makeCraftColorInput(first, second);
        final Optional<Object> map = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, craftingInput, level).map(recipeHolder -> recipeHolder.value().assemble(craftingInput, level.registryAccess())).map((Function<? super Object, ?>)ItemStack::getItem);
        final Class<DyeItem> obj = DyeItem.class;
        Objects.requireNonNull(obj);
        final Optional<Object> filter = map.filter(obj::isInstance);
        final Class<DyeItem> obj2 = DyeItem.class;
        Objects.requireNonNull(obj2);
        return filter.map((Function<? super Object, ?>)obj2::cast).map((Function<? super Object, ?>)DyeItem::getDyeColor).orElseGet(() -> level.random.nextBoolean() ? first : second);
    }
    
    private static CraftingInput makeCraftColorInput(final DyeColor first, final DyeColor second) {
        return CraftingInput.of(2, 1, List.of(new ItemStack(DyeItem.byColor(first)), new ItemStack(DyeItem.byColor(second))));
    }
    
    static {
        BY_ID = ByIdMap.continuous(DyeColor::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        BY_FIREWORK_COLOR = new Int2ObjectOpenHashMap<DyeColor>((Map<? extends Integer, ? extends DyeColor>)Arrays.stream(values()).collect(Collectors.toMap(dyeColor -> dyeColor.fireworkColor, dyeColor -> dyeColor)));
        CODEC = StringRepresentable.fromEnum(DyeColor::values);
        STREAM_CODEC = ByteBufCodecs.idMapper(DyeColor.BY_ID, DyeColor::getId);
        LEGACY_ID_CODEC = Codec.BYTE.xmap((Function<? super Object, ? extends DyeColor>)DyeColor::byId, dyeColor -> Byte.valueOf((byte)dyeColor.id));
    }
}
