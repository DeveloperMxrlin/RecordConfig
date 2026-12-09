package mxrlin.config.error;

import mxrlin.config.ConfigLoaderException;

import java.util.List;

public interface ErrorHandler {

    /*
    false to continue
    true to abort
     */
    boolean handleErrors(Result<?> result);

    ErrorHandler LOG_AND_ABORT = result -> {
        for (Error error : result.getErrors()) {
            System.err.println("Error {" + error.getCode() + "}: " + error.getMessage() +
                    (error.hasException() ? ", with exception message '" + error.getException().getMessage() + "'" : ""));
        }
        return !result.hadErrors();
    };

    ErrorHandler LOG_AND_CONTINUE = result -> {
        for (Error error : result.getErrors()) {
            System.err.println("Error {" + error.getCode() + "}: " + error.getMessage() +
                    (error.hasException() ? ", with exception message '" + error.getException().getMessage() + "'" : ""));
        }
        return false;
    };

    ErrorHandler SILENT_ABORT = result -> !result.hadErrors();

    ErrorHandler THROW = result -> {
        throw new ConfigLoaderException(result);
    };

}
