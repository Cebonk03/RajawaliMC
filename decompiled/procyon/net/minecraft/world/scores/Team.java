// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.function.IntFunction;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import java.util.Collection;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;

public abstract class Team
{
    public boolean isAlliedTo(final Team other) {
        return other != null && this == other;
    }
    
    public abstract String getName();
    
    public abstract MutableComponent getFormattedName(final Component p0);
    
    public abstract boolean canSeeFriendlyInvisibles();
    
    public abstract boolean isAllowFriendlyFire();
    
    public abstract Visibility getNameTagVisibility();
    
    public abstract ChatFormatting getColor();
    
    public abstract Collection<String> getPlayers();
    
    public abstract Visibility getDeathMessageVisibility();
    
    public abstract CollisionRule getCollisionRule();
    
    public enum CollisionRule implements StringRepresentable
    {
        ALWAYS("always", 0), 
        NEVER("never", 1), 
        PUSH_OTHER_TEAMS("pushOtherTeams", 2), 
        PUSH_OWN_TEAM("pushOwnTeam", 3);
        
        public static final Codec<CollisionRule> CODEC;
        private static final IntFunction<CollisionRule> BY_ID;
        public static final StreamCodec<ByteBuf, CollisionRule> STREAM_CODEC;
        public final String name;
        public final int id;
        
        private CollisionRule(final String name, final int id) {
            this.name = name;
            this.id = id;
        }
        
        public Component getDisplayName() {
            return Component.translatable("team.collision." + this.name);
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(CollisionRule::values);
            BY_ID = ByIdMap.continuous(collisionRule -> collisionRule.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(CollisionRule.BY_ID, collisionRule -> collisionRule.id);
        }
    }
    
    public enum Visibility implements StringRepresentable
    {
        ALWAYS("always", 0), 
        NEVER("never", 1), 
        HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2), 
        HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);
        
        public static final Codec<Visibility> CODEC;
        private static final IntFunction<Visibility> BY_ID;
        public static final StreamCodec<ByteBuf, Visibility> STREAM_CODEC;
        public final String name;
        public final int id;
        
        private Visibility(final String name, final int id) {
            this.name = name;
            this.id = id;
        }
        
        public Component getDisplayName() {
            return Component.translatable("team.visibility." + this.name);
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(Visibility::values);
            BY_ID = ByIdMap.continuous(visibility -> visibility.id, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
            STREAM_CODEC = ByteBufCodecs.idMapper(Visibility.BY_ID, visibility -> visibility.id);
        }
    }
}
