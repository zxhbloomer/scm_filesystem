package com.xinyirun.fs.filemanager.exception;

public class StorageFileNotFoundException extends StorageException {

    private static final long serialVersionUID = -1179840389283547497L;

    public StorageFileNotFoundException(String message) {
        super(message);
    }

    public StorageFileNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}