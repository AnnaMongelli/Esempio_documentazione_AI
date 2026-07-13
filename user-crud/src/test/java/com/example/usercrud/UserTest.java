package com.example.usercrud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserTest {

    @Test
    void constructorSetsAllFields() {
        User user = new User(1, "Mario Rossi", "mario@example.com", 30);

        assertEquals(1, user.getId());
        assertEquals("Mario Rossi", user.getName());
        assertEquals("mario@example.com", user.getEmail());
        assertEquals(30, user.getAge());
    }

    @Test
    void settersUpdateFields() {
        User user = new User(1, "Mario Rossi", "mario@example.com", 30);

        user.setId(2);
        user.setName("Luigi Verdi");
        user.setEmail("luigi@example.com");
        user.setAge(40);

        assertEquals(2, user.getId());
        assertEquals("Luigi Verdi", user.getName());
        assertEquals("luigi@example.com", user.getEmail());
        assertEquals(40, user.getAge());
    }

    @Test
    void toStringContainsAllFields() {
        User user = new User(1, "Mario Rossi", "mario@example.com", 30);

        String result = user.toString();

        assertEquals("User{id=1, name='Mario Rossi', email='mario@example.com', age=30}", result);
    }
}
