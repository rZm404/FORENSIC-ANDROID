## Android03

Ouverture de l'apk
```bash
sudo jadx-gui Android03.apk
```

On trouve un intent, qui redirige vers le fichier MessageActivity : 

![Screenshot_20240201_161300.png](/docs/images/Screenshot_20240201_161300.png)


On trouve la clé pentesterlab : 

![Screenshot_20240201_161517.png](/docs/images/Screenshot_20240201_161517.png)

Attention au piège il y a un retour à la ligne \n  il faut donc bien le prendre en compte et l'enlever.

Le flag est : 
```bash
ebd4620a-f808-4d73-8051-36ed1244632b
```
