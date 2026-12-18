// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import java.util.Arrays;
import org.jetbrains.annotations.Contract;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;

public enum GameType implements StringRepresentable
{
    SURVIVAL(0, "survival"), 
    CREATIVE(1, "creative"), 
    ADVENTURE(2, "adventure"), 
    SPECTATOR(3, "spectator");
    
    public static final GameType DEFAULT_MODE;
    public static final EnumCodec<GameType> CODEC;
    private static final IntFunction<GameType> BY_ID;
    public static final StreamCodec<ByteBuf, GameType> STREAM_CODEC;
    @Deprecated
    public static final Codec<GameType> LEGACY_ID_CODEC;
    private static final int NOT_SET = -1;
    private final int id;
    private final String name;
    private final Component shortName;
    private final Component longName;
    
    private GameType(final int id, final String name) {
        this.id = id;
        this.name = name;
        this.shortName = Component.translatable("selectWorld.gameMode." + name);
        this.longName = Component.translatable("gameMode." + name);
    }
    
    public int getId() {
        return this.id;
    }
    
    public String getName() {
        return this.name;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    public Component getLongDisplayName() {
        return this.longName;
    }
    
    public Component getShortDisplayName() {
        return this.shortName;
    }
    
    public void updatePlayerAbilities(final Abilities abilities) {
        if (this == GameType.CREATIVE) {
            abilities.mayfly = true;
            abilities.instabuild = true;
            abilities.invulnerable = true;
        }
        else if (this == GameType.SPECTATOR) {
            abilities.mayfly = true;
            abilities.instabuild = false;
            abilities.invulnerable = true;
            abilities.flying = true;
        }
        else {
            abilities.mayfly = false;
            abilities.instabuild = false;
            abilities.invulnerable = false;
            abilities.flying = false;
        }
        abilities.mayBuild = !this.isBlockPlacingRestricted();
    }
    
    public boolean isBlockPlacingRestricted() {
        return this == GameType.ADVENTURE || this == GameType.SPECTATOR;
    }
    
    public boolean isCreative() {
        return this == GameType.CREATIVE;
    }
    
    public boolean isSurvival() {
        return this == GameType.SURVIVAL || this == GameType.ADVENTURE;
    }
    
    public static GameType byId(final int id) {
        return GameType.BY_ID.apply(id);
    }
    
    public static GameType byName(final String name) {
        return byName(name, GameType.SURVIVAL);
    }
    
    @Contract("_,!null->!null;_,null->_")
    public static GameType byName(final String name, final GameType fallback) {
        final GameType gameType = GameType.CODEC.byName(name);
        return (gameType != null) ? gameType : fallback;
    }
    
    public static int getNullableId(final GameType gameType) {
        return (gameType != null) ? gameType.id : -1;
    }
    
    public static GameType byNullableId(final int id) {
        return (id == -1) ? null : byId(id);
    }
    
    public static boolean isValidId(final int id) {
        return Arrays.stream(values()).anyMatch(gameType -> gameType.id == id);
    }
    
    static {
        DEFAULT_MODE = GameType.SURVIVAL;
        CODEC = StringRepresentable.fromEnum(GameType::values);
        BY_ID = ByIdMap.continuous(GameType::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        STREAM_CODEC = ByteBufCodecs.idMapper(GameType.BY_ID, GameType::getId);
        LEGACY_ID_CODEC = Codec.INT.xmap((Function<? super Object, ? extends GameType>)GameType::byId, (Function<? super GameType, ?>)GameType::getId);
    }
}
