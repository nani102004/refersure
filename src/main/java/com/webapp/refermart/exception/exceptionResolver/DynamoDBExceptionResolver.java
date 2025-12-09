package com.webapp.refermart.exception.exceptionResolver;

import com.webapp.refermart.exception.DynamoDBOperationException;
import com.webapp.refermart.exception.ServiceException;
import org.springframework.stereotype.Service;

import static com.webapp.refermart.constant.BeanConstants.DYNAMO_DB_EXCEPTION_RESOLVER;

@Service(value = DYNAMO_DB_EXCEPTION_RESOLVER)
public class DynamoDBExceptionResolver implements ExceptionResolver {

    @Override
    public ServiceException resolveException(final String message, final Exception exception) {
        return new DynamoDBOperationException(message, exception);
    }

}
