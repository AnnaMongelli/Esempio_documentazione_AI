# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

`user-crud` is a small Java console application for CRUD management of `User` records, persisted to a local `users.json` file. It builds with Maven (Java 17), targeting the standard `src/main/java` layout.

## Commands

Run all commands from `user-crud/`.

Build (produces an executable JAR with the main class set in the manifest):
```
mvn package
```

Run:
```
java -jar target/user-crud.jar
```

Run without packaging first:
```
mvn exec:java
```

Run the test suite:
```
mvn test
```

Run a single test class:
```
mvn test -Dtest=UserRepositoryTest
```

Run a single test method:
```
mvn test -Dtest=UserRepositoryTest#updateModifiesExistingUserAndReturnsTrue
```

There is no linter configured in this repo.

## Architecture

- `Main.java` — entry point; runs an interactive text menu loop (create/list/find/update/delete/exit) reading input via `Scanner` and delegating to `UserRepository`. Not covered by unit tests since it's driven by console I/O.
- `User.java` — plain mutable POJO (`id`, `name`, `email`, `age`).
- `UserRepository.java` — in-memory `List<User>` acting as the source of truth at runtime. Loads all users from disk on construction and rewrites the entire file after every create/update/delete (no incremental writes). `nextId` is derived as `max(existing ids) + 1` at load time. The JSON file path is passed to the constructor; `Main` hardcodes it as `users.json`, resolved relative to the current working directory at run time. Tests use `@TempDir` to avoid touching the real `users.json`.
- `JsonUtil.java` — hand-rolled JSON encoder/decoder for `List<User>`, using string building and regex matching instead of a JSON library. `OBJECT_PATTERN` matches flat `{...}` blocks (no nested objects/arrays support), and per-field extraction is done with individual regexes for each key. Any change to `User`'s fields must be mirrored manually in both `toJson` and `fromJson`. String values are escaped/unescaped for `"` and `\` so field values containing quotes round-trip correctly.

## Tests

JUnit 5 (Jupiter) tests live under `src/test/java/com/example/usercrud`, mirroring the main package: `UserTest`, `JsonUtilTest`, `UserRepositoryTest`.

## Pre-commit hook

`.githooks/pre-commit` runs `mvn test` in `user-crud/` before any commit that stages files under `user-crud/`, blocking the commit if tests fail. It is not picked up automatically by a fresh clone (git doesn't version `.git/hooks/`); enable it per clone with either:
```
git config core.hooksPath .githooks
```
or by copying it into `.git/hooks/pre-commit` and marking it executable (`chmod +x`).
