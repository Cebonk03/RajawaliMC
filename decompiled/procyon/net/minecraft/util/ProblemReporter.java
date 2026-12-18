// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import org.slf4j.Logger;
import net.minecraft.resources.ResourceKey;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Collection;
import com.google.common.collect.Multimap;
import java.util.Objects;
import com.google.common.collect.HashMultimap;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.LinkedHashSet;
import java.util.Set;

public interface ProblemReporter
{
    public static final ProblemReporter DISCARDING = new ProblemReporter() {
        @Override
        public ProblemReporter forChild(final PathElement child) {
            return this;
        }
        
        @Override
        public void report(final Problem problem) {
        }
    };
    
    ProblemReporter forChild(final PathElement p0);
    
    void report(final Problem p0);
    
    public static class Collector implements ProblemReporter
    {
        public static final PathElement EMPTY_ROOT;
        private final Collector parent;
        private final PathElement element;
        private final Set<Entry> problems;
        
        public Collector() {
            this(Collector.EMPTY_ROOT);
        }
        
        public Collector(final PathElement element) {
            this.parent = null;
            this.problems = new LinkedHashSet<Entry>();
            this.element = element;
        }
        
        private Collector(final Collector parent, final PathElement element) {
            this.problems = parent.problems;
            this.parent = parent;
            this.element = element;
        }
        
        @Override
        public ProblemReporter forChild(final PathElement child) {
            return new Collector(this, child);
        }
        
        @Override
        public void report(final Problem problem) {
            this.problems.add(new Entry(this, problem));
        }
        
        public boolean isEmpty() {
            return this.problems.isEmpty();
        }
        
        public void forEach(final BiConsumer<String, Problem> action) {
            final List<PathElement> list = new ArrayList<PathElement>();
            final StringBuilder stringBuilder = new StringBuilder();
            for (final Entry entry : this.problems) {
                for (Collector collector = entry.source; collector != null; collector = collector.parent) {
                    list.add(collector.element);
                }
                for (int i = list.size() - 1; i >= 0; --i) {
                    stringBuilder.append(list.get(i).get());
                }
                action.accept(stringBuilder.toString(), entry.problem());
                stringBuilder.setLength();
                list.clear();
            }
        }
        
        public String getReport() {
            final HashMultimap<Object, Object> create;
            final Multimap<String, Problem> multimap = (Multimap<String, Problem>)(create = HashMultimap.create());
            Objects.requireNonNull((Multimap<String, Problem>)create);
            this.forEach((BiConsumer<String, Problem>)create::put);
            return multimap.asMap().entrySet().stream().map(entry -> " at " + (String)entry.getKey() + ": " + (String)entry.getValue().stream().map((Function<? super Object, ?>)Problem::description).collect((java.util.stream.Collector<? super Object, ?, String>)Collectors.joining("; "))).collect((java.util.stream.Collector<? super Object, ?, String>)Collectors.joining("\n"));
        }
        
        public String getTreeReport() {
            final List<PathElement> list = new ArrayList<PathElement>();
            final ProblemTreeNode problemTreeNode = new ProblemTreeNode(this.element);
            for (final Entry entry : this.problems) {
                for (Collector collector = entry.source; collector != this; collector = collector.parent) {
                    list.add(collector.element);
                }
                ProblemTreeNode problemTreeNode2 = problemTreeNode;
                for (int i = list.size() - 1; i >= 0; --i) {
                    problemTreeNode2 = problemTreeNode2.child(list.get(i));
                }
                list.clear();
                problemTreeNode2.problems.add(entry.problem);
            }
            return String.join("\n", problemTreeNode.getLines());
        }
        
        static {
            EMPTY_ROOT = (() -> "");
        }
        
        record Entry(Collector source, Problem problem) {}
        
        record ProblemTreeNode(PathElement element, List<Problem> problems, Map<PathElement, ProblemTreeNode> children) {
            public ProblemTreeNode(final PathElement element) {
                this(element, new ArrayList<Problem>(), new LinkedHashMap<PathElement, ProblemTreeNode>());
            }
            
            public ProblemTreeNode child(final PathElement element) {
                return this.children.computeIfAbsent(element, ProblemTreeNode::new);
            }
            
            public List<String> getLines() {
                final int size = this.problems.size();
                final int size2 = this.children.size();
                if (size == 0 && size2 == 0) {
                    return List.of();
                }
                if (size == 0 && size2 == 1) {
                    final List<String> list = new ArrayList<String>();
                    this.children.forEach((pathElement, problemTreeNode) -> list.addAll(problemTreeNode.getLines()));
                    list.set(0, this.element.get() + (String)list.get(0));
                    return list;
                }
                if (size == 1 && size2 == 0) {
                    return List.of(this.element.get() + ": " + this.problems.getFirst().description());
                }
                final List<String> list = new ArrayList<String>();
                this.children.forEach((pathElement, problemTreeNode) -> list.addAll(problemTreeNode.getLines()));
                list.replaceAll(string -> "  " + string);
                for (Problem problem : this.problems) {
                    list.add("  " + problem.description());
                }
                list.addFirst(this.element.get());
                return list;
            }
        }
    }
    
    record ElementReferencePathElement(ResourceKey<?> id) implements PathElement {
        @Override
        public String get() {
            return "->{" + String.valueOf(this.id.identifier()) + "@" + String.valueOf(this.id.registry());
        }
    }
    
    record FieldPathElement(String name) implements PathElement {
        @Override
        public String get() {
            return "." + this.name;
        }
    }
    
    record IndexedFieldPathElement(String name, int index) implements PathElement {
        @Override
        public String get() {
            return "." + this.name + "[" + this.index;
        }
    }
    
    record IndexedPathElement(int index) implements PathElement {
        @Override
        public String get() {
            return "[" + this.index;
        }
    }
    
    record RootElementPathElement(ResourceKey<?> id) implements PathElement {
        @Override
        public String get() {
            return "{" + String.valueOf(this.id.identifier()) + "@" + String.valueOf(this.id.registry());
        }
    }
    
    record RootFieldPathElement(String name) implements PathElement {
        @Override
        public String get() {
            return this.name;
        }
    }
    
    public static class ScopedCollector extends Collector implements AutoCloseable
    {
        private final Logger logger;
        
        public ScopedCollector(final Logger logger) {
            this.logger = logger;
        }
        
        public ScopedCollector(final PathElement element, final Logger logger) {
            super(element);
            this.logger = logger;
        }
        
        @Override
        public void close() {
            if (!this.isEmpty()) {
                this.logger.warn("[{}] Serialization errors:\n{}", this.logger.getName(), this.getTreeReport());
            }
        }
    }
    
    @FunctionalInterface
    public interface PathElement
    {
        String get();
    }
    
    public interface Problem
    {
        String description();
    }
}
