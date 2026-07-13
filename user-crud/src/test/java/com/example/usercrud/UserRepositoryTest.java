package com.example.usercrud;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRepositoryTest {

    @TempDir
    Path tempDir;

    private Path usersFile;

    @BeforeEach
    void setUp() {
        usersFile = tempDir.resolve("users.json");
    }

    @Test
    void findAllOnEmptyRepositoryReturnsEmptyList() {
        UserRepository repository = new UserRepository(usersFile);

        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void createAddsUserAndAssignsIncrementalIds() {
        UserRepository repository = new UserRepository(usersFile);

        User first = repository.create("Mario Rossi", "mario@example.com", 30);
        User second = repository.create("Luigi Verdi", "luigi@example.com", 25);

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals(2, repository.findAll().size());
    }

    @Test
    void findByIdReturnsMatchingUser() {
        UserRepository repository = new UserRepository(usersFile);
        User created = repository.create("Mario Rossi", "mario@example.com", 30);

        Optional<User> found = repository.findById(created.getId());

        assertTrue(found.isPresent());
        assertEquals("Mario Rossi", found.get().getName());
    }

    @Test
    void findByIdReturnsEmptyWhenNotFound() {
        UserRepository repository = new UserRepository(usersFile);

        assertTrue(repository.findById(999).isEmpty());
    }

    @Test
    void updateModifiesExistingUserAndReturnsTrue() {
        UserRepository repository = new UserRepository(usersFile);
        User created = repository.create("Mario Rossi", "mario@example.com", 30);

        boolean updated = repository.update(created.getId(), "Mario Bianchi", "bianchi@example.com", 31);

        assertTrue(updated);
        User result = repository.findById(created.getId()).orElseThrow();
        assertEquals("Mario Bianchi", result.getName());
        assertEquals("bianchi@example.com", result.getEmail());
        assertEquals(31, result.getAge());
    }

    @Test
    void updateReturnsFalseWhenUserNotFound() {
        UserRepository repository = new UserRepository(usersFile);

        boolean updated = repository.update(999, "Nome", "email@example.com", 20);

        assertFalse(updated);
    }

    @Test
    void deleteRemovesUserAndReturnsTrue() {
        UserRepository repository = new UserRepository(usersFile);
        User created = repository.create("Mario Rossi", "mario@example.com", 30);

        boolean deleted = repository.delete(created.getId());

        assertTrue(deleted);
        assertTrue(repository.findById(created.getId()).isEmpty());
    }

    @Test
    void deleteReturnsFalseWhenUserNotFound() {
        UserRepository repository = new UserRepository(usersFile);

        assertFalse(repository.delete(999));
    }

    @Test
    void changesPersistAcrossRepositoryInstances() {
        UserRepository repository = new UserRepository(usersFile);
        repository.create("Mario Rossi", "mario@example.com", 30);

        assertTrue(Files.exists(usersFile));

        UserRepository reloaded = new UserRepository(usersFile);
        List<User> users = reloaded.findAll();

        assertEquals(1, users.size());
        assertEquals("Mario Rossi", users.get(0).getName());
    }

    @Test
    void nextIdContinuesAfterReload() {
        UserRepository repository = new UserRepository(usersFile);
        repository.create("Mario Rossi", "mario@example.com", 30);

        UserRepository reloaded = new UserRepository(usersFile);
        User second = reloaded.create("Luigi Verdi", "luigi@example.com", 25);

        assertEquals(2, second.getId());
    }
}
