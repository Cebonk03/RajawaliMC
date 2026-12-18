// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import java.util.AbstractList;
import java.util.function.BiConsumer;
import com.mojang.serialization.DataResult;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.function.Function;
import java.util.Collections;
import com.mojang.serialization.Codec;
import org.apache.commons.lang3.mutable.MutableBoolean;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.Objects;
import net.minecraft.nbt.ListTag;
import java.util.function.Supplier;
import com.google.common.collect.Iterables;
import net.minecraft.nbt.CollectionTag;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.nbt.TagParser;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.List;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import com.mojang.brigadier.arguments.ArgumentType;

public class NbtPathArgument implements ArgumentType<NbtPath>
{
    private static final Collection<String> EXAMPLES;
    public static final SimpleCommandExceptionType ERROR_INVALID_NODE;
    public static final SimpleCommandExceptionType ERROR_DATA_TOO_DEEP;
    public static final DynamicCommandExceptionType ERROR_NOTHING_FOUND;
    static final DynamicCommandExceptionType ERROR_EXPECTED_LIST;
    static final DynamicCommandExceptionType ERROR_INVALID_INDEX;
    private static final char INDEX_MATCH_START = '[';
    private static final char INDEX_MATCH_END = ']';
    private static final char KEY_MATCH_START = '{';
    private static final char KEY_MATCH_END = '}';
    private static final char QUOTED_KEY_START = '\"';
    private static final char SINGLE_QUOTED_KEY_START = '\'';
    
    public static NbtPathArgument nbtPath() {
        return new NbtPathArgument();
    }
    
