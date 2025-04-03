## Projet : Dispatcher

---

### 1. Versions des frameworks / environnements utilisés
- Java : 21 LTS
- Gradle : 8.8

---

### 2. Librairies et versions employées

Les dépendances utilisées par ce projet sont spécifiées dans le fichier `build.gradle`.

#### Dépendances Java
- Log4j (Logging) :
    - `org.apache.logging.log4j:log4j-core:2.17.1`
    - `org.apache.logging.log4j:log4j-api:2.17.1`
- Jackson (JSON Parsing) :
    - `com.fasterxml.jackson.core:jackson-databind:2.15.0`
- jBCrypt (Hashing de mots de passe) :
    - `org.mindrot:jbcrypt:0.4`
---

### 3. Compilation de chaque partie du projet

Ce projet utilise Gradle comme outil de build.

#### Compilation avec Gradle
```bash
./gradlew build
```
---

### 4. Démarrage du projet

Pour démarrer l'application avec Gradle :

```bash
./gradlew run
```
---

### 5. Copies des prompts IA envoyés et réponses fournies

- William Jiang: https://dispatcher-9fecc2.users.helmo.be/william-jiang-ia-conv-export.html ([william-jiang-ia-conv-export.html](website/william-jiang-ia-conv-export.html))
- Dave Foto Foto: https://dispatcher-9fecc2.users.helmo.be/prompt-dave.html ([prompt-dave.html](website%2Fprompt-dave.html))

---

### 6. Fichiers de configuration JSON

Le projet utilise un fichier de configuration JSON nommé `config.json` pour personnaliser certains paramètres réseau, sécurité TLS, stockage de fichiers temporaires, et la liste des utilisateurs.

#### Exemple de fichier de configuration (`config.json`)

```json
{
  "multicastAddress" : "224.123.123.123",
  "multicastPort" : 50000,
  "unicastPort" : 32000,
  "networkInterface" : "wireless_32768",
  "tls" : true,
  "workingFolderPath" : "src/main/resources/tmp_files",
  "users" : []
}
```

---

### Description des configurations

- `multicastAddress` : Adresse IP utilisée pour la communication en multicast.
- `multicastPort` : Port utilisé pour la communication en multicast.
- `unicastPort` : Port utilisé pour la communication en unicast.
- `networkInterface` : Interface réseau utilisée pour la communication multicast. Il s'agit de l'interface par laquelle les messages multicast sont envoyés et reçus.
- `tls` : Indique si la connexion utilise TLS. /!\ Non utilisé
- `workingFolderPath` : Chemin vers le dossier où les fichiers temporaires sont stockés.
- `users` : Liste des utilisateurs enregistrés. Ici, elle est vide, mais elle peut être automatiquement remplie par l'application lorsque de nouveaux utilisateurs s'enregistrent.
---
