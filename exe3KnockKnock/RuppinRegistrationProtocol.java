package exe3KnockKnock;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class RuppinRegistrationProtocol {
    private static final String END_TURN = "<<END_TURN>>";
    private final ClientRegistry registry;

    public RuppinRegistrationProtocol(ClientRegistry registry) {
        this.registry = registry;
    }

    public void handleSession(BufferedReader in, PrintWriter out) throws IOException {
        String answer;
        while (true) {
            out.println("Do you want to register? (yes/no)");
            out.println(END_TURN);

            answer = in.readLine();
            if (answer == null) {
                return;
            }
            answer = answer.trim();

            if (answer.equalsIgnoreCase("yes")) {
                handleRegistration(in, out);
                return;
            }
            if (answer.equalsIgnoreCase("no")) {
                handleLoginAndUpdate(in, out);
                return;
            }

            out.println("Invalid choice. Please answer 'yes' or 'no'.");
        }
    }

    private void handleRegistration(BufferedReader in, PrintWriter out) throws IOException {
        String username;
        while (true) {
            out.println("Enter username:");
            out.println(END_TURN);
            username = in.readLine();
            if (username == null) {
                return;
            }
            username = username.trim();
            out.println("Checking name...");
            if (username.isEmpty()) {
                out.println("Username cannot be empty.");
                continue;
            }
            if (registry.isUsernameTaken(username)) {
                out.println("Username already exists. Please choose another.");
                continue;
            }
            break;
        }

        String password;
        while (true) {
            out.println("Enter password (min 9 chars, uppercase, lowercase, digit):");
            out.println(END_TURN);
            password = in.readLine();
            if (password == null) {
                return;
            }
            if (!PasswordValidator.isStrongPassword(password)) {
                out.println("Weak password. Try again.");
                continue;
            }
            out.println("Password accepted.");
            break;
        }

        String status;
        while (true) {
            out.println("Enter academic status (student/teacher/other):");
            out.println(END_TURN);
            status = in.readLine();
            if (status == null) {
                return;
            }
            status = status.trim().toLowerCase();
            if (status.equals("student") || status.equals("teacher") || status.equals("other")) {
                break;
            }
            out.println("Invalid status. Please enter student, teacher, or other.");
        }

        Integer years = readNonNegativeInt(in, out, "Enter years at Ruppin:");
        if (years == null) {
            return;
        }

        Client newClient = new Client(username, password, status, years);
        boolean registered = registry.registerClient(newClient);
        if (registered) {
            out.println("Registration successful! Total registered users: " + registry.size());
        } else {
            out.println("Registration failed (username already exists).");
        }
        out.println("Goodbye.");
    }

    private void handleLoginAndUpdate(BufferedReader in, PrintWriter out) throws IOException {
        out.println("Enter username:");
        out.println(END_TURN);
        String username = in.readLine();
        if (username == null) {
            return;
        }
        username = username.trim();

        out.println("Enter password:");
        out.println(END_TURN);
        String password = in.readLine();
        if (password == null) {
            return;
        }

        Client client = registry.authenticate(username, password);
        if (client == null) {
            out.println("Invalid username or password.");
            out.println("Goodbye.");
            return;
        }

        out.println("Login successful!");

        while (true) {
            out.println("Do you want to update your details? (yes/no)");
            out.println(END_TURN);
            String updateAns = in.readLine();
            if (updateAns == null) {
                return;
            }
            updateAns = updateAns.trim();

            if (updateAns.equalsIgnoreCase("no")) {
                out.println("Goodbye.");
                return;
            }
            if (!updateAns.equalsIgnoreCase("yes")) {
                out.println("Invalid choice. Please answer 'yes' or 'no'.");
                continue;
            }

            out.println("Enter new username (or press Enter to keep current):");
            out.println(END_TURN);
            String newUsername = in.readLine();
            if (newUsername == null) {
                return;
            }
            newUsername = newUsername.trim();
            if (!newUsername.isEmpty()) {
                if (!registry.updateUsername(client, newUsername)) {
                    out.println("Username already taken. Keeping current username.");
                } else {
                    out.println("Username updated.");
                }
            }

            out.println("Enter new password (or press Enter to keep current):");
            out.println(END_TURN);
            String newPassword = in.readLine();
            if (newPassword == null) {
                return;
            }
            if (!newPassword.isEmpty()) {
                if (!PasswordValidator.isStrongPassword(newPassword)) {
                    out.println("Weak password. Keeping current password.");
                } else {
                    registry.updatePassword(client, newPassword);
                    out.println("Password updated.");
                }
            }

            out.println("Do you want to update years at Ruppin? (yes/no)");
            out.println(END_TURN);
            String yearsAns = in.readLine();
            if (yearsAns == null) {
                return;
            }
            yearsAns = yearsAns.trim();
            if (yearsAns.equalsIgnoreCase("yes")) {
                Integer newYears = readNonNegativeInt(in, out, "Enter new years at Ruppin:");
                if (newYears == null) {
                    return;
                }
                registry.updateYearsAtRuppin(client, newYears);
                out.println("Years updated.");
            } else if (!yearsAns.equalsIgnoreCase("no")) {
                out.println("Invalid choice. Skipping years update.");
            }

            out.println("Update complete. Goodbye.");
            return;
        }
    }

    private Integer readNonNegativeInt(BufferedReader in, PrintWriter out, String prompt) throws IOException {
        while (true) {
            out.println(prompt);
            out.println(END_TURN);
            String line = in.readLine();
            if (line == null) {
                return null;
            }
            try {
                int val = Integer.parseInt(line.trim());
                if (val >= 0) {
                    return val;
                }
                out.println("Value must be non-negative.");
            } catch (NumberFormatException e) {
                out.println("Invalid number. Please enter a non-negative integer.");
            }
        }
    }
}