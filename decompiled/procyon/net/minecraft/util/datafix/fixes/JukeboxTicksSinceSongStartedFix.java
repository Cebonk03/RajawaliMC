// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Typed;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.schemas.Schema;

public class JukeboxTicksSinceSongStartedFix extends NamedEntityFix
{
    public JukeboxTicksSinceSongStartedFix(final Schema outputSchema) {
        super(outputSchema, false, "JukeboxTicksSinceSongStartedFix", References.BLOCK_ENTITY, "minecraft:jukebox");
    }
    
    public Dynamic<?> fixTag(final Dynamic<?> tag) {
        final long l = tag.get("TickCount").asLong(0L) - tag.get("RecordStartTick").asLong(0L);
        final Dynamic<?> dynamic = tag.remove("IsPlaying").remove("TickCount").remove("RecordStartTick");
        return (l > 0L) ? dynamic.set("ticks_since_song_started", tag.createLong(l)) : dynamic;
    }
    
    @Override
    protected Typed<?> fix(final Typed<?> typed) {
        return (Typed<?>)typed.update((OpticFinder)DSL.remainderFinder(), (Function)this::fixTag);
    }
}
