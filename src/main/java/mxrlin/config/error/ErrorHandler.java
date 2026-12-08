package mxrlin.config.error;

import mxrlin.config.ConfigLoaderException;

import java.util.List;

public interface ErrorHandler {

    /**
     * true if abort
     */
    boolean handleErrors(List<Error> errors);

    ErrorHandler LOG_AND_ABORT = errors -> {
        for (Error error : errors) {
            System.err.println("Error {" + error.getCode() + "}: " + error.getMessage() +
                    (error.hasException() ? ", with exception message '" + error.getException().getMessage() + "'" : ""));
        }
        return false; // todo momentan continued es immer
    };

    ErrorHandler LOG_AND_CONTINUE = errors -> {
        for (Error error : errors) {
            System.err.println("Error {" + error.getCode() + "}: " + error.getMessage() +
                    (error.hasException() ? ", with exception message '" + error.getException().getMessage() + "'" : "") +
                    ", Continuing...");
        }
        return true;
    };

    ErrorHandler SILENT_ABORT = _ -> false;

    ErrorHandler THROW = errors -> {
        throw new ConfigLoaderException(new Result<>(errors));
    };

}
