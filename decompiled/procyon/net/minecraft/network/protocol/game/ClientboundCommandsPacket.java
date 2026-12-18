// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.game;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.network.PacketListener;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.network.protocol.PacketType;
import java.util.stream.Stream;
import java.util.function.ToIntFunction;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import java.util.Objects;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Queue;
import java.util.ArrayDeque;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.function.BiPredicate;
import java.util.Collection;
import net.minecraft.network.codec.StreamDecoder;
import com.mojang.brigadier.tree.CommandNode;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import com.mojang.brigadier.tree.RootCommandNode;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ClientboundCommandsPacket implements Packet<ClientGamePacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ClientboundCommandsPacket> STREAM_CODEC;
    private static final byte MASK_TYPE = 3;
    private static final byte FLAG_EXECUTABLE = 4;
    private static final byte FLAG_REDIRECT = 8;
    private static final byte FLAG_CUSTOM_SUGGESTIONS = 16;
    private static final byte FLAG_RESTRICTED = 32;
    private static final byte TYPE_ROOT = 0;
    private static final byte TYPE_LITERAL = 1;
    private static final byte TYPE_ARGUMENT = 2;
    private final int rootIndex;
    private final List<Entry> entries;
    
    public <S> ClientboundCommandsPacket(final RootCommandNode<S> root, final NodeInspector<S> nodeInspector) {
        final Object2IntMap<CommandNode<S>> map = enumerateNodes(root);
        this.entries = createEntries(map, nodeInspector);
        this.rootIndex = map.getInt(root);
    }
    
    private ClientboundCommandsPacket(final FriendlyByteBuf buffer) {
        this.entries = buffer.readList(ClientboundCommandsPacket::readNode);
        this.rootIndex = buffer.readVarInt();
        validateEntries(this.entries);
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeCollection(this.entries, (buffer1, value) -> value.write(buffer1));
        buffer.writeVarInt(this.rootIndex);
    }
    
    private static void validateEntries(final List<Entry> entries, final BiPredicate<Entry, IntSet> validator) {
        final IntSet set = new IntOpenHashSet(IntSets.fromTo(0, entries.size()));
        while (!set.isEmpty()) {
            final boolean flag = set.removeIf(i -> validator.test(entries.get(i), set));
            if (!flag) {
                throw new IllegalStateException("Server sent an impossible command tree");
            }
        }
    }
    
    private static void validateEntries(final List<Entry> entries) {
        validateEntries(entries, Entry::canBuild);
        validateEntries(entries, Entry::canResolve);
    }
    
    private static <S> Object2IntMap<CommandNode<S>> enumerateNodes(final RootCommandNode<S> rootNode) {
        final Object2IntMap<CommandNode<S>> map = new Object2IntOpenHashMap<CommandNode<S>>();
        final Queue<CommandNode<S>> queue = new ArrayDeque<CommandNode<S>>();
        queue.add(rootNode);
        CommandNode<S> commandNode;
        while ((commandNode = queue.poll()) != null) {
            if (!map.containsKey(commandNode)) {
                final int size = map.size();
                map.put(commandNode, size);
                queue.addAll((Collection<?>)commandNode.getChildren());
                if (commandNode.getRedirect() == null) {
                    continue;
                }
                queue.add(commandNode.getRedirect());
            }
        }
        return map;
    }
    
    private static <S> List<Entry> createEntries(final Object2IntMap<CommandNode<S>> nodes, final NodeInspector<S> nodeInspector) {
        final ObjectArrayList<Entry> list = new ObjectArrayList<Entry>(nodes.size());
        list.size(nodes.size());
        for (final Object2IntMap.Entry<CommandNode<S>> entry : Object2IntMaps.fastIterable(nodes)) {
            list.set(entry.getIntValue(), createEntry(entry.getKey(), nodeInspector, nodes));
        }
        return list;
    }
    
    private static Entry readNode(final FriendlyByteBuf buffer) {
        final byte _byte = buffer.readByte();
        final int[] varIntArray = buffer.readVarIntArray();
        final int i = ((_byte & 0x8) != 0x0) ? buffer.readVarInt() : 0;
        final NodeStub nodeStub = read(buffer, _byte);
        return new Entry(nodeStub, _byte, i, varIntArray);
    }
    
    private static NodeStub read(final FriendlyByteBuf buffer, final byte flags) {
        final int i = flags & 0x3;
        if (i == 2) {
            final String utf = buffer.readUtf();
            final int varInt = buffer.readVarInt();
            final ArgumentTypeInfo<?, ?> argumentTypeInfo = BuiltInRegistries.COMMAND_ARGUMENT_TYPE.byId(varInt);
            if (argumentTypeInfo == null) {
                return null;
            }
            final ArgumentTypeInfo.Template<?> template = (ArgumentTypeInfo.Template<?>)argumentTypeInfo.deserializeFromNetwork(buffer);
            final Identifier identifier = ((flags & 0x10) != 0x0) ? buffer.readIdentifier() : null;
            return new ArgumentNodeStub(utf, template, identifier);
        }
        else {
            if (i == 1) {
                final String utf = buffer.readUtf();
                return new LiteralNodeStub(utf);
            }
            return null;
        }
    }
    
    private static <S> Entry createEntry(final CommandNode<S> node, final NodeInspector<S> nodeInspector, final Object2IntMap<CommandNode<S>> nodes) {
        int i = 0;
        int _int;
        if (node.getRedirect() != null) {
            i |= 0x8;
            _int = nodes.getInt(node.getRedirect());
        }
        else {
            _int = 0;
        }
        if (nodeInspector.isExecutable(node)) {
            i |= 0x4;
        }
        if (nodeInspector.isRestricted(node)) {
            i |= 0x20;
        }
        Objects.requireNonNull(node);
        NodeStub nodeStub = null;
        switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_24.invoke(node, false)) {
            case 0: {
                final RootCommandNode<S> rootCommandNode = (RootCommandNode)node;
                i |= 0x0;
                nodeStub = null;
                break;
            }
            case 1: {
                final ArgumentCommandNode<S, ?> argumentCommandNode = (ArgumentCommandNode)node;
                final Identifier identifier = nodeInspector.suggestionId(argumentCommandNode);
                nodeStub = new ArgumentNodeStub(argumentCommandNode.getName(), ArgumentTypeInfos.unpack(argumentCommandNode.getType()), identifier);
                i |= 0x2;
                if (identifier != null) {
                    i |= 0x10;
                    break;
                }
                break;
            }
            case 2: {
                final LiteralCommandNode<S> literalCommandNode = (LiteralCommandNode)node;
                nodeStub = new LiteralNodeStub(literalCommandNode.getLiteral());
                i |= 0x1;
                break;
            }
            default: {
                throw new UnsupportedOperationException("Unknown node type " + String.valueOf(node));
            }
        }
        final Stream<CommandNode<S>> stream = node.getChildren().stream();
        Objects.requireNonNull(nodes);
        final int[] ints = stream.mapToInt(nodes::getInt).toArray();
        return new Entry(nodeStub, i, _int, ints);
    }
    
    @Override
    public PacketType<ClientboundCommandsPacket> type() {
        return GamePacketTypes.CLIENTBOUND_COMMANDS;
    }
    
    @Override
    public void handle(final ClientGamePacketListener handler) {
        handler.handleCommands(this);
    }
    
    public <S> RootCommandNode<S> getRoot(final CommandBuildContext context, final NodeBuilder<S> nodeBuilder) {
        return (RootCommandNode)new NodeResolver<S>(context, nodeBuilder, this.entries).resolve(this.rootIndex);
    }
    
    static {
        STREAM_CODEC = Packet.codec(ClientboundCommandsPacket::write, ClientboundCommandsPacket::new);
    }
    
    record ArgumentNodeStub(String id, ArgumentTypeInfo.Template<?> argumentType, Identifier suggestionId) implements NodeStub {
        @Override
        public <S> ArgumentBuilder<S, ?> build(final CommandBuildContext context, final NodeBuilder<S> nodeBuilder) {
            final ArgumentType<?> argumentType = (ArgumentType<?>)this.argumentType.instantiate(context);
            return nodeBuilder.createArgument(this.id, argumentType, this.suggestionId);
        }
        
        @Override
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeUtf(this.id);
            serializeCap(buffer, this.argumentType);
            if (this.suggestionId != null) {
                buffer.writeIdentifier(this.suggestionId);
            }
        }
        
        private static <A extends ArgumentType<?>> void serializeCap(final FriendlyByteBuf buffer, final ArgumentTypeInfo.Template<A> argumentInfoTemplate) {
            serializeCap(buffer, argumentInfoTemplate.type(), argumentInfoTemplate);
        }
        
        private static <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void serializeCap(final FriendlyByteBuf buffer, final ArgumentTypeInfo<A, T> argumentInfo, final ArgumentTypeInfo.Template<A> argumentInfoTemplate) {
            buffer.writeVarInt(BuiltInRegistries.COMMAND_ARGUMENT_TYPE.getId(argumentInfo));
            argumentInfo.serializeToNetwork((T)argumentInfoTemplate, buffer);
        }
    }
    
    record Entry(NodeStub stub, int flags, int redirect, int[] children) {
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeByte(this.flags);
            buffer.writeVarIntArray(this.children);
            if ((this.flags & 0x8) != 0x0) {
                buffer.writeVarInt(this.redirect);
            }
            if (this.stub != null) {
                this.stub.write(buffer);
            }
        }
        
        public boolean canBuild(final IntSet children) {
            return (this.flags & 0x8) == 0x0 || !children.contains(this.redirect);
        }
        
        public boolean canResolve(final IntSet children) {
            for (final int i : this.children) {
                if (children.contains(i)) {
                    return false;
                }
            }
            return true;
        }
    }
    
    record LiteralNodeStub(String id) implements NodeStub {
        @Override
        public <S> ArgumentBuilder<S, ?> build(final CommandBuildContext context, final NodeBuilder<S> nodeBuilder) {
            return nodeBuilder.createLiteral(this.id);
        }
        
        @Override
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeUtf(this.id);
        }
    }
    
    static class NodeResolver<S>
    {
        private final CommandBuildContext context;
        private final NodeBuilder<S> builder;
        private final List<Entry> entries;
        private final List<CommandNode<S>> nodes;
        
        NodeResolver(final CommandBuildContext context, final NodeBuilder<S> builder, final List<Entry> entries) {
            this.context = context;
            this.builder = builder;
            this.entries = entries;
            final ObjectArrayList<CommandNode<S>> list = new ObjectArrayList<CommandNode<S>>();
            list.size(entries.size());
            this.nodes = list;
        }
        
        public CommandNode<S> resolve(final int index) {
            final CommandNode<S> commandNode = this.nodes.get(index);
            if (commandNode != null) {
                return commandNode;
            }
            final Entry entry = this.entries.get(index);
            CommandNode<S> commandNode2;
            if (entry.stub == null) {
                commandNode2 = new RootCommandNode<S>();
            }
            else {
                final ArgumentBuilder<S, ?> argumentBuilder = entry.stub.build(this.context, this.builder);
                if ((entry.flags & 0x8) != 0x0) {
                    argumentBuilder.redirect(this.resolve(entry.redirect));
                }
                final boolean flag = (entry.flags & 0x4) != 0x0;
                final boolean flag2 = (entry.flags & 0x20) != 0x0;
                commandNode2 = this.builder.configure(argumentBuilder, flag, flag2).build();
            }
            this.nodes.set(index, commandNode2);
            for (final int i : entry.children) {
                final CommandNode<S> commandNode3 = this.resolve(i);
                if (!(commandNode3 instanceof RootCommandNode)) {
                    commandNode2.addChild(commandNode3);
                }
            }
            return commandNode2;
        }
    }
    
    public interface NodeInspector<S>
    {
        Identifier suggestionId(final ArgumentCommandNode<S, ?> p0);
        
        boolean isExecutable(final CommandNode<S> p0);
        
        boolean isRestricted(final CommandNode<S> p0);
    }
    
    interface NodeStub
    {
         <S> ArgumentBuilder<S, ?> build(final CommandBuildContext p0, final NodeBuilder<S> p1);
        
        void write(final FriendlyByteBuf p0);
    }
    
    public interface NodeBuilder<S>
    {
        ArgumentBuilder<S, ?> createLiteral(final String p0);
        
        ArgumentBuilder<S, ?> createArgument(final String p0, final ArgumentType<?> p1, final Identifier p2);
        
        ArgumentBuilder<S, ?> configure(final ArgumentBuilder<S, ?> p0, final boolean p1, final boolean p2);
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_24
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_24.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_24.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_24.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_24.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_24.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), RootCommandNode.class, ArgumentCommandNode.class, LiteralCommandNode.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_24.fence = 1;
                ProcyonInvokeDynamicHelper_24.handle = handle;
                ProcyonInvokeDynamicHelper_24.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_24.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
