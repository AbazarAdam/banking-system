package com.bankingsystem.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthRateLimitInterceptorTest {

    @Test
    void sixthLoginRequestFromSameIpIsRejected() throws Exception {
        AuthRateLimitInterceptor interceptor = new AuthRateLimitInterceptor();
        ReflectionTestUtils.setField(interceptor, "maxRequests", 5);
        ReflectionTestUtils.setField(interceptor, "windowSeconds", 60L);
        MockHttpServletRequest request = request("/api/auth/login");

        for (int attempt = 0; attempt < 5; attempt++) {
            assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
        }

        MockHttpServletResponse response = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(429, response.getStatus());
        assertTrue(response.getContentAsString().contains("Too Many Requests"));
    }

    @Test
    void nonAuthenticationEndpointIsNotRateLimited() throws Exception {
        AuthRateLimitInterceptor interceptor = new AuthRateLimitInterceptor();

        assertTrue(interceptor.preHandle(request("/api/users/1"),
                new MockHttpServletResponse(), new Object()));
    }

    private MockHttpServletRequest request(String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", uri);
        request.setRemoteAddr("192.0.2.10");
        return request;
    }
}
