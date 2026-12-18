// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class GoatHornIdFix extends ItemStackTagRemainderFix
{
    private static final String[] INSTRUMENTS;
    
    public GoatHornIdFix(final Schema outputSchema) {
        super(outputSchema, "GoatHornIdFix", string -> string.equals("minecraft:goat_horn"));
    }
    
    @Override
    protected <T> Dynamic<T> fixItemStackTag(final Dynamic<T> data) {
        final int _int = data.get("SoundVariant").asInt(0);
        final String string = GoatHornIdFix.INSTRUMENTS[(_int >= 0 && _int < GoatHornIdFix.INSTRUMENTS.length) ? _int : 0];
        return data.remove("SoundVariant").set("instrument", data.createString(string));
    }
    
    static {
        INSTRUMENTS = new String[] { "minecraft:ponder_goat_horn", "minecraft:sing_goat_horn", "minecraft:seek_goat_horn", "minecraft:feel_goat_horn", "minecraft:admire_goat_horn", "minecraft:call_goat_horn", "minecraft:yearn_goat_horn", "minecraft:dream_goat_horn" };
    }
}
