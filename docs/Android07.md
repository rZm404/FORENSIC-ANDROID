## Android07
## **Méthode avec BLUEJ**

### **Récupération du code de vérification du PIN**
Via jadx-gui on récupère le code de vérification du code pin : 

Ouverture de l'apk
```bash
sudo jadx-gui Android07.apk
```
Dans la classe MessageActivity, on repère que la clé est retourner mais avec un mécanisme de chiffrement.
![Screenshot_20240207_110509.png](/docs/images/Screenshot_20240207_110509.png)

On repère quelle classe fait le chiffrement, ici c'est la classe 'a'
![Screenshot_20240207_110811.png](/docs/images/Screenshot_20240207_110811.png)

### **Bruteforce avec BLUEJ**

Maintenant que l'on a nos deux arguments et le code java on va le faire tourner dans Bluej :

Code dans bluej : 
```java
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
            System.out.println("Test du PIN : " + pin); // Affichage en temps réel du PIN testé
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
```
On exécute le code dans bluej, et le bruteforce opère (un peu long) :
![Screenshot_20240207_111413.png](/docs/images/Screenshot_20240207_111413.png)

### **FLAG**

résultat : 

PIN trouvé : 1337 | Clé : 0b7a3e8b-6320-425c-be90-c24785925dfc

Le flag est  :
```bash
0b7a3e8b-6320-425c-be90-c24785925dfc
```


## **Méthode avec FRIDA**

### **Installation ADB**
Sur Arch Linux, ADB est disponible via le paquet android-tools, qui se trouve dans les dépôts Extra :
![Screenshot_20240204_210310.png](/docs/images/Screenshot_20240204_210310.png)

Pour installer ADB, on fait la commande pacman qui va bien :
```bash
sudo pacman -Sy android-tools
```
Puis on vérifie qu'il est bien installer :
```bash
adb --version
```
![Screenshot_20240204_205928.png](/docs/images/Screenshot_20240204_205928.png)

### **Envoi de l'APK vers la VM Android-x86**

Le projet `Android-x86 9.0-R2 Pie` est utilisé pour la VM, disponible officiellement sur SourceForge :

 - **[SourceForge](https://sourceforge.net/projects/android-x86/files/)**
 > Source: [https://sourceforge.net ©️](https://sourceforge.net/projects/android-x86/files/)

Des images VMware ou VirtualBox en 64 bits sont téléchargeables sur OSBoxes :

 - **[OSBoxes](https://www.osboxes.org/android-x86/#android-x86-9-0-r2-vmware)**
 > Source: [https://www.osboxes.org ©️](https://www.osboxes.org/android-x86/#android-x86-9-0-r2-vmware)

Tout d'abord on va envoyer l'APK vers la VM Android-X86 via ADB :

```bash
adb connect 192.168.161.145
adb root
adb -s 192.168.161.145 install /home/sebnetix/Téléchargements/Android07.apk
```
![Screenshot_20240204_205322.png](/docs/images/Screenshot_20240204_205322.png)

Sur la VM Android on voit que l'APK s'est bien installé : 
![ScreenAPK07toVMandroid.png](/docs/images/ScreenAPK07toVMandroid.png)

### **Bruteforce avec FRIDA** 
L'objectif est de crocheter la méthode 'a' de la classe 'a' pour bruteforcer le code pin.

Je télécharge frida-inject latest 
> Source: [Github frida ©️](https://github.com/frida/frida/releases/tag/16.1.11)

celui là précisément : 
> Source: [Frida-Inject ©️](https://github.com/frida/frida/releases/download/16.1.11/frida-inject-16.1.11-android-x86_64.xz)

j'upload le fichier frida-inject dans l'application dans un endroit injectable : 
```bash
adb push ./frida-inject-16.1.11-android-x86_64 /data/cache
adb push ./exploitAndroid07.js /data/cache

adb shell
cd /data/cache
chmod 777 *
```

### **Exécution du script Frida** 

Tout d'abord, on va s'assurer que la VM Android-x86 puisse affiché correctement les caractères UTF-8.
Pour se faire, on va modifier la variable d'environnement 'LANG' :

```bash
x86_64:/data/cache # echo $LANG                                                             

x86_64:/data/cache # export LANG=fr_FR.UTF-8
x86_64:/data/cache # echo $LANG                                                             
fr_FR.UTF-8
```
On définit simplement la console de la tablette pour utiliser UTF-8 `export LANG=fr_FR.UTF-8` comme ca quand on affichera clé ca n'affichera pas cl?

On récupère le PID du processus de l'APK et puis on lance l'exploit :

```bash
x86_64:/data/cache # ps -A | grep pentesterlab
u0_a77        4045  1996 3360568 164444 ep_poll             0 S com.pentesterlab.android07
x86_64:/data/cache # ./frida-inject-16.1.11-android-x86_64 -p 4045 -s exploitAndroid07.js                    
PIN trouvé : 1337 | Clé : 0b7a3e8b-6320-425c-be90-c24785925dfc
```

Le code de l'exploit :

**➜  Téléchargements cat exploitAndroid07.js**
```javascript
Java.perform(function () {
    const targetClass = Java.use("com.pentesterlab.android07.a");
    const decryptMethod = targetClass.a.overload('java.lang.String', 'java.lang.String');
    const uuidPattern = /^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/;
    let found = false;

    for (let pin = 0; pin <= 9999; pin++) {
        if (found) break;

        let pinStr = ("0000" + pin.toString()).slice(-4);
        console.log("Test du PIN : " + pinStr); // compteur
        
        Java.scheduleOnMainThread(function () {
            if (found) return; 
            
            try {
                let decrypted = decryptMethod.call(targetClass, "ED1nf3uLW4Hkwr1aGw+NpN5sgcRMPCFuk0XgtW181m4o6d0Ml3D/j6h1NSyOh4dbcGsbK6rcZOUyzHxWVb4QkA", pinStr);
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

### **FLAG**

On récupère le code pin : 

PIN trouvé : 1337 | Clé : 0b7a3e8b-6320-425c-be90-c24785925dfc

![Screenshot_20240207_130340.png](/docs/images/Screenshot_20240207_130340.png)

Le flag est  :
```bash
0b7a3e8b-6320-425c-be90-c24785925dfc
```



