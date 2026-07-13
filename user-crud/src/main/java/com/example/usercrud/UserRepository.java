package com.example.usercrud;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * In-memory {@code User} store backed by a JSON file.
 *
 * <p>All users are loaded into memory once, on construction; every mutating
 * operation (create/update/delete) rewrites the entire file, there is no
 * incremental/partial write. Callers must not rely on this class for
 * concurrent or large-scale use.
 */
public class UserRepository {

    private final Path filePath;
    private List<User> users;
    private int nextId;

    public UserRepository(Path filePath) {
        this.filePath = filePath;
        this.users = load();
        this.nextId = users.stream().mapToInt(User::getId).max().orElse(0) + 1;
    }

    public User create(String name, String email, int age) {
        User user = new User(nextId++, name, email, age);
        users.add(user);
        persist();
        return user;
    }

    /**
     * Returns the live internal list: mutating it or the {@code User}
     * instances it contains changes in-memory state without persisting
     * to disk, and does not go through {@link #persist()}.
     */
    public List<User> findAll() {
        return users;
    }

    public Optional<User> findById(int id) {
        return users.stream().filter(u -> u.getId() == id).findFirst();
    }

    public boolean update(int id, String name, String email, int age) {
        Optional<User> found = findById(id);
        if (found.isEmpty()) {
            return false;
        }
        User user = found.get();
        user.setName(name);
        user.setEmail(email);
        user.setAge(age);
        persist();
        return true;
    }

    public boolean delete(int id) {
        boolean removed = users.removeIf(u -> u.getId() == id);
        if (removed) {
            persist();
        }
        return removed;
    }

    private List<User> load() {
        if (!Files.exists(filePath)) {
            return new java.util.ArrayList<>();
        }
        try {
            String content = Files.readString(filePath, StandardCharsets.UTF_8);
            return JsonUtil.fromJson(content);
        } catch (IOException e) {
            throw new RuntimeException("Impossibile leggere il file utenti: " + filePath, e);
        }
    }

    private void persist() {
        try {
            Files.writeString(filePath, JsonUtil.toJson(users), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Impossibile scrivere il file utenti: " + filePath, e);
        }
    }
}
