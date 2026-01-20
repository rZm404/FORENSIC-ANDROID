## Android05

Ouverture de l'apk
```bash
sudo jadx-gui Android05.apk
```

On observe une classe java suspecte de retourner le code que l'on cherche :

![Screenshot_20240202_134429.png](/docs/images/Screenshot_20240202_134429.png)

En observant attentivement, on voit que cette classe prend deux arguments.
On va donc explorer le code à la recherche de ces arguments.
![Screenshot_20240204_193253.png](/docs/images/Screenshot_20240204_193253.png)

Pour le 1er argument, il est en clair dans `Message Activity` et le deuxième argument il se trouve dans **`ressources.arsc > res > values > strings.xml`**

Une recherche exhaustive dans tous les fichier du string `decryption_key` nous permet d'identifier précisément sa valeur et dans quel fichier il se trouve :
![Screenshot_20240204_195118.png](/docs/images/Screenshot_20240204_195118.png)

Le fichier dans lequel se trouve decryption_key :
![Screenshot_20240204_195252.png](/docs/images/Screenshot_20240204_195252.png)

Le 1er argument est :
```bash
i]\rD\u0004\u0015\u0017\u0004_~\u0002\u0006`HZ@UBY\\Ku\u0002O2\u0003_MQB\u0010\u0007G~\u0004Q
```

Le deuxième argument est :
```bash
PentesterLab
```

Maintenant que l'on a nos deux arguments et le code java on va le faire tourner dans Bluej :

```java
public class Android05
{
    public static void main(String[] args) {
     String argument01 = "i]\rD\u0004\u0015\u0017\u0004_~\u0002\u0006`HZ@UBY\\Ku\u0002O2\u0003_MQB\u0010\u0007G~\u0004Q";
     String argument02 = "PentesterLab";
     String result = key(argument01, argument02);
     System.out.println(result);
     }
    
     // Méthode statique key() pour retourner la clef
    public static String key(String argument01, String argument02) {
        byte[] bytes = argument01.getBytes();
        byte[] bytes2 = argument02.getBytes();
        byte[] bArr = new byte[bytes.length];
        for (int i = 0; i < bytes.length; i++) {
            bArr[i] = (byte) (bytes[i] ^ bytes2[i % bytes2.length]);
        }
        return new String(bArr);
    }
}
```

En exécutant le code dans Bluej on obtient le résultat suivant : 
![Screenshot_20240204_201151.png](/docs/images/Screenshot_20240204_201151.png)

Le flag est : 
```bash
98c0afca-2cd0-4401-999c-bf1941db52e3
```
