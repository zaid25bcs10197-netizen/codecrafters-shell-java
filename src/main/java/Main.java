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
                return candidate.toString();
            }
        }

        return null;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Set<String> builtins = Set.of("echo", "exit", "type", "pwd");

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            String[] parts = input.split(" ");

            if (parts[0].equals("exit")) {
                System.exit(0);
            } else if (parts[0].equals("echo")) {
                System.out.println(input.substring(5));
            } else if (parts[0].equals("pwd")) {
                System.out.println(Paths.get("").toAbsolutePath().toString());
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
                String executable = findExecutable(parts[0]);

                if (executable != null) {

                    List<String> command = new ArrayList<>();

                    command.add(parts[0]); // program name, not full path

                    for (int i = 1; i < parts.length; i++) {
                        command.add(parts[i]);
                    }

                    try {
                        ProcessBuilder pb = new ProcessBuilder(command);

                        // Make sure PATH is available so ProcessBuilder can find it
                        pb.environment().put("PATH", System.getenv("PATH"));

                        pb.inheritIO();

                        Process process = pb.start();
                        process.waitFor();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } else {
                    System.out.println(parts[0] + ": command not found");
                }
            }
        }
    }
}