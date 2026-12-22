/*
 * Copyright The RESTEasy Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.resteasy.providers.jackson.patch;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;

/**
 * Tests the <a href="https://www.rfc-editor.org/rfc/rfc6902">RFC 6902</a> operations of {@link JacksonJsonPatch} without
 * a server.
 */
class JacksonJsonPatchTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void replaceRoot() {
        assertPatched("{\"b\": 2}",
                "{\"a\": 1}",
                "[{\"op\": \"replace\", \"path\": \"\", \"value\": {\"b\": 2}}]");
    }

    @Test
    void moveOntoItself() {
        assertPatched("{\"a\": 1}",
                "{\"a\": 1}",
                "[{\"op\": \"move\", \"from\": \"/a\", \"path\": \"/a\"}]");
    }

    @Test
    void moveRootOntoItself() {
        assertPatched("{\"a\": 1}",
                "{\"a\": 1}",
                "[{\"op\": \"move\", \"from\": \"\", \"path\": \"\"}]");
    }

    @Test
    void testNumbersAreNumericallyEqual() {
        assertPatched("{\"a\": 1}",
                "{\"a\": 1}",
                "[{\"op\": \"test\", \"path\": \"/a\", \"value\": 1.0}]");
    }

    @Test
    void testNestedNumbersAreNumericallyEqual() {
        assertPatched("{\"a\": {\"b\": [1]}}",
                "{\"a\": {\"b\": [1]}}",
                "[{\"op\": \"test\", \"path\": \"/a\", \"value\": {\"b\": [1.0]}}]");
    }

    @Test
    void testStringIsNotEqualToNumber() {
        final JacksonJsonPatch patch = patch("[{\"op\": \"test\", \"path\": \"/a\", \"value\": \"1\"}]");
        final JsonNode target = MAPPER.readTree("{\"a\": 1}");
        final WebApplicationException exception = Assertions.assertThrows(WebApplicationException.class,
                () -> patch.apply(target));
        Assertions.assertEquals(Response.Status.PRECONDITION_FAILED.getStatusCode(), exception.getResponse().getStatus());
    }

    private static void assertPatched(final String expected, final String target, final String patch) {
        Assertions.assertEquals(MAPPER.readTree(expected), patch(patch).apply(MAPPER.readTree(target)));
    }

    private static JacksonJsonPatch patch(final String patch) {
        return new JacksonJsonPatch((ArrayNode) MAPPER.readTree(patch));
    }
}
