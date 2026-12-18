// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.OpticFinder;
import java.util.Optional;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.serialization.Dynamic;
import java.util.Objects;
import java.util.function.Function;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import com.mojang.datafixers.DataFix;

public class ScoreboardDisplaySlotFix extends DataFix
{
    private static final Map<String, String> SLOT_RENAMES;
    
    public ScoreboardDisplaySlotFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    private static String rename(final String oldName) {
        return ScoreboardDisplaySlotFix.SLOT_RENAMES.get(oldName);
    }
    
    @Override
    protected TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.SAVED_DATA_SCOREBOARD);
        final OpticFinder<?> opticFinder = type.findField("data");
        return this.fixTypeEverywhereTyped("Scoreboard DisplaySlot rename", type, typed -> typed.updateTyped(opticFinder, typed1 -> typed1.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("DisplaySlots", dynamic1 -> dynamic1.updateMapValues(pair -> pair.mapFirst(dynamic2 -> {
            dynamic2.asString().result().map(ScoreboardDisplaySlotFix::rename);
            Objects.requireNonNull(dynamic2);
            final Optional optional;
            return (Dynamic)DataFixUtils.orElse(optional.map(dynamic2::createString), dynamic2);
        }))))));
    }
    
    static {
        SLOT_RENAMES = ImmutableMap.builder().put("slot_0", "list").put("slot_1", "sidebar").put("slot_2", "below_name").put("slot_3", "sidebar.team.black").put("slot_4", "sidebar.team.dark_blue").put("slot_5", "sidebar.team.dark_green").put("slot_6", "sidebar.team.dark_aqua").put("slot_7", "sidebar.team.dark_red").put("slot_8", "sidebar.team.dark_purple").put("slot_9", "sidebar.team.gold").put("slot_10", "sidebar.team.gray").put("slot_11", "sidebar.team.dark_gray").put("slot_12", "sidebar.team.blue").put("slot_13", "sidebar.team.green").put("slot_14", "sidebar.team.aqua").put("slot_15", "sidebar.team.red").put("slot_16", "sidebar.team.light_purple").put("slot_17", "sidebar.team.yellow").put("slot_18", "sidebar.team.white").build();
    }
}
