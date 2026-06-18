import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        // TODO: Uncomment the code below to pass the first stage
        Scanner sc = new Scanner(System.in);
        while (true) {
            // Display the prompt
            System.out.print("$ ");
            // Read the command
            String cmd = sc.nextLine();
            if (cmd.equals("exit")) {
                // Exit the shell
                break;
            }
            // Print the error message
            if (cmd.startsWith("echo ")) {
                // Handle the echo command
                System.out.println(cmd.substring(5));
            } else {
                System.out.println(cmd + ": command not found");
            }
        }
    }
}
