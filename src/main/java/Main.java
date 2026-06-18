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
            if (input.equals("exit")) {
                // Exit the shell
                break;
            }
            // Print the error message
            System.out.println(cmd + ": command not found");
        }
    }
}
