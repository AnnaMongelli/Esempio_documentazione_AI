package com.example.usercrud;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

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
        System.out.print("Nome: ");
        String name = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        int age = readInt(scanner, "Eta': ");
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
        System.out.print("Nuovo nome: ");
        String name = scanner.nextLine().trim();
        System.out.print("Nuova email: ");
        String email = scanner.nextLine().trim();
        int age = readInt(scanner, "Nuova eta': ");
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
}
