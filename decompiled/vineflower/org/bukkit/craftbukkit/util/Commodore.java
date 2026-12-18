package org.bukkit.craftbukkit.util;

import com.google.common.base.Predicates;
import com.google.common.io.ByteStreams;
import io.papermc.paper.pluginremap.reflect.ReflectionRemapper;
import io.papermc.paper.util.MappingEnvironment;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;
import javax.annotation.Nonnull;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import org.bukkit.Material;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.legacy.MaterialRerouting;
import org.bukkit.craftbukkit.legacy.MethodRerouting;
import org.bukkit.craftbukkit.legacy.enums.EnumEvil;
import org.bukkit.craftbukkit.legacy.reroute.Reroute;
import org.bukkit.craftbukkit.legacy.reroute.RerouteArgument;
import org.bukkit.craftbukkit.legacy.reroute.RerouteBuilder;
import org.bukkit.craftbukkit.legacy.reroute.RerouteMethodData;
import org.bukkit.plugin.AuthorNagException;
import org.jetbrains.annotations.VisibleForTesting;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.RecordComponentVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.TypePath;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.SimpleRemapper;

public class Commodore {
   private static final String BUKKIT_GENERATED_METHOD_PREFIX = "BUKKIT_CUSTOM_METHOD_";
   private static final Set<String> EVIL = new HashSet<>(
      Arrays.asList(
         "org/bukkit/World (III)I getBlockTypeIdAt",
         "org/bukkit/World (Lorg/bukkit/Location;)I getBlockTypeIdAt",
         "org/bukkit/block/Block ()I getTypeId",
         "org/bukkit/block/Block (I)Z setTypeId",
         "org/bukkit/block/Block (IZ)Z setTypeId",
         "org/bukkit/block/Block (IBZ)Z setTypeIdAndData",
         "org/bukkit/block/Block (B)V setData",
         "org/bukkit/block/Block (BZ)V setData",
         "org/bukkit/inventory/ItemStack ()I getTypeId",
         "org/bukkit/inventory/ItemStack (I)V setTypeId",
         "org/bukkit/inventory/ItemStack (S)V setDurability"
      )
   );
   private static final Map<String, String> ENUM_RENAMES = Map.of(
      "java/lang/Enum",
      "java/lang/Object",
      "java/util/EnumSet",
      "org/bukkit/craftbukkit/legacy/enums/ImposterEnumSet",
      "java/util/EnumMap",
      "org/bukkit/craftbukkit/legacy/enums/ImposterEnumMap"
   );
   private static final Map<String, String> RENAMES = Map.of(
      "org/bukkit/entity/TextDisplay$TextAligment",
      "org/bukkit/entity/TextDisplay$TextAlignment",
      "org/spigotmc/event/entity/EntityMountEvent",
      "org/bukkit/event/entity/EntityMountEvent",
      "org/spigotmc/event/entity/EntityDismountEvent",
      "org/bukkit/event/entity/EntityDismountEvent",
      "org/bukkit/block/data/type/Crafter$Orientation",
      "org/bukkit/block/Orientation",
      "org/bukkit/block/data/type/Jigsaw$Orientation",
      "org/bukkit/block/Orientation",
      "org/bukkit/block/data/type/MossyCarpet$Height",
      "org/bukkit/block/data/type/Wall$Height"
   );
   private static final Map<String, String> CLASS_TO_INTERFACE = Map.ofEntries(
      Map.entry("org/bukkit/inventory/InventoryView", "org/bukkit/craftbukkit/inventory/CraftAbstractInventoryView"),
      Map.entry("org/bukkit/entity/Villager$Type", "NOP"),
      Map.entry("org/bukkit/entity/Villager$Profession", "NOP"),
      Map.entry("org/bukkit/entity/Frog$Variant", "NOP"),
      Map.entry("org/bukkit/entity/Cat$Type", "NOP"),
      Map.entry("org/bukkit/map/MapCursor$Type", "NOP"),
      Map.entry("org/bukkit/block/banner/PatternType", "NOP"),
      Map.entry("org/bukkit/Art", "NOP"),
      Map.entry("org/bukkit/attribute/Attribute", "NOP"),
      Map.entry("org/bukkit/block/Biome", "NOP"),
      Map.entry("org/bukkit/Fluid", "NOP"),
      Map.entry("org/bukkit/Sound", "NOP")
   );
   private final List<Reroute> reroutes = new ArrayList<>();
   private Reroute materialReroute;
   private Reroute reroute;
   private static final String CB_PACKAGE_PREFIX = "org/bukkit/".concat("craftbukkit/");
   private static final String LEGACY_CB_PACKAGE_PREFIX = CB_PACKAGE_PREFIX + "v1_21_R7/";

