// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration.file;

import org.bukkit.configuration.ConfigurationOptions;
import org.bukkit.configuration.MemoryConfigurationOptions;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import java.io.FileNotFoundException;
import java.io.File;
import java.util.Collection;
import java.util.LinkedList;
import org.yaml.snakeyaml.error.Mark;
import org.yaml.snakeyaml.nodes.Tag;
import java.util.Map;
import java.util.ArrayList;
import org.yaml.snakeyaml.nodes.ScalarNode;
import java.util.Iterator;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.AnchorNode;
import org.yaml.snakeyaml.nodes.NodeTuple;
import java.io.Reader;
import org.yaml.snakeyaml.comments.CommentLine;
import java.io.IOException;
import org.yaml.snakeyaml.error.YAMLException;
import org.bukkit.configuration.InvalidConfigurationException;
import java.io.InputStream;
import org.yaml.snakeyaml.reader.UnicodeReader;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.yaml.snakeyaml.nodes.MappingNode;
import java.io.Writer;
import org.yaml.snakeyaml.nodes.Node;
import java.io.StringWriter;
import java.util.List;
import org.yaml.snakeyaml.comments.CommentType;
import org.bukkit.configuration.ConfigurationSection;
import org.yaml.snakeyaml.representer.Representer;
import org.yaml.snakeyaml.constructor.BaseConstructor;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.DumperOptions;

public class YamlConfiguration extends FileConfiguration
{
    @Deprecated(since = "1.18.1")
    protected static final String COMMENT_PREFIX = "# ";
    @Deprecated(since = "1.18.1")
    protected static final String BLANK_CONFIG = "{}\n";
    private final DumperOptions yamlDumperOptions;
    private final LoaderOptions yamlLoaderOptions;
    private final YamlConstructor constructor;
    private final YamlRepresenter representer;
    private final Yaml yaml;
    
    public YamlConfiguration() {
        (this.yamlDumperOptions = new DumperOptions()).setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        (this.yamlLoaderOptions = new LoaderOptions()).setMaxAliasesForCollections(Integer.MAX_VALUE);
        this.yamlLoaderOptions.setCodePointLimit(Integer.MAX_VALUE);
        this.yamlLoaderOptions.setNestingDepthLimit(100);
        this.constructor = new YamlConstructor(this.yamlLoaderOptions);
        (this.representer = new YamlRepresenter(this.yamlDumperOptions)).setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
        this.yaml = new Yaml((BaseConstructor)this.constructor, (Representer)this.representer, this.yamlDumperOptions, this.yamlLoaderOptions);
    }
    
    @NotNull
    @Override
    public String saveToString() {
        this.yamlDumperOptions.setIndent(this.options().indent());
        this.yamlDumperOptions.setWidth(this.options().width());
        this.yamlDumperOptions.setProcessComments(this.options().parseComments());
        final MappingNode node = this.toNodeTree(this);
        node.setBlockComments((List)this.getCommentLines(this.saveHeader(this.options().getHeader()), CommentType.BLOCK));
        node.setEndComments((List)this.getCommentLines(this.options().getFooter(), CommentType.BLOCK));
        final StringWriter writer = new StringWriter();
        if (node.getBlockComments().isEmpty() && node.getEndComments().isEmpty() && node.getValue().isEmpty()) {
            writer.write("");
        }
        else {
            if (node.getValue().isEmpty()) {
                node.setFlowStyle(DumperOptions.FlowStyle.FLOW);
            }
            this.yaml.serialize((Node)node, (Writer)writer);
        }
        return writer.toString();
    }
    
    @Override
    public void loadFromString(@NotNull final String contents) throws InvalidConfigurationException {
        Preconditions.checkArgument(contents != null, (Object)"Contents cannot be null");
        this.yamlLoaderOptions.setProcessComments(this.options().parseComments());
        this.yamlLoaderOptions.setCodePointLimit(this.options().codePointLimit());
        MappingNode node;
        try (final Reader reader = (Reader)new UnicodeReader((InputStream)new ByteArrayInputStream(contents.getBytes(StandardCharsets.UTF_8)))) {
            final Node rawNode = this.yaml.compose(reader);
            try {
                node = (MappingNode)rawNode;
            }
            catch (final ClassCastException e) {
                throw new InvalidConfigurationException("Top level is not a Map.");
            }
        }
        catch (final YAMLException | IOException | ClassCastException e2) {
            throw new InvalidConfigurationException(e2);
        }
        this.map.clear();
        if (node != null) {
            this.adjustNodeComments(node);
            this.options().setHeader(this.loadHeader(this.getCommentLines(node.getBlockComments())));
            this.options().setFooter(this.getCommentLines(node.getEndComments()));
            this.fromNodeTree(node, this);
        }
    }
    
    private void adjustNodeComments(final MappingNode node) {
        if (node.getBlockComments() == null && !node.getValue().isEmpty()) {
            final Node firstNode = node.getValue().get(0).getKeyNode();
            final List<CommentLine> lines = firstNode.getBlockComments();
            if (lines != null) {
                int index = -1;
                for (int i = 0; i < lines.size(); ++i) {
                    if (lines.get(i).getCommentType() == CommentType.BLANK_LINE) {
                        index = i;
                    }
                }
                if (index != -1) {
                    node.setBlockComments((List)lines.subList(0, index + 1));
                    firstNode.setBlockComments((List)lines.subList(index + 1, lines.size()));
                }
            }
        }
    }
    
