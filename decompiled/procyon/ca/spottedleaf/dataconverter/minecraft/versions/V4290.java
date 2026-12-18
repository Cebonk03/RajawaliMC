// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import com.mojang.logging.LogUtils;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import ca.spottedleaf.dataconverter.types.nbt.NBTMapType;
import net.minecraft.nbt.TagParser;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ListType;
import org.slf4j.Logger;

public final class V4290
{
    public static final int VERSION = 4290;
    private static final Logger LOGGER;
    
    private static void convertNestedList(final ListType components) {
        if (components == null) {
            return;
        }
        for (int i = 0, len = components.size(); i < len; ++i) {
            convertNested(components.getGeneric(i));
        }
    }
    
    private static void convertNested(final Object component) {
        if (component instanceof final ListType listType) {
            convertNestedList(listType);
        }
        else if (component instanceof final MapType root) {
            convertLegacyHover(root);
            convertNestedList(root.getListUnchecked("extra"));
            convertNested(root.getGeneric("separator"));
            final MapType hoverEvent = root.getMap("hoverEvent");
            if (hoverEvent != null) {
                final String string = hoverEvent.getString("action", "");
                switch (string) {
                    case "show_text": {
                        convertNested(hoverEvent.getGeneric("contents"));
                    }
                    case "show_entity": {
                        convertNested(hoverEvent.getGeneric("name"));
                        break;
                    }
                }
            }
        }
    }
    
    private static void convertLegacyHover(final MapType textComponent) {
        final TypeUtil<?> typeUtil = textComponent.getTypeUtil();
        final MapType hoverEvent = textComponent.getMap("hoverEvent");
        if (hoverEvent == null) {
            return;
        }
        final Object legacyValue = hoverEvent.getGeneric("value");
        if (legacyValue == null) {
            return;
        }
        final String string = hoverEvent.getString("action", "");
        switch (string) {
            case "show_text": {
                hoverEvent.remove("value");
                hoverEvent.setGeneric("contents", legacyValue);
                break;
            }
            case "show_item": {
                hoverEvent.remove("value");
                if (legacyValue instanceof final String legacyItemStr) {
                    MapType legacyItem;
                    try {
                        legacyItem = new NBTMapType(TagParser.parseCompoundFully(legacyItemStr));
                    }
                    catch (final Exception ex) {
                        V4290.LOGGER.error("Failed to parse SNBT for legacy item HoverEvent: " + legacyItemStr, (Throwable)ex);
                        break;
                    }
                    hoverEvent.setMap("contents", legacyItem);
                    break;
                }
                V4290.LOGGER.error("Legacy HoverEvent with action=show_item has invalid value, expected string: " + String.valueOf(legacyValue));
                break;
            }
            case "show_entity": {
                hoverEvent.remove("value");
                if (!(legacyValue instanceof String)) {
                    V4290.LOGGER.error("Legacy HoverEvent with action=show_entity has invalid value, expected string: " + String.valueOf(legacyValue));
                    break;
                }
                final String legacyEntityStr = (String)legacyValue;
                MapType legacyEntity;
                try {
                    legacyEntity = new NBTMapType(TagParser.parseCompoundFully(legacyEntityStr));
                }
                catch (final Exception ex) {
                    V4290.LOGGER.error("Failed to parse SNBT for legacy entity HoverEvent: " + legacyEntityStr, (Throwable)ex);
                    break;
                }
                final MapType newContents = typeUtil.createEmptyMap();
                hoverEvent.setMap("contents", newContents);
                final String name = legacyEntity.getString("name");
                if (name != null) {
                    newContents.setString("name", name);
                }
                final String type = legacyEntity.getString("type");
                if (type != null) {
                    newContents.setString("type", type);
                }
                final String id = legacyEntity.getString("id");
                if (id != null) {
                    newContents.setString("id", id);
                    break;
                }
                break;
            }
        }
    }
    
    private static void directWalkComponentList(final ListType list, final long fromVersion, final long toVersion) {
        for (int i = 0, len = list.size(); i < len; ++i) {
            directWalkComponent(list.getGeneric(i), fromVersion, toVersion);
        }
    }
    
    private static void directWalkComponent(final Object input, final long fromVersion, final long toVersion) {
        if (input instanceof final ListType listType) {
            directWalkComponentList(listType, fromVersion, toVersion);
        }
        else if (input instanceof final MapType root) {
            final ListType extra = root.getListUnchecked("extra");
            if (extra != null) {
                directWalkComponentList(extra, fromVersion, toVersion);
            }
            final Object separator = root.getGeneric("separator");
            if (separator != null) {
                directWalkComponent(separator, fromVersion, toVersion);
            }
            final MapType clickEvent = root.getMap("clickEvent");
            if (clickEvent != null) {
                final String string = clickEvent.getString("action", "");
                switch (string) {
                    case "run_command":
                    case "suggest_command": {
                        WalkerUtils.convert(MCTypeRegistry.DATACONVERTER_CUSTOM_TYPE_COMMAND, clickEvent, "value", fromVersion, toVersion);
                        break;
                    }
                }
            }
            final MapType hoverEvent = root.getMap("hoverEvent");
            if (hoverEvent != null) {
                final String string2 = hoverEvent.getString("action", "");
                switch (string2) {
                    case "show_text": {
                        final Object contents = hoverEvent.getGeneric("contents");
                        if (contents != null) {
                            directWalkComponent(contents, fromVersion, toVersion);
                            break;
                        }
                        break;
                    }
                    case "show_item": {
                        if (hoverEvent.hasKey("contents", ObjectType.STRING)) {
                            WalkerUtils.convert(MCTypeRegistry.ITEM_NAME, hoverEvent, "contents", fromVersion, toVersion);
                            break;
                        }
                        WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, hoverEvent, "contents", fromVersion, toVersion);
                        break;
                    }
                    case "show_entity": {
                        WalkerUtils.convert(MCTypeRegistry.ENTITY_NAME, hoverEvent, "type", fromVersion, toVersion);
                        final Object name = hoverEvent.getGeneric("name");
                        if (name != null) {
                            directWalkComponent(name, fromVersion, toVersion);
                            break;
                        }
                        break;
                    }
                }
            }
        }
    }
    
    public static void register() {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     3: new             Lca/spottedleaf/dataconverter/minecraft/versions/V4290$1;
        //     6: dup            
        //     7: sipush          4290
        //    10: invokespecial   ca/spottedleaf/dataconverter/minecraft/versions/V4290$1.<init>:(I)V
        //    13: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/DynamicDataType.addStructureConverter:(Lca/spottedleaf/dataconverter/converters/DataConverter;)V
        //    16: getstatic       ca/spottedleaf/dataconverter/minecraft/datatypes/MCTypeRegistry.TEXT_COMPONENT:Lca/spottedleaf/dataconverter/minecraft/datatypes/DynamicDataType;
        //    19: sipush          4290
        //    22: iconst_1       
        //    23: invokedynamic   BootstrapMethod #4, walk:()Lca/spottedleaf/dataconverter/converters/datatypes/DataWalker;
        //    28: invokevirtual   ca/spottedleaf/dataconverter/minecraft/datatypes/DynamicDataType.addStructureWalker:(IILca/spottedleaf/dataconverter/converters/datatypes/DataWalker;)V
        //    31: return         
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot invoke "com.strobel.assembler.metadata.TypeReference.getSimpleType()" because the return value of "com.strobel.decompiler.ast.Variable.getType()" is null
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.generateNameForVariable(NameVariables.java:252)
        //     at com.strobel.decompiler.languages.java.ast.NameVariables.assignNamesToVariables(NameVariables.java:185)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.nameVariables(AstMethodBodyBuilder.java:1482)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.populateVariables(AstMethodBodyBuilder.java:1411)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:210)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    private V4290() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
