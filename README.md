# SmsUploaderApp — URL & numéros éditables + Historique

- **URL du PHP configurable** directement dans l’app.
- **Plusieurs numéros autorisés** (séparés par des virgules).
- **Historique local** (Room) consultable dans l’onglet *Historique*.
- **Notifications** activables/désactivables.
- CI **GitHub Actions** incluse (Gradle 8.7, Java 17, sans wrapper).
- Fix **AndroidX** via `gradle.properties` (android.useAndroidX=true).

## Pas à pas

### 1) Serveur PHP/MySQL
1. Crée la table (exécute `server/schema.sql`).
2. Déploie `server/receive_sms.php` en **HTTPS** et configure les identifiants DB.

### 2) App Android
1. Ouvre le projet dans **Android Studio**.
2. Dans l’app, saisis **l’URL du script PHP** et **les numéros autorisés** (ex: `+33123456789,+33600000000`).
3. Active les **Notifications** si désiré (Android 13+ demandera la permission).
4. Appuie **Envoyer un test** pour vérifier la connexion. Va dans **Historique** pour voir les logs.

### 3) GitHub Desktop
1. `Add local repository...` → choisis le dossier.
2. `Commit to main` → `Publish repository`.

### 4) CI GitHub Actions
Le workflow `.github/workflows/android.yml` compile avec Gradle 8.7 et Java 17 (pas de wrapper).

### Notes
- Filtrage : si la liste de numéros n’est pas vide, seul un SMS dont l’expéditeur **contient** au moins une de ces entrées est envoyé.
- Historique : enregistre **succès/échec**, réponse serveur, date, expéditeur, contenu (prudence RGPD).

## Licence
MIT © 2025
