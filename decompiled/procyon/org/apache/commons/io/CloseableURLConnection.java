// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.io;

import java.security.Permission;
import java.io.OutputStream;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.net.URL;
import java.io.IOException;
import java.util.Objects;
import java.net.URI;
import java.net.URLConnection;

final class CloseableURLConnection extends URLConnection implements AutoCloseable
{
    private final URLConnection urlConnection;
    
    static CloseableURLConnection open(final URI uri) throws IOException {
        return open(Objects.requireNonNull(uri, "uri").toURL());
    }
    
    static CloseableURLConnection open(final URL url) throws IOException {
        return new CloseableURLConnection(url.openConnection());
    }
    
    CloseableURLConnection(final URLConnection urlConnection) {
        super(Objects.requireNonNull(urlConnection, "urlConnection").getURL());
        this.urlConnection = urlConnection;
    }
    
    @Override
    public void addRequestProperty(final String key, final String value) {
        this.urlConnection.addRequestProperty(key, value);
    }
    
    @Override
    public void close() {
        IOUtils.close(this.urlConnection);
    }
    
    @Override
    public void connect() throws IOException {
        this.urlConnection.connect();
    }
    
    @Override
    public boolean equals(final Object obj) {
        return this.urlConnection.equals(obj);
    }
    
    @Override
    public boolean getAllowUserInteraction() {
        return this.urlConnection.getAllowUserInteraction();
    }
    
    @Override
    public int getConnectTimeout() {
        return this.urlConnection.getConnectTimeout();
    }
    
    @Override
    public Object getContent() throws IOException {
        return this.urlConnection.getContent();
    }
    
    @Override
    public Object getContent(final Class[] classes) throws IOException {
        return this.urlConnection.getContent(classes);
    }
    
    @Override
    public String getContentEncoding() {
        return this.urlConnection.getContentEncoding();
    }
    
    @Override
    public int getContentLength() {
        return this.urlConnection.getContentLength();
    }
    
    @Override
    public long getContentLengthLong() {
        return this.urlConnection.getContentLengthLong();
    }
    
    @Override
    public String getContentType() {
        return this.urlConnection.getContentType();
    }
    
    @Override
    public long getDate() {
        return this.urlConnection.getDate();
    }
    
    @Override
    public boolean getDefaultUseCaches() {
        return this.urlConnection.getDefaultUseCaches();
    }
    
    @Override
    public boolean getDoInput() {
        return this.urlConnection.getDoInput();
    }
    
    @Override
    public boolean getDoOutput() {
        return this.urlConnection.getDoOutput();
    }
    
    @Override
    public long getExpiration() {
        return this.urlConnection.getExpiration();
    }
    
    @Override
    public String getHeaderField(final int n) {
        return this.urlConnection.getHeaderField(n);
    }
    
    @Override
    public String getHeaderField(final String name) {
        return this.urlConnection.getHeaderField(name);
    }
    
    @Override
    public long getHeaderFieldDate(final String name, final long Default) {
        return this.urlConnection.getHeaderFieldDate(name, Default);
    }
    
    @Override
    public int getHeaderFieldInt(final String name, final int Default) {
        return this.urlConnection.getHeaderFieldInt(name, Default);
    }
    
    @Override
    public String getHeaderFieldKey(final int n) {
        return this.urlConnection.getHeaderFieldKey(n);
    }
    
    @Override
    public long getHeaderFieldLong(final String name, final long Default) {
        return this.urlConnection.getHeaderFieldLong(name, Default);
    }
    
    @Override
    public Map<String, List<String>> getHeaderFields() {
        return this.urlConnection.getHeaderFields();
    }
    
    @Override
    public long getIfModifiedSince() {
        return this.urlConnection.getIfModifiedSince();
    }
    
    @Override
    public InputStream getInputStream() throws IOException {
        return this.urlConnection.getInputStream();
    }
    
    @Override
    public long getLastModified() {
        return this.urlConnection.getLastModified();
    }
    
    @Override
    public OutputStream getOutputStream() throws IOException {
        return this.urlConnection.getOutputStream();
    }
    
    @Override
    public Permission getPermission() throws IOException {
        return this.urlConnection.getPermission();
    }
    
    @Override
    public int getReadTimeout() {
        return this.urlConnection.getReadTimeout();
    }
    
    @Override
    public Map<String, List<String>> getRequestProperties() {
        return this.urlConnection.getRequestProperties();
    }
    
    @Override
    public String getRequestProperty(final String key) {
        return this.urlConnection.getRequestProperty(key);
    }
    
    @Override
    public URL getURL() {
        return this.urlConnection.getURL();
    }
    
    @Override
    public boolean getUseCaches() {
        return this.urlConnection.getUseCaches();
    }
    
    @Override
    public int hashCode() {
        return this.urlConnection.hashCode();
    }
    
    @Override
    public void setAllowUserInteraction(final boolean allowUserInteraction) {
        this.urlConnection.setAllowUserInteraction(allowUserInteraction);
    }
    
    @Override
    public void setConnectTimeout(final int timeout) {
        this.urlConnection.setConnectTimeout(timeout);
    }
    
    @Override
    public void setDefaultUseCaches(final boolean defaultUseCaches) {
        this.urlConnection.setDefaultUseCaches(defaultUseCaches);
    }
    
    @Override
    public void setDoInput(final boolean doInput) {
        this.urlConnection.setDoInput(doInput);
    }
    
    @Override
    public void setDoOutput(final boolean doOutput) {
        this.urlConnection.setDoOutput(doOutput);
    }
    
    @Override
    public void setIfModifiedSince(final long ifModifiedSince) {
        this.urlConnection.setIfModifiedSince(ifModifiedSince);
    }
    
    @Override
    public void setReadTimeout(final int timeout) {
        this.urlConnection.setReadTimeout(timeout);
    }
    
    @Override
    public void setRequestProperty(final String key, final String value) {
        this.urlConnection.setRequestProperty(key, value);
    }
    
    @Override
    public void setUseCaches(final boolean useCaches) {
        this.urlConnection.setUseCaches(useCaches);
    }
    
    @Override
    public String toString() {
        return this.urlConnection.toString();
    }
}
