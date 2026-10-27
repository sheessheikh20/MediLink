package com.medilink.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "ThisIsASuperSecretKeyForMediLinkJWTTestingPurpose32BytesLong!");
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 3600000);
    }

    @Test
    void testGenerateAndValidateToken() {
        String token = jwtUtils.generateJwtToken("john.doe@medilink.com", "PATIENT");

        assertNotNull(token);
        assertTrue(jwtUtils.validateJwtToken(token));
    }

    @Test
    void testExtractEmailFromToken() {
        String token = jwtUtils.generateJwtToken("sarah.doc@medilink.com", "DOCTOR");

        String email = jwtUtils.getEmailFromJwtToken(token);

        assertEquals("sarah.doc@medilink.com", email);
    }

    @Test
    void testValidateInvalidToken() {
        assertFalse(jwtUtils.validateJwtToken("invalid.jwt.token"));
    }
}
