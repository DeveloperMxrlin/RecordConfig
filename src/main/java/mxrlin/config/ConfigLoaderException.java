package mxrlin.config;

import mxrlin.config.error.Result;

public class ConfigLoaderException extends RuntimeException {

    private Result<?> result;

    public ConfigLoaderException(Result<?> result) {
        this.result = result;
    }

    public Result<?> getResult() {
        return result;
    }
}
