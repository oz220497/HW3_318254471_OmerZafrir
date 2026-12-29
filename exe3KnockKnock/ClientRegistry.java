package exe3KnockKnock;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientRegistry {
    private final List<Client> clientState = new ArrayList<>();
    private final File backupDir;
    private final AtomicInteger backupSeq = new AtomicInteger(0);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public ClientRegistry(String backupDirPath) {
        this.backupDir = new File(backupDirPath);
        if (!this.backupDir.exists()) {
            this.backupDir.mkdirs();
        }
    }

    public synchronized boolean isUsernameTaken(String username) {
        if (username == null) return false;
        Client probe = new Client(username, "", "", 0);
        return clientState.contains(probe);
    }

    public synchronized boolean registerClient(Client newClient) {
        if (newClient == null || newClient.getUsername() == null || newClient.getUsername().isEmpty()) {
            return false;
        }
        if (clientState.contains(newClient)) {
            return false;
        }
        clientState.add(newClient);
        if (clientState.size() % 3 == 0) {
            writeBackupCsvLocked();
        }
        return true;
    }

    public synchronized Client authenticate(String username, String password) {
        for (Client c : clientState) {
            if (c.getUsername().equals(username) && c.checkPassword(password)) {
                return c;
            }
        }
        return null;
    }

    public synchronized boolean updateUsername(Client client, String newUsername) {
        if (client == null || newUsername == null || newUsername.isEmpty()) {
            return false;
        }
        if (client.getUsername().equals(newUsername)) {
            return true;
        }
        if (isUsernameTaken(newUsername)) {
            return false;
        }
        client.setUsername(newUsername);
        return true;
    }

    public synchronized void updatePassword(Client client, String newPassword) {
        if (client != null) {
            client.setPassword(newPassword);
        }
    }

    public synchronized void updateYearsAtRuppin(Client client, int years) {
        if (client != null && years >= 0) {
            client.setYearsAtRuppin(years);
        }
    }

    public synchronized int size() {
        return clientState.size();
    }

    private void writeBackupCsvLocked() {
        String ts = LocalDateTime.now().format(DATE_FMT);
        int id = backupSeq.incrementAndGet();
        File target = new File(backupDir, "backup_" + ts + "_" + id + ".csv");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(target))) {
            writer.write("username,password,academicStatus,yearsAtRuppin");
            writer.newLine();
            for (Client c : clientState) {
                writer.write(c.toCsvRow());
                writer.newLine();
            }
            System.out.println("[Backup] Saved " + target.getPath() + " (" + clientState.size() + " clients)");
        } catch (IOException e) {
            System.err.println("[Backup Error] " + e.getMessage());
        }
    }
}