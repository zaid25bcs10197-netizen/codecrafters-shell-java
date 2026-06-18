import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Set<String> builtins = Set.of("echo", "exit", "type");

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            String[] parts = input.split(" ");

            if (parts[0].equals("exit")) {
                System.exit(0);
            } else if (parts[0].equals("echo")) {
                System.out.println(input.substring(5));
            } else if (parts[0].equals("type")) {
                String command = parts[1];

                if (builtins.contains(command)) {
                    System.out.println(command + " is a shell builtin");
                } else {
                    System.out.println(command + ": not found");
                }
            } else {
                System.out.println(parts[0] + ": command not found");
            }
        }
    }
}