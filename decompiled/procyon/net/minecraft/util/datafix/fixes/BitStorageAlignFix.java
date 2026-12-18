// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import java.util.stream.LongStream;
import net.minecraft.util.Mth;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.DataFix;

public class BitStorageAlignFix extends DataFix
{
    private static final int BIT_TO_LONG_SHIFT = 6;
    private static final int SECTION_WIDTH = 16;
    private static final int SECTION_HEIGHT = 16;
    private static final int SECTION_SIZE = 4096;
    private static final int HEIGHTMAP_BITS = 9;
    private static final int HEIGHTMAP_SIZE = 256;
    
    public BitStorageAlignFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.CHUNK);
        final Type<?> type2 = type.findFieldType("Level");
        final OpticFinder<?> opticFinder = DSL.fieldFinder("Level", type2);
        final OpticFinder<?> opticFinder2 = opticFinder.type().findField("Sections");
        final Type<?> element = ((List.ListType)opticFinder2.type()).getElement();
        final OpticFinder<?> opticFinder3 = DSL.typeFinder(element);
        final Type<Pair<String, Dynamic<?>>> type3 = DSL.named(References.BLOCK_STATE.typeName(), DSL.remainderType());
        final OpticFinder<java.util.List<Pair<String, Dynamic<?>>>> opticFinder4 = DSL.fieldFinder("Palette", (Type<java.util.List<Pair<String, Dynamic<?>>>>)DSL.list(type3));
        return this.fixTypeEverywhereTyped("BitStorageAlignFix", type, this.getOutputSchema().getType(References.CHUNK), typed -> typed.updateTyped(opticFinder, typed1 -> this.updateHeightmaps(updateSections(opticFinder1, opticFinder2, opticFinder3, (Typed<?>)typed1))));
    }
    
    private Typed<?> updateHeightmaps(final Typed<?> data) {
        return (Typed<?>)data.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("Heightmaps", dynamic1 -> dynamic1.updateMapValues(pair -> pair.mapSecond(dynamic2 -> updateBitStorage(dynamic, dynamic2, 256, 9)))));
    }
    
    private static Typed<?> updateSections(final OpticFinder<?> sectionsFinder, final OpticFinder<?> sectionElementFinder, final OpticFinder<java.util.List<Pair<String, Dynamic<?>>>> paletteFinder, final Typed<?> data) {
        return (Typed<?>)data.updateTyped((OpticFinder)sectionsFinder, typed -> typed.updateTyped(sectionElementFinder, typed1 -> {
            final int i = typed1.getOptional(paletteFinder).map(list -> Math.max(4, DataFixUtils.ceillog2(list.size()))).orElse(0);
            return (i != 0 && !Mth.isPowerOfTwo(i)) ? typed1.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("BlockStates", dynamic1 -> updateBitStorage(dynamic, dynamic1, 4096, i))) : typed1;
        }));
    }
    
    private static Dynamic<?> updateBitStorage(final Dynamic<?> output, final Dynamic<?> data, final int numBits, final int bitWidth) {
        final long[] longs = data.asLongStream().toArray();
        final long[] longs2 = addPadding(numBits, bitWidth, longs);
        return output.createLongList(LongStream.of(longs2));
    }
    
    public static long[] addPadding(final int numBits, final int bitWidth, final long[] inputData) {
        final int i = inputData.length;
        if (i == 0) {
            return inputData;
        }
        final long l = (1L << bitWidth) - 1L;
        final int i2 = 64 / bitWidth;
        final int i3 = (numBits + i2 - 1) / i2;
        final long[] longs = new long[i3];
        int i4 = 0;
        int i5 = 0;
        long l2 = 0L;
        int i6 = 0;
        long l3 = inputData[0];
        long l4 = (i > 1) ? inputData[1] : 0L;
        for (int i7 = 0; i7 < numBits; ++i7) {
            final int i8 = i7 * bitWidth;
            final int i9 = i8 >> 6;
            final int i10 = (i7 + 1) * bitWidth - 1 >> 6;
            final int i11 = i8 ^ i9 << 6;
            if (i9 != i6) {
                l3 = l4;
                l4 = ((i9 + 1 < i) ? inputData[i9 + 1] : 0L);
                i6 = i9;
            }
            long l5;
            if (i9 == i10) {
                l5 = (l3 >>> i11 & l);
            }
            else {
                final int i12 = 64 - i11;
                l5 = ((l3 >>> i11 | l4 << i12) & l);
            }
            final int i12 = i5 + bitWidth;
            if (i12 >= 64) {
                longs[i4++] = l2;
                l2 = l5;
                i5 = bitWidth;
            }
            else {
                l2 |= l5 << i5;
                i5 = i12;
            }
        }
        if (l2 != 0L) {
            longs[i4] = l2;
        }
        return longs;
    }
}
