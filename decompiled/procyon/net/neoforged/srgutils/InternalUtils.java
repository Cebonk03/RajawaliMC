// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.srgutils;

import java.util.Deque;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Collections;
import java.io.Reader;
import java.io.LineNumberReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

class InternalUtils
{
    private static final List<String> ORDER;
    
    static IMappingFile load(final InputStream in) throws IOException {
        final INamedMappingFile named = loadNamed(in);
        return named.getMap(named.getNames().get(0), named.getNames().get(1));
    }
    
    static INamedMappingFile loadNamed(final InputStream in) throws IOException {
        final LineNumberReader reader = new LineNumberReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String firstLine;
        do {
            firstLine = reader.readLine();
            if (firstLine == null) {
                return IMappingBuilder.create(new String[0]).build();
            }
        } while (stripComment(firstLine).isEmpty());
        final String test = firstLine.split(" ")[0];
        if ("PK:".equals(test) || "CL:".equals(test) || "FD:".equals(test) || "MD:".equals(test)) {
            return loadSRG(firstLine, reader).build();
        }
        if (firstLine.contains(" -> ")) {
            return loadProguard(firstLine, reader).build();
        }
        if (firstLine.startsWith("v1\t")) {
            return loadTinyV1(firstLine, reader).build();
        }
        if (firstLine.startsWith("tiny\t")) {
            return loadTinyV2(firstLine, reader).build();
        }
        if (firstLine.startsWith("tsrg2 ")) {
            return loadTSrg2(firstLine, reader).build();
        }
        final List<String> list = new ArrayList<String>(Collections.singletonList(firstLine));
        list.addAll(filter(collectLines(reader)));
        return loadSlimSRG(list).build();
    }
    
    private static List<String> collectLines(final LineNumberReader reader) {
        return reader.lines().filter(l -> !l.isEmpty()).collect((Collector<? super String, ?, List<String>>)Collectors.toList());
    }
    
    private static List<String> filter(final List<String> lines) {
        return lines.stream().map((Function<? super Object, ?>)InternalUtils::stripComment).filter(l -> !l.isEmpty()).collect((Collector<? super Object, ?, List<String>>)Collectors.toList());
    }
    
    private static IMappingBuilder loadSRG(final String firstContentLine, final LineNumberReader reader) throws IOException {
        final IMappingBuilder ret = IMappingBuilder.create("left", "right");
        final Map<String, IMappingBuilder.IClass> classes = new HashMap<String, IMappingBuilder.IClass>();
        for (String line = firstContentLine; line != null; line = reader.readLine()) {
            if (!isEmptyOrCommentLine(line)) {
                final String[] pts = line.split(" ");
                final String s = pts[0];
                switch (s) {
                    case "PK:": {
                        ret.addPackage(pts[1], pts[2]);
                        break;
                    }
                    case "CL:": {
                        classes.put(pts[1], ret.addClass(pts[1], pts[2]));
                        break;
                    }
                    case "FD:": {
                        if (pts.length == 5) {
                            final String[] left = rsplit(pts[1], '/', 1);
                            final String[] right = rsplit(pts[3], '/', 1);
                            classes.computeIfAbsent(left[0], k -> ret.addClass(left[0], right[0])).field(left[1], right[1]).descriptor(pts[2]);
                            break;
                        }
                        final String[] left = rsplit(pts[1], '/', 1);
                        final String[] right = rsplit(pts[2], '/', 1);
                        classes.computeIfAbsent(left[0], k -> ret.addClass(left[0], right[0])).field(left[1], right[1]);
                        break;
                    }
                    case "MD:": {
                        final String[] left = rsplit(pts[1], '/', 1);
                        final String[] right = rsplit(pts[3], '/', 1);
                        classes.computeIfAbsent(left[0], k -> ret.addClass(left[0], right[0])).method(pts[2], left[1], right[1]);
                        break;
                    }
                    default: {
                        throw new IOException("Invalid SRG file, Unknown type: " + line);
                    }
                }
            }
        }
        return ret;
    }
    
