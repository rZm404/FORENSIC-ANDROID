import java.util.Base64; // Utiliser pour remplacer la base64 android en base64 java
import java.security.MessageDigest;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.regex.Pattern; // Utiliser pour la regex de l'UUID PentesterLab

public class Android07 {

    public static String key(String str, String str2) {
        try {
            byte[] decode = Base64.getDecoder().decode(str);
            byte[] ivBytes = new byte[16]; 
            System.arraycopy(decode, 0, ivBytes, 0, ivBytes.length);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
            int encryptedLength = decode.length - 16;
            byte[] encryptedBytes = new byte[encryptedLength];
            System.arraycopy(decode, 16, encryptedBytes, 0, encryptedLength);
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            messageDigest.update(str2.getBytes("UTF-8"));
            byte[] keyBytes = new byte[16];
            System.arraycopy(messageDigest.digest(), 0, keyBytes, 0, keyBytes.length);
            SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
            return new String(cipher.doFinal(encryptedBytes));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void bruteForce(String encrypted) {
        // Pattern pour matcher un UUID
        Pattern uuidPattern = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
        for (int i = 0; i <= 9999; i++) {
            String pin = String.format("%04d", i);
            System.out.println("Test du PIN : " + pin); // Affichage en temps réel le PIN testé
            String decrypted = key(encrypted, pin);
            if (decrypted != null && uuidPattern.matcher(decrypted).matches()) {
                // Affichage du résultat
                System.out.println("PIN trouvé : " + pin + " | Clé : " + decrypted);
                break; // Sortir de la boucle une fois le pin et la clé trouvée
            }
        }
    }

    public static void main(String[] args) {
        String encryptedData = "ED1nf3uLW4Hkwr1aGw+NpN5sgcRMPCFuk0XgtW181m4o6d0Ml3D/j6h1NSyOh4dbcGsbK6rcZOUyzHxWVb4QkA";
        bruteForce(encryptedData);
    }
}