package com.example.usercrud;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Main {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@.]+\\.[^\\s@]+$");
    private static final int MIN_AGE = 0;
    private static final int MAX_AGE = 150;

    public static void main(String[] args) {
        UserRepository repository = new UserRepository(Path.of("users.json"));
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> createUser(scanner, repository);
                case "2" -> readAllUsers(repository);
                case "3" -> readUserById(scanner, repository);
                case "4" -> updateUser(scanner, repository);
                case "5" -> deleteUser(scanner, repository);
                case "6" -> running = false;
                default -> System.out.println("Opzione non valida.");
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== Gestione Utenti ===");
        System.out.println("1. Crea utente");
        System.out.println("2. Elenca utenti");
        System.out.println("3. Cerca utente per id");
        System.out.println("4. Aggiorna utente");
        System.out.println("5. Elimina utente");
        System.out.println("6. Esci");
        System.out.print("Scelta: ");
    }

    private static void createUser(Scanner scanner, UserRepository repository) {
        String name = readNonBlank(scanner, "Nome: ");
        String email = readEmail(scanner, "Email: ");
        int age = readAge(scanner, "Eta': ");
        User created = repository.create(name, email, age);
        System.out.println("Utente creato: " + created);
    }

    private static void readAllUsers(UserRepository repository) {
        List<User> users = repository.findAll();
        if (users.isEmpty()) {
            System.out.println("Nessun utente presente.");
            return;
        }
        users.forEach(System.out::println);
    }

    private static void readUserById(Scanner scanner, UserRepository repository) {
        int id = readInt(scanner, "Id: ");
        Optional<User> user = repository.findById(id);
        System.out.println(user.isPresent() ? user.get() : "Utente non trovato.");
    }

    private static void updateUser(Scanner scanner, UserRepository repository) {
        int id = readInt(scanner, "Id da aggiornare: ");
        String name = readNonBlank(scanner, "Nuovo nome: ");
        String email = readEmail(scanner, "Nuova email: ");
        int age = readAge(scanner, "Nuova eta': ");
        boolean updated = repository.update(id, name, email, age);
        System.out.println(updated ? "Utente aggiornato." : "Utente non trovato.");
    }

    private static void deleteUser(Scanner scanner, UserRepository repository) {
        int id = readInt(scanner, "Id da eliminare: ");
        boolean deleted = repository.delete(id);
        System.out.println(deleted ? "Utente eliminato." : "Utente non trovato.");
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Valore non valido, inserisci un numero intero.");
            }
        }
    }

    private static String readNonBlank(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Il valore non puo' essere vuoto.");
        }
    }

    private static String readEmail(Scanner scanner, String prompt) {
        while (true) {
            String email = readNonBlank(scanner, prompt);
            if (EMAIL_PATTERN.matcher(email).matches()) {
                return email;
            }
            System.out.println("Email non valida.");
        }
    }

    private static int readAge(Scanner scanner, String prompt) {
        while (true) {
            int age = readInt(scanner, prompt);
            if (age >= MIN_AGE && age <= MAX_AGE) {
                return age;
            }
            System.out.println("Eta' non valida, inserisci un valore tra " + MIN_AGE + " e " + MAX_AGE + ".");
        }
    }
}
