## Android01

Ouverture de l'apk
```bash
sudo jadx-gui Android01.apk
```

### Analyse
En allant dans le fichier java principal on voit que le code renvoit vers une autre page (MessageActivity) via un intent.

![Screenshot_20240201_135818.png](/docs/images/Screenshot_20240201_135818.png)

### String intéressant
On se rend dans le fichier MessageActivity et on se rend compte qu'il y a le nom d'une string intéressante :

![Screenshot_20240201_140133.png](/docs/images/Screenshot_20240201_140133.png)

### Trouver le flag
On utilise la fonction recherche pour parcourir tous les fichier contenant ptlab_key :

![Screenshot_20240201_140440.png](/docs/images/Screenshot_20240201_140440.png)


Le flag est : 
```bash
be5be0f9-9c0a-404d-8440-c72193a7b396
```


