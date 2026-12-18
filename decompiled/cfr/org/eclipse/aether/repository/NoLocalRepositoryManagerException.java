/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.repository;

import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.repository.LocalRepository;

public class NoLocalRepositoryManagerException
extends RepositoryException {
    private final transient LocalRepository repository;
    private static transient /* synthetic */ String OfeGlCQspV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public NoLocalRepositoryManagerException(LocalRepository repository) {
        this(repository, NoLocalRepositoryManagerException.toMessage(repository));
    }

    public NoLocalRepositoryManagerException(LocalRepository repository, String message) {
        super(message);
        this.repository = repository;
    }

    public NoLocalRepositoryManagerException(LocalRepository repository, Throwable cause) {
        this(repository, NoLocalRepositoryManagerException.toMessage(repository), cause);
    }

    public NoLocalRepositoryManagerException(LocalRepository repository, String message, Throwable cause) {
        super(message, cause);
        this.repository = repository;
    }

    private static String toMessage(LocalRepository repository) {
        if (repository != null) {
            return "No manager available for local repository (" + repository.getBasedir().getAbsolutePath() + ") of type " + repository.getContentType();
        }
        return "No manager available for local repository";
    }

    public LocalRepository getRepository() {
        return this.repository;
    }
}

