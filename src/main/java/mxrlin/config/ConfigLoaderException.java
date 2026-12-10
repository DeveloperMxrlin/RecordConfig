package mxrlin.config;

import mxrlin.config.error.Error;

public class ConfigLoaderException extends RuntimeException {

    private Error error;

    public ConfigLoaderException(Error error) {
        this.error = error;
    }

    public Error getError() {
        return error;
    }

}