    private static IMappingBuilder loadProguard(final String firstContentLine, final LineNumberReader reader) throws IOException {
        final IMappingBuilder ret = IMappingBuilder.create("left", "right");
        IMappingBuilder.IClass cls = null;
        for (String line = firstContentLine; line != null; line = reader.readLine()) {
            if (!isEmptyOrCommentLine(line)) {
                line = line.replace('.', '/');
                if (!line.startsWith("    ") && line.endsWith(":")) {
                    final String[] pts = line.replace('.', '/').split(" -> ");
                    cls = ret.addClass(pts[0], pts[1].substring(0, pts[1].length() - 1));
                }
                else if (line.contains("(") && line.contains(")")) {
                    if (cls == null) {
                        throw proguardException("missing class", line, reader.getLineNumber());
                    }
                    line = line.trim();
                    int start = 0;
                    int end = 0;
                    if (line.indexOf(58) != -1) {
                        final int i = line.indexOf(58);
                        final int j = line.indexOf(58, i + 1);
                        start = Integer.parseInt(line.substring(0, i));
                        end = Integer.parseInt(line.substring(i + 1, j));
                        line = line.substring(j + 1);
                    }
                    final String obf = line.split(" -> ")[1];
                    final String _ret = toDesc(line.split(" ")[0]);
                    final String name = line.substring(line.indexOf(32) + 1, line.indexOf(40));
                    final String[] args = line.substring(line.indexOf(40) + 1, line.indexOf(41)).split(",");
                    final StringBuffer desc = new StringBuffer();
                    desc.append('(');
                    for (final String arg : args) {
                        if (arg.isEmpty()) {
                            break;
                        }
                        desc.append(toDesc(arg));
                    }
                    desc.append(')').append(_ret);
                    final IMappingBuilder.IMethod mtd = cls.method(desc.toString(), name, obf);
                    if (start != 0) {
                        mtd.meta("start_line", Integer.toString(start));
                    }
                    if (end != 0) {
                        mtd.meta("end_line", Integer.toString(end));
                    }
                }
                else {
                    if (cls == null) {
                        throw proguardException("missing class", line, reader.getLineNumber());
                    }
                    final String[] pts = line.trim().split(" ");
                    cls.field(pts[1], pts[3]).descriptor(toDesc(pts[0]));
                }
            }
        }
        return ret;
    }
    
    private static IOException proguardException(final String reason, final String line, final int lineNum) {
        return new IOException("Invalid ProGuard line (#" + lineNum + "), " + reason + ": " + line);
    }
    
    private static IMappingBuilder loadSlimSRG(final List<String> lines) throws IOException {
        final IMappingBuilder ret = IMappingBuilder.create("left", "right");
        final Map<String, IMappingBuilder.IClass> classes = new HashMap<String, IMappingBuilder.IClass>();
        String[] pts = null;
        lines.stream().filter(l -> l.charAt(0) != '\t').map(l -> l.split(" ")).filter(pts -> pts.length == 2).forEach(pts -> {
            if (pts[0].endsWith("/")) {
                ret.addPackage(pts[0].substring(0, pts[0].length() - 1), pts[1].substring(0, pts[1].length() - 1));
            }
            else {
                classes.put(pts[0], ret.addClass(pts[0], pts[1]));
            }
            return;
        });
        IMappingBuilder.IClass cls = null;
        for (final String line : lines) {
            pts = line.split(" ");
            if (pts[0].charAt(0) == '\t') {
                if (cls == null) {
                    throw new IOException("Invalid TSRG line, missing class: " + line);
                }
                pts[0] = pts[0].substring(1);
                if (pts.length == 2) {
                    cls.field(pts[0], pts[1]);
                }
                else {
                    if (pts.length != 3) {
                        throw new IOException("Invalid TSRG line, to many parts: " + line);
                    }
                    cls.method(pts[1], pts[0], pts[2]);
                }
            }
            else if (pts.length == 2) {
                if (pts[0].endsWith("/")) {
                    continue;
                }
                cls = classes.get(pts[0]);
            }
            else if (pts.length == 3) {
                classes.computeIfAbsent(pts[0], k -> ret.addClass(k, k)).field(pts[1], pts[2]);
            }
            else {
                if (pts.length != 4) {
                    throw new IOException("Invalid CSRG line, to many parts: " + line);
                }
                classes.computeIfAbsent(pts[0], k -> ret.addClass(k, k)).method(pts[2], pts[1], pts[3]);
            }
        }
        return ret;
    }
    
