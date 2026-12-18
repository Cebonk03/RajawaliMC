// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.advancements.criterion;

import java.util.function.Function;
import java.util.Arrays;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.GameType;
import java.util.List;

record GameTypePredicate(List<GameType> types) {
    public static final GameTypePredicate ANY;
    public static final GameTypePredicate SURVIVAL_LIKE;
    public static final Codec<GameTypePredicate> CODEC;
    
    public static GameTypePredicate of(final GameType... types) {
        return new GameTypePredicate(Arrays.stream(types).toList());
    }
    
    public boolean matches(final GameType type) {
        return this.types.contains(type);
    }
    
    static {
        ANY = of(GameType.values());
        SURVIVAL_LIKE = of(GameType.SURVIVAL, GameType.ADVENTURE);
        CODEC = GameType.CODEC.listOf().xmap((Function<? super List<Object>, ? extends GameTypePredicate>)GameTypePredicate::new, (Function<? super GameTypePredicate, ? extends List<Object>>)GameTypePredicate::types);
    }
}
