// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.help;

import com.google.common.base.Preconditions;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.command.PluginIdentifiableCommand;
import java.util.TreeSet;
import java.util.Set;
import org.bukkit.help.GenericCommandHelpTopic;
import org.bukkit.command.PluginCommand;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Collection;
import org.bukkit.command.MultipleCommandAlias;
import org.bukkit.help.IndexHelpTopic;
import com.google.common.collect.Collections2;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.bukkit.Server;
import java.util.HashMap;
import java.util.Comparator;
import java.util.TreeMap;
import org.bukkit.help.HelpTopicComparator;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.command.Command;
import org.bukkit.help.HelpTopicFactory;
import java.util.Map;
import org.bukkit.help.HelpTopic;
import org.bukkit.help.HelpMap;

public class SimpleHelpMap implements HelpMap
{
    private HelpTopic defaultTopic;
    private final Map<String, HelpTopic> helpTopics;
    private final Map<Class, HelpTopicFactory<Command>> topicFactoryMap;
    private final CraftServer server;
    private HelpYamlReader yaml;
    
    public SimpleHelpMap(final CraftServer server) {
        this.helpTopics = new TreeMap<String, HelpTopic>(HelpTopicComparator.topicNameComparatorInstance());
        this.topicFactoryMap = new HashMap<Class, HelpTopicFactory<Command>>();
        this.server = server;
        this.yaml = new HelpYamlReader(server);
        Predicate<? super HelpTopic> indexFilter = Predicates.not(Predicates.instanceOf(CommandAliasHelpTopic.class));
        if (!this.yaml.commandTopicsInMasterIndex()) {
            indexFilter = Predicates.and(indexFilter, (Predicate<? super HelpTopic>)Predicates.not((Predicate<? super T>)new IsCommandTopicPredicate()));
        }
        this.defaultTopic = new IndexHelpTopic("Index", null, null, Collections2.filter(this.helpTopics.values(), indexFilter), "Use /help [n] to get page n of help.");
        this.registerHelpTopicFactory(MultipleCommandAlias.class, new MultipleCommandAliasHelpTopicFactory());
    }
    
    @Override
    public synchronized HelpTopic getHelpTopic(final String topicName) {
        if (topicName.isEmpty()) {
            return this.defaultTopic;
        }
        if (this.helpTopics.containsKey(topicName)) {
            return this.helpTopics.get(topicName);
        }
        return null;
    }
    
    @Override
    public Collection<HelpTopic> getHelpTopics() {
        return this.helpTopics.values();
    }
    
    @Override
    public synchronized void addTopic(final HelpTopic topic) {
        if (!this.helpTopics.containsKey(topic.getName())) {
            this.helpTopics.put(topic.getName(), topic);
        }
    }
    
    @Override
    public synchronized void clear() {
        this.helpTopics.clear();
    }
    
    @Override
    public List<String> getIgnoredPlugins() {
        return this.yaml.getIgnoredPlugins();
    }
    
    public synchronized void initializeGeneralTopics() {
        this.yaml = new HelpYamlReader(this.server);
        for (final HelpTopic topic : this.yaml.getGeneralTopics()) {
            this.addTopic(topic);
        }
        for (final HelpTopic topic : this.yaml.getIndexTopics()) {
            if (topic.getName().equals("Default")) {
                this.defaultTopic = topic;
            }
            else {
                this.addTopic(topic);
            }
        }
    }
    