    private static IMappingBuilder loadTSrg2(final String headerLine, final LineNumberReader reader) throws IOException {
        final String[] header = headerLine.split(" ");
        if (header.length < 3) {
            throw new IOException("Invalid TSrg v2 Header: " + headerLine);
        }
        final IMappingBuilder ret = IMappingBuilder.create((String[])Arrays.copyOfRange(header, 1, header.length));
        final int nameCount = header.length - 1;
        IMappingBuilder.IClass cls = null;
        IMappingBuilder.IMethod mtd = null;
        for (String line = reader.readLine(); line != null; line = reader.readLine()) {
            if (!isEmptyOrCommentLine(line)) {
                if (line.length() < 2) {
                    throw tSrg2Exception("too short", line, reader.getLineNumber());
                }
                final String[] pts = line.split(" ");
                if (line.charAt(0) != '\t') {
                    if (pts.length != nameCount) {
                        throw tSrg2Exception("namespace count mismatch", line, reader.getLineNumber());
                    }
                    if (pts[0].charAt(pts[0].length() - 1) == '/') {
                        for (int x = 0; x < pts.length; ++x) {
                            pts[x] = pts[x].substring(0, pts[x].length() - 1);
                        }
                        ret.addPackage(pts);
                        cls = null;
                    }
                    else {
                        cls = ret.addClass(pts);
                    }
                    mtd = null;
                }
                else if (line.charAt(1) == '\t') {
                    if (mtd == null) {
                        throw tSrg2Exception("missing method", line, reader.getLineNumber());
                    }
                    pts[0] = pts[0].substring(2);
                    if (pts.length == 1 && pts[0].equals("static")) {
                        mtd.meta("is_static", "true");
                    }
                    else {
                        if (pts.length != nameCount + 1) {
                            throw tSrg2Exception("too many parts", line, reader.getLineNumber());
                        }
                        mtd.parameter(Integer.parseInt(pts[0]), (String[])Arrays.copyOfRange(pts, 1, pts.length));
                    }
                }
                else {
                    if (cls == null) {
                        throw tSrg2Exception("missing class", line, reader.getLineNumber());
                    }
                    pts[0] = pts[0].substring(1);
                    if (pts.length == nameCount) {
                        cls.field(pts);
                    }
                    else {
                        if (pts.length != 1 + nameCount) {
                            throw tSrg2Exception("too many parts", line, reader.getLineNumber());
                        }
                        swapFirst(pts);
                        if (pts[0].charAt(0) == '(') {
                            mtd = cls.method(pts[0], (String[])Arrays.copyOfRange(pts, 1, pts.length));
                        }
                        else {
                            mtd = null;
                            cls.field((String[])Arrays.copyOfRange(pts, 1, pts.length)).descriptor(pts[0]);
                        }
                    }
                }
            }
        }
        return ret;
    }
    
    private static boolean isEmptyOrCommentLine(final String line) {
        return line.isEmpty() || stripComment(line).isEmpty();
    }
    
    private static IOException tSrg2Exception(final String reason, final String line, final int lineNum) {
        return new IOException("Invalid TSRG v2 line (#" + lineNum + "), " + reason + ": " + line);
    }
    
    private static IMappingBuilder loadTinyV1(final String headerLine, final LineNumberReader reader) throws IOException {
        final String[] header = headerLine.split("\t");
        if (header.length < 3) {
            throw new IOException("Invalid Tiny v1 Header: " + headerLine);
        }
        final IMappingBuilder ret = IMappingBuilder.create((String[])Arrays.copyOfRange(header, 1, header.length));
        final Map<String, IMappingBuilder.IClass> classes = new HashMap<String, IMappingBuilder.IClass>();
        final int nameCount = header.length - 1;
        for (String read = reader.readLine(); read != null; read = reader.readLine()) {
            if (!isEmptyOrCommentLine(read)) {
                final String[] line = read.split("\t");
                final String s = line[0];
                switch (s) {
                    case "CLASS": {
                        if (line.length != nameCount + 1) {
                            throw new IOException("Invalid Tiny v1 line: #" + reader.getLineNumber() + ": " + read);
                        }
                        classes.put(line[1], ret.addClass((String[])Arrays.copyOfRange(line, 1, line.length)));
                        break;
                    }
                    case "FIELD": {
                        if (line.length != nameCount + 3) {
                            throw new IOException("Invalid Tiny v1 line: #" + reader.getLineNumber() + ": " + read);
                        }
                        classes.computeIfAbsent(line[1], k -> ret.addClass(duplicate(k, nameCount))).field((String[])Arrays.copyOfRange(line, 3, line.length)).descriptor(line[2]);
                        break;
                    }
                    case "METHOD": {
                        if (line.length != nameCount + 3) {
                            throw new IOException("Invalid Tiny v1 line: #" + reader.getLineNumber() + ": " + read);
                        }
                        classes.computeIfAbsent(line[1], k -> ret.addClass(duplicate(k, nameCount))).method(line[2], (String[])Arrays.copyOfRange(line, 3, line.length));
                        break;
                    }
                    default: {
                        throw new IOException("Invalid Tiny v1 line: #" + reader.getLineNumber() + ": " + read);
                    }
                }
            }
        }
        return ret;
    }
    
