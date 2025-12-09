package com.webapp.refermart.exception.exceptionResolver;

import org.springframework.stereotype.Service;

import static com.webapp.refermart.constant.BeanConstants.DEFAULT_EXCEPTION_RESOLVER;

@Service(value = DEFAULT_EXCEPTION_RESOLVER)
public class DefaultExceptionResolver implements ExceptionResolver {
}
