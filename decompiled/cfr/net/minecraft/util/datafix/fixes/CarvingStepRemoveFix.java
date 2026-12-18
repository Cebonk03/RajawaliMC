/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.fixes.References;

public class CarvingStepRemoveFix
extends DataFix {
    private static transient /* synthetic */ String obuMAfQRRD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CarvingStepRemoveFix(Schema outputSchema) {
        super(outputSchema, false);
    }

    @Override
    protected TypeRewriteRule makeRule() {
        return this.fixTypeEverywhereTyped("CarvingStepRemoveFix", this.getInputSchema().getType(References.CHUNK), CarvingStepRemoveFix::fixChunk);
    }

    private static Typed<?> fixChunk(Typed<?> chunkTag) {
        return chunkTag.update(DSL.remainderFinder(), dynamic -> {
            Optional optional1;
            Dynamic dynamic1 = dynamic;
            Optional optional = dynamic.get("CarvingMasks").result();
            if (optional.isPresent() && (optional1 = optional.get().get("AIR").result()).isPresent()) {
                dynamic1 = dynamic.set("carving_mask", optional1.get());
            }
            return dynamic1.remove("CarvingMasks");
        });
    }
}

