package com.xinyirun.fs.filemanager.exception;

public class StorageException extends RuntimeException {

    private static final long serialVersionUID = 5798822511041314320L;

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
