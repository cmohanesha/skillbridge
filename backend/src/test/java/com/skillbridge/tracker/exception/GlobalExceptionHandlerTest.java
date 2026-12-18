package com.skillbridge.tracker.exception;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    @Test void handlesApiAndUnexpectedExceptions() {
        GlobalExceptionHandler handler=new GlobalExceptionHandler();
        MockHttpServletRequest request=new MockHttpServletRequest("GET","/api/test");
        var api=handler.handleApi(new ApiException(HttpStatus.CONFLICT,"Conflict"),request);
        assertEquals(HttpStatus.CONFLICT,api.getStatusCode());
        var unexpected=handler.handleUnexpected(new RuntimeException("failure"),request);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,unexpected.getStatusCode());
        assertEquals(HttpStatus.CONFLICT,api.getStatusCode());
    }
}
