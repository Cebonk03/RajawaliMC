// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.types.templates.TaggedChoice;
import java.util.Iterator;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.Optional;
import java.util.Objects;
import com.mojang.datafixers.OpticFinder;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import org.slf4j.Logger;
import com.mojang.datafixers.DataFix;

public class TrappedChestBlockEntityFix extends DataFix
{
    private static final Logger LOGGER;
    private static final int SIZE = 4096;
    private static final short SIZE_BITS = 12;
    
    public TrappedChestBlockEntityFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getOutputSchema().getType(References.CHUNK);
        final Type<?> type2 = type.findFieldType("Level");
        final Type<?> fieldType = type2.findFieldType("TileEntities");
        if (!(fieldType instanceof List.ListType)) {
            throw new IllegalStateException("Tile entity type is not a list type.");
        }
        final List.ListType<?> listType = (List.ListType<?>)fieldType;
        final OpticFinder<? extends java.util.List<?>> opticFinder = DSL.fieldFinder("TileEntities", listType);
        final Type<?> type3 = this.getInputSchema().getType(References.CHUNK);
        final OpticFinder<?> opticFinder2 = type3.findField("Level");
        final OpticFinder<?> opticFinder3 = opticFinder2.type().findField("Sections");
        final Type<?> type4 = opticFinder3.type();
        if (!(type4 instanceof List.ListType)) {
            throw new IllegalStateException("Expecting sections to be a list.");
        }
        final Type<?> element = ((List.ListType)type4).getElement();
        final OpticFinder<?> opticFinder4 = DSL.typeFinder(element);
        return TypeRewriteRule.seq(new AddNewChoices(this.getOutputSchema(), "AddTrappedChestFix", References.BLOCK_ENTITY).makeRule(), this.fixTypeEverywhereTyped("Trapped Chest fix", type3, typed -> typed.updateTyped(opticFinder1, typed1 -> {
            final Optional<? extends Typed<?>> optionalTyped = typed1.getOptionalTyped(opticFinder2);
            if (optionalTyped.isEmpty()) {
                return typed1;
            }
            else {
                final java.util.List<? extends Typed<?>> allTyped = ((Typed)optionalTyped.get()).getAllTyped(opticFinder3);
                final IntSet set = new IntOpenHashSet();
                allTyped.iterator();
                final Iterator iterator;
                Typed<?> typed3 = null;
                while (iterator.hasNext()) {
                    typed3 = (Typed<?>)iterator.next();
                    final TrappedChestSection trappedChestSection = new TrappedChestSection(typed3, this.getInputSchema());
                    if (!trappedChestSection.isSkippable()) {
                        for (int i = 0; i < 4096; ++i) {
                            final int block = trappedChestSection.getBlock(i);
                            if (trappedChestSection.isTrappedChest(block)) {
                                set.add(trappedChestSection.getIndex() << 12 | i);
                            }
                        }
                    }
                }
                final Dynamic<?> dynamic = (Dynamic<?>)typed1.get((OpticFinder)DSL.remainderFinder());
                final int _int = dynamic.get("xPos").asInt(0);
                final int _int2 = dynamic.get("zPos").asInt(0);
                final TaggedChoice.TaggedChoiceType<String> taggedChoiceType = (TaggedChoice.TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.BLOCK_ENTITY);
                return typed1.updateTyped(opticFinder, typed3 -> typed3.updateTyped((OpticFinder)taggedChoiceType.finder(), typed4 -> {
                    final Dynamic<?> dynamic2 = (Dynamic<?>)typed4.getOrCreate((OpticFinder)DSL.remainderFinder());
                    final int i2 = dynamic2.get("x").asInt(0) - (_int << 4);
                    final int _int3 = dynamic2.get("y").asInt(0);
                    final int i3 = dynamic2.get("z").asInt(0) - (_int1 << 4);
                    return set.contains(LeavesFix.getIndex(i2, _int3, i3)) ? typed4.update((OpticFinder)taggedChoiceType.finder(), pair -> pair.mapFirst(string -> {
                        if (!Objects.equals(string, "minecraft:chest")) {
                            TrappedChestBlockEntityFix.LOGGER.warn("Block Entity was expected to be a chest");
                        }
                        return "minecraft:trapped_chest";
                    })) : typed4;
                }));
            }
        })));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static final class TrappedChestSection extends LeavesFix.Section
    {
        private IntSet chestIds;
        
        public TrappedChestSection(final Typed<?> data, final Schema schema) {
            super(data, schema);
        }
        
        @Override
        protected boolean skippable() {
            this.chestIds = new IntOpenHashSet();
            for (int i = 0; i < super.palette.size(); ++i) {
                final Dynamic<?> dynamic = super.palette.get(i);
                final String string = dynamic.get("Name").asString("");
                if (Objects.equals(string, "minecraft:trapped_chest")) {
                    this.chestIds.add(i);
                }
            }
            return this.chestIds.isEmpty();
        }
        
        public boolean isTrappedChest(final int id) {
            return this.chestIds.contains(id);
        }
    }
}
