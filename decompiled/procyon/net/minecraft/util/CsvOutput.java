// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringEscapeUtils;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.stream.Stream;
import java.io.IOException;
import java.util.List;
import java.io.Writer;

public class CsvOutput
{
    private static final String LINE_SEPARATOR = "\r\n";
    private static final String FIELD_SEPARATOR = ",";
    private final Writer output;
    private final int columnCount;
    
    CsvOutput(final Writer output, final List<String> firstRow) throws IOException {
        this.output = output;
        this.columnCount = firstRow.size();
        this.writeLine(firstRow.stream());
    }
    
    public static Builder builder() {
        return new Builder();
    }
    
    public void writeRow(final Object... data) throws IOException {
        if (data.length != this.columnCount) {
            throw new IllegalArgumentException("Invalid number of columns, expected " + this.columnCount + ", but got " + data.length);
        }
        this.writeLine(Stream.of(data));
    }
    
    private void writeLine(final Stream<?> data) throws IOException {
        this.output.write((String)data.map((Function<?, ?>)CsvOutput::getStringValue).collect((Collector<? super Object, ?, String>)Collectors.joining(",")) + "\r\n");
    }
    
    private static String getStringValue(final Object value) {
        return StringEscapeUtils.escapeCsv((value != null) ? value.toString() : "[null]");
    }
    
    public static class Builder
    {
        private final List<String> headers;
        
        public Builder() {
            this.headers = (List<String>)Lists.newArrayList();
        }
        
        public Builder addColumn(final String header) {
            this.headers.add(header);
            return this;
        }
        
        public CsvOutput build(final Writer output) throws IOException {
            return new CsvOutput(output, this.headers);
        }
    }
}