   public Commodore() {
   }

   public Commodore(Predicate<String> compatibilityPresent) {
      this.updateReroute(compatibilityPresent);
   }

   public void updateReroute(Predicate<String> compatibilityPresent) {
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
      return MappingEnvironment.reobf() ? LEGACY_CB_PACKAGE_PREFIX : CB_PACKAGE_PREFIX;
   }

   @Nonnull
   private static String getOriginalOrRewrite(@Nonnull String original) {
      if (!MappingEnvironment.reobf() && !MappingEnvironment.hasMappings() && original.contains(LEGACY_CB_PACKAGE_PREFIX)) {
         original = original.replace(LEGACY_CB_PACKAGE_PREFIX, CB_PACKAGE_PREFIX);
      }

      return original;
   }

   public static void main(String[] args) {
      OptionParser parser = new OptionParser();
      OptionSpec<File> inputFlag = parser.acceptsAll(Arrays.asList("i", "input")).withRequiredArg().ofType(File.class).required();
      OptionSpec<File> outputFlag = parser.acceptsAll(Arrays.asList("o", "output")).withRequiredArg().ofType(File.class).required();
      OptionSet options = parser.parse(args);
      File input = options.valueOf(inputFlag);
      File output = options.valueOf(outputFlag);
      Commodore commodore = new Commodore(Predicates.alwaysTrue());
      if (input.isDirectory()) {
         if (!output.isDirectory()) {
            System.err.println("If input directory specified, output directory required too");
            return;
         }

         for (File in : input.listFiles()) {
            if (in.getName().endsWith(".jar")) {
               convert(in, new File(output, in.getName()), commodore);
            }
         }
      } else {
         convert(input, output, commodore);
      }
   }

   private static void convert(File in, File out, Commodore commodore) {
      System.out.println("Attempting to convert " + in + " to " + out);

      try (JarFile inJar = new JarFile(in, false)) {
         JarEntry entry = inJar.getJarEntry(".commodore");
         if (entry == null) {
            try (JarOutputStream outJar = new JarOutputStream(new FileOutputStream(out))) {
               Enumeration<JarEntry> entries = inJar.entries();

               while (entries.hasMoreElements()) {
                  entry = entries.nextElement();

                  try (InputStream is = inJar.getInputStream(entry)) {
                     byte[] b = ByteStreams.toByteArray(is);
                     if (entry.getName().endsWith(".class")) {
                        b = commodore.convert(b, "dummy", ApiVersion.NONE, Collections.emptySet());
                        entry = new JarEntry(entry.getName());
                     }

                     outJar.putNextEntry(entry);
                     outJar.write(b);
                  }
               }

               outJar.putNextEntry(new ZipEntry(".commodore"));
            }
         }
      } catch (Exception ex) {
         System.err.println("Fatal error trying to convert " + in);
         ex.printStackTrace();
      }
   }

   public byte[] convert(byte[] b, final String pluginName, final ApiVersion pluginVersion, final Set<String> activeCompatibilities) {
      final boolean modern = pluginVersion.isNewerThanOrSameAs(ApiVersion.FLATTENING);
      ClassReader cr = new ClassReader(b);
      ClassWriter cw = new ClassWriter(cr, 0);
      ClassVisitor visitor = cw;
      visitor = ReflectionRemapper.visitor(visitor);
      Map<String, String> renames = new HashMap<>(RENAMES);
      if (pluginVersion.isOlderThan(ApiVersion.ABSTRACT_COW)) {
         renames.put("org/bukkit/entity/Cow", "org/bukkit/entity/AbstractCow");
      }

      cr.accept(
         new ClassRemapper(
            new ClassVisitor(589824, visitor) {
               final Set<RerouteMethodData> rerouteMethodData = new HashSet<>();
               String className;
               boolean isInterface;

               @Override
               public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
                  this.className = name;
                  this.isInterface = (access & 512) != 0;
                  String craftbukkitClass = Commodore.CLASS_TO_INTERFACE.get(superName);
                  if (craftbukkitClass != null) {
                     superName = craftbukkitClass;
                  }

                  super.visit(version, access, name, signature, superName, interfaces);
               }

               @Override
               public void visitEnd() {
                  for (RerouteMethodData rerouteMethodData : this.rerouteMethodData) {
                     MethodVisitor methodVisitor = super.visitMethod(
                        4105, Commodore.buildMethodName(rerouteMethodData), Commodore.buildMethodDesc(rerouteMethodData), null, null
                     );
                     methodVisitor.visitCode();
                     int index = 0;
                     int extraSize = 0;

                     for (RerouteArgument argument : rerouteMethodData.arguments()) {
                        if (argument.injectPluginName()) {
                           methodVisitor.visitLdcInsn(pluginName);
                        } else if (argument.injectPluginVersion()) {
                           methodVisitor.visitLdcInsn(pluginVersion.getVersionString());
                           methodVisitor.visitMethodInsn(
                              184,
                              Type.getInternalName(ApiVersion.class),
                              "getOrCreateVersion",
                              "(Ljava/lang/String;)L" + Type.getInternalName(ApiVersion.class) + ";",
                              false
                           );
                        } else if (argument.injectCompatibility() != null) {
                           methodVisitor.visitLdcInsn(activeCompatibilities.contains(argument.injectCompatibility()));
                        } else {
                           methodVisitor.visitVarInsn(argument.instruction(), index);
                           index++;
                           extraSize += argument.type().getSize() - 1;
                        }
                     }

                     methodVisitor.visitMethodInsn(
                        184, rerouteMethodData.targetOwner(), rerouteMethodData.targetName(), rerouteMethodData.targetType().getDescriptor(), false
                     );
                     methodVisitor.visitInsn(rerouteMethodData.rerouteReturn().instruction());
                     methodVisitor.visitMaxs(rerouteMethodData.arguments().size() + extraSize, index + extraSize);
                     methodVisitor.visitEnd();
                  }

                  super.visitEnd();
               }

               @Override
               public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                  return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotation(descriptor, visible));
               }

               @Override
               public AnnotationVisitor visitTypeAnnotation(int typeRef, TypePath typePath, String descriptor, boolean visible) {
                  return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitTypeAnnotation(typeRef, typePath, descriptor, visible));
               }

