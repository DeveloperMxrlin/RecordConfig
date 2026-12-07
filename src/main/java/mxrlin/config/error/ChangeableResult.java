package mxrlin.config.error;

public class ChangeableResult<T> extends Result<T>{

    public ChangeableResult(){
        super((T) null);
    }

    public void setResult(T result){
        this.result = result;
    }

}
