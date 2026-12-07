package mxrlin.config.error;

public class Error {

    private final int code;
    private final String message;
    private final Exception exception;

    public Error(int code, String message) {
        this.code = code;
        this.message = message;
        this.exception = null;
    }

    public Error(int code, String message, Exception exception) {
        this.code = code;
        this.message = message;
        this.exception = exception;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public Exception getException() {
        return exception;
    }

    public boolean hasException(){
        return exception != null;
    }
}