               @Override
               public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
                  return new MethodVisitor(super.api, super.visitMethod(access, name, desc, signature, exceptions)) {
                     @Override
                     public void visitTypeInsn(int opcode, String type) {
                        type = Commodore.getOriginalOrRewrite(type);
                        super.visitTypeInsn(opcode, type);
                     }

                     @Override
                     public void visitFrame(int type, int nLocal, Object[] local, int nStack, Object[] stack) {
                        for (int i = 0; i < local.length; i++) {
                           if (local[i] instanceof String) {
                              local[i] = Commodore.getOriginalOrRewrite((String)local[i]);
                           }
                        }

                        for (int i = 0; i < stack.length; i++) {
                           if (stack[i] instanceof String) {
                              stack[i] = Commodore.getOriginalOrRewrite((String)stack[i]);
                           }
                        }

                        super.visitFrame(type, nLocal, local, nStack, stack);
                     }

                     @Override
                     public void visitLocalVariable(String name, String descriptor, String signaturex, Label start, Label end, int index) {
                        descriptor = Commodore.getOriginalOrRewrite(descriptor);
                        super.visitLocalVariable(name, descriptor, signaturex, start, end, index);
                     }

                     @Override
                     public void visitFieldInsn(int opcode, String owner, String namex, String descx) {
                        owner = Commodore.getOriginalOrRewrite(owner);
                        if (descx != null) {
                           descx = Commodore.getOriginalOrRewrite(descx);
                        }

                        namex = FieldRename.rename(pluginVersion, owner, namex);
                        if (modern) {
                           if (owner.equals("org/bukkit/Material")) {
                              switch (namex) {
                                 case "CACTUS_GREEN":
                                    namex = "GREEN_DYE";
                                    break;
                                 case "DANDELION_YELLOW":
                                    namex = "YELLOW_DYE";
                                    break;
                                 case "ROSE_RED":
                                    namex = "RED_DYE";
                                    break;
                                 case "SIGN":
                                    namex = "OAK_SIGN";
                                    break;
                                 case "WALL_SIGN":
                                    namex = "OAK_WALL_SIGN";
                                    break;
                                 case "ZOMBIE_PIGMAN_SPAWN_EGG":
                                    namex = "ZOMBIFIED_PIGLIN_SPAWN_EGG";
                                    break;
                                 case "GRASS_PATH":
                                    namex = "DIRT_PATH";
                                    break;
                                 case "GRASS":
                                    namex = "SHORT_GRASS";
                                    break;
                                 case "SCUTE":
                                    namex = "TURTLE_SCUTE";
                                    break;
                                 case "CHAIN":
                                    namex = "IRON_CHAIN";
                              }
                           }

                           super.visitFieldInsn(opcode, owner, namex, descx);
                        } else if (owner.equals("org/bukkit/Material")) {
                           try {
                              Material.valueOf("LEGACY_" + namex);
                           } catch (IllegalArgumentException ex) {
                              throw new AuthorNagException(
                                 "No legacy enum constant for " + namex + ". Did you forget to define a modern (1.13+) api-version in your plugin.yml?"
                              );
                           }

                           super.visitFieldInsn(opcode, owner, "LEGACY_" + namex, descx);
                        } else {
                           if (owner.equals("org/bukkit/Art")) {
                              switch (namex) {
                                 case "BURNINGSKULL":
                                    super.visitFieldInsn(opcode, owner, "BURNING_SKULL", descx);
                                    return;
                                 case "DONKEYKONG":
                                    super.visitFieldInsn(opcode, owner, "DONKEY_KONG", descx);
                                    return;
                              }
                           }

                           if (owner.equals("org/bukkit/DyeColor")) {
                              switch (namex) {
                                 case "SILVER":
                                    super.visitFieldInsn(opcode, owner, "LIGHT_GRAY", descx);
                                    return;
                              }
                           }

                           super.visitFieldInsn(opcode, owner, namex, descx);
                        }
                     }

                     private void handleMethod(
                        Commodore.MethodPrinter visitor,
                        int opcode,
                        String owner,
                        String namex,
                        String descx,
                        boolean itf,
                        Type samMethodType,
                        Type instantiatedMethodType
                     ) {
                        if (!this.checkReroute(visitor, Commodore.this.reroute, opcode, owner, namex, descx, samMethodType, instantiatedMethodType)) {
                           String craftbukkitClass = Commodore.CLASS_TO_INTERFACE.get(owner);
                           if (craftbukkitClass != null) {
                              if (opcode != 183 && opcode != 7) {
                                 if (opcode == 182) {
                                    opcode = 185;
                                 }

                                 if (opcode == 5) {
                                    opcode = 9;
                                 }

                                 itf = true;
                              } else {
                                 owner = craftbukkitClass;
                              }
                           }

                           if (owner.equals("org/bukkit/map/MapView") && namex.equals("getId") && descx.equals("()S")) {
                              visitor.visit(
                                 opcode, owner, namex, "()I", itf, samMethodType, Type.getMethodType("(Lorg/bukkit/map/MapView;)Ljava/lang/Integer;")
                              );
                           } else if ((owner.equals("org/bukkit/Bukkit") || owner.equals("org/bukkit/Server"))
                              && namex.equals("getMap")
                              && descx.equals("(S)Lorg/bukkit/map/MapView;")) {
                              visitor.visit(opcode, owner, namex, "(I)Lorg/bukkit/map/MapView;", itf, samMethodType, instantiatedMethodType);
                           } else if (owner.startsWith("org/bukkit") && descx.contains("org/bukkit/util/Consumer")) {
                              visitor.visit(
                                 opcode,
                                 owner,
                                 namex,
                                 descx.replace("org/bukkit/util/Consumer", "java/util/function/Consumer"),
                                 itf,
                                 samMethodType,
                                 instantiatedMethodType
                              );
                           } else {
                              owner = Commodore.getOriginalOrRewrite(owner);
                              if (descx != null) {
                                 descx = Commodore.getOriginalOrRewrite(descx);
                              }

                              if ((owner.equals("org/bukkit/OfflinePlayer") || owner.equals("org/bukkit/entity/Player"))
                                 && namex.equals("getPlayerProfile")
                                 && descx.equals("()Lorg/bukkit/profile/PlayerProfile;")) {
                                 super.visitMethodInsn(opcode, owner, namex, "()Lcom/destroystokyo/paper/profile/PlayerProfile;", itf);
                              } else if (owner.equals("org/bukkit/advancement/Advancement")
                                 && namex.equals("getDisplay")
                                 && descx.endsWith(")Lorg/bukkit/advancement/AdvancementDisplay;")) {
                                 super.visitTypeInsn(192, Commodore.runtimeCbPkgPrefix() + "advancement/CraftAdvancement");
                                 super.visitMethodInsn(182, Commodore.runtimeCbPkgPrefix() + "advancement/CraftAdvancement", "getDisplay0", descx, false);
                              } else if (owner.equals("org/bukkit/WorldCreator")
                                 && namex.equals("keepSpawnLoaded")
                                 && descx.equals("(Lnet/kyori/adventure/util/TriState;)V")) {
                                 super.visitMethodInsn(opcode, owner, namex, "(Lnet/kyori/adventure/util/TriState;)Lorg/bukkit/WorldCreator;", itf);
                                 super.visitInsn(87);
                              } else if (owner.equals("org/bukkit/inventory/ItemFactory")
                                 && namex.equals("getSpawnEgg")
                                 && descx.equals("(Lorg/bukkit/entity/EntityType;)Lorg/bukkit/inventory/ItemStack;")) {
                                 super.visitInsn(95);
                                 super.visitTypeInsn(192, Commodore.runtimeCbPkgPrefix() + "inventory/CraftItemFactory");
                                 super.visitInsn(95);
                                 super.visitMethodInsn(182, Commodore.runtimeCbPkgPrefix() + "inventory/CraftItemFactory", "getSpawnEgg0", descx, false);
                              } else if (modern) {
                                 if (owner.equals("org/bukkit/Material")
                                    || instantiatedMethodType != null && instantiatedMethodType.getDescriptor().startsWith("(Lorg/bukkit/Material;)")) {
                                    switch (namex) {
                                       case "values":
                                          visitor.visit(
                                             opcode,
                                             "org/bukkit/craftbukkit/util/CraftLegacy",
                                             "modern_" + namex,
                                             descx,
                                             itf,
                                             samMethodType,
                                             instantiatedMethodType
                                          );
                                          return;
                                       case "ordinal":
                                          visitor.visit(
                                             184,
                                             "org/bukkit/craftbukkit/util/CraftLegacy",
                                             "modern_" + namex,
                                             "(Lorg/bukkit/Material;)I",
                                             false,
                                             samMethodType,
                                             instantiatedMethodType
                                          );
                                          return;
                                    }
                                 }

                                 visitor.visit(opcode, owner, namex, descx, itf, samMethodType, instantiatedMethodType);
                              } else if (owner.equals("org/bukkit/Particle") && namex.equals("getDataType") && descx.equals("()Ljava/lang/Class;")) {
                                 visitor.visit(
                                    184,
                                    "org/bukkit/craftbukkit/legacy/CraftEvil",
                                    namex,
                                    "(Lorg/bukkit/Particle;)Ljava/lang/Class;",
                                    false,
                                    samMethodType,
                                    instantiatedMethodType
                                 );
                              } else if (owner.equals("org/bukkit/ChunkSnapshot") && namex.equals("getBlockData") && descx.equals("(III)I")) {
                                 visitor.visit(opcode, owner, "getData", descx, itf, samMethodType, instantiatedMethodType);
                              } else {
                                 Type retType = Type.getReturnType(descx);
                                 if (!Commodore.EVIL.contains(owner + " " + descx + " " + namex)
                                    && (!owner.startsWith("org/bukkit/block/") || !(descx + " " + namex).equals("()I getTypeId"))
                                    && (!owner.startsWith("org/bukkit/block/") || !(descx + " " + namex).equals("(I)Z setTypeId"))) {
                                    if (owner.equals("org/bukkit/DyeColor")
                                       && namex.equals("valueOf")
                                       && descx.equals("(Ljava/lang/String;)Lorg/bukkit/DyeColor;")) {
                                       visitor.visit(opcode, owner, "legacyValueOf", descx, itf, samMethodType, instantiatedMethodType);
                                    } else {
                                       if (owner.equals("org/bukkit/Material")
                                          || instantiatedMethodType != null && instantiatedMethodType.getDescriptor().startsWith("(Lorg/bukkit/Material;)")) {
                                          if (namex.equals("getMaterial") && descx.equals("(I)Lorg/bukkit/Material;")) {
                                             visitor.visit(
                                                opcode, "org/bukkit/craftbukkit/legacy/CraftEvil", namex, descx, itf, samMethodType, instantiatedMethodType
                                             );
                                             return;
                                          }

                                          switch (namex) {
                                             case "values":
                                             case "valueOf":
                                             case "getMaterial":
                                             case "matchMaterial":
                                                visitor.visit(
                                                   opcode,
                                                   "org/bukkit/craftbukkit/legacy/CraftLegacy",
                                                   namex,
                                                   descx,
                                                   itf,
                                                   samMethodType,
                                                   instantiatedMethodType
                                                );
                                                return;
                                             case "ordinal":
                                                visitor.visit(
                                                   184,
                                                   "org/bukkit/craftbukkit/legacy/CraftLegacy",
                                                   "ordinal",
                                                   "(Lorg/bukkit/Material;)I",
                                                   false,
                                                   samMethodType,
                                                   instantiatedMethodType
                                                );
                                                return;
                                             case "name":
                                             case "toString":
                                                visitor.visit(
                                                   184,
                                                   "org/bukkit/craftbukkit/legacy/CraftLegacy",
                                                   namex,
                                                   "(Lorg/bukkit/Material;)Ljava/lang/String;",
                                                   false,
                                                   samMethodType,
                                                   instantiatedMethodType
                                                );
                                                return;
                                          }
                                       }

                                       if (!owner.startsWith("org/bukkit")
                                          || !this.checkReroute(
                                             visitor, Commodore.this.materialReroute, opcode, owner, namex, descx, samMethodType, instantiatedMethodType
                                          )) {
                                          visitor.visit(opcode, owner, namex, descx, itf, samMethodType, instantiatedMethodType);
                                       }
                                    }
                                 } else {
                                    Type[] args = Type.getArgumentTypes(descx);
                                    Type[] newArgs = new Type[args.length + 1];
                                    newArgs[0] = Type.getObjectType(owner);
                                    System.arraycopy(args, 0, newArgs, 1, args.length);
                                    visitor.visit(
                                       184,
                                       "org/bukkit/craftbukkit/legacy/CraftEvil",
                                       namex,
                                       Type.getMethodDescriptor(retType, newArgs),
                                       false,
                                       samMethodType,
                                       instantiatedMethodType
                                    );
                                 }
                              }
                           }
                        }
                     }

                     private boolean checkReroute(
                        Commodore.MethodPrinter visitor,
                        Reroute reroute,
                        int opcode,
                        String owner,
                        String namex,
                        String descx,
                        Type samMethodType,
                        Type instantiatedMethodType
                     ) {
                        return Commodore.rerouteMethods(
                           pluginVersion,
                           reroute,
                           opcode == 184 || opcode == 6,
                           owner,
                           namex,
                           descx,
                           data -> {
                              visitor.visit(
                                 184,
                                 className,
                                 Commodore.buildMethodName(data),
                                 Commodore.buildMethodDesc(data),
                                 isInterface,
                                 samMethodType,
                                 instantiatedMethodType
                              );
                              rerouteMethodData.add(data);
                           }
                        );
                     }

                     @Override
                     public void visitMethodInsn(int opcode, String owner, String namex, String descx, boolean itf) {
                        this.handleMethod(
                           (newOpcode, newOwner, newName, newDescription, newItf, newSam, newInstantiated) -> super.visitMethodInsn(
                              newOpcode, newOwner, newName, newDescription, newItf
                           ),
                           opcode,
                           owner,
                           namex,
                           descx,
                           itf,
                           null,
                           null
                        );
                     }

                     @Override
                     public void visitLdcInsn(Object value) {
                        if (value instanceof Type type && (type.getSort() == 10 || type.getSort() == 9)) {
                           value = Type.getType(Commodore.getOriginalOrRewrite(type.getDescriptor()));
                        }

                        if (value instanceof String && ((String)value).equals("com.mysql.jdbc.Driver")) {
                           super.visitLdcInsn("com.mysql.cj.jdbc.Driver");
                        } else {
                           super.visitLdcInsn(value);
                        }
                     }

                     @Override
                     public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrapMethodHandle, Object... bootstrapMethodArguments) {
                        name = Commodore.getOriginalOrRewrite(name);
                        if (descriptor != null) {
                           descriptor = Commodore.getOriginalOrRewrite(descriptor);
                        }

                        String fName = name;
                        String fDescriptor = descriptor;
                        if (bootstrapMethodHandle.getOwner().equals("java/lang/invoke/LambdaMetafactory")
                           && bootstrapMethodHandle.getName().equals("metafactory")
                           && bootstrapMethodArguments.length == 3) {
                           Type samMethodType = (Type)bootstrapMethodArguments[0];
                           Handle implMethod = (Handle)bootstrapMethodArguments[1];
                           Type instantiatedMethodType = (Type)bootstrapMethodArguments[2];
                           this.handleMethod(
                              (newOpcode, newOwner, newName, newDescription, newItf, newSam, newInstantiated) -> {
                                 if (newOpcode == 184) {
                                    newOpcode = 6;
                                 }

                                 List<Object> methodArgs = new ArrayList<>();
                                 methodArgs.add(newSam);
                                 methodArgs.add(new Handle(newOpcode, newOwner, newName, newDescription, newItf));
                                 methodArgs.add(newInstantiated);
                                 super.visitInvokeDynamicInsn(fName, fDescriptor, bootstrapMethodHandle, methodArgs.toArray(Object[]::new));
                              },
                              implMethod.getTag(),
                              implMethod.getOwner(),
                              implMethod.getName(),
                              implMethod.getDesc(),
                              implMethod.isInterface(),
                              samMethodType,
                              instantiatedMethodType
                           );
                        } else {
                           super.visitInvokeDynamicInsn(name, descriptor, bootstrapMethodHandle, bootstrapMethodArguments);
                        }
                     }

