package com.sworzzey.storecatalog.serialization;

import java.io.IOException;

public class VersionTooNewException extends IOException {
    public VersionTooNewException(String message) {
        super(message);
    }
}
