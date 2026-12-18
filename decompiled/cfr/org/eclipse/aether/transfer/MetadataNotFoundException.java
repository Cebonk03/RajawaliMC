/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.transfer;

import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.repository.LocalRepository;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.transfer.MetadataTransferException;

public class MetadataNotFoundException
extends MetadataTransferException {
    private static transient /* synthetic */ String EBMpVsRzBE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MetadataNotFoundException(Metadata metadata, LocalRepository repository) {
        super(metadata, null, "Could not find metadata " + metadata + MetadataNotFoundException.getString(" in ", repository));
    }

    private static String getString(String prefix, LocalRepository repository) {
        if (repository == null) {
            return "";
        }
        return prefix + repository.getId() + " (" + repository.getBasedir() + ")";
    }

    public MetadataNotFoundException(Metadata metadata, RemoteRepository repository) {
        super(metadata, repository, "Could not find metadata " + metadata + MetadataNotFoundException.getString(" in ", repository));
    }

    public MetadataNotFoundException(Metadata metadata, RemoteRepository repository, String message) {
        super(metadata, repository, message);
    }

    public MetadataNotFoundException(Metadata metadata, RemoteRepository repository, String message, boolean fromCache) {
        super(metadata, repository, message, fromCache);
    }

    public MetadataNotFoundException(Metadata metadata, RemoteRepository repository, String message, Throwable cause) {
        super(metadata, repository, message, cause);
    }
}

