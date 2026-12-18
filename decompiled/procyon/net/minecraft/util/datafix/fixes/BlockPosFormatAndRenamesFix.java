// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.types.Type;
import java.util.function.Function;
import java.util.ArrayList;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.serialization.Dynamic;
import java.util.Iterator;
import com.mojang.datafixers.OpticFinder;
import java.util.function.UnaryOperator;
import net.minecraft.util.datafix.ExtraDataFixUtils;
import com.mojang.datafixers.DSL;
import java.util.Map;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import java.util.List;
import com.mojang.datafixers.DataFix;

public class BlockPosFormatAndRenamesFix extends DataFix
{
    private static final List<String> PATROLLING_MOBS;
    
    public BlockPosFormatAndRenamesFix(final Schema outputSchema) {
        super(outputSchema, true);
    }
    
    private Typed<?> fixFields(final Typed<?> data, final Map<String, String> renames) {
        return (Typed<?>)data.update((OpticFinder)DSL.remainderFinder(), dynamic -> {
            renames.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<String, String> entry = iterator.next();
                dynamic = dynamic.renameAndFixField(entry.getKey(), entry.getValue(), ExtraDataFixUtils::fixBlockPos);
            }
            return dynamic;
        });
    }
    
    private <T> Dynamic<T> fixMapSavedData(final Dynamic<T> data) {
        return data.update("frames", dynamic -> dynamic.createList(dynamic.asStream().map(dynamic1 -> {
            dynamic1 = dynamic1.renameAndFixField("Pos", "pos", ExtraDataFixUtils::fixBlockPos);
            dynamic1 = dynamic1.renameField("Rotation", "rotation");
            return dynamic1.renameField("EntityId", "entity_id");
        }))).update("banners", dynamic -> dynamic.createList(dynamic.asStream().map(dynamic1 -> {
            dynamic1 = dynamic1.renameField("Pos", "pos");
            dynamic1 = dynamic1.renameField("Color", "color");
            return dynamic1.renameField("Name", "name");
        })));
    }
    
    public TypeRewriteRule makeRule() {
        final List<TypeRewriteRule> list = new ArrayList<TypeRewriteRule>();
        this.addEntityRules(list);
        this.addBlockEntityRules(list);
        list.add(this.writeFixAndRead("BlockPos format for map frames", this.getInputSchema().getType(References.SAVED_DATA_MAP_DATA), this.getOutputSchema().getType(References.SAVED_DATA_MAP_DATA), dynamic -> dynamic.update("data", this::fixMapSavedData)));
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        list.add(this.fixTypeEverywhereTyped("BlockPos format for compass target", type, ItemStackTagFix.createFixer(type, "minecraft:compass"::equals, typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.update("LodestonePos", ExtraDataFixUtils::fixBlockPos)))));
        return TypeRewriteRule.seq((List)list);
    }
    
    private void addEntityRules(final List<TypeRewriteRule> output) {
        output.add(this.createEntityFixer(References.ENTITY, "minecraft:bee", Map.of("HivePos", "hive_pos", "FlowerPos", "flower_pos")));
        output.add(this.createEntityFixer(References.ENTITY, "minecraft:end_crystal", Map.of("BeamTarget", "beam_target")));
        output.add(this.createEntityFixer(References.ENTITY, "minecraft:wandering_trader", Map.of("WanderTarget", "wander_target")));
        for (final String string : BlockPosFormatAndRenamesFix.PATROLLING_MOBS) {
            output.add(this.createEntityFixer(References.ENTITY, string, Map.of("PatrolTarget", "patrol_target")));
        }
        output.add(this.fixTypeEverywhereTyped("BlockPos format in Leash for mobs", this.getInputSchema().getType(References.ENTITY), typed -> typed.update((OpticFinder)DSL.remainderFinder(), dynamic -> dynamic.renameAndFixField("Leash", "leash", ExtraDataFixUtils::fixBlockPos))));
    }
    
    private void addBlockEntityRules(final List<TypeRewriteRule> output) {
        output.add(this.createEntityFixer(References.BLOCK_ENTITY, "minecraft:beehive", Map.of("FlowerPos", "flower_pos")));
        output.add(this.createEntityFixer(References.BLOCK_ENTITY, "minecraft:end_gateway", Map.of("ExitPortal", "exit_portal")));
    }
    
    private TypeRewriteRule createEntityFixer(final DSL.TypeReference reference, final String entityId, final Map<String, String> renames) {
        final String string = "BlockPos format in " + String.valueOf(renames.keySet()) + " for " + entityId + " (" + reference.typeName();
        final OpticFinder<?> opticFinder = DSL.namedChoice(entityId, this.getInputSchema().getChoiceType(reference, entityId));
        return this.fixTypeEverywhereTyped(string, this.getInputSchema().getType(reference), typed -> typed.updateTyped(opticFinder, typed1 -> this.fixFields((Typed<?>)typed1, renames)));
    }
    
    static {
        PATROLLING_MOBS = List.of("minecraft:witch", "minecraft:ravager", "minecraft:pillager", "minecraft:illusioner", "minecraft:evoker", "minecraft:vindicator");
    }
}
