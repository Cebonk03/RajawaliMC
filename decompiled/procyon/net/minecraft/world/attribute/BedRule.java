// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.util.StringRepresentable;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import java.util.Optional;

record BedRule(Rule canSleep, Rule canSetSpawn, boolean explodes, Optional<Component> errorMessage) {
    public static final BedRule CAN_SLEEP_WHEN_DARK;
    public static final BedRule EXPLODES;
    public static final Codec<BedRule> CODEC;
    
    public boolean canSleep(final Level level) {
        return this.canSleep.test(level);
    }
    
    public boolean canSetSpawn(final Level level) {
        return this.canSetSpawn.test(level);
    }
    
    public Player.BedSleepingProblem asProblem() {
        return new Player.BedSleepingProblem(this.errorMessage.orElse(null));
    }
    
    static {
        CAN_SLEEP_WHEN_DARK = new BedRule(Rule.WHEN_DARK, Rule.ALWAYS, false, (Optional<Component>)Optional.of(Component.translatable("block.minecraft.bed.no_sleep")));
        EXPLODES = new BedRule(Rule.NEVER, Rule.NEVER, true, Optional.empty());
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Rule.CODEC.fieldOf("can_sleep").forGetter(BedRule::canSleep), Rule.CODEC.fieldOf("can_set_spawn").forGetter(BedRule::canSetSpawn), Codec.BOOL.optionalFieldOf("explodes", false).forGetter(BedRule::explodes), ComponentSerialization.CODEC.optionalFieldOf("error_message").forGetter(BedRule::errorMessage)).apply(instance, BedRule::new));
    }
    
    public enum Rule implements StringRepresentable
    {
        ALWAYS("always"), 
        WHEN_DARK("when_dark"), 
        NEVER("never");
        
        public static final Codec<Rule> CODEC;
        private final String name;
        
        private Rule(final String name) {
            this.name = name;
        }
        
        public boolean test(final Level level) {
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> true;
                case 1 -> level.isDarkOutside();
                case 2 -> false;
            };
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Rule::values);
        }
    }
}
