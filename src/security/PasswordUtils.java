


package security;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.GeneralSecurityException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtils {

    // Generate a random salt
    public static String generateSalt() {

        SecureRandom random = new SecureRandom();

        byte[] salt = new byte[16];

        random.nextBytes(salt);

        return Base64.getEncoder().encodeToString(salt);
    }

    // Hash the password
    public static String hashPassword(
            String password, String salt) {

        byte[] saltBytes =
            Base64.getDecoder().decode(salt);

        PBEKeySpec spec = new PBEKeySpec(
            password.toCharArray(),
            saltBytes,
            600000,
            256
        );

        try {

            SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                    "PBKDF2WithHmacSHA256");

            byte[] hash =
                factory.generateSecret(spec).getEncoded();

            return Base64.getEncoder()
                .encodeToString(hash);

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                "Password hashing failed", e);

        } finally {

            spec.clearPassword();
        }
    }

    // Verify a password during login
    public static boolean verifyPassword(
            String password, String salt,
            String storedHash) {

        String enteredHash =
            hashPassword(password, salt);

        return MessageDigest.isEqual(
            Base64.getDecoder().decode(enteredHash),
            Base64.getDecoder().decode(storedHash)
        );
    }
}