    private static IMappingBuilder loadTinyV2(final String headerLine, final LineNumberReader reader) throws IOException {
        final String[] header = headerLine.split("\t");
        if (header.length < 5) {
            throw new IOException("Invalid Tiny v2 Header: " + headerLine);
        }
        try {
            final int major = Integer.parseInt(header[1]);
            final int minor = Integer.parseInt(header[2]);
            if (major != 2 || minor != 0) {
                throw new IOException("Unsupported Tiny v2 version: " + headerLine);
            }
        }
        catch (final NumberFormatException e) {
            throw new IOException("Invalid Tiny v2 Header: " + headerLine);
        }
        final IMappingBuilder ret = IMappingBuilder.create((String[])Arrays.copyOfRange(header, 3, header.length));
        final int nameCount = header.length - 3;
        boolean escaped = false;
        final Map<String, String> properties = new HashMap<String, String>();
        boolean doneReadingProperties = false;
        final Deque<TinyV2State> stack = new ArrayDeque<TinyV2State>();
        IMappingBuilder.IClass cls = null;
        IMappingBuilder.IField field = null;
        IMappingBuilder.IMethod method = null;
        IMappingBuilder.IParameter param = null;
        while (true) {
            String line = reader.readLine();
            if (line == null) {
                return ret;
            }
            if (!doneReadingProperties) {
                final String[] splitLine = line.split("\t");
                if (splitLine[0].isEmpty()) {
                    properties.put(splitLine[1], (splitLine.length < 3) ? null : (escaped ? unescapeTinyString(splitLine[2]) : splitLine[2]));
                    if ("escaped-names".equals(splitLine[1])) {
                        escaped = true;
                        continue;
                    }
                    continue;
                }
                else {
                    doneReadingProperties = true;
                }
            }
            int newdepth;
            for (newdepth = 0; line.charAt(newdepth) == '\t'; ++newdepth) {}
            if (newdepth != 0) {
                line = line.substring(newdepth);
            }
            if (newdepth != stack.size()) {
                while (stack.size() != newdepth) {
                    switch (stack.pop()) {
                        case CLASS: {
                            cls = null;
                            continue;
                        }
                        case FIELD: {
                            field = null;
                            continue;
                        }
                        case METHOD: {
                            method = null;
                            continue;
                        }
                        case PARAMETER: {
                            param = null;
                            continue;
                        }
                        default: {
                            continue;
                        }
                    }
                }
            }
            final String[] parts = line.split("\t");
            if (escaped) {
                for (int y = 1; y < parts.length; ++y) {
                    parts[y] = unescapeTinyString(parts[y]);
                }
            }
            final String s = parts[0];
            switch (s) {
                case "c": {
                    if (stack.size() != 0) {
                        final String comment = unescapeTinyString(parts[1]);
                        switch (stack.peek()) {
                            case CLASS: {
                                if (cls == null) {
                                    throw tiny2Exception(reader.getLineNumber(), line);
                                }
                                cls.meta("comment", comment);
                                continue;
                            }
                            case FIELD: {
                                if (field == null) {
                                    throw tiny2Exception(reader.getLineNumber(), line);
                                }
                                field.meta("comment", comment);
                                continue;
                            }
                            case METHOD: {
                                if (method == null) {
                                    throw tiny2Exception(reader.getLineNumber(), line);
                                }
                                method.meta("comment", comment);
                                continue;
                            }
                            case PARAMETER: {
                                if (param == null) {
                                    throw tiny2Exception(reader.getLineNumber(), line);
                                }
                                param.meta("comment", comment);
                                continue;
                            }
                            default: {
                                throw tiny2Exception(reader.getLineNumber(), line);
                            }
                        }
                        continue;
                    }
                    if (parts.length != nameCount + 1) {
                        throw tiny2Exception(reader.getLineNumber(), line);
                    }
                    cls = ret.addClass((String[])Arrays.copyOfRange(parts, 1, parts.length));
                    stack.push(TinyV2State.CLASS);
                    continue;
                }
                case "f": {
                    if (parts.length != nameCount + 2 || stack.peek() != TinyV2State.CLASS) {
                        throw tiny2Exception(reader.getLineNumber(), line);
                    }
                    field = cls.field((String[])Arrays.copyOfRange(parts, 2, parts.length)).descriptor(parts[1]);
                    stack.push(TinyV2State.FIELD);
                    continue;
                }
                case "m": {
                    if (parts.length != nameCount + 2 || stack.peek() != TinyV2State.CLASS) {
                        throw tiny2Exception(reader.getLineNumber(), line);
                    }
                    method = cls.method(parts[1], (String[])Arrays.copyOfRange(parts, 2, parts.length));
                    stack.push(TinyV2State.METHOD);
                    continue;
                }
                case "p": {
                    if (parts.length != nameCount + 2 || stack.peek() != TinyV2State.METHOD) {
                        throw tiny2Exception(reader.getLineNumber(), line);
                    }
                    param = method.parameter(Integer.parseInt(parts[1]), (String[])Arrays.copyOfRange(parts, 2, parts.length));
                    stack.push(TinyV2State.PARAMETER);
                    continue;
                }
                case "v": {
                    continue;
                }
                default: {
                    throw tiny2Exception(reader.getLineNumber(), line);
                }
            }
        }
    }
    
