/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.Supplier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

final class StructureTemplateManager$$Lambda
implements Supplier {
    private final StructureTemplateManager arg$1;
    private static transient /* synthetic */ String orbzLinzDX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private StructureTemplateManager$$Lambda(StructureTemplateManager structureTemplateManager) {
        this.arg$1 = structureTemplateManager;
    }

    public Object get() {
        return this.arg$1.listResources();
    }
}

