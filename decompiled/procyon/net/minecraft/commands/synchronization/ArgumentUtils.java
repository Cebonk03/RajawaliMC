// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.synchronization;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import com.mojang.logging.LogUtils;
import java.util.HashSet;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Set;
import java.util.function.Predicate;
import java.util.Iterator;
import java.util.Collection;
import com.google.gson.JsonArray;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import java.util.Objects;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.CommandDispatcher;
import com.google.gson.JsonElement;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.brigadier.arguments.ArgumentType;
import com.google.gson.JsonObject;
import org.slf4j.Logger;

public class ArgumentUtils
{
    private static final Logger LOGGER;
    private static final byte NUMBER_FLAG_MIN = 1;
    private static final byte NUMBER_FLAG_MAX = 2;
    
    public static int createNumberFlags(final boolean min, final boolean max) {
        int i = 0;
        if (min) {
            i |= 0x1;
        }
        if (max) {
            i |= 0x2;
        }
        return i;
    }
    
    public static boolean numberHasMin(final byte number) {
        return (number & 0x1) != 0x0;
    }
    
    public static boolean numberHasMax(final byte number) {
        return (number & 0x2) != 0x0;
    }
    
    private static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void serializeArgumentCap(final JsonObject json, final ArgumentTypeInfo<A, T> type, final ArgumentTypeInfo.Template<A> template) {
        type.serializeToJson((T)template, json);
    }
    
    private static <T extends ArgumentType<?>> void serializeArgumentToJson(final JsonObject json, final T type) {
        final ArgumentTypeInfo.Template<T> template = ArgumentTypeInfos.unpack(type);
        json.addProperty("type", "argument");
        json.addProperty("parser", String.valueOf(BuiltInRegistries.COMMAND_ARGUMENT_TYPE.getKey(template.type())));
        final JsonObject jsonObject = new JsonObject();
        serializeArgumentCap(jsonObject, template.type(), template);
        if (!jsonObject.isEmpty()) {
            json.add("properties", jsonObject);
        }
    }
    
    public static <S> JsonObject serializeNodeToJson(final CommandDispatcher<S> dispatcher, final CommandNode<S> node) {
        final JsonObject jsonObject = new JsonObject();
        Objects.requireNonNull(node);
        switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_18.invoke(node, false)) {
            case 0: {
                final RootCommandNode<S> rootCommandNode = (RootCommandNode)node;
                jsonObject.addProperty("type", "root");
                break;
            }
            case 1: {
                final LiteralCommandNode<S> literalCommandNode = (LiteralCommandNode)node;
                jsonObject.addProperty("type", "literal");
                break;
            }
            case 2: {
                final ArgumentCommandNode<S, ?> argumentCommandNode = (ArgumentCommandNode)node;
                serializeArgumentToJson(jsonObject, argumentCommandNode.getType());
                break;
            }
            default: {
                ArgumentUtils.LOGGER.error("Could not serialize node {} ({})!", node, node.getClass());
                jsonObject.addProperty("type", "unknown");
                break;
            }
        }
        final Collection<CommandNode<S>> children = node.getChildren();
        if (!children.isEmpty()) {
            final JsonObject jsonObject2 = new JsonObject();
            for (final CommandNode<S> commandNode : children) {
                jsonObject2.add(commandNode.getName(), serializeNodeToJson((CommandDispatcher<Object>)dispatcher, (CommandNode<Object>)commandNode));
            }
            jsonObject.add("children", jsonObject2);
        }
        if (node.getCommand() != null) {
            jsonObject.addProperty("executable", true);
        }
        final Predicate<S> requirement = node.getRequirement();
        if (requirement instanceof PermissionProviderCheck) {
            final PermissionProviderCheck<?> permissionProviderCheck = (PermissionProviderCheck<?>)requirement;
            final JsonElement jsonElement = PermissionCheck.CODEC.encodeStart((DynamicOps<JsonElement>)JsonOps.INSTANCE, permissionProviderCheck.test()).getOrThrow(string1 -> new IllegalStateException("Failed to serialize requirement: " + string1));
            jsonObject.add("permissions", jsonElement);
        }
        if (node.getRedirect() != null) {
            final Collection<String> path = dispatcher.getPath(node.getRedirect());
            if (!path.isEmpty()) {
                final JsonArray jsonArray = new JsonArray();
                for (final String string : path) {
                    jsonArray.add(string);
                }
                jsonObject.add("redirect", jsonArray);
            }
        }
        return jsonObject;
    }
    
    public static <T> Set<ArgumentType<?>> findUsedArgumentTypes(final CommandNode<T> node) {
        final Set<CommandNode<T>> set = new ReferenceOpenHashSet<CommandNode<T>>();
        final Set<ArgumentType<?>> set2 = new HashSet<ArgumentType<?>>();
        findUsedArgumentTypes(node, set2, set);
        return set2;
    }
    
    private static <T> void findUsedArgumentTypes(final CommandNode<T> node, final Set<ArgumentType<?>> types, final Set<CommandNode<T>> nodes) {
        if (nodes.add(node)) {
            if (node instanceof final ArgumentCommandNode argumentCommandNode2) {
                final ArgumentCommandNode<T, ?> argumentCommandNode = argumentCommandNode2;
                types.add(argumentCommandNode.getType());
            }
            node.getChildren().forEach(childNode -> findUsedArgumentTypes(childNode, types, (Set<CommandNode<Object>>)nodes));
            final CommandNode<T> redirect = node.getRedirect();
            if (redirect != null) {
                findUsedArgumentTypes((CommandNode<Object>)redirect, types, (Set<CommandNode<Object>>)nodes);
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_18
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_18.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_18.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_18.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_18.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_18.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), RootCommandNode.class, LiteralCommandNode.class, ArgumentCommandNode.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_18.fence = 1;
                ProcyonInvokeDynamicHelper_18.handle = handle;
                ProcyonInvokeDynamicHelper_18.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_18.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
