package org.example.errand.auth;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

class ErrorResponseWriterTest {

    @Test
    void write_shouldMap401ToHttp401() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        ErrorResponseWriter.write(response, 40101, "UNAUTHORIZED");
        Assertions.assertEquals(401, response.getStatus());
    }

    @Test
    void write_shouldMap409ToHttp409() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        ErrorResponseWriter.write(response, 40912, "DUPLICATE_REQUEST");
        Assertions.assertEquals(409, response.getStatus());
    }

    @Test
    void write_shouldMap500ToHttp500() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        ErrorResponseWriter.write(response, 50000, "INTERNAL_ERROR");
        Assertions.assertEquals(500, response.getStatus());
    }
}