    private void fromNodeTree(@NotNull final MappingNode input, @NotNull final ConfigurationSection section) {
        this.constructor.flattenMapping(input);
        for (final NodeTuple nodeTuple : input.getValue()) {
            final Node key = nodeTuple.getKeyNode();
            final String keyString = String.valueOf(this.constructor.construct(key));
            Node value;
            for (value = nodeTuple.getValueNode(); value instanceof AnchorNode; value = ((AnchorNode)value).getRealNode()) {}
            if (value instanceof MappingNode && !this.hasSerializedTypeKey((MappingNode)value)) {
                this.fromNodeTree((MappingNode)value, section.createSection(keyString));
            }
            else {
                section.set(keyString, this.constructor.construct(value));
            }
            section.setComments(keyString, this.getCommentLines(key.getBlockComments()));
            if (value instanceof MappingNode || value instanceof SequenceNode) {
                section.setInlineComments(keyString, this.getCommentLines(key.getInLineComments()));
            }
            else {
                section.setInlineComments(keyString, this.getCommentLines(value.getInLineComments()));
            }
        }
    }
    
    private boolean hasSerializedTypeKey(final MappingNode node) {
        for (final NodeTuple nodeTuple : node.getValue()) {
            final Node keyNode = nodeTuple.getKeyNode();
            if (!(keyNode instanceof ScalarNode)) {
                continue;
            }
            final String key = ((ScalarNode)keyNode).getValue();
            if (key.equals("==")) {
                return true;
            }
        }
        return false;
    }
    
    private MappingNode toNodeTree(@NotNull final ConfigurationSection section) {
        final List<NodeTuple> nodeTuples = new ArrayList<NodeTuple>();
        for (final Map.Entry<String, Object> entry : section.getValues(false).entrySet()) {
            final Node key = this.representer.represent((Object)entry.getKey());
            Node value;
            if (entry.getValue() instanceof ConfigurationSection) {
                value = (Node)this.toNodeTree(entry.getValue());
            }
            else {
                value = this.representer.represent(entry.getValue());
            }
            key.setBlockComments((List)this.getCommentLines(section.getComments(entry.getKey()), CommentType.BLOCK));
            if (value instanceof MappingNode || value instanceof SequenceNode) {
                key.setInLineComments((List)this.getCommentLines(section.getInlineComments(entry.getKey()), CommentType.IN_LINE));
            }
            else {
                value.setInLineComments((List)this.getCommentLines(section.getInlineComments(entry.getKey()), CommentType.IN_LINE));
            }
            nodeTuples.add(new NodeTuple(key, value));
        }
        return new MappingNode(Tag.MAP, (List)nodeTuples, DumperOptions.FlowStyle.BLOCK);
    }
    
    private List<String> getCommentLines(final List<CommentLine> comments) {
        final List<String> lines = new ArrayList<String>();
        if (comments != null) {
            for (final CommentLine comment : comments) {
                if (comment.getCommentType() == CommentType.BLANK_LINE) {
                    lines.add(null);
                }
                else {
                    String line = comment.getValue();
                    line = (line.startsWith(" ") ? line.substring(1) : line);
                    lines.add(line);
                }
            }
        }
        return lines;
    }
    
    private List<CommentLine> getCommentLines(final List<String> comments, final CommentType commentType) {
        final List<CommentLine> lines = new ArrayList<CommentLine>();
        for (final String comment : comments) {
            if (comment == null) {
                lines.add(new CommentLine((Mark)null, (Mark)null, "", CommentType.BLANK_LINE));
            }
            else {
                String line = comment;
                line = (line.isEmpty() ? line : (" " + line));
                lines.add(new CommentLine((Mark)null, (Mark)null, line, commentType));
            }
        }
        return lines;
    }
    
    private List<String> loadHeader(final List<String> header) {
        final LinkedList<String> list = new LinkedList<String>(header);
        if (!list.isEmpty()) {
            list.removeLast();
        }
        while (!list.isEmpty() && list.peek() == null) {
            list.remove();
        }
        return list;
    }
    
    private List<String> saveHeader(final List<String> header) {
        final LinkedList<String> list = new LinkedList<String>(header);
        if (!list.isEmpty()) {
            list.add(null);
        }
        return list;
    }
    
    @NotNull
    @Override
    public YamlConfigurationOptions options() {
        if (this.options == null) {
            this.options = new YamlConfigurationOptions(this);
        }
        return (YamlConfigurationOptions)this.options;
    }
    
    @NotNull
    public static YamlConfiguration loadConfiguration(@NotNull final File file) {
        Preconditions.checkArgument(file != null, (Object)"File cannot be null");
        final YamlConfiguration config = new YamlConfiguration();
        try {
            config.load(file);
        }
        catch (final FileNotFoundException ex3) {}
        catch (final IOException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Cannot load " + String.valueOf(file), (Throwable)ex);
        }
        catch (final InvalidConfigurationException ex2) {
            Bukkit.getLogger().log(Level.SEVERE, "Cannot load " + String.valueOf(file), (Throwable)ex2);
        }
        return config;
    }
    
    @NotNull
    public static YamlConfiguration loadConfiguration(@NotNull final Reader reader) {
        Preconditions.checkArgument(reader != null, (Object)"Stream cannot be null");
        final YamlConfiguration config = new YamlConfiguration();
        try {
            config.load(reader);
        }
        catch (final IOException ex) {
            Bukkit.getLogger().log(Level.SEVERE, "Cannot load configuration from stream", ex);
        }
        catch (final InvalidConfigurationException ex2) {
            Bukkit.getLogger().log(Level.SEVERE, "Cannot load configuration from stream", ex2);
        }
        return config;
    }
}
