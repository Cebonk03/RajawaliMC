// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.functions;

import net.minecraft.resources.Identifier;
import java.util.Iterator;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import net.minecraft.commands.execution.UnboundEntryAction;
import java.util.List;
import net.minecraft.commands.ExecutionCommandSource;

class FunctionBuilder<T extends ExecutionCommandSource<T>>
{
    private List<UnboundEntryAction<T>> plainEntries;
    private List<MacroFunction.Entry<T>> macroEntries;
    private final List<String> macroArguments;
    
    FunctionBuilder() {
        this.plainEntries = new ArrayList<UnboundEntryAction<T>>();
        this.macroArguments = new ArrayList<String>();
    }
    
    public void addCommand(final UnboundEntryAction<T> command) {
        if (this.macroEntries != null) {
            this.macroEntries.add(new MacroFunction.PlainTextEntry<T>(command));
        }
        else {
            this.plainEntries.add(command);
        }
    }
    
    private int getArgumentIndex(final String argument) {
        int index = this.macroArguments.indexOf(argument);
        if (index == -1) {
            index = this.macroArguments.size();
            this.macroArguments.add(argument);
        }
        return index;
    }
    
    private IntList convertToIndices(final List<String> arguments) {
        final IntArrayList list = new IntArrayList(arguments.size());
        for (final String string : arguments) {
            list.add(this.getArgumentIndex(string));
        }
        return list;
    }
    
    public void addMacro(final String name, final int lineNumber, final T compilationContext) {
        StringTemplate stringTemplate;
        try {
            stringTemplate = StringTemplate.fromString(name);
        }
        catch (final Exception var7) {
            throw new IllegalArgumentException("Can't parse function line " + lineNumber + ": '" + name, (Throwable)var7);
        }
        if (this.plainEntries != null) {
            this.macroEntries = new ArrayList<MacroFunction.Entry<T>>(this.plainEntries.size() + 1);
            for (final UnboundEntryAction<T> unboundEntryAction : this.plainEntries) {
                this.macroEntries.add(new MacroFunction.PlainTextEntry<T>(unboundEntryAction));
            }
            this.plainEntries = null;
        }
        this.macroEntries.add(new MacroFunction.MacroEntry<T>(stringTemplate, this.convertToIndices(stringTemplate.variables()), compilationContext));
    }
    
    public CommandFunction<T> build(final Identifier id) {
        return (CommandFunction<T>)((this.macroEntries != null) ? new MacroFunction<T>(id, (List<MacroFunction.Entry<ExecutionCommandSource>>)this.macroEntries, this.macroArguments) : new PlainTextFunction<T>(id, (List<UnboundEntryAction<Object>>)this.plainEntries));
    }
}