    public synchronized void initializeCommands() {
        final Set<String> ignoredPlugins = new HashSet<String>(this.yaml.getIgnoredPlugins());
        if (ignoredPlugins.contains("All")) {
            return;
        }
    Label_0043:
        for (final Command command : this.server.getCommandMap().getCommands()) {
            if (this.commandInIgnoredPlugin(command, ignoredPlugins)) {
                continue;
            }
            for (final Class c : this.topicFactoryMap.keySet()) {
                if (c.isAssignableFrom(command.getClass())) {
                    final HelpTopic t = this.topicFactoryMap.get(c).createTopic(command);
                    if (t != null) {
                        this.addTopic(t);
                        continue Label_0043;
                    }
                    continue Label_0043;
                }
                else {
                    if (!(command instanceof PluginCommand) || !c.isAssignableFrom(((PluginCommand)command).getExecutor().getClass())) {
                        continue;
                    }
                    final HelpTopic t = this.topicFactoryMap.get(c).createTopic(command);
                    if (t != null) {
                        this.addTopic(t);
                        continue Label_0043;
                    }
                    continue Label_0043;
                }
            }
            this.addTopic(new GenericCommandHelpTopic(command));
        }
        for (Command command : this.server.getCommandMap().getCommands()) {
            if (this.commandInIgnoredPlugin(command, ignoredPlugins)) {
                continue;
            }
            for (String alias : command.getAliases()) {
                if (this.server.getCommandMap().getCommand(alias) == command) {
                    this.addTopic(new CommandAliasHelpTopic("/" + alias, "/" + command.getLabel(), (HelpMap)this));
                }
            }
        }
        final Collection<HelpTopic> filteredTopics = Collections2.filter(this.helpTopics.values(), Predicates.instanceOf(CommandAliasHelpTopic.class));
        if (!filteredTopics.isEmpty()) {
            this.addTopic(new IndexHelpTopic("Aliases", "Lists command aliases", null, filteredTopics));
        }
        final Map<String, Set<HelpTopic>> pluginIndexes = new HashMap<String, Set<HelpTopic>>();
        this.fillPluginIndexes(pluginIndexes, this.server.getCommandMap().getCommands());
        for (Map.Entry<String, Set<HelpTopic>> entry : pluginIndexes.entrySet()) {
            this.addTopic(new IndexHelpTopic((String)entry.getKey(), "All commands for " + (String)entry.getKey(), (String)null, (Collection<HelpTopic>)entry.getValue(), "Below is a list of all " + (String)entry.getKey() + " commands:"));
        }
        for (final HelpTopicAmendment amendment : this.yaml.getTopicAmendments()) {
            if (this.helpTopics.containsKey(amendment.getTopicName())) {
                this.helpTopics.get(amendment.getTopicName()).amendTopic(amendment.getShortText(), amendment.getFullText());
                if (amendment.getPermission() == null) {
                    continue;
                }
                this.helpTopics.get(amendment.getTopicName()).amendCanSee(amendment.getPermission());
            }
        }
    }
    
    private void fillPluginIndexes(final Map<String, Set<HelpTopic>> pluginIndexes, final Collection<? extends Command> commands) {
        for (Command command : commands) {
            final String pluginName = this.getCommandPluginName(command);
            if (pluginName != null) {
                final HelpTopic topic = this.getHelpTopic("/" + command.getLabel());
                if (topic == null) {
                    continue;
                }
                if (!pluginIndexes.containsKey(pluginName)) {
                    pluginIndexes.put(pluginName, new TreeSet<HelpTopic>(HelpTopicComparator.helpTopicComparatorInstance()));
                }
                pluginIndexes.get(pluginName).add(topic);
            }
        }
    }
    
    private String getCommandPluginName(final Command command) {
        if (command instanceof final PluginIdentifiableCommand pluginIdentifiableCommand) {
            return pluginIdentifiableCommand.getPlugin().getName();
        }
        if (command instanceof final VanillaCommandWrapper wrapper) {
            return wrapper.helpCommandNamespace;
        }
        if (command instanceof BukkitCommand) {
            return "Bukkit";
        }
        return null;
    }
    
    private boolean commandInIgnoredPlugin(final Command command, final Set<String> ignoredPlugins) {
        return (command instanceof BukkitCommand && ignoredPlugins.contains("Bukkit")) || (command instanceof PluginIdentifiableCommand && ignoredPlugins.contains(((PluginIdentifiableCommand)command).getPlugin().getName()));
    }
    
    @Override
    public void registerHelpTopicFactory(final Class commandClass, final HelpTopicFactory factory) {
        Preconditions.checkArgument(Command.class.isAssignableFrom(commandClass) || CommandExecutor.class.isAssignableFrom(commandClass), "commandClass (%s) must implement either Command or CommandExecutor", commandClass.getName());
        this.topicFactoryMap.put(commandClass, factory);
    }
    
    private class IsCommandTopicPredicate implements Predicate<HelpTopic>
    {
        private IsCommandTopicPredicate(final SimpleHelpMap simpleHelpMap) {
        }
        
        @Override
        public boolean apply(final HelpTopic topic) {
            return topic.getName().charAt(0) == '/';
        }
    }
}
