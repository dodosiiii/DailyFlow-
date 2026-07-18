# DailyFlow 🌸 - Habit Tracker & Gratitude Journal

**DailyFlow** est une application Android native élégante et privée, conçue pour vous aider à suivre vos habitudes quotidiennes, gérer vos tâches et enregistrer votre journal de gratitude avec suivi d'humeur. Tout est stocké localement sur votre appareil pour respecter pleinement votre vie privée (aucune dépendance au cloud).

---

## 🌟 Fonctionnalités principales

* **📊 Tableau de bord interactif** : Visualisez votre progression de la journée grâce à des anneaux de complétion et parcourez les jours précédents grâce à un sélecteur de calendrier hebdomadaire réactif.
* **🔥 Suivi d'habitudes intelligent** : Ajoutez des habitudes avec description, catégorie et priorité. L'application calcule automatiquement vos séries de jours consécutifs (streaks) et enregistre vos records de complétion.
* **✅ Checklist de tâches ordonnée** : Planifiez vos tâches par date et niveau de priorité (Haute, Moyenne, Basse) pour rester organisé.
* **✍️ Journal intime et Humeur** : Sélectionnez votre humeur du jour via un sélecteur d'émojis animés et écrivez vos réflexions ou pensées positives. Consultez ensuite l'historique complet de vos notes.
* **🎨 Design premium Material 3** : Thème personnalisé avec des couleurs pastel douces, des cartes arrondies transparentes, et supporte les modes sombre et clair.

---

## 🛠️ Stack Technique

* **Langage** : Kotlin 2.0+
* **Interface graphique** : Jetpack Compose (Modern UI déclarative)
* **Architecture** : MVVM (Model-View-ViewModel) + Repository
* **Persistance locale** : SQLite via Room Database
* **Moteur d'asynchronisme** : Coroutines Kotlin & Flows (mises à jour de l'UI réactives)
* **Build tool** : Gradle 8.14+

---

## 🚀 Comment compiler et exécuter l'application ?

### Prérequis
* Un ordinateur sous Windows, macOS ou Linux.
* **Java JDK 21** ou supérieur.
* Le SDK Android installé.

### Compilation
Pour compiler et générer l'APK de débogage sur votre ordinateur, lancez la commande suivante à la racine du projet :

```bash
# Windows
gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

L'APK sera généré dans le dossier :
`app/build/outputs/apk/debug/app-debug.apk`

### Installation directe (via USB)
Si votre téléphone est connecté avec le débogage USB activé, vous pouvez l'installer d'un coup de ligne de commande :
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## ℹ️ Informations Projet

* **Version** : v0.0.1
* **Auteur** : dodosi (compagnon d'apprentissage et de développement)
* **Licence** : MIT