                     @Override
                     public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotation(descriptor, visible));
                     }

                     @Override
                     public AnnotationVisitor visitAnnotationDefault() {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotationDefault());
                     }

                     @Override
                     public AnnotationVisitor visitInsnAnnotation(int typeRef, TypePath typePath, String descriptor, boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitInsnAnnotation(typeRef, typePath, descriptor, visible));
                     }

                     @Override
                     public AnnotationVisitor visitLocalVariableAnnotation(
                        int typeRef, TypePath typePath, Label[] start, Label[] end, int[] index, String descriptor, boolean visible
                     ) {
                        return Commodore.createAnnotationVisitor(
                           pluginVersion, super.api, super.visitLocalVariableAnnotation(typeRef, typePath, start, end, index, descriptor, visible)
                        );
                     }

                     @Override
                     public AnnotationVisitor visitParameterAnnotation(int parameter, String descriptor, boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitParameterAnnotation(parameter, descriptor, visible));
                     }

                     @Override
                     public AnnotationVisitor visitTryCatchAnnotation(int typeRef, TypePath typePath, String descriptor, boolean visible) {
                        return Commodore.createAnnotationVisitor(
                           pluginVersion, super.api, super.visitTryCatchAnnotation(typeRef, typePath, descriptor, visible)
                        );
                     }

                     @Override
                     public AnnotationVisitor visitTypeAnnotation(int typeRef, TypePath typePath, String descriptor, boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitTypeAnnotation(typeRef, typePath, descriptor, visible));
                     }
                  };
               }

               @Override
               public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
                  descriptor = Commodore.getOriginalOrRewrite(descriptor);
                  if (signature != null) {
                     signature = Commodore.getOriginalOrRewrite(signature);
                  }

                  return new FieldVisitor(super.api, super.visitField(access, name, descriptor, signature, value)) {
                     @Override
                     public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotation(descriptor, visible));
                     }

                     @Override
                     public AnnotationVisitor visitTypeAnnotation(int typeRef, TypePath typePath, String descriptorx, boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitTypeAnnotation(typeRef, typePath, descriptorx, visible));
                     }
                  };
               }

               @Override
               public RecordComponentVisitor visitRecordComponent(String name, String descriptor, String signature) {
                  return new RecordComponentVisitor(super.api, super.visitRecordComponent(name, descriptor, signature)) {
                     @Override
                     public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitAnnotation(descriptor, visible));
                     }

                     @Override
                     public AnnotationVisitor visitTypeAnnotation(int typeRef, TypePath typePath, String descriptorx, boolean visible) {
                        return Commodore.createAnnotationVisitor(pluginVersion, super.api, super.visitTypeAnnotation(typeRef, typePath, descriptorx, visible));
                     }
                  };
               }
            },
            new SimpleRemapper(renames)
         ),
         0
      );
      return cw.toByteArray();
   }

   private static AnnotationVisitor createAnnotationVisitor(final ApiVersion apiVersion, int api, AnnotationVisitor delegate) {
      return new AnnotationVisitor(api, delegate) {
         @Override
         public void visitEnum(String name, String descriptor, String value) {
            super.visitEnum(name, descriptor, FieldRename.rename(apiVersion, Type.getType(descriptor).getInternalName(), value));
         }

         @Override
         public AnnotationVisitor visitArray(String name) {
            return Commodore.createAnnotationVisitor(apiVersion, super.api, super.visitArray(name));
         }

         @Override
         public AnnotationVisitor visitAnnotation(String name, String descriptor) {
            return Commodore.createAnnotationVisitor(apiVersion, super.api, super.visitAnnotation(name, descriptor));
         }
      };
   }

   public static boolean rerouteMethods(
      ApiVersion pluginVersion, Reroute reroute, boolean staticCall, String owner, String name, String desc, Consumer<RerouteMethodData> consumer
   ) {
      return reroute.apply(pluginVersion, owner, name, desc, staticCall, consumer);
   }

   private static List<String> getMethodSignatures(byte[] clazz) {
      final List<String> methods = new ArrayList<>();
      ClassReader cr = new ClassReader(clazz);
      cr.accept(new ClassVisitor(589824) {
         @Override
         public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
            methods.add(descriptor + " " + name);
            return null;
         }
      }, 0);
      return methods;
   }

   private static String buildMethodName(RerouteMethodData rerouteMethodData) {
      return "BUKKIT_CUSTOM_METHOD_" + rerouteMethodData.targetOwner().replace('/', '_') + "_" + rerouteMethodData.targetName();
   }

   private static String buildMethodDesc(RerouteMethodData rerouteMethodData) {
      return Type.getMethodDescriptor(
         rerouteMethodData.sourceDesc().getReturnType(),
         rerouteMethodData.arguments()
            .stream()
            .filter(a -> !a.injectPluginName())
            .filter(a -> !a.injectPluginVersion())
            .filter(a -> a.injectCompatibility() == null)
            .map(RerouteArgument::sourceType)
            .toArray(Type[]::new)
      );
   }

   @FunctionalInterface
   private interface MethodPrinter {
      void visit(int var1, String var2, String var3, String var4, boolean var5, Type var6, Type var7);
   }
}
