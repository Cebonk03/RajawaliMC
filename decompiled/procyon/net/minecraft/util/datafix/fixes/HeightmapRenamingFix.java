// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class HeightmapRenamingFix extends DataFix
{
    public HeightmapRenamingFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final OpticFinder<?> opticFinder = type.findField("Level");
        return this.fixTypeEverywhereTyped("HeightmapRenamingFix", type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), (Function)this::fix)));
    }
    
    private Dynamic<?> fix(final Dynamic<?> dynamic) {
        final Optional<? extends Dynamic<?>> optional = dynamic.get("Heightmaps").result();
        if (optional.isEmpty()) {
            return dynamic;
        }
        Dynamic<?> dynamic2 = (Dynamic<?>)optional.get();
        final Optional<? extends Dynamic<?>> optional2 = dynamic2.get("LIQUID").result();
        if (optional2.isPresent()) {
            dynamic2 = dynamic2.remove("LIQUID");
            dynamic2 = dynamic2.set("WORLD_SURFACE_WG", (Dynamic<?>)optional2.get());
        }
        final Optional<? extends Dynamic<?>> optional3 = dynamic2.get("SOLID").result();
        if (optional3.isPresent()) {
            dynamic2 = dynamic2.remove("SOLID");
            dynamic2 = dynamic2.set("OCEAN_FLOOR_WG", (Dynamic<?>)optional3.get());
            dynamic2 = dynamic2.set("OCEAN_FLOOR", (Dynamic<?>)optional3.get());
        }
        final Optional<? extends Dynamic<?>> optional4 = dynamic2.get("LIGHT").result();
        if (optional4.isPresent()) {
            dynamic2 = dynamic2.remove("LIGHT");
            dynamic2 = dynamic2.set("LIGHT_BLOCKING", (Dynamic<?>)optional4.get());
        }
        final Optional<? extends Dynamic<?>> optional5 = dynamic2.get("RAIN").result();
        if (optional5.isPresent()) {
            dynamic2 = dynamic2.remove("RAIN");
            dynamic2 = dynamic2.set("MOTION_BLOCKING", (Dynamic<?>)optional5.get());
            dynamic2 = dynamic2.set("MOTION_BLOCKING_NO_LEAVES", (Dynamic<?>)optional5.get());
        }
        return dynamic.set("Heightmaps", dynamic2);
    }
}