    public static NbtPath getPath(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, NbtPath.class);
    }
    
    @Override
    public NbtPath parse(final StringReader reader) throws CommandSyntaxException {
        final List<Node> list = (List<Node>)Lists.newArrayList();
        final int cursor = reader.getCursor();
        final Object2IntMap<Node> map = new Object2IntOpenHashMap<Node>();
        boolean flag = true;
        while (reader.canRead() && reader.peek() != ' ') {
            final Node node = parseNode(reader, flag);
            list.add(node);
            map.put(node, reader.getCursor() - cursor);
            flag = false;
            if (reader.canRead()) {
                final char c = reader.peek();
                if (c == ' ' || c == '[' || c == '{') {
                    continue;
                }
                reader.expect('.');
            }
        }
        return new NbtPath(reader.getString().substring(cursor, reader.getCursor()), list.toArray(new Node[0]), map);
    }
    
    private static Node parseNode(final StringReader reader, final boolean first) throws CommandSyntaxException {
        return switch (reader.peek()) {
            case '\"',  '\'' -> readObjectNode(reader, reader.readString());
            case '[' -> {
                reader.skip();
                final int i = reader.peek();
                if (i == 123) {
                    final CompoundTag compoundTag1 = TagParser.parseCompoundAsArgument(reader);
                    reader.expect(']');
                    yield new MatchElementNode(compoundTag1);
                }
                if (i == 93) {
                    reader.skip();
                    yield AllElementsNode.INSTANCE;
                }
                final int _int = reader.readInt();
                reader.expect(']');
                yield new IndexedElementNode(_int);
            }
            case '{' -> {
                if (!first) {
                    throw NbtPathArgument.ERROR_INVALID_NODE.createWithContext(reader);
                }
                final CompoundTag compoundTag2 = TagParser.parseCompoundAsArgument(reader);
                yield new MatchRootObjectNode(compoundTag2);
            }
            default -> readObjectNode(reader, readUnquotedName(reader));
        };
    }
    
    private static Node readObjectNode(final StringReader reader, final String name) throws CommandSyntaxException {
        if (name.isEmpty()) {
            throw NbtPathArgument.ERROR_INVALID_NODE.createWithContext(reader);
        }
        if (reader.canRead() && reader.peek() == '{') {
            final CompoundTag compoundTag = TagParser.parseCompoundAsArgument(reader);
            return new MatchObjectNode(name, compoundTag);
        }
        return new CompoundChildNode(name);
    }
    
    private static String readUnquotedName(final StringReader reader) throws CommandSyntaxException {
        final int cursor = reader.getCursor();
        while (reader.canRead() && isAllowedInUnquotedName(reader.peek())) {
            reader.skip();
        }
        if (reader.getCursor() == cursor) {
            throw NbtPathArgument.ERROR_INVALID_NODE.createWithContext(reader);
        }
        return reader.getString().substring(cursor, reader.getCursor());
    }
    
    @Override
    public Collection<String> getExamples() {
        return NbtPathArgument.EXAMPLES;
    }
    
    private static boolean isAllowedInUnquotedName(final char ch) {
        return ch != ' ' && ch != '\"' && ch != '\'' && ch != '[' && ch != ']' && ch != '.' && ch != '{' && ch != '}';
    }
    
    static Predicate<Tag> createTagPredicate(final CompoundTag tag) {
        return other -> NbtUtils.compareNbt(tag, other, true);
    }
    
    static {
        EXAMPLES = Arrays.asList("foo", "foo.bar", "foo[0]", "[0]", "[]", "{foo=bar}");
        ERROR_INVALID_NODE = new SimpleCommandExceptionType(Component.translatable("arguments.nbtpath.node.invalid"));
        ERROR_DATA_TOO_DEEP = new SimpleCommandExceptionType(Component.translatable("arguments.nbtpath.too_deep"));
        ERROR_NOTHING_FOUND = new DynamicCommandExceptionType(path -> Component.translatableEscape("arguments.nbtpath.nothing_found", path));
        ERROR_EXPECTED_LIST = new DynamicCommandExceptionType(actualType -> Component.translatableEscape("commands.data.modify.expected_list", actualType));
        ERROR_INVALID_INDEX = new DynamicCommandExceptionType(invalidIndex -> Component.translatableEscape("commands.data.modify.invalid_index", invalidIndex));
    }
    
    static class AllElementsNode implements Node
    {
        public static final AllElementsNode INSTANCE;
        
        private AllElementsNode() {
        }
        
        @Override
        public void getTag(final Tag tag, final List<Tag> tags) {
            if (tag instanceof final CollectionTag collectionTag) {
                Iterables.addAll(tags, collectionTag);
            }
        }
        
        @Override
        public void getOrCreateTag(final Tag tag, final Supplier<Tag> supplier, final List<Tag> tags) {
            if (tag instanceof final CollectionTag collectionTag) {
                if (collectionTag.isEmpty()) {
                    final Tag tag2 = supplier.get();
                    if (collectionTag.addTag(0, tag2)) {
                        tags.add(tag2);
                    }
                }
                else {
                    Iterables.addAll(tags, collectionTag);
                }
            }
        }
        
        @Override
        public Tag createPreferredParentTag() {
            return new ListTag();
        }
        
        @Override
        public int setTag(final Tag tag, final Supplier<Tag> supplier) {
            if (!(tag instanceof CollectionTag)) {
                return 0;
            }
            final CollectionTag collectionTag = (CollectionTag)tag;
            final int size = collectionTag.size();
            if (size == 0) {
                collectionTag.addTag(0, supplier.get());
                return 1;
            }
            final Tag tag2 = supplier.get();
            final int n = size;
            final Stream<Tag> stream = collectionTag.stream();
            final Tag obj = tag2;
            Objects.requireNonNull(obj);
            final int i = n - (int)stream.filter(obj::equals).count();
            if (i == 0) {
                return 0;
            }
            collectionTag.clear();
            if (!collectionTag.addTag(0, tag2)) {
                return 0;
            }
            for (int i2 = 1; i2 < size; ++i2) {
                collectionTag.addTag(i2, supplier.get());
            }
            return i;
        }
        
        @Override
        public int removeTag(final Tag tag) {
            if (tag instanceof final CollectionTag collectionTag) {
                final int size = collectionTag.size();
                if (size > 0) {
                    collectionTag.clear();
                    return size;
                }
            }
            return 0;
        }
        
        static {
            INSTANCE = new AllElementsNode();
        }
    }
    
    static class CompoundChildNode implements Node
    {
        private final String name;
        
        public CompoundChildNode(final String name) {
            this.name = name;
        }
        
        @Override
        public void getTag(final Tag tag, final List<Tag> tags) {
            if (tag instanceof final CompoundTag compoundTag) {
                final Tag tag2 = compoundTag.get(this.name);
                if (tag2 != null) {
                    tags.add(tag2);
                }
            }
        }
        
        @Override
        public void getOrCreateTag(final Tag tag, final Supplier<Tag> supplier, final List<Tag> tags) {
            if (tag instanceof final CompoundTag compoundTag) {
                Tag tag2;
                if (compoundTag.contains(this.name)) {
                    tag2 = compoundTag.get(this.name);
                }
                else {
                    tag2 = supplier.get();
                    compoundTag.put(this.name, tag2);
                }
                tags.add(tag2);
            }
        }
        
        @Override
        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }
        
        @Override
        public int setTag(final Tag tag, final Supplier<Tag> supplier) {
            if (tag instanceof final CompoundTag compoundTag) {
                final Tag tag2 = supplier.get();
                final Tag tag3 = compoundTag.put(this.name, tag2);
                if (!tag2.equals(tag3)) {
                    return 1;
                }
            }
            return 0;
        }
        
        @Override
        public int removeTag(final Tag tag) {
            if (tag instanceof final CompoundTag compoundTag) {
                if (compoundTag.contains(this.name)) {
                    compoundTag.remove(this.name);
                    return 1;
                }
            }
            return 0;
        }
    }
    
    static class IndexedElementNode implements Node
    {
        private final int index;
        
        public IndexedElementNode(final int index) {
            this.index = index;
        }
        
        @Override
        public void getTag(final Tag tag, final List<Tag> tags) {
            if (tag instanceof final CollectionTag collectionTag) {
                final int size = collectionTag.size();
                final int i = (this.index < 0) ? (size + this.index) : this.index;
                if (0 <= i && i < size) {
                    tags.add(collectionTag.get(i));
                }
            }
        }
        
        @Override
        public void getOrCreateTag(final Tag tag, final Supplier<Tag> supplier, final List<Tag> tags) {
            this.getTag(tag, tags);
        }
        
        @Override
        public Tag createPreferredParentTag() {
            return new ListTag();
        }
        
        @Override
        public int setTag(final Tag tag, final Supplier<Tag> supplier) {
            if (tag instanceof final CollectionTag collectionTag) {
                final int size = collectionTag.size();
                final int i = (this.index < 0) ? (size + this.index) : this.index;
                if (0 <= i && i < size) {
                    final Tag tag2 = collectionTag.get(i);
                    final Tag tag3 = supplier.get();
                    if (!tag3.equals(tag2) && collectionTag.setTag(i, tag3)) {
                        return 1;
                    }
                }
            }
            return 0;
        }
        
        @Override
        public int removeTag(final Tag tag) {
            if (tag instanceof final CollectionTag collectionTag) {
                final int size = collectionTag.size();
                final int i = (this.index < 0) ? (size + this.index) : this.index;
                if (0 <= i && i < size) {
                    collectionTag.remove(i);
                    return 1;
                }
            }
            return 0;
        }
    }
    
    static class MatchElementNode implements Node
    {
        private final CompoundTag pattern;
        private final Predicate<Tag> predicate;
        
        public MatchElementNode(final CompoundTag pattern) {
            this.pattern = pattern;
            this.predicate = NbtPathArgument.createTagPredicate(pattern);
        }
        
        @Override
        public void getTag(final Tag tag, final List<Tag> tags) {
            if (tag instanceof final ListTag listTag) {
                final Stream<Tag> filter = listTag.stream().filter(this.predicate);
                Objects.requireNonNull(tags);
                filter.forEach(tags::add);
            }
        }
        
        @Override
        public void getOrCreateTag(final Tag tag, final Supplier<Tag> supplier, final List<Tag> tags) {
            final MutableBoolean mutableBoolean = new MutableBoolean();
            if (tag instanceof final ListTag listTag) {
                listTag.stream().filter(this.predicate).forEach(currentTag -> {
                    tags.add(currentTag);
                    mutableBoolean.setTrue();
                    return;
                });
                if (mutableBoolean.isFalse()) {
                    final CompoundTag compoundTag = this.pattern.copy();
                    ((AbstractList<CompoundTag>)listTag).add(compoundTag);
                    tags.add(compoundTag);
                }
            }
        }
        
        @Override
        public Tag createPreferredParentTag() {
            return new ListTag();
        }
        
        @Override
        public int setTag(final Tag tag, final Supplier<Tag> supplier) {
            int i = 0;
            if (tag instanceof final ListTag listTag) {
                final int size = listTag.size();
                if (size == 0) {
                    listTag.add(supplier.get());
                    ++i;
                }
                else {
                    for (int i2 = 0; i2 < size; ++i2) {
                        final Tag tag2 = listTag.get(i2);
                        if (this.predicate.test(tag2)) {
                            final Tag tag3 = supplier.get();
                            if (!tag3.equals(tag2) && listTag.setTag(i2, tag3)) {
                                ++i;
                            }
                        }
                    }
                }
            }
            return i;
        }
        
        @Override
        public int removeTag(final Tag tag) {
            int i = 0;
            if (tag instanceof final ListTag listTag) {
                for (int i2 = listTag.size() - 1; i2 >= 0; --i2) {
                    if (this.predicate.test(listTag.get(i2))) {
                        listTag.remove(i2);
                        ++i;
                    }
                }
            }
            return i;
        }
    }
    
    static class MatchObjectNode implements Node
    {
        private final String name;
        private final CompoundTag pattern;
        private final Predicate<Tag> predicate;
        
        public MatchObjectNode(final String name, final CompoundTag pattern) {
            this.name = name;
            this.pattern = pattern;
            this.predicate = NbtPathArgument.createTagPredicate(pattern);
        }
        
        @Override
        public void getTag(final Tag tag, final List<Tag> tags) {
            if (tag instanceof final CompoundTag compoundTag) {
                final Tag tag2 = compoundTag.get(this.name);
                if (this.predicate.test(tag2)) {
                    tags.add(tag2);
                }
            }
        }
        
        @Override
        public void getOrCreateTag(final Tag tag, final Supplier<Tag> supplier, final List<Tag> tags) {
            if (tag instanceof final CompoundTag compoundTag) {
                final Tag tag2 = compoundTag.get(this.name);
                if (tag2 == null) {
                    final Tag var6 = this.pattern.copy();
                    compoundTag.put(this.name, var6);
                    tags.add(var6);
                }
                else if (this.predicate.test(tag2)) {
                    tags.add(tag2);
                }
            }
        }
        
        @Override
        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }
        
        @Override
        public int setTag(final Tag tag, final Supplier<Tag> supplier) {
            if (tag instanceof final CompoundTag compoundTag) {
                final Tag tag2 = compoundTag.get(this.name);
                if (this.predicate.test(tag2)) {
                    final Tag tag3 = supplier.get();
                    if (!tag3.equals(tag2)) {
                        compoundTag.put(this.name, tag3);
                        return 1;
                    }
                }
            }
            return 0;
        }
        
        @Override
        public int removeTag(final Tag tag) {
            if (tag instanceof final CompoundTag compoundTag) {
                final Tag tag2 = compoundTag.get(this.name);
                if (this.predicate.test(tag2)) {
                    compoundTag.remove(this.name);
                    return 1;
                }
            }
            return 0;
        }
    }
    
    static class MatchRootObjectNode implements Node
    {
        private final Predicate<Tag> predicate;
        
        public MatchRootObjectNode(final CompoundTag tag) {
            this.predicate = NbtPathArgument.createTagPredicate(tag);
        }
        
        @Override
        public void getTag(final Tag tag, final List<Tag> tags) {
            if (tag instanceof CompoundTag && this.predicate.test(tag)) {
                tags.add(tag);
            }
        }
        
        @Override
        public void getOrCreateTag(final Tag tag, final Supplier<Tag> supplier, final List<Tag> tags) {
            this.getTag(tag, tags);
        }
        
        @Override
        public Tag createPreferredParentTag() {
            return new CompoundTag();
        }
        
        @Override
        public int setTag(final Tag tag, final Supplier<Tag> supplier) {
            return 0;
        }
        
        @Override
        public int removeTag(final Tag tag) {
            return 0;
        }
    }
    
    public static class NbtPath
    {
        private final String original;
        private final Object2IntMap<Node> nodeToOriginalPosition;
        private final Node[] nodes;
        public static final Codec<NbtPath> CODEC;
        
        public static NbtPath of(final String path) throws CommandSyntaxException {
            return new NbtPathArgument().parse(new StringReader(path));
        }
        
        public NbtPath(final String original, final Node[] nodes, final Object2IntMap<Node> nodeToOriginalPosition) {
            this.original = original;
            this.nodes = nodes;
            this.nodeToOriginalPosition = nodeToOriginalPosition;
        }
        
        public List<Tag> get(final Tag tag) throws CommandSyntaxException {
            List<Tag> list = Collections.singletonList(tag);
            for (final Node node : this.nodes) {
                list = node.get(list);
                if (list.isEmpty()) {
                    throw this.createNotFoundException(node);
                }
            }
            return list;
        }
        
        public int countMatching(final Tag tag) {
            List<Tag> list = Collections.singletonList(tag);
            for (final Node node : this.nodes) {
                list = node.get(list);
                if (list.isEmpty()) {
                    return 0;
                }
            }
            return list.size();
        }
        
        private List<Tag> getOrCreateParents(final Tag tag) throws CommandSyntaxException {
            List<Tag> list = Collections.singletonList(tag);
            for (int i = 0; i < this.nodes.length - 1; ++i) {
                final Node node = this.nodes[i];
                final int i2 = i + 1;
                final Node node2 = node;
                final List<Tag> tags = list;
                final Node obj = this.nodes[i2];
                Objects.requireNonNull(obj);
                list = node2.getOrCreate(tags, obj::createPreferredParentTag);
                if (list.isEmpty()) {
                    throw this.createNotFoundException(node);
                }
            }
            return list;
        }
        
        public List<Tag> getOrCreate(final Tag tag, final Supplier<Tag> supplier) throws CommandSyntaxException {
            final List<Tag> parents = this.getOrCreateParents(tag);
            final Node node = this.nodes[this.nodes.length - 1];
            return node.getOrCreate(parents, supplier);
        }
        
        private static int apply(final List<Tag> tags, final Function<Tag, Integer> function) {
            return tags.stream().map((Function<? super Object, ? extends Integer>)function).reduce(Integer.valueOf(0), (integer, integer1) -> integer + integer1);
        }
        
        public static boolean isTooDeep(final Tag tag, final int currentDepth) {
            if (currentDepth >= 512) {
                return true;
            }
            if (tag instanceof final CompoundTag compoundTag) {
                for (final Tag tag2 : compoundTag.values()) {
                    if (isTooDeep(tag2, currentDepth + 1)) {
                        return true;
                    }
                }
            }
            else if (tag instanceof final ListTag listTag) {
                for (final Tag tag1x : listTag) {
                    if (isTooDeep(tag1x, currentDepth + 1)) {
                        return true;
                    }
                }
            }
            return false;
        }
        
        public int set(final Tag tag, final Tag other) throws CommandSyntaxException {
            if (isTooDeep(other, this.estimatePathDepth())) {
                throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
            }
            final Tag tag2 = other.copy();
            final List<Tag> parents = this.getOrCreateParents(tag);
            if (parents.isEmpty()) {
                return 0;
            }
            final Node node = this.nodes[this.nodes.length - 1];
            final MutableBoolean mutableBoolean = new MutableBoolean(false);
            return apply(parents, tag2 -> node.setTag(tag2, () -> {
                if (mutableBoolean.isFalse()) {
                    mutableBoolean.setTrue();
                    return tag1;
                }
                else {
                    return tag1.copy();
                }
            }));
        }
        
        private int estimatePathDepth() {
            return this.nodes.length;
        }
        
        public int insert(final int index, final CompoundTag rootTag, final List<Tag> tagsToInsert) throws CommandSyntaxException {
            final List<Tag> list = new ArrayList<Tag>(tagsToInsert.size());
            for (final Tag tag : tagsToInsert) {
                final Tag tag2 = tag.copy();
                list.add(tag2);
                if (isTooDeep(tag2, this.estimatePathDepth())) {
                    throw NbtPathArgument.ERROR_DATA_TOO_DEEP.create();
                }
            }
            final Collection<Tag> collection = this.getOrCreate(rootTag, (Supplier<Tag>)ListTag::new);
            int i = 0;
            boolean flag = false;
            for (final Tag tag3 : collection) {
                if (!(tag3 instanceof CollectionTag)) {
                    throw NbtPathArgument.ERROR_EXPECTED_LIST.create(tag3);
                }
                final CollectionTag collectionTag = (CollectionTag)tag3;
                boolean flag2 = false;
                int i2 = (index < 0) ? (collectionTag.size() + index + 1) : index;
                for (final Tag tag4 : list) {
                    try {
                        if (!collectionTag.addTag(i2, flag ? tag4.copy() : tag4)) {
                            continue;
                        }
                        ++i2;
                        flag2 = true;
                    }
                    catch (final IndexOutOfBoundsException var16) {
                        throw NbtPathArgument.ERROR_INVALID_INDEX.create(i2);
                    }
                }
                flag = true;
                i += (flag2 ? 1 : 0);
            }
            return i;
        }
        
        public int remove(final Tag tag) {
            List<Tag> list = Collections.singletonList(tag);
            for (int i = 0; i < this.nodes.length - 1; ++i) {
                list = this.nodes[i].get(list);
            }
            final Node node = this.nodes[this.nodes.length - 1];
            final List<Tag> tags = list;
            final Node obj = node;
            Objects.requireNonNull(obj);
            return apply(tags, obj::removeTag);
        }
        
        private CommandSyntaxException createNotFoundException(final Node node) {
            final int _int = this.nodeToOriginalPosition.getInt(node);
            return NbtPathArgument.ERROR_NOTHING_FOUND.create(this.original.substring(0, _int));
        }
        
        @Override
        public String toString() {
            return this.original;
        }
        
        public String asString() {
            return this.original;
        }
        
        static {
            CODEC = Codec.STRING.comapFlatMap(string -> {
                try {
                    final NbtPath nbtPath = new NbtPathArgument().parse(new StringReader(string));
                    return DataResult.success(nbtPath);
                }
                catch (final CommandSyntaxException var2) {
                    return DataResult.error(() -> "Failed to parse path " + string + ": " + var2.getMessage());
                }
            }, (Function<? super NbtPath, ?>)NbtPath::asString);
        }
    }
    
    interface Node
    {
        void getTag(final Tag p0, final List<Tag> p1);
        
        void getOrCreateTag(final Tag p0, final Supplier<Tag> p1, final List<Tag> p2);
        
        Tag createPreferredParentTag();
        
        int setTag(final Tag p0, final Supplier<Tag> p1);
        
        int removeTag(final Tag p0);
        
        default List<Tag> get(final List<Tag> tags) {
            return this.collect(tags, this::getTag);
        }
        
        default List<Tag> getOrCreate(final List<Tag> tags, final Supplier<Tag> supplier) {
            return this.collect(tags, (tag, tagList) -> this.getOrCreateTag(tag, supplier, tagList));
        }
        
        default List<Tag> collect(final List<Tag> tags, final BiConsumer<Tag, List<Tag>> consumer) {
            final List<Tag> list = (List<Tag>)Lists.newArrayList();
            for (final Tag tag : tags) {
                consumer.accept(tag, list);
            }
            return list;
        }
    }
}
