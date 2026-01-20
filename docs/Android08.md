## Android08

## **Méthode avec BLUEJ**

### Analyse du code
Ouverture de l'apk
```bash
sudo jadx-gui Android08.apk
```

Après analyse de la méthode `a` de classe `a`, on observe que cette méthode prend trois arguments : une chaine de caractères chiffrée, une clé JSON et un code PIN.

### Récupération des arguments

- **1er argument : La chaine de caractère chiffrée**

Dans la classe MainActivity on récupère la chaîne ci-dessous : 

![Screenshot_20240207_143130.png](/docs/images/Screenshot_20240207_143130.png)

```bash
G38zckAufW4B9A6sywz28kzgW8CCx1UWugLUTjKlo/kwV1CVesmr0tPX/JZOW0aik0TlkrcAIZZ/G0BigUtmeg==
```

- **2e argument : La clé JSON** 

Après analyse de la méthode `a` de classe `a`, on trouve une URL qui stocke une clé au format JSON :
```json
{
    "key": "<=== P3nt3st3rL4b ===>"
}
```
 > Source: [https://pentesterlab.com/android08/keys.json](https://pentesterlab.com/android08/keys.json)

![Screenshot_20240207_133225.png](/docs/images/Screenshot_20240207_133225.png)

- **3e argument : Le code PIN**

Pour trouver le bon code PIN, on utilise la même approche de bruteforce que dans l'exercice Android07.


### Bruteforce avec BLUEJ 

Dans BLUEJ, on crée une nouvelle classe Android08, ou l'on va copié/coller le code de la méthode `a` de la classe `a` et bruteforcer le code PIN avec les deux arguments préalablement récupérés :

```java
import java.util.Base64; // Utiliser pour remplacer la base64 android en base64 java
import java.security.MessageDigest;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.regex.Pattern; // Utilisé pour la vérification du format UUID

public class Android08 {

    public static String key(String str, String str2, String str3) {
        // str = la chaine de caractère chiffrée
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
```

On compile le code dans BLUEJ, et clique droit éxécuter la fonction main : 

![Screenshot_20240207_145851.png](/docs/images/Screenshot_20240207_145851.png)


### FLAG

Via le bruteforce, on récupère le code PIN : 

- **PIN trouvé : 5903 | Clé : f413569c-1c11-4556-8a0f-50c9faa07a87**

![Screenshot_20240207_150136.png](/docs/images/Screenshot_20240207_150136.png)

Le flag est  :
```bash
f413569c-1c11-4556-8a0f-50c9faa07a87
```

## Méthode avec FRIDA

### **Envoi de l'APK vers la VM Android-x86**

Tout d'abord on va envoyer l'APK vers la VM Android-X86 via ADB :

```bash
adb connect 192.168.161.145
adb root
adb -s 192.168.161.145 install /home/sebnetix/Téléchargements/Android08.apk
```

![Screenshot_20240207_153614.png](/docs/images/Screenshot_20240207_153614.png)

### **Bruteforce avec FRIDA** 
L'objectif est de crocheter (CaptainCrochet) la méthode `a` de la classe `a` pour bruteforcer le code PIN.

J'upload le fichier frida-inject dans l'application dans un endroit injectable : 
> Source: [Frida-Inject ©️](https://github.com/frida/frida/releases/download/16.1.11/frida-inject-16.1.11-android-x86_64.xz)

```bash
adb push ./frida-inject-16.1.11-android-x86_64 /data/cache
adb push ./exploitAndroid08.js /data/cache
```
![Screenshot_20240207_154545.png](/docs/images/Screenshot_20240207_154545.png)

### **Exécution du script Frida** 

On se connecte à la VM Android via ADB et on se donne les droits d'éxécution :
```bash
adb shell
cd /data/cache
chmod 777 *
```

![Screenshot_20240207_154807.png](/docs/images/Screenshot_20240207_154807.png)

Activé l'encodage UTF-8 dans la VM Android-x86 :
```bashs
export LANG=fr_FR.UTF-8
```

![Screenshot_20240207_155029.png](/docs/images/Screenshot_20240207_155029.png)

On lance l'application dans la VM Android-x86 :

![Screen-Frida-Android08.png](/docs/images/Screen-Frida-Android08.png)

On récupère le PID du processus de l'APK et puis on lance l'exploit :
```bash
ps -A | grep pentesterlab
./frida-inject-16.1.11-android-x86_64 -p 6954 -s exploitAndroid08.js 
```
![Screenshot_20240207_155757.png](/docs/images/Screenshot_20240207_155757.png)

Le code de `exploitAndroid08.js` :
```javascript
Java.perform(function () {
    const targetClass = Java.use("com.pentesterlab.android08.a"); 
    const decryptMethod = targetClass.a.overload('java.lang.String', 'java.lang.String', 'java.lang.String'); // ajout de un java.lang.String ca y'a 3 strings
    const uuidPattern = /^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/;
    let found = false;

    const encryptedData = "G38zckAufW4B9A6sywz28kzgW8CCx1UWugLUTjKlo/kwV1CVesmr0tPX/JZOW0aik0TlkrcAIZZ/G0BigUtmeg=="; // Chaîne chiffrée 
    const keyJson = "<=== P3nt3st3rL4b ===>"; // Clé JSON 

    for (let pin = 0; pin <= 9999; pin++) {
        if (found) break;

        let pinStr = ("0000" + pin.toString()).slice(-4);
        console.log("Test du PIN : " + pinStr); // compteur

        Java.scheduleOnMainThread(function () {
            if (found) return; 
            
            try {
                let decrypted = decryptMethod.call(targetClass, encryptedData, pinStr, keyJson); // ajout de la clé JSON
                if (uuidPattern.test(decrypted)) {
                    console.log("PIN trouvé : " + pinStr + " | Clé : " + decrypted);
                    found = true; 
                }
            } catch (e) {
                console.error("Erreur lors du test du PIN " + pinStr + ": " + e.message);
            }
        });

        const thread = Java.use('java.lang.Thread');
        thread.sleep(1); // pause nécessaire pour pas aller trop vite, y'a de l'asynchrone dans android
    }
});
```
J'ai tout simplement copié/collé mon exploit de l'exercice 07 et j'ai simplement ajouté la clé JSON, changé les valeurs des variables et le nom de la classe cible bien entendu.

### **FLAG**

On récupère le code pin : 

- **PIN trouvé : 5903 | Clé : f413569c-1c11-4556-8a0f-50c9faa07a87**

![Screenshot_20240207_155611.png](/docs/images/Screenshot_20240207_155611.png)

Le flag est  :
```bash
f413569c-1c11-4556-8a0f-50c9faa07a87
```
