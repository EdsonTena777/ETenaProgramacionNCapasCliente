//
package com.digis.com.ETenaProgramacionNCapasMaven.ML;

import java.util.List;

public class Result<T> {
    public boolean correct;
    public String errorMessage;
    public Exception ex;
    public T object; //devolver un registro
    public List<T>objects; //devolver mas de un registro
    
}
