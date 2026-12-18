// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import net.minecraft.network.chat.Style;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Component;

public interface ScoreHolder
{
    public static final String WILDCARD_NAME = "*";
    public static final ScoreHolder WILDCARD = new ScoreHolder() {
        @Override
        public String getScoreboardName() {
            return "*";
        }
    };
    
    String getScoreboardName();
    
    default Component getDisplayName() {
        return null;
    }
    
    default Component getFeedbackDisplayName() {
        final Component displayName = this.getDisplayName();
        return (displayName != null) ? displayName.copy().withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(Component.literal(this.getScoreboardName())))) : Component.literal(this.getScoreboardName());
    }
    
    default ScoreHolder forNameOnly(final String name) {
        if (name.equals("*")) {
            return ScoreHolder.WILDCARD;
        }
        final Component component = Component.literal(name);
        return new ScoreHolder() {
            @Override
            public String getScoreboardName() {
                return name;
            }
            
            @Override
            public Component getFeedbackDisplayName() {
                return component;
            }
        };
    }
    
    default ScoreHolder fromGameProfile(final GameProfile gameProfile) {
        final String string = gameProfile.name();
        return new ScoreHolder() {
            @Override
            public String getScoreboardName() {
                return string;
            }
        };
    }
}
