package com.kbrag.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ApiKeyHasherTest {

    @Test
    void producesKnownSha256Hex() {
        assertThat(ApiKeyHasher.hash("abc"))
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }

    @Test
    void isDeterministicAndKeySensitive() {
        assertThat(ApiKeyHasher.hash("key-1")).isEqualTo(ApiKeyHasher.hash("key-1"));
        assertThat(ApiKeyHasher.hash("key-1")).isNotEqualTo(ApiKeyHasher.hash("key-2"));
        assertThat(ApiKeyHasher.hash("key-1")).hasSize(64);
    }
}
