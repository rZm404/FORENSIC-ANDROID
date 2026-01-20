# FORENSIC-ANDROID

---
title: TP-240201-SebastienLavaux
updated: 2024-01-20 17:45:08Z
created: 2023-11-14 15:24:41Z
latitude: 48.85661400
longitude: 2.35222190
altitude: 0.0000
---

![Android Studio](https://img.shields.io/badge/Android%20Studio-3DDC84.svg?style=for-the-badge&logo=android-studio&logoColor=white)![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)

## **M2I-2023-M2-Android 📗**

| Etudiant | Date | Sujet | OS |
| --- | --- | --- | --- |
| Sébastien Lavaux | 01/02/2023 | Reverse Engineering `APK` | ![Arch](https://img.shields.io/badge/Arch%20Linux-1793D1?logo=arch-linux&logoColor=fff&style=for-the-badge) |

## **Objectifs 🎯**

- Trouver les flags, conditions OSCP.
* Procéder au *reverse engineering* (ou rétro-ingénierie) d'applications Android
* Trouver la clef qui peut être dans le code, ou dans les ressources...

## **Outils 🔧**
* Les outils utilisés et leurs fonctionnalités

| Outil        | Fonctionnalité                                                                                        |
|--------------|-------------------------------------------------------------------------------------------------------|
| `jadx-gui`   | Décompilateur Java utilisé pour décompiler des fichiers APK en classes Java.                          |
| `Frida`      | Outil d'injection de code permettant d'injecter dynamiquement du code JavaScript pour piloter du Java.|
| `ADB`        | Android Debug Bridge utilisé pour se connecter à une VM Android-x86 afin d'exécuter les APK fournit.  |
| `BlueJ`      | Environnement de développement intégré graphique pour créer et exécuter les classes Java extraites.   |

## **Tableau récapitulatif des clés 🔑**

| Numéro d'exercice    | Clé                                        |
|----------------------|--------------------------------------------|
| ✅ Android01         | **`be5be0f9-9c0a-404d-8440-c72193a7b396`** |
| ✅ Android02         | **`7efd4c1c-24d1-43bb-8f4b-bf46c91c94c9`** |
| ✅ Android03         | **`ebd4620a-f808-4d73-8051-36ed1244632b`** |
| ✅ Android05         | **`98c0afca-2cd0-4401-999c-bf1941db52e3`** |
| ✅ Android07         | **`0b7a3e8b-6320-425c-be90-c24785925dfc`** |
| ✅ Android08         | **`f413569c-1c11-4556-8a0f-50c9faa07a87`** |

## **Exercices 📒**

Vous devez trouver la clef pour les exercices en :

* simplement décompilant les APK suivantes `Android01.apk`, `Android02.apk` et `Android03.apk`
* décompilant et "exécutant" en Java pour les APK `Android05.apk`, `Android07.apk` et `Android08.apk` 
* en utilisant [Frida](https://frida.re/) `Android07.apk` 

* les exercices 7 et 8 attendent la saisie d'un code PIN sur 4 chiffres `0000..9999`

## **Rendu 📑**
* un projet MkDocs avec une page par APK : `TP-240201-PrenomNom.zip`
* le compte rendu contiendra un tableau récapitulatif des clefs "copiable et collable" et numéros d'exercices en page d'accueil
* un projet BlueJ `TP-240201-PrenomNom` contenant une classe `Android0n` pour chaque APK :
    * le méthode statique `key()` doit retourner la clef

* les fichiers `Frida` avec une identification claire permettant de distinguer à quel exercice chaque fichier correspond

```
TP-240201-PrenomNom.zip
    mkdocs.yml
    /docs
    TP-240201-PrenomNom/ <= projet BlueJ
```

## **Material for MkDocs 💙**
Ce mkdocs-materials a été fait via la commande docker : 
```bash
docker run --rm -it -p 8000:8000 -v ${PWD}:/docs squidfunk/mkdocs-material
```

