package com.tsTech.practice.IMS_v2.common.advices;

import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/// //////////////////////////////////////////
//
// Name: Global Exception Handler
//
// Description:
//
// Version history:
//
// v1.1 || type : Change || Jun 24, 2026 || TaukirS (ER 1003 - validation and generalize response and error coding)
// v1.2 || type : Change || Dec 03, 2026 || TaukirS (ER 1025 - swagger integration for api docs)

/// /////////////////////////////////////////////

@RestControllerAdvice
public class GlobalResponseHandler implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        //Start Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
        /*
        => if api responses are from swagger openapi, then return false, because it will not alter the coming response
            True: for response where it should be of type ApiResponse
            False: if response shouldn't be altered.
         */
        if (returnType.getContainingClass().getName().startsWith("org.springdoc"))
            return false;
        else
            return true;
        //End Dec 03, 2026 TaukirS (ER 1025 - swagger integration for api docs)
    }

    @Override
    public @Nullable Object beforeBodyWrite(@Nullable Object body, MethodParameter returnType, MediaType selectedContentType, Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request, ServerHttpResponse response) {
        if (body instanceof ApiResponse<?>)
            return body;
        return new ApiResponse<>(body);
    }
}
