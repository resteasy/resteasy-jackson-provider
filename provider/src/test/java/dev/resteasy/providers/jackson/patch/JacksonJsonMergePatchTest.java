/*
 * Copyright The RESTEasy Authors
 * SPDX-License-Identifier: Apache-2.0
 */

package dev.resteasy.providers.jackson.patch;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.ObjectMapper;

/**
 * Tests the <a href="https://www.rfc-editor.org/rfc/rfc7396">RFC 7396</a> merge rules of {@link JacksonJsonMergePatch}
 * without a server.
 */
class JacksonJsonMergePatchTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void nestedNullIsDroppedForNewField() {
        assertMerged("{\"a\": {\"b\": 1}}",
                "{}",
                "{\"a\": {\"b\": 1, \"c\": null}}");
    }

    @Test
    void nestedNullIsDroppedWhenReplacingValue() {
        assertMerged("{\"a\": {\"b\": 1}}",
                "{\"a\": \"text\"}",
                "{\"a\": {\"b\": 1, \"c\": null}}");
    }

    @Test
    void nullIsDroppedWhenTargetIsNotAnObject() {
        assertMerged("{\"a\": 1}",
                "[1, 2]",
                "{\"a\": 1, \"b\": null}");
    }

    private static void assertMerged(final String expected, final String target, final String patch) {
        Assertions.assertEquals(MAPPER.readTree(expected),
                new JacksonJsonMergePatch(MAPPER.readTree(patch)).apply(MAPPER.readTree(target)));
    }
}
