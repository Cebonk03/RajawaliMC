/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.List;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.util.datafix.fixes.AddNewChoices;
import net.minecraft.util.datafix.fixes.LeavesFix;
import net.minecraft.util.datafix.fixes.References;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public class TrappedChestBlockEntityFix
extends DataFix {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SIZE = 4096;
    private static final short SIZE_BITS = 12;
    private static transient /* synthetic */ String nDeYTxMuly = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TrappedChestBlockEntityFix(Schema outputSchema, boolean changesType) {
        super(outputSchema, changesType);
    }

    @Override
    public TypeRewriteRule makeRule() {
        Type<?> type = this.getOutputSchema().getType(References.CHUNK);
        Type<?> type1 = type.findFieldType("Level");
        Type<?> type2 = type1.findFieldType("TileEntities");
        if (!(type2 instanceof List.ListType)) {
            throw new IllegalStateException("Tile entity type is not a list type.");
        }
        List.ListType listType = (List.ListType)type2;
        OpticFinder opticFinder = DSL.fieldFinder("TileEntities", listType);
        Type<?> type3 = this.getInputSchema().getType(References.CHUNK);
        OpticFinder<?> opticFinder1 = type3.findField("Level");
        OpticFinder<?> opticFinder2 = opticFinder1.type().findField("Sections");
        Type<?> type4 = opticFinder2.type();
        if (!(type4 instanceof List.ListType)) {
            throw new IllegalStateException("Expecting sections to be a list.");
        }
        Type element = ((List.ListType)type4).getElement();
        OpticFinder opticFinder3 = DSL.typeFinder(element);
        return TypeRewriteRule.seq(new AddNewChoices(this.getOutputSchema(), "AddTrappedChestFix", References.BLOCK_ENTITY).makeRule(), this.fixTypeEverywhereTyped("Trapped Chest fix", type3, typed -> typed.updateTyped(opticFinder1, typed1 -> {
            Optional optionalTyped = typed1.getOptionalTyped(opticFinder2);
            if (optionalTyped.isEmpty()) {
                return typed1;
            }
            List allTyped = optionalTyped.get().getAllTyped(opticFinder3);
            IntOpenHashSet set = new IntOpenHashSet();
            for (Typed typed2 : allTyped) {
                TrappedChestSection trappedChestSection = new TrappedChestSection(typed2, this.getInputSchema());
                if (trappedChestSection.isSkippable()) continue;
                for (int i = 0; i < 4096; ++i) {
                    int block = trappedChestSection.getBlock(i);
                    if (!trappedChestSection.isTrappedChest(block)) continue;
                    set.add(trappedChestSection.getIndex() << 12 | i);
                }
            }
            Dynamic<?> dynamic = typed1.get(DSL.remainderFinder());
            int _int = dynamic.get("xPos").asInt(0);
            int _int1 = dynamic.get("zPos").asInt(0);
            TaggedChoice.TaggedChoiceType<?> taggedChoiceType = this.getInputSchema().findChoiceType(References.BLOCK_ENTITY);
            return typed1.updateTyped(opticFinder, typed3 -> typed3.updateTyped(taggedChoiceType.finder(), typed4 -> {
                int i2;
                int _int2;
                Dynamic<?> dynamic1 = typed4.getOrCreate(DSL.remainderFinder());
                int i1 = dynamic1.get("x").asInt(0) - (_int << 4);
                return set.contains(LeavesFix.getIndex(i1, _int2 = dynamic1.get("y").asInt(0), i2 = dynamic1.get("z").asInt(0) - (_int1 << 4))) ? typed4.update(taggedChoiceType.finder(), pair -> pair.mapFirst(string -> {
                    if (!Objects.equals(string, "minecraft:chest")) {
                        LOGGER.warn("Block Entity was expected to be a chest");
                    }
                    return "minecraft:trapped_chest";
                })) : typed4;
            }));
        })));
    }

    public static final class TrappedChestSection
    extends LeavesFix.Section {
        private @Nullable IntSet chestIds;
        private static transient /* synthetic */ String KFftnPjbbz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public TrappedChestSection(Typed<?> data, Schema schema) {
            super(data, schema);
        }

        @Override
        protected boolean skippable() {
            this.chestIds = new IntOpenHashSet();
            for (int i = 0; i < this.palette.size(); ++i) {
                Dynamic<?> dynamic = this.palette.get(i);
                String string = dynamic.get("Name").asString("");
                if (!Objects.equals(string, "minecraft:trapped_chest")) continue;
                this.chestIds.add(i);
            }
            return this.chestIds.isEmpty();
        }

        public boolean isTrappedChest(int id) {
            return this.chestIds.contains(id);
        }
    }
}

