import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.util.regex.Pattern;

public class Main {
    private static String findExecutable(String command) {
        String pathEnv = System.getenv("PATH");

        if (pathEnv == null) {
            return null;
        }

        String[] directories = pathEnv.split(Pattern.quote(File.pathSeparator));

        for (String dir : directories) {
            Path candidate = Paths.get(dir, command);

            if (Files.exists(candidate) &&
                    Files.isExecutable(candidate)) {
                return candidate.toAbsolutePath().toString();
            }
        }

        return null;
    }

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
                    String executable = findExecutable(command);

                    if (executable != null) {
                        System.out.println(command + " is " + executable);
                    } else {
                        System.out.println(command + ": not found");
                    }
                }
            } else {
                System.out.println(parts[0] + ": command not found");
            }
        }
    }
}