// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import javax.xml.transform.Transformer;
import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.TransformerException;
import java.util.concurrent.TimeUnit;
import javax.xml.parsers.ParserConfigurationException;
import java.time.temporal.TemporalAccessor;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import org.w3c.dom.Node;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import com.google.common.base.Stopwatch;
import org.w3c.dom.Element;
import org.w3c.dom.Document;

public class JUnitLikeTestReporter implements TestReporter
{
    private final Document document;
    private final Element testSuite;
    private final Stopwatch stopwatch;
    private final File destination;
    
    public JUnitLikeTestReporter(final File destination) throws ParserConfigurationException {
        this.destination = destination;
        this.document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        this.testSuite = this.document.createElement("testsuite");
        final Element element = this.document.createElement("testsuite");
        element.appendChild(this.testSuite);
        this.document.appendChild(element);
        this.testSuite.setAttribute("timestamp", DateTimeFormatter.ISO_INSTANT.format(Instant.now()));
        this.stopwatch = Stopwatch.createStarted();
    }
    
    private Element createTestCase(final GameTestInfo testInfo, final String name) {
        final Element element = this.document.createElement("testcase");
        element.setAttribute("name", name);
        element.setAttribute("classname", testInfo.getStructure().toString());
        element.setAttribute("time", String.valueOf(testInfo.getRunTime() / 1000.0));
        this.testSuite.appendChild(element);
        return element;
    }
    
    @Override
    public void onTestFailed(final GameTestInfo testInfo) {
        final String string = testInfo.id().toString();
        final String message = testInfo.getError().getMessage();
        final Element element = this.document.createElement(testInfo.isRequired() ? "failure" : "skipped");
        element.setAttribute("message", "(" + testInfo.getTestBlockPos().toShortString() + ") " + message);
        final Element element2 = this.createTestCase(testInfo, string);
        element2.appendChild(element);
    }
    
    @Override
    public void onTestSuccess(final GameTestInfo testInfo) {
        final String string = testInfo.id().toString();
        this.createTestCase(testInfo, string);
    }
    
    @Override
    public void finish() {
        this.stopwatch.stop();
        this.testSuite.setAttribute("time", String.valueOf(this.stopwatch.elapsed(TimeUnit.MILLISECONDS) / 1000.0));
        try {
            this.save(this.destination);
        }
        catch (final TransformerException var2) {
            throw new Error("Couldn't save test report", var2);
        }
    }
    
    public void save(final File destination) throws TransformerException {
        final TransformerFactory instance = TransformerFactory.newInstance();
        final Transformer transformer = instance.newTransformer();
        final DOMSource domSource = new DOMSource(this.document);
        final StreamResult streamResult = new StreamResult(destination);
        transformer.transform(domSource, streamResult);
    }
}
