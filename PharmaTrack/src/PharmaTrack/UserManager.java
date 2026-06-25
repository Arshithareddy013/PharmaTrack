package PharmaTrack;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserManager {
    private static final String USERS_CSV = "users.csv";
    private final Map<String, User> users = new HashMap<>();
    private static final int ITERATIONS = 100000;
    private static final int KEY_LENGTH = 256;

    private static class User {
        String passwordHash, salt, role, email;
    }

    public UserManager() {
        loadUsers();
    }

    private void loadUsers() {
        File f = new File(USERS_CSV);
        if (!f.exists()) {
            createDefaultAdmin();
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 5) continue;
                User u = new User();
                u.passwordHash = parts[1];
                u.salt = parts[2];
                u.role = parts[3];
                u.email = parts[4];
                users.put(parts[0], u);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void createDefaultAdmin() {
        System.out.println("🔐 No users found. Creating default admin (admin / admin123)");
        String salt = generateSalt();
        String hash = hashPassword("admin123", salt);
        User u = new User();
        u.passwordHash = hash;
        u.salt = salt;
        u.role = "Admin";
        u.email = "admin@pharmatrack.com";
        users.put("admin", u);
        saveUsers();
    }

    private String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private String hashPassword(String password, String salt) {
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                Base64.getDecoder().decode(salt),
                ITERATIONS,
                KEY_LENGTH
            );
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean signup(String username, String password, String role, String email) {
        if (users.containsKey(username)) return false;
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        User u = new User();
        u.passwordHash = hash;
        u.salt = salt;
        u.role = role;
        u.email = email;
        users.put(username, u);
        saveUsers();
        return true;
    }

    public String login(String username, String password) {
        User u = users.get(username);
        if (u == null) return null;
        String hash = hashPassword(password, u.salt);
        return hash.equals(u.passwordHash) ? u.role : null;
    }

    private void saveUsers() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_CSV))) {
            pw.println("username,passwordHash,salt,role,email");
            for (Map.Entry<String, User> e : users.entrySet()) {
                User u = e.getValue();
                pw.printf("%s,%s,%s,%s,%s%n",
                    e.getKey(), u.passwordHash, u.salt, u.role, u.email);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}