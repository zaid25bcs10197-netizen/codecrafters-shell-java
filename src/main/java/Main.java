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
        String currentDir = Paths.get("").toAbsolutePath().toString();

        Set<String> builtins = Set.of("echo", "exit", "type", "pwd", "cd");

        while (true) {
            System.out.print("$ ");
            String input = scanner.nextLine();

            List<String> partsList = new ArrayList<>();
            StringBuilder currentArg = new StringBuilder();
            boolean inSingleQuotes = false;
            boolean inDoubleQuotes = false;
            boolean inArg = false;

            for (int i = 0; i < input.length(); i++) {
                char c = input.charAt(i);
                if (c == '\\' && !inSingleQuotes && !inDoubleQuotes) {
                    if (i + 1 < input.length()) {
                        currentArg.append(input.charAt(i + 1));
                        i++;
                        inArg = true;
                    }
                } else if (c == '\\' && inDoubleQuotes) {
                    if (i + 1 < input.length()) {
                        char next = input.charAt(i + 1);
                        if (next == '"' || next == '\\' || next == '$' || next == '`') {
                            currentArg.append(next);
                            i++;
                            inArg = true;
                        } else {
                            currentArg.append(c);
                            inArg = true;
                        }
                    } else {
                        currentArg.append(c);
                        inArg = true;
                    }
                } else if (c == '\'' && !inDoubleQuotes) {
                    inSingleQuotes = !inSingleQuotes;
                    inArg = true;
                } else if (c == '"' && !inSingleQuotes) {
                    inDoubleQuotes = !inDoubleQuotes;
                    inArg = true;
                } else if (c == ' ' && !inSingleQuotes && !inDoubleQuotes) {
                    if (inArg) {
                        partsList.add(currentArg.toString());
                        currentArg.setLength(0);
                        inArg = false;
                    }
                } else {
                    currentArg.append(c);
                    inArg = true;
                }
            }
            if (inArg) {
                partsList.add(currentArg.toString());
            }

            String[] parts = partsList.toArray(new String[0]);
            
            if (parts.length == 0) continue;

            if (parts[0].equals("exit")) {
                System.exit(0);
            } else if (parts[0].equals("echo")) {
                System.out.println(String.join(" ", Arrays.copyOfRange(parts, 1, parts.length)));
            } else if (parts[0].equals("pwd")) {
                System.out.println(currentDir);
            } else if (parts[0].equals("cd")) {
                String target = parts[1];
                if (target.equals("~")) {
                    target = System.getenv("HOME");
                } else if (target.startsWith("~/")) {
                    target = System.getenv("HOME") + target.substring(1);
                }
                Path targetPath = Paths.get(currentDir).resolve(target).normalize();
                if (Files.exists(targetPath) && Files.isDirectory(targetPath)) {
                    currentDir = targetPath.normalize().toString();
                } else {
                    System.out.println("cd: " + target + ": No such file or directory");
                }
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
                        pb.directory(new File(currentDir));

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