// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.jspecify.annotations.NullMarked;
import net.kyori.adventure.sound.Sound;

@NullMarked
public enum SoundCategory implements Sound.Source.Provider
{
    MASTER, 
    MUSIC, 
    RECORDS, 
    WEATHER, 
    BLOCKS, 
    HOSTILE, 
    NEUTRAL, 
    PLAYERS, 
    AMBIENT, 
    VOICE, 
    UI;
    
    public Sound.Source soundSource() {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> Sound.Source.MASTER;
            case 1 -> Sound.Source.MUSIC;
            case 2 -> Sound.Source.RECORD;
            case 3 -> Sound.Source.WEATHER;
            case 4 -> Sound.Source.BLOCK;
            case 5 -> Sound.Source.HOSTILE;
            case 6 -> Sound.Source.NEUTRAL;
            case 7 -> Sound.Source.PLAYER;
            case 8 -> Sound.Source.AMBIENT;
            case 9 -> Sound.Source.VOICE;
            case 10 -> Sound.Source.UI;
        };
    }
}
