/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.help;

import com.google.common.base.Preconditions;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Collections2;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.MultipleCommandAlias;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.command.defaults.BukkitCommand;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import org.bukkit.craftbukkit.help.CommandAliasHelpTopic;
import org.bukkit.craftbukkit.help.HelpTopicAmendment;
import org.bukkit.craftbukkit.help.HelpYamlReader;
import org.bukkit.craftbukkit.help.MultipleCommandAliasHelpTopicFactory;
import org.bukkit.help.GenericCommandHelpTopic;
import org.bukkit.help.HelpMap;
import org.bukkit.help.HelpTopic;
import org.bukkit.help.HelpTopicComparator;
import org.bukkit.help.HelpTopicFactory;
import org.bukkit.help.IndexHelpTopic;

public class SimpleHelpMap
implements HelpMap {
    private HelpTopic defaultTopic;
    private final Map<String, HelpTopic> helpTopics = new TreeMap<String, HelpTopic>(HelpTopicComparator.topicNameComparatorInstance());
    private final Map<Class, HelpTopicFactory<Command>> topicFactoryMap = new HashMap<Class, HelpTopicFactory<Command>>();
    private final CraftServer server;
    private HelpYamlReader yaml;
    private static transient /* synthetic */ String YewKiYhtXZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SimpleHelpMap(CraftServer server) {
        this.server = server;
        this.yaml = new HelpYamlReader(server);
        Predicate<Object> indexFilter = Predicates.not(Predicates.instanceOf(CommandAliasHelpTopic.class));
        if (!this.yaml.commandTopicsInMasterIndex()) {
            indexFilter = Predicates.and(indexFilter, Predicates.not(new IsCommandTopicPredicate(this)));
        }
        this.defaultTopic = new IndexHelpTopic("Index", null, null, Collections2.filter(this.helpTopics.values(), indexFilter), "Use /help [n] to get page n of help.");
        this.registerHelpTopicFactory((Class)MultipleCommandAlias.class, (HelpTopicFactory)new MultipleCommandAliasHelpTopicFactory());
    }

    @Override
    public synchronized HelpTopic getHelpTopic(String topicName) {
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
    public synchronized void addTopic(HelpTopic topic) {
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
        for (HelpTopic topic : this.yaml.getGeneralTopics()) {
            this.addTopic(topic);
        }
        for (HelpTopic topic : this.yaml.getIndexTopics()) {
            if (topic.getName().equals("Default")) {
                this.defaultTopic = topic;
                continue;
            }
            this.addTopic(topic);
        }
    }

    public synchronized void initializeCommands() {
        HashSet<String> ignoredPlugins = new HashSet<String>(this.yaml.getIgnoredPlugins());
        if (ignoredPlugins.contains("All")) {
            return;
        }
        block0: for (Command command : this.server.getCommandMap().getCommands()) {
            if (this.commandInIgnoredPlugin(command, ignoredPlugins)) continue;
            for (Class clazz : this.topicFactoryMap.keySet()) {
                HelpTopic t;
                if (clazz.isAssignableFrom(command.getClass())) {
                    t = this.topicFactoryMap.get(clazz).createTopic(command);
                    if (t == null) continue block0;
                    this.addTopic(t);
                    continue block0;
                }
                if (!(command instanceof PluginCommand) || !clazz.isAssignableFrom(((PluginCommand)command).getExecutor().getClass())) continue;
                t = this.topicFactoryMap.get(clazz).createTopic(command);
                if (t == null) continue block0;
                this.addTopic(t);
                continue block0;
            }
            this.addTopic(new GenericCommandHelpTopic(command));
        }
        for (Command command : this.server.getCommandMap().getCommands()) {
            if (this.commandInIgnoredPlugin(command, ignoredPlugins)) continue;
            for (String string : command.getAliases()) {
                if (this.server.getCommandMap().getCommand(string) != command) continue;
                this.addTopic(new CommandAliasHelpTopic("/" + string, "/" + command.getLabel(), this));
            }
        }
        Collection<HelpTopic> filteredTopics = Collections2.filter(this.helpTopics.values(), Predicates.instanceOf(CommandAliasHelpTopic.class));
        if (!filteredTopics.isEmpty()) {
            this.addTopic(new IndexHelpTopic("Aliases", "Lists command aliases", null, filteredTopics));
        }
        HashMap<String, Set<HelpTopic>> pluginIndexes = new HashMap<String, Set<HelpTopic>>();
        this.fillPluginIndexes(pluginIndexes, this.server.getCommandMap().getCommands());
        for (Map.Entry entry : pluginIndexes.entrySet()) {
            this.addTopic(new IndexHelpTopic((String)entry.getKey(), "All commands for " + (String)entry.getKey(), null, (Collection)entry.getValue(), "Below is a list of all " + (String)entry.getKey() + " commands:"));
        }
        for (HelpTopicAmendment helpTopicAmendment : this.yaml.getTopicAmendments()) {
            if (!this.helpTopics.containsKey(helpTopicAmendment.getTopicName())) continue;
            this.helpTopics.get(helpTopicAmendment.getTopicName()).amendTopic(helpTopicAmendment.getShortText(), helpTopicAmendment.getFullText());
            if (helpTopicAmendment.getPermission() == null) continue;
            this.helpTopics.get(helpTopicAmendment.getTopicName()).amendCanSee(helpTopicAmendment.getPermission());
        }
    }

    private void fillPluginIndexes(Map<String, Set<HelpTopic>> pluginIndexes, Collection<? extends Command> commands) {
        for (Command command : commands) {
            HelpTopic topic;
            String pluginName = this.getCommandPluginName(command);
            if (pluginName == null || (topic = this.getHelpTopic("/" + command.getLabel())) == null) continue;
            if (!pluginIndexes.containsKey(pluginName)) {
                pluginIndexes.put(pluginName, new TreeSet<HelpTopic>(HelpTopicComparator.helpTopicComparatorInstance()));
            }
            pluginIndexes.get(pluginName).add(topic);
        }
    }

    private String getCommandPluginName(Command command) {
        if (command instanceof PluginIdentifiableCommand) {
            return ((PluginIdentifiableCommand)((Object)command)).getPlugin().getName();
        }
        if (command instanceof VanillaCommandWrapper) {
            VanillaCommandWrapper wrapper = (VanillaCommandWrapper)command;
            return wrapper.helpCommandNamespace;
        }
        if (command instanceof BukkitCommand) {
            return "Bukkit";
        }
        return null;
    }

    private boolean commandInIgnoredPlugin(Command command, Set<String> ignoredPlugins) {
        if (command instanceof BukkitCommand && ignoredPlugins.contains("Bukkit")) {
            return true;
        }
        return command instanceof PluginIdentifiableCommand && ignoredPlugins.contains(((PluginIdentifiableCommand)((Object)command)).getPlugin().getName());
    }

    public void registerHelpTopicFactory(Class commandClass, HelpTopicFactory factory) {
        Preconditions.checkArgument(Command.class.isAssignableFrom(commandClass) || CommandExecutor.class.isAssignableFrom(commandClass), "commandClass (%s) must implement either Command or CommandExecutor", (Object)commandClass.getName());
        this.topicFactoryMap.put(commandClass, factory);
    }

    private class IsCommandTopicPredicate
    implements Predicate<HelpTopic> {
        private static transient /* synthetic */ String eVaehDkKxI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private IsCommandTopicPredicate(SimpleHelpMap simpleHelpMap) {
        }

        @Override
        public boolean apply(HelpTopic topic) {
            return topic.getName().charAt(0) == '/';
        }
    }
}

