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

    private static String readInput() throws Exception {
        StringBuilder sb = new StringBuilder();
        int b;
        while ((b = System.in.read()) != -1) {
            char c = (char) b;
            if (c == '\n') {
                break;
            } else if (c == '\t') {
                String current = sb.toString();
                List<String> matches = new ArrayList<>();
                for (String builtin : Set.of("echo", "exit")) {
                    if (builtin.startsWith(current)) {
                        matches.add(builtin);
                    }
                }
                if (matches.size() == 1) {
                    String match = matches.get(0);
                    String completion = match.substring(current.length()) + " ";
                    sb.append(completion);
                    System.out.print(completion);
                } else {
                    System.out.print("\007");
                }
            } else {
                sb.append(c);
            }
        }
        if (b == -1 && sb.length() == 0) {
            System.exit(0);
        }
        String result = sb.toString();
        if (result.endsWith("\r")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        String currentDir = Paths.get("").toAbsolutePath().toString();

        Set<String> builtins = Set.of("echo", "exit", "type", "pwd", "cd");

        while (true) {
            System.out.print("$ ");
            String input = readInput();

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

            String outFile = null;
            String errFile = null;
            boolean appendOut = false;
            boolean appendErr = false;
            int redirectIndex = parts.length;
            for (int i = 0; i < parts.length; i++) {
                if (parts[i].equals(">") || parts[i].equals("1>")) {
                    if (redirectIndex == parts.length) redirectIndex = i;
                    if (i + 1 < parts.length) {
                        outFile = parts[i + 1];
                        appendOut = false;
                    }
                } else if (parts[i].equals(">>") || parts[i].equals("1>>")) {
                    if (redirectIndex == parts.length) redirectIndex = i;
                    if (i + 1 < parts.length) {
                        outFile = parts[i + 1];
                        appendOut = true;
                    }
                } else if (parts[i].equals("2>")) {
                    if (redirectIndex == parts.length) redirectIndex = i;
                    if (i + 1 < parts.length) {
                        errFile = parts[i + 1];
                        appendErr = false;
                    }
                } else if (parts[i].equals("2>>")) {
                    if (redirectIndex == parts.length) redirectIndex = i;
                    if (i + 1 < parts.length) {
                        errFile = parts[i + 1];
                        appendErr = true;
                    }
                }
            }

            if (redirectIndex != parts.length) {
                String[] newParts = new String[redirectIndex];
                System.arraycopy(parts, 0, newParts, 0, redirectIndex);
                parts = newParts;
            }

            if (parts.length == 0) continue;

            if (outFile != null) {
                File file = new File(outFile);
                if (file.getParentFile() != null && !file.getParentFile().exists()) {
                    file.getParentFile().mkdirs();
                }
            }
            if (errFile != null) {
                File file = new File(errFile);
                if (file.getParentFile() != null && !file.getParentFile().exists()) {
                    file.getParentFile().mkdirs();
                }
                try {
                    new FileOutputStream(file, appendErr).close();
                } catch (Exception e) {}
            }

            PrintStream out = System.out;
            boolean redirectBuiltin = false;
            if (outFile != null && builtins.contains(parts[0])) {
                try {
                    out = new PrintStream(new FileOutputStream(outFile, appendOut));
                    redirectBuiltin = true;
                } catch (Exception e) {
                    System.out.println("Error opening file");
                    continue;
                }
            }

            if (parts[0].equals("exit")) {
                System.exit(0);
            } else if (parts[0].equals("echo")) {
                out.println(String.join(" ", Arrays.copyOfRange(parts, 1, parts.length)));
            } else if (parts[0].equals("pwd")) {
                out.println(currentDir);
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
                    if (errFile != null) {
                        try (PrintStream errStream = new PrintStream(new FileOutputStream(errFile, true))) {
                            errStream.println("cd: " + target + ": No such file or directory");
                        } catch (Exception e) {}
                    } else {
                        System.out.println("cd: " + target + ": No such file or directory");
                    }
                }
            } else if (parts[0].equals("type")) {
                String command = parts[1];

                if (builtins.contains(command)) {
                    out.println(command + " is a shell builtin");
                } else {
                    String executable = findExecutable(command);

                    if (executable != null) {
                        out.println(command + " is " + executable);
                    } else {
                        if (errFile != null) {
                            try (PrintStream errStream = new PrintStream(new FileOutputStream(errFile, true))) {
                                errStream.println(command + ": not found");
                            } catch (Exception e) {}
                        } else {
                            System.out.println(command + ": not found");
                        }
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

                        if (outFile != null) {
                            if (appendOut) {
                                pb.redirectOutput(ProcessBuilder.Redirect.appendTo(new File(outFile)));
                            } else {
                                pb.redirectOutput(new File(outFile));
                            }
                        } else {
                            pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
                        }
                        
                        if (errFile != null) {
                            if (appendErr) {
                                pb.redirectError(ProcessBuilder.Redirect.appendTo(new File(errFile)));
                            } else {
                                pb.redirectError(new File(errFile));
                            }
                        } else {
                            pb.redirectError(ProcessBuilder.Redirect.INHERIT);
                        }

                        pb.redirectInput(ProcessBuilder.Redirect.INHERIT);

                        Process process = pb.start();
                        process.waitFor();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                } else {
                    if (errFile != null) {
                        try (PrintStream errStream = new PrintStream(new FileOutputStream(errFile, true))) {
                            errStream.println(parts[0] + ": command not found");
                        } catch (Exception e) {}
                    } else {
                        System.out.println(parts[0] + ": command not found");
                    }
                }
            }

            if (redirectBuiltin) {
                out.close();
            }
        }
    }
}