## Android02

Ouverture de l'apk
```bash
sudo jadx-gui Android02.apk
```

## Analyse de l'environnement 

Dans le code java de l'activité principal on voit qu'il faut ouvrir une base de données

![Screenshot_20240201_145957.png](/docs/images/Screenshot_20240201_145957.png)

On récupère la base de données :

![Screenshot_20240201_151904.png](/docs/images/Screenshot_20240201_151904.png)

On peut simplement extraire l'archive de l'APK et récuperer la base de donnée qui correspond au fichier data.sqlite :

![Screenshot_20240201_154000.png](/docs/images/Screenshot_20240201_154000.png)

On ouvre la base de donnée avec l'outil sqlitebrowser et dans la colonne Key on voit la valeur de la clé ptlabkey: 

![Screenshot_20240201_154836.png](/docs/images/Screenshot_20240201_154836.png)

Le flag est : 
```bash 
7efd4c1c-24d1-43bb-8f4b-bf46c91c94c9
```

