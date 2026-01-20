import java.util.Base64; // Utiliser pour remplacer la base64 android en base64 java
import java.security.MessageDigest;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.regex.Pattern; // Utilisé pour la vérification du format UUID

public class Android08 {

    public static String key(String str, String str2, String str3) {
        // str = la chaine de caractère chifrée
        // str2 = le PIN
        // str3 = la clé JSON
        try {
            byte[] decode = Base64.getDecoder().decode(str); // on décode avec la lib java et non android 
            byte[] ivBytes = new byte[16];
            System.arraycopy(decode, 0, ivBytes, 0, ivBytes.length);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
            int length = decode.length - 16;
            byte[] bArr4 = new byte[length];
            System.arraycopy(decode, 16, bArr4, 0, length);
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            messageDigest.update(str3.getBytes("UTF-8")); 
            messageDigest.update(str2.getBytes("UTF-8")); 
            byte[] bArr3 = messageDigest.digest();
            SecretKeySpec secretKeySpec = new SecretKeySpec(bArr3, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
            return new String(cipher.doFinal(bArr4));
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static void bruteForce(String encrypted, String keyJson) {
        Pattern uuidPattern = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"); // Pattern pour matcher un UUID
        for (int i = 0; i <= 9999; i++) {
            String pin = String.format("%04d", i);
            System.out.println("Test du PIN : " + pin); // Affichage en temps réel du PIN testé
            String decrypted = key(encrypted, pin, keyJson);
            if (decrypted != null && uuidPattern.matcher(decrypted).matches()) {
                System.out.println("PIN trouvé : " + pin + " | Clé : " + decrypted); // Affichage du résultat
                break; // Dès que prêt, sortir de la boucle
            }
        }
    }

    public static void main(String[] args) {
        String encryptedData = "G38zckAufW4B9A6sywz28kzgW8CCx1UWugLUTjKlo/kwV1CVesmr0tPX/JZOW0aik0TlkrcAIZZ/G0BigUtmeg==";
        String keyJson = "<=== P3nt3st3rL4b ===>";
        bruteForce(encryptedData, keyJson);
    }
}