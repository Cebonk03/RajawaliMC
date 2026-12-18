// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import java.util.Collection;
import java.util.function.Function;
import java.util.function.Consumer;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.SimpleRemapper;
import org.objectweb.asm.RecordComponentVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Handle;
import org.bukkit.plugin.AuthorNagException;
import org.bukkit.Material;
import org.objectweb.asm.Label;
import org.objectweb.asm.TypePath;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.MethodVisitor;
import java.util.Iterator;
import org.objectweb.asm.Type;
import org.bukkit.craftbukkit.legacy.reroute.RerouteArgument;
import java.util.HashSet;
import org.bukkit.craftbukkit.legacy.reroute.RerouteMethodData;
import org.objectweb.asm.ClassVisitor;
import java.util.HashMap;
import io.papermc.paper.pluginremap.reflect.ReflectionRemapper;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.ClassReader;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.Collections;
import com.google.common.io.ByteStreams;
import java.util.zip.ZipEntry;
import java.util.jar.JarEntry;
import java.io.OutputStream;
import java.util.jar.JarOutputStream;
import java.io.FileOutputStream;
import java.util.jar.JarFile;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import com.google.common.base.Predicates;
import java.io.File;
import java.util.Arrays;
import joptsimple.OptionParser;
import javax.annotation.Nonnull;
import io.papermc.paper.util.MappingEnvironment;
import org.jetbrains.annotations.VisibleForTesting;
import org.bukkit.craftbukkit.legacy.enums.EnumEvil;
import org.bukkit.craftbukkit.legacy.MethodRerouting;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.legacy.MaterialRerouting;
import org.bukkit.craftbukkit.legacy.reroute.RerouteBuilder;
import java.util.function.Predicate;
import java.util.ArrayList;
import org.bukkit.craftbukkit.legacy.reroute.Reroute;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Commodore
{
    private static final String BUKKIT_GENERATED_METHOD_PREFIX = "BUKKIT_CUSTOM_METHOD_";
    private static final Set<String> EVIL;
    private static final Map<String, String> ENUM_RENAMES;
    private static final Map<String, String> RENAMES;
    private static final Map<String, String> CLASS_TO_INTERFACE;
    private final List<Reroute> reroutes;
    private Reroute materialReroute;
    private Reroute reroute;
    private static final String CB_PACKAGE_PREFIX;
    private static final String LEGACY_CB_PACKAGE_PREFIX;
    
    public Commodore() {
        this.reroutes = new ArrayList<Reroute>();
    }
    
    public Commodore(final Predicate<String> compatibilityPresent) {
        this.reroutes = new ArrayList<Reroute>();
        this.updateReroute(compatibilityPresent);
    }
    
    public void updateReroute(final Predicate<String> compatibilityPresent) {
        this.materialReroute = RerouteBuilder.create(compatibilityPresent).forClass(MaterialRerouting.class).build();
        this.reroute = RerouteBuilder.create(compatibilityPresent).forClass(FieldRename.class).forClass(MethodRerouting.class).forClass(EnumEvil.class).build();
        this.reroutes.clear();
        this.reroutes.add(this.materialReroute);
        this.reroutes.add(this.reroute);
    }
    
    @VisibleForTesting
    public List<Reroute> getReroutes() {
        return this.reroutes;
    }
    
    private static String runtimeCbPkgPrefix() {
        if (MappingEnvironment.reobf()) {
            return Commodore.LEGACY_CB_PACKAGE_PREFIX;
        }
        return Commodore.CB_PACKAGE_PREFIX;
    }
    
    @Nonnull
    private static String getOriginalOrRewrite(@Nonnull String original) {
        if (!MappingEnvironment.reobf() && !MappingEnvironment.hasMappings() && original.contains(Commodore.LEGACY_CB_PACKAGE_PREFIX)) {
            original = original.replace(Commodore.LEGACY_CB_PACKAGE_PREFIX, Commodore.CB_PACKAGE_PREFIX);
        }
        return original;
    }
    
    public static void main(final String[] args) {
        final OptionParser parser = new OptionParser();
        final OptionSpec<File> inputFlag = parser.acceptsAll(Arrays.asList("i", "input")).withRequiredArg().ofType(File.class).required();
        final OptionSpec<File> outputFlag = parser.acceptsAll(Arrays.asList("o", "output")).withRequiredArg().ofType(File.class).required();
        final OptionSet options = parser.parse(args);
        final File input = options.valueOf(inputFlag);
        final File output = options.valueOf(outputFlag);
        final Commodore commodore = new Commodore((Predicate<String>)Predicates.alwaysTrue());
        if (input.isDirectory()) {
            if (!output.isDirectory()) {
                System.err.println("If input directory specified, output directory required too");
                return;
            }
            for (final File in : input.listFiles()) {
                if (in.getName().endsWith(".jar")) {
                    convert(in, new File(output, in.getName()), commodore);
                }
            }
        }
        else {
            convert(input, output, commodore);
        }
    }
    
    private static void convert(final File in, final File out, final Commodore commodore) {
        System.out.println("Attempting to convert " + String.valueOf(in) + " to " + String.valueOf(out));
        try (final JarFile inJar = new JarFile(in, false)) {
            JarEntry entry = inJar.getJarEntry(".commodore");
            if (entry != null) {
                inJar.close();
                return;
            }
            try (final JarOutputStream outJar = new JarOutputStream(new FileOutputStream(out))) {
                final Enumeration<JarEntry> entries = inJar.entries();
                while (entries.hasMoreElements()) {
                    entry = entries.nextElement();
                    try (final InputStream is = inJar.getInputStream(entry)) {
                        byte[] b = ByteStreams.toByteArray(is);
                        if (entry.getName().endsWith(".class")) {
                            b = commodore.convert(b, "dummy", ApiVersion.NONE, Collections.emptySet());
                            entry = new JarEntry(entry.getName());
                        }
                        outJar.putNextEntry(entry);
                        outJar.write(b);
                        if (is == null) {
                            continue;
                        }
                    }
                }
                outJar.putNextEntry(new ZipEntry(".commodore"));
            }
        }
        catch (final Exception ex) {
            System.err.println("Fatal error trying to convert " + String.valueOf(in));
            ex.printStackTrace();
        }
    }
    
    public byte[] convert(final byte[] b, final String pluginName, final ApiVersion pluginVersion, final Set<String> activeCompatibilities) {
        final boolean modern = pluginVersion.isNewerThanOrSameAs(ApiVersion.FLATTENING);
        final ClassReader cr = new ClassReader(b);
        ClassVisitor visitor;
        final ClassWriter cw = (ClassWriter)(visitor = new ClassWriter(cr, 0));
        visitor = ReflectionRemapper.visitor(visitor);
        final Map<String, String> renames = new HashMap<String, String>(Commodore.RENAMES);
        if (pluginVersion.isOlderThan(ApiVersion.ABSTRACT_COW)) {
            renames.put("org/bukkit/entity/Cow", "org/bukkit/entity/AbstractCow");
        }
        cr.accept(new ClassRemapper(new ClassVisitor(589824, visitor) {
            final Set<RerouteMethodData> rerouteMethodData = new HashSet<RerouteMethodData>();
            String className;
            boolean isInterface;
            
            @Override
            public void visit(final int version, final int access, final String name, final String signature, String superName, final String[] interfaces) {
                this.className = name;
                this.isInterface = ((access & 0x200) != 0x0);
                final String craftbukkitClass = Commodore.CLASS_TO_INTERFACE.get(superName);
                if (craftbukkitClass != null) {
                    superName = craftbukkitClass;
                }
                super.visit(version, access, name, signature, superName, interfaces);
            }
            
            @Override
            public void visitEnd() {
                for (RerouteMethodData rerouteMethodData : this.rerouteMethodData) {
                    final MethodVisitor methodVisitor = super.visitMethod(4105, Commodore.buildMethodName(rerouteMethodData), Commodore.buildMethodDesc(rerouteMethodData), null, null);
                    methodVisitor.visitCode();
                    int index = 0;
                    int extraSize = 0;
                    for (RerouteArgument argument : rerouteMethodData.arguments()) {
                        if (argument.injectPluginName()) {
                            methodVisitor.visitLdcInsn(pluginName);
                        }
                        else if (argument.injectPluginVersion()) {
                            methodVisitor.visitLdcInsn(pluginVersion.getVersionString());
                            methodVisitor.visitMethodInsn(184, Type.getInternalName(ApiVersion.class), "getOrCreateVersion", "(Ljava/lang/String;)L" + Type.getInternalName(ApiVersion.class), false);
                        }
                        else if (argument.injectCompatibility() != null) {
                            methodVisitor.visitLdcInsn(activeCompatibilities.contains(argument.injectCompatibility()));
                        }
                        else {
                            methodVisitor.visitVarInsn(argument.instruction(), index);
                            ++index;
                            extraSize += argument.type().getSize() - 1;
                        }
                    }
                    methodVisitor.visitMethodInsn(184, rerouteMethodData.targetOwner(), rerouteMethodData.targetName(), rerouteMethodData.targetType().getDescriptor(), false);
                    methodVisitor.visitInsn(rerouteMethodData.rerouteReturn().instruction());
                    methodVisitor.visitMaxs(rerouteMethodData.arguments().size() + extraSize, index + extraSize);
                    methodVisitor.visitEnd();
                }
                super.visitEnd();
            }
            
            @Override
            public AnnotationVisitor visitAnnotation(final String descriptor, final boolean visible) {
                return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotation(descriptor, visible));
            }
            
            @Override
            public AnnotationVisitor visitTypeAnnotation(final int typeRef, final TypePath typePath, final String descriptor, final boolean visible) {
                return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitTypeAnnotation(typeRef, typePath, descriptor, visible));
            }
            
            @Override
            public MethodVisitor visitMethod(final int access, final String name, final String desc, final String signature, final String[] exceptions) {
                return new MethodVisitor(super.api, super.visitMethod(access, name, desc, signature, exceptions)) {
                    @Override
                    public void visitTypeInsn(final int opcode, String type) {
                        type = Commodore.getOriginalOrRewrite(type);
                        super.visitTypeInsn(opcode, type);
                    }
                    
                    @Override
                    public void visitFrame(final int type, final int nLocal, final Object[] local, final int nStack, final Object[] stack) {
                        for (int i = 0; i < local.length; ++i) {
                            if (local[i] instanceof final String s) {
                                local[i] = Commodore.getOriginalOrRewrite(s);
                            }
                        }
                        for (int i = 0; i < stack.length; ++i) {
                            if (stack[i] instanceof final String s2) {
                                stack[i] = Commodore.getOriginalOrRewrite(s2);
                            }
                        }
                        super.visitFrame(type, nLocal, local, nStack, stack);
                    }
                    
                    @Override
                    public void visitLocalVariable(final String name, String descriptor, final String signature, final Label start, final Label end, final int index) {
                        descriptor = Commodore.getOriginalOrRewrite(descriptor);
                        super.visitLocalVariable(name, descriptor, signature, start, end, index);
                    }
                    
                    @Override
                    public void visitFieldInsn(final int opcode, String owner, String name, String desc) {
                        owner = Commodore.getOriginalOrRewrite(owner);
                        if (desc != null) {
                            desc = Commodore.getOriginalOrRewrite(desc);
                        }
                        name = FieldRename.rename(pluginVersion, owner, name);
                        if (modern) {
                            if (owner.equals("org/bukkit/Material")) {
                                final String s = name;
                                switch (s) {
                                    case "CACTUS_GREEN": {
                                        name = "GREEN_DYE";
                                        break;
                                    }
                                    case "DANDELION_YELLOW": {
                                        name = "YELLOW_DYE";
                                        break;
                                    }
                                    case "ROSE_RED": {
                                        name = "RED_DYE";
                                        break;
                                    }
                                    case "SIGN": {
                                        name = "OAK_SIGN";
                                        break;
                                    }
                                    case "WALL_SIGN": {
                                        name = "OAK_WALL_SIGN";
                                        break;
                                    }
                                    case "ZOMBIE_PIGMAN_SPAWN_EGG": {
                                        name = "ZOMBIFIED_PIGLIN_SPAWN_EGG";
                                        break;
                                    }
                                    case "GRASS_PATH": {
                                        name = "DIRT_PATH";
                                        break;
                                    }
                                    case "GRASS": {
                                        name = "SHORT_GRASS";
                                        break;
                                    }
                                    case "SCUTE": {
                                        name = "TURTLE_SCUTE";
                                        break;
                                    }
                                    case "CHAIN": {
                                        name = "IRON_CHAIN";
                                        break;
                                    }
                                }
                            }
                            super.visitFieldInsn(opcode, owner, name, desc);
                            return;
                        }
                        if (owner.equals("org/bukkit/Material")) {
                            try {
                                Material.valueOf("LEGACY_" + name);
                            }
                            catch (final IllegalArgumentException ex) {
                                throw new AuthorNagException("No legacy enum constant for " + name + ". Did you forget to define a modern (1.13+) api-version in your plugin.yml?");
                            }
                            super.visitFieldInsn(opcode, owner, "LEGACY_" + name, desc);
                            return;
                        }
                        if (owner.equals("org/bukkit/Art")) {
                            final String s2 = name;
                            switch (s2) {
                                case "BURNINGSKULL": {
                                    super.visitFieldInsn(opcode, owner, "BURNING_SKULL", desc);
                                    return;
                                }
                                case "DONKEYKONG": {
                                    super.visitFieldInsn(opcode, owner, "DONKEY_KONG", desc);
                                    return;
                                }
                            }
                        }
                        if (owner.equals("org/bukkit/DyeColor")) {
                            final String s3 = name;
                            switch (s3) {
                                case "SILVER": {
                                    super.visitFieldInsn(opcode, owner, "LIGHT_GRAY", desc);
                                    return;
                                }
                            }
                        }
                        super.visitFieldInsn(opcode, owner, name, desc);
                    }
                    
                    private void handleMethod(final MethodPrinter visitor, int opcode, String owner, final String name, String desc, boolean itf, final Type samMethodType, final Type instantiatedMethodType) {
                        if (this.checkReroute(visitor, Commodore.this.reroute, opcode, owner, name, desc, samMethodType, instantiatedMethodType)) {
                            return;
                        }
                        final String craftbukkitClass = Commodore.CLASS_TO_INTERFACE.get(owner);
                        if (craftbukkitClass != null) {
                            if (opcode == 183 || opcode == 7) {
                                owner = craftbukkitClass;
                            }
                            else {
                                if (opcode == 182) {
                                    opcode = 185;
                                }
                                if (opcode == 5) {
                                    opcode = 9;
                                }
                                itf = true;
                            }
                        }
                        if (owner.equals("org/bukkit/map/MapView") && name.equals("getId") && desc.equals("()S")) {
                            visitor.visit(opcode, owner, name, "()I", itf, samMethodType, Type.getMethodType("(Lorg/bukkit/map/MapView;)Ljava/lang/Integer;"));
                            return;
                        }
                        if ((owner.equals("org/bukkit/Bukkit") || owner.equals("org/bukkit/Server")) && name.equals("getMap") && desc.equals("(S)Lorg/bukkit/map/MapView;")) {
                            visitor.visit(opcode, owner, name, "(I)Lorg/bukkit/map/MapView;", itf, samMethodType, instantiatedMethodType);
                            return;
                        }
                        if (owner.startsWith("org/bukkit") && desc.contains("org/bukkit/util/Consumer")) {
                            visitor.visit(opcode, owner, name, desc.replace("org/bukkit/util/Consumer", "java/util/function/Consumer"), itf, samMethodType, instantiatedMethodType);
                            return;
                        }
                        owner = Commodore.getOriginalOrRewrite(owner);
                        if (desc != null) {
                            desc = Commodore.getOriginalOrRewrite(desc);
                        }
                        if ((owner.equals("org/bukkit/OfflinePlayer") || owner.equals("org/bukkit/entity/Player")) && name.equals("getPlayerProfile") && desc.equals("()Lorg/bukkit/profile/PlayerProfile;")) {
                            super.visitMethodInsn(opcode, owner, name, "()Lcom/destroystokyo/paper/profile/PlayerProfile;", itf);
                            return;
                        }
                        if (owner.equals("org/bukkit/advancement/Advancement") && name.equals("getDisplay") && desc.endsWith(")Lorg/bukkit/advancement/AdvancementDisplay;")) {
                            super.visitTypeInsn(192, Commodore.runtimeCbPkgPrefix() + "advancement/CraftAdvancement");
                            super.visitMethodInsn(182, Commodore.runtimeCbPkgPrefix() + "advancement/CraftAdvancement", "getDisplay0", desc, false);
                            return;
                        }
                        if (owner.equals("org/bukkit/WorldCreator") && name.equals("keepSpawnLoaded") && desc.equals("(Lnet/kyori/adventure/util/TriState;)V")) {
                            super.visitMethodInsn(opcode, owner, name, "(Lnet/kyori/adventure/util/TriState;)Lorg/bukkit/WorldCreator;", itf);
                            super.visitInsn(87);
                            return;
                        }
                        if (owner.equals("org/bukkit/inventory/ItemFactory") && name.equals("getSpawnEgg") && desc.equals("(Lorg/bukkit/entity/EntityType;)Lorg/bukkit/inventory/ItemStack;")) {
                            super.visitInsn(95);
                            super.visitTypeInsn(192, Commodore.runtimeCbPkgPrefix() + "inventory/CraftItemFactory");
                            super.visitInsn(95);
                            super.visitMethodInsn(182, Commodore.runtimeCbPkgPrefix() + "inventory/CraftItemFactory", "getSpawnEgg0", desc, false);
                            return;
                        }
                        if (modern) {
                            if (owner.equals("org/bukkit/Material") || (instantiatedMethodType != null && instantiatedMethodType.getDescriptor().startsWith("(Lorg/bukkit/Material;)"))) {
                                switch (name) {
                                    case "values": {
                                        visitor.visit(opcode, "org/bukkit/craftbukkit/util/CraftLegacy", "modern_" + name, desc, itf, samMethodType, instantiatedMethodType);
                                        return;
                                    }
                                    case "ordinal": {
                                        visitor.visit(184, "org/bukkit/craftbukkit/util/CraftLegacy", "modern_" + name, "(Lorg/bukkit/Material;)I", false, samMethodType, instantiatedMethodType);
                                        return;
                                    }
                                }
                            }
                            visitor.visit(opcode, owner, name, desc, itf, samMethodType, instantiatedMethodType);
                            return;
                        }
                        if (owner.equals("org/bukkit/Particle") && name.equals("getDataType") && desc.equals("()Ljava/lang/Class;")) {
                            visitor.visit(184, "org/bukkit/craftbukkit/legacy/CraftEvil", name, "(Lorg/bukkit/Particle;)Ljava/lang/Class;", false, samMethodType, instantiatedMethodType);
                            return;
                        }
                        if (owner.equals("org/bukkit/ChunkSnapshot") && name.equals("getBlockData") && desc.equals("(III)I")) {
                            visitor.visit(opcode, owner, "getData", desc, itf, samMethodType, instantiatedMethodType);
                            return;
                        }
                        final Type retType = Type.getReturnType(desc);
                        if (Commodore.EVIL.contains(owner + " " + desc + " " + name) || (owner.startsWith("org/bukkit/block/") && (desc + " " + name).equals("()I getTypeId")) || (owner.startsWith("org/bukkit/block/") && (desc + " " + name).equals("(I)Z setTypeId"))) {
                            final Type[] args = Type.getArgumentTypes(desc);
                            final Type[] newArgs = new Type[args.length + 1];
                            newArgs[0] = Type.getObjectType(owner);
                            System.arraycopy(args, 0, newArgs, 1, args.length);
                            visitor.visit(184, "org/bukkit/craftbukkit/legacy/CraftEvil", name, Type.getMethodDescriptor(retType, newArgs), false, samMethodType, instantiatedMethodType);
                            return;
                        }
                        if (owner.equals("org/bukkit/DyeColor") && name.equals("valueOf") && desc.equals("(Ljava/lang/String;)Lorg/bukkit/DyeColor;")) {
                            visitor.visit(opcode, owner, "legacyValueOf", desc, itf, samMethodType, instantiatedMethodType);
                            return;
                        }
                        if (owner.equals("org/bukkit/Material") || (instantiatedMethodType != null && instantiatedMethodType.getDescriptor().startsWith("(Lorg/bukkit/Material;)"))) {
                            if (name.equals("getMaterial") && desc.equals("(I)Lorg/bukkit/Material;")) {
                                visitor.visit(opcode, "org/bukkit/craftbukkit/legacy/CraftEvil", name, desc, itf, samMethodType, instantiatedMethodType);
                                return;
                            }
                            switch (name) {
                                case "values":
                                case "valueOf":
                                case "getMaterial":
                                case "matchMaterial": {
                                    visitor.visit(opcode, "org/bukkit/craftbukkit/legacy/CraftLegacy", name, desc, itf, samMethodType, instantiatedMethodType);
                                    return;
                                }
                                case "ordinal": {
                                    visitor.visit(184, "org/bukkit/craftbukkit/legacy/CraftLegacy", "ordinal", "(Lorg/bukkit/Material;)I", false, samMethodType, instantiatedMethodType);
                                    return;
                                }
                                case "name":
                                case "toString": {
                                    visitor.visit(184, "org/bukkit/craftbukkit/legacy/CraftLegacy", name, "(Lorg/bukkit/Material;)Ljava/lang/String;", false, samMethodType, instantiatedMethodType);
                                    return;
                                }
                            }
                        }
                        if (owner.startsWith("org/bukkit") && this.checkReroute(visitor, Commodore.this.materialReroute, opcode, owner, name, desc, samMethodType, instantiatedMethodType)) {
                            return;
                        }
                        visitor.visit(opcode, owner, name, desc, itf, samMethodType, instantiatedMethodType);
                    }
                    
                    private boolean checkReroute(final MethodPrinter visitor, final Reroute reroute, final int opcode, final String owner, final String name, final String desc, final Type samMethodType, final Type instantiatedMethodType) {
                        return Commodore.rerouteMethods(pluginVersion, reroute, opcode == 184 || opcode == 6, owner, name, desc, data -> {
                            visitor.visit(184, ClassVisitor.this.className, Commodore.buildMethodName(data), Commodore.buildMethodDesc(data), ClassVisitor.this.isInterface, samMethodType, instantiatedMethodType);
                            ClassVisitor.this.rerouteMethodData.add(data);
                        });
                    }
                    
                    @Override
                    public void visitMethodInsn(final int opcode, final String owner, final String name, final String desc, final boolean itf) {
                        this.handleMethod((newOpcode, newOwner, newName, newDescription, newItf, newSam, newInstantiated) -> super.visitMethodInsn(newOpcode, newOwner, newName, newDescription, newItf), opcode, owner, name, desc, itf, null, null);
                    }
                    
                    @Override
                    public void visitLdcInsn(Object value) {
                        if (value instanceof final Type type) {
                            if (type.getSort() == 10 || type.getSort() == 9) {
                                value = Type.getType(Commodore.getOriginalOrRewrite(type.getDescriptor()));
                            }
                        }
                        if (value instanceof String && ((String)value).equals("com.mysql.jdbc.Driver")) {
                            super.visitLdcInsn("com.mysql.cj.jdbc.Driver");
                            return;
                        }
                        super.visitLdcInsn(value);
                    }
                    
                    @Override
                    public void visitInvokeDynamicInsn(String name, String descriptor, final Handle bootstrapMethodHandle, final Object... bootstrapMethodArguments) {
                        name = Commodore.getOriginalOrRewrite(name);
                        if (descriptor != null) {
                            descriptor = Commodore.getOriginalOrRewrite(descriptor);
                        }
                        final String fName = name;
                        final String fDescriptor = descriptor;
                        if (bootstrapMethodHandle.getOwner().equals("java/lang/invoke/LambdaMetafactory") && bootstrapMethodHandle.getName().equals("metafactory") && bootstrapMethodArguments.length == 3) {
                            final Type samMethodType = (Type)bootstrapMethodArguments[0];
                            final Handle implMethod = (Handle)bootstrapMethodArguments[1];
                            final Type instantiatedMethodType = (Type)bootstrapMethodArguments[2];
                            this.handleMethod((newOpcode, newOwner, newName, newDescription, newItf, newSam, newInstantiated) -> {
                                if (newOpcode == 184) {
                                    newOpcode = 6;
                                }
                                final ArrayList<Type> methodArgs = new ArrayList<Type>();
                                methodArgs.add(newSam);
                                methodArgs.add((Type)new Handle(newOpcode, newOwner, newName, newDescription, newItf));
                                methodArgs.add(newInstantiated);
                                super.visitInvokeDynamicInsn(fName, fDescriptor, bootstrapMethodHandle, methodArgs.toArray(Object[]::new));
                            }, implMethod.getTag(), implMethod.getOwner(), implMethod.getName(), implMethod.getDesc(), implMethod.isInterface(), samMethodType, instantiatedMethodType);
                            return;
                        }
                        super.visitInvokeDynamicInsn(name, descriptor, bootstrapMethodHandle, bootstrapMethodArguments);
                    }
                    
                    @Override
                    public AnnotationVisitor visitAnnotation(final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotation(descriptor, visible));
                    }
                    
                    @Override
                    public AnnotationVisitor visitAnnotationDefault() {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotationDefault());
                    }
                    
                    @Override
                    public AnnotationVisitor visitInsnAnnotation(final int typeRef, final TypePath typePath, final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitInsnAnnotation(typeRef, typePath, descriptor, visible));
                    }
                    
                    @Override
                    public AnnotationVisitor visitLocalVariableAnnotation(final int typeRef, final TypePath typePath, final Label[] start, final Label[] end, final int[] index, final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitLocalVariableAnnotation(typeRef, typePath, start, end, index, descriptor, visible));
                    }
                    
                    @Override
                    public AnnotationVisitor visitParameterAnnotation(final int parameter, final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitParameterAnnotation(parameter, descriptor, visible));
                    }
                    
                    @Override
                    public AnnotationVisitor visitTryCatchAnnotation(final int typeRef, final TypePath typePath, final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitTryCatchAnnotation(typeRef, typePath, descriptor, visible));
                    }
                    
                    @Override
                    public AnnotationVisitor visitTypeAnnotation(final int typeRef, final TypePath typePath, final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitTypeAnnotation(typeRef, typePath, descriptor, visible));
                    }
                };
            }
            
            @Override
            public FieldVisitor visitField(final int access, final String name, String descriptor, String signature, final Object value) {
                descriptor = Commodore.getOriginalOrRewrite(descriptor);
                if (signature != null) {
                    signature = Commodore.getOriginalOrRewrite(signature);
                }
                return new FieldVisitor(super.api, super.visitField(access, name, descriptor, signature, value)) {
                    @Override
                    public AnnotationVisitor visitAnnotation(final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotation(descriptor, visible));
                    }
                    
                    @Override
                    public AnnotationVisitor visitTypeAnnotation(final int typeRef, final TypePath typePath, final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitTypeAnnotation(typeRef, typePath, descriptor, visible));
                    }
                };
            }
            
            @Override
            public RecordComponentVisitor visitRecordComponent(final String name, final String descriptor, final String signature) {
                return new RecordComponentVisitor(super.api, super.visitRecordComponent(name, descriptor, signature)) {
                    @Override
                    public AnnotationVisitor visitAnnotation(final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotation(descriptor, visible));
                    }
                    
                    @Override
                    public AnnotationVisitor visitTypeAnnotation(final int typeRef, final TypePath typePath, final String descriptor, final boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitTypeAnnotation(typeRef, typePath, descriptor, visible));
                    }
                };
            }
        }, new SimpleRemapper(renames)), 0);
        return cw.toByteArray();
    }
    
    private static AnnotationVisitor createAnnotationVisitor(final ApiVersion apiVersion, final int api, final AnnotationVisitor delegate) {
        return new AnnotationVisitor(api, delegate) {
            @Override
            public void visitEnum(final String name, final String descriptor, final String value) {
                super.visitEnum(name, descriptor, FieldRename.rename(apiVersion, Type.getType(descriptor).getInternalName(), value));
            }
            
            @Override
            public AnnotationVisitor visitArray(final String name) {
                return Commodore.createAnnotationVisitor(apiVersion, super.api, super.visitArray(name));
            }
            
            @Override
            public AnnotationVisitor visitAnnotation(final String name, final String descriptor) {
                return Commodore.createAnnotationVisitor(apiVersion, super.api, super.visitAnnotation(name, descriptor));
            }
        };
    }
    
    public static boolean rerouteMethods(final ApiVersion pluginVersion, final Reroute reroute, final boolean staticCall, final String owner, final String name, final String desc, final Consumer<RerouteMethodData> consumer) {
        return reroute.apply(pluginVersion, owner, name, desc, staticCall, consumer);
    }
    
    private static List<String> getMethodSignatures(final byte[] clazz) {
        final List<String> methods = new ArrayList<String>();
        final ClassReader cr = new ClassReader(clazz);
        cr.accept(new ClassVisitor(589824) {
            @Override
            public MethodVisitor visitMethod(final int access, final String name, final String descriptor, final String signature, final String[] exceptions) {
                methods.add(descriptor + " " + name);
                return null;
            }
        }, 0);
        return methods;
    }
    
    private static String buildMethodName(final RerouteMethodData rerouteMethodData) {
        return "BUKKIT_CUSTOM_METHOD_" + rerouteMethodData.targetOwner().replace('/', '_') + "_" + rerouteMethodData.targetName();
    }
    
    private static String buildMethodDesc(final RerouteMethodData rerouteMethodData) {
        return Type.getMethodDescriptor(rerouteMethodData.sourceDesc().getReturnType(), (Type[])rerouteMethodData.arguments().stream().filter(a -> !a.injectPluginName()).filter(a -> !a.injectPluginVersion()).filter(a -> a.injectCompatibility() == null).map((Function<? super Object, ?>)RerouteArgument::sourceType).toArray(Type[]::new));
    }
    
    static {
        EVIL = new HashSet<String>(Arrays.asList("org/bukkit/World (III)I getBlockTypeIdAt", "org/bukkit/World (Lorg/bukkit/Location;)I getBlockTypeIdAt", "org/bukkit/block/Block ()I getTypeId", "org/bukkit/block/Block (I)Z setTypeId", "org/bukkit/block/Block (IZ)Z setTypeId", "org/bukkit/block/Block (IBZ)Z setTypeIdAndData", "org/bukkit/block/Block (B)V setData", "org/bukkit/block/Block (BZ)V setData", "org/bukkit/inventory/ItemStack ()I getTypeId", "org/bukkit/inventory/ItemStack (I)V setTypeId", "org/bukkit/inventory/ItemStack (S)V setDurability"));
        ENUM_RENAMES = Map.of("java/lang/Enum", "java/lang/Object", "java/util/EnumSet", "org/bukkit/craftbukkit/legacy/enums/ImposterEnumSet", "java/util/EnumMap", "org/bukkit/craftbukkit/legacy/enums/ImposterEnumMap");
        RENAMES = Map.of("org/bukkit/entity/TextDisplay$TextAligment", "org/bukkit/entity/TextDisplay$TextAlignment", "org/spigotmc/event/entity/EntityMountEvent", "org/bukkit/event/entity/EntityMountEvent", "org/spigotmc/event/entity/EntityDismountEvent", "org/bukkit/event/entity/EntityDismountEvent", "org/bukkit/block/data/type/Crafter$Orientation", "org/bukkit/block/Orientation", "org/bukkit/block/data/type/Jigsaw$Orientation", "org/bukkit/block/Orientation", "org/bukkit/block/data/type/MossyCarpet$Height", "org/bukkit/block/data/type/Wall$Height");
        CLASS_TO_INTERFACE = Map.ofEntries(Map.entry("org/bukkit/inventory/InventoryView", "org/bukkit/craftbukkit/inventory/CraftAbstractInventoryView"), Map.entry("org/bukkit/entity/Villager$Type", "NOP"), Map.entry("org/bukkit/entity/Villager$Profession", "NOP"), Map.entry("org/bukkit/entity/Frog$Variant", "NOP"), Map.entry("org/bukkit/entity/Cat$Type", "NOP"), Map.entry("org/bukkit/map/MapCursor$Type", "NOP"), Map.entry("org/bukkit/block/banner/PatternType", "NOP"), Map.entry("org/bukkit/Art", "NOP"), Map.entry("org/bukkit/attribute/Attribute", "NOP"), Map.entry("org/bukkit/block/Biome", "NOP"), Map.entry("org/bukkit/Fluid", "NOP"), Map.entry("org/bukkit/Sound", "NOP"));
        CB_PACKAGE_PREFIX = "org/bukkit/".concat("craftbukkit/");
        LEGACY_CB_PACKAGE_PREFIX = Commodore.CB_PACKAGE_PREFIX + "v1_21_R7/";
    }
    
    @FunctionalInterface
    private interface MethodPrinter
    {
        void visit(final int p0, final String p1, final String p2, final String p3, final boolean p4, final Type p5, final Type p6);
    }
}