    private static IOException tiny2Exception(final int line, final String data) {
        return new IOException("Invalid Tiny v2 line: #" + line + ": " + data);
    }
    
    private static String unescapeTinyString(final String value) {
        return value.replace("\\\\", "\\").replace("\\n", "\n").replace("\\r", "\r").replace("\\t", "\t").replace("\\0", "\u0000");
    }
    
    static String escapeTinyString(final String value) {
        return value.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t").replace("\u0000", "\\0");
    }
    
    static String toDesc(final String type) {
        if (type.endsWith("[]")) {
            return "[" + toDesc(type.substring(0, type.length() - 2));
        }
        if (type.equals("int")) {
            return "I";
        }
        if (type.equals("void")) {
            return "V";
        }
        if (type.equals("boolean")) {
            return "Z";
        }
        if (type.equals("byte")) {
            return "B";
        }
        if (type.equals("char")) {
            return "C";
        }
        if (type.equals("short")) {
            return "S";
        }
        if (type.equals("double")) {
            return "D";
        }
        if (type.equals("float")) {
            return "F";
        }
        if (type.equals("long")) {
            return "J";
        }
        if (type.contains("/")) {
            return "L" + type + ";";
        }
        throw new RuntimeException("Invalid toDesc input: " + type);
    }
    
    static String toSource(final String desc) {
        final char first = desc.charAt(0);
        switch (first) {
            case 'I': {
                return "int";
            }
            case 'V': {
                return "void";
            }
            case 'Z': {
                return "boolean";
            }
            case 'B': {
                return "byte";
            }
            case 'C': {
                return "char";
            }
            case 'S': {
                return "short";
            }
            case 'D': {
                return "double";
            }
            case 'F': {
                return "float";
            }
            case 'J': {
                return "long";
            }
            case '[': {
                return toSource(desc.substring(1)) + "[]";
            }
            case 'L': {
                return desc.substring(1, desc.length() - 1).replace('/', '.');
            }
            default: {
                throw new IllegalArgumentException("Unknown descriptor: " + desc);
            }
        }
    }
    
    static String toSource(final String name, final String desc) {
        final StringBuilder buf = new StringBuilder();
        final int endParams = desc.lastIndexOf(41);
        final String ret = desc.substring(endParams + 1);
        buf.append(toSource(ret)).append(' ').append(name).append('(');
        int idx = 1;
        while (idx < endParams) {
            int array = 0;
            char c = desc.charAt(idx);
            if (c == '[') {
                while (desc.charAt(idx) == '[') {
                    ++array;
                    ++idx;
                }
                c = desc.charAt(idx);
            }
            if (c == 'L') {
                final int end = desc.indexOf(59, idx);
                buf.append(toSource(desc.substring(idx, end + 1)));
                idx = end;
            }
            else {
                buf.append(toSource(c + ""));
            }
            while (array-- > 0) {
                buf.append("[]");
            }
            if (++idx < endParams) {
                buf.append(',');
            }
        }
        buf.append(')');
        return buf.toString();
    }
    
