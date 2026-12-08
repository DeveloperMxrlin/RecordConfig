package mxrlin.config.error;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Result<T> {

    public static <T> Result<T> of(int code, String message){
        return new Result<>(new Error(code, message));
    }

    protected T result;
    protected final List<Error> errors;

    public Result(T result){
        this.result = result;
        this.errors = new ArrayList<>();
    }

    public Result(Error error){
        this.result = null;
        this.errors = Collections.singletonList(error);
    }

    public T getResult() {
        return result;
    }

    public Result<T> addError(Error error){
        this.errors.add(error);
        return this;
    }

    public List<Error> getErrors() {
        return errors;
    }

    public boolean hasResult(){
        return result != null;
    }

    public boolean hadErrors(){
        return !errors.isEmpty();
    }

    public Result<T> collectErrors(Result<?> result){
        errors.addAll(result.getErrors());
        return this;
    }

}
