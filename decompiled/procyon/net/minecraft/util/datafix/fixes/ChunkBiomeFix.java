// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.Typed;
import java.util.Optional;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import java.util.Arrays;
import java.util.stream.IntStream;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class ChunkBiomeFix extends DataFix
{
    public ChunkBiomeFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final OpticFinder<?> opticFinder = type.findField("Level");
        return this.fixTypeEverywhereTyped("Leaves fix", type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            final Optional<IntStream> optional = dynamic.get("Biomes").asIntStreamOpt().result();
            if (optional.isEmpty()) {
                return dynamic;
            }
            else {
                final int[] ints = optional.get().toArray();
                if (ints.length != 256) {
                    return dynamic;
                }
                else {
                    final int[] ints2 = new int[1024];
                    for (int i = 0; i < 4; ++i) {
                        for (int i2 = 0; i2 < 4; ++i2) {
                            final int i3 = (i2 << 2) + 2;
                            final int i4 = (i << 2) + 2;
                            final int i5 = i4 << 4 | i3;
                            ints2[i << 2 | i2] = ints[i5];
                        }
                    }
                    for (int j = 1; j < 64; ++j) {
                        System.arraycopy(ints2, 0, ints2, j * 16, 16);
                    }
                    return dynamic.set("Biomes", dynamic.createIntList(Arrays.stream(ints2)));
                }
            }
        })));
    }
}
