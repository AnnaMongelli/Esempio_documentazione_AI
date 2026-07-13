package com.example.usercrud;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonUtilTest {

    @Test
    void toJsonOfEmptyListProducesEmptyArray() {
        String json = JsonUtil.toJson(List.of());

        assertEquals("[\n]", json);
    }

    @Test
    void fromJsonOfBlankInputProducesEmptyList() {
        assertTrue(JsonUtil.fromJson("").isEmpty());
        assertTrue(JsonUtil.fromJson(null).isEmpty());
    }

    @Test
    void roundTripPreservesUserData() {
        List<User> users = List.of(
                new User(1, "Mario Rossi", "mario@example.com", 30),
                new User(2, "Luigi Verdi", "luigi@example.com", 25)
        );

        String json = JsonUtil.toJson(users);
        List<User> parsed = JsonUtil.fromJson(json);

        assertEquals(2, parsed.size());
        assertEquals(1, parsed.get(0).getId());
        assertEquals("Mario Rossi", parsed.get(0).getName());
        assertEquals("mario@example.com", parsed.get(0).getEmail());
        assertEquals(30, parsed.get(0).getAge());
        assertEquals(2, parsed.get(1).getId());
        assertEquals("Luigi Verdi", parsed.get(1).getName());
        assertEquals("luigi@example.com", parsed.get(1).getEmail());
        assertEquals(25, parsed.get(1).getAge());
    }

    @Test
    void roundTripEscapesQuotesAndBackslashes() {
        List<User> users = List.of(new User(1, "Ann\"a \\Test", "a@example.com", 20));

        String json = JsonUtil.toJson(users);
        List<User> parsed = JsonUtil.fromJson(json);

        assertEquals(1, parsed.size());
        assertEquals("Ann\"a \\Test", parsed.get(0).getName());
    }
}
