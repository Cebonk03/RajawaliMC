// 
// Decompiled by Procyon v0.6.0
// 

package net.minecrell.terminalconsole;

import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.InputStream;
import org.jline.reader.UserInterruptException;
import org.jline.reader.EndOfFileException;
import org.jline.terminal.Terminal;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;

public abstract class SimpleTerminalConsole
{
    protected abstract boolean isRunning();
    
    protected abstract void runCommand(final String p0);
    
    protected abstract void shutdown();
    
    protected void processInput(final String input) {
        final String command = input.trim();
        if (!command.isEmpty()) {
            this.runCommand(command);
        }
    }
    
    protected LineReader buildReader(final LineReaderBuilder builder) {
        final LineReader reader = builder.build();
        reader.setOpt(LineReader.Option.DISABLE_EVENT_EXPANSION);
        reader.unsetOpt(LineReader.Option.INSERT_TAB);
        return reader;
    }
    
    public void start() {
        try {
            final Terminal terminal = TerminalConsoleAppender.getTerminal();
            if (terminal != null) {
                this.readCommands(terminal);
            }
            else {
                this.readCommands(System.in);
            }
        }
        catch (final IOException e) {
            LogManager.getLogger("TerminalConsole").error("Failed to read console input", e);
        }
    }
    
    private void readCommands(final Terminal terminal) {
        final LineReader reader = this.buildReader(LineReaderBuilder.builder().terminal(terminal));
        TerminalConsoleAppender.setReader(reader);
        try {
            while (this.isRunning()) {
                String line;
                try {
                    line = reader.readLine("> ");
                }
                catch (final EndOfFileException ignored) {
                    continue;
                }
                if (line == null) {
                    break;
                }
                this.processInput(line);
            }
        }
        catch (final UserInterruptException e) {
            this.shutdown();
        }
        finally {
            TerminalConsoleAppender.setReader(null);
        }
    }
    
    private void readCommands(final InputStream in) throws IOException {
        try (final BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            String line;
            while (this.isRunning() && (line = reader.readLine()) != null) {
                this.processInput(line);
            }
        }
    }
}
