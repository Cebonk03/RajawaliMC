/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.transfer;

import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.repository.RemoteRepository;

public class NoRepositoryLayoutException
extends RepositoryException {
    private final transient RemoteRepository repository;
    private static transient /* synthetic */ String uzMxhGoQKx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public NoRepositoryLayoutException(RemoteRepository repository) {
        this(repository, NoRepositoryLayoutException.toMessage(repository));
    }

    public NoRepositoryLayoutException(RemoteRepository repository, String message) {
        super(message);
        this.repository = repository;
    }

    public NoRepositoryLayoutException(RemoteRepository repository, Throwable cause) {
        this(repository, NoRepositoryLayoutException.toMessage(repository), cause);
    }

    public NoRepositoryLayoutException(RemoteRepository repository, String message, Throwable cause) {
        super(message, cause);
        this.repository = repository;
    }

    private static String toMessage(RemoteRepository repository) {
        if (repository != null) {
            return "Unsupported repository layout " + repository.getContentType();
        }
        return "Unsupported repository layout";
    }

    public RemoteRepository getRepository() {
        return this.repository;
    }
}