    private static String[] rsplit(String str, final char chr, int count) {
        final List<String> pts = new ArrayList<String>();
        int idx;
        while ((idx = str.lastIndexOf(chr)) != -1 && count > 0) {
            pts.add(str.substring(idx + 1));
            str = str.substring(0, idx);
            --count;
        }
        pts.add(str);
        Collections.reverse(pts);
        return pts.toArray(new String[pts.size()]);
    }
    
    public static int compareLines(final String o1, final String o2) {
        final String[] pt1 = o1.split(" ");
        final String[] pt2 = o2.split(" ");
        if (!pt1[0].equals(pt2[0])) {
            return InternalUtils.ORDER.indexOf(pt1[0]) - InternalUtils.ORDER.lastIndexOf(pt2[0]);
        }
        if ("PK:".equals(pt1[0])) {
            return o1.compareTo(o2);
        }
        if ("CL:".equals(pt1[0])) {
            return compareCls(pt1[1], pt2[1]);
        }
        if (!"FD:".equals(pt1[0]) && !"MD:".equals(pt1[0])) {
            return o1.compareTo(o2);
        }
        final String[][] y = { { pt1[1].substring(0, pt1[1].lastIndexOf(47)), pt1[1].substring(pt1[1].lastIndexOf(47) + 1) }, { pt2[1].substring(0, pt2[1].lastIndexOf(47)), pt2[1].substring(pt2[1].lastIndexOf(47) + 1) } };
        final int ret = compareCls(y[0][0], y[1][0]);
        if (ret != 0) {
            return ret;
        }
        return y[0][1].compareTo(y[1][1]);
    }
    
    public static int compareCls(final String cls1, final String cls2) {
        if (cls1.indexOf(47) > 0 && cls2.indexOf(47) > 0) {
            return cls1.compareTo(cls2);
        }
        final String[][] t = { cls1.split("\\$"), cls2.split("\\$") };
        final int max = Math.min(t[0].length, t[1].length);
        int i = 0;
        while (i < max) {
            if (!t[0][i].equals(t[1][i])) {
                if (t[0][i].length() != t[1][i].length()) {
                    return t[0][i].length() - t[1][i].length();
                }
                return t[0][i].compareTo(t[1][i]);
            }
            else {
                ++i;
            }
        }
        return Integer.compare(t[0].length, t[1].length);
    }
    
    public static String stripComment(String str) {
        final int idx = str.indexOf(35);
        if (idx == 0) {
            return "";
        }
        if (idx != -1) {
            str = str.substring(0, idx - 1);
        }
        int end;
        for (end = str.length(); end > 1 && str.charAt(end - 1) == ' '; --end) {}
        return (end == 0) ? "" : str.substring(0, end);
    }
    
    private static void swapFirst(final String[] values) {
        final String tmp = values[0];
        values[0] = values[1];
        values[1] = tmp;
    }
    
    private static String[] duplicate(final String value, final int count) {
        final String[] ret = new String[count];
        Arrays.fill(ret, value);
        return ret;
    }
    
    static void writeMeta(final IMappingFile.Format format, final List<String> lines, final Element element, final Map<String, String> meta) {
        int indent = 0;
        switch (element) {
            case PACKAGE:
            case CLASS: {
                indent = 1;
                break;
            }
            case FIELD:
            case METHOD: {
                indent = 2;
                break;
            }
            case PARAMETER: {
                indent = 3;
                break;
            }
        }
        switch (format) {
            case TINY: {
                final String comment = meta.get("comment");
                if (comment != null) {
                    final char[] prefix = new char[indent];
                    Arrays.fill(prefix, '\t');
                    lines.add(new String(prefix) + "c\t" + escapeTinyString(comment));
                    break;
                }
                break;
            }
            case TSRG2: {
                if (meta.containsKey("is_static")) {
                    final char[] prefix = new char[indent];
                    Arrays.fill(prefix, '\t');
                    lines.add(new String(prefix) + "static");
                    break;
                }
                break;
            }
        }
    }
    
    static {
        ORDER = Arrays.asList("PK:", "CL:", "FD:", "MD:");
    }
    
    enum TinyV2State
    {
        ROOT, 
        CLASS, 
        FIELD, 
        METHOD, 
        PARAMETER;
    }
    
    enum Element
    {
        PACKAGE, 
        CLASS, 
        FIELD, 
        METHOD, 
        PARAMETER;
    }
}
