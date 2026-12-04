# atelier-spring-batch-microservices

Projet Spring Boot / Spring Batch (`import-clients-batch`) illustrant l'importation d'un fichier CSV (`src/main/resources/clients.csv`), la validation et la normalisation des données clients, la persistance en base H2 (`CLIENT`), la journalisation des rejets (`REJET_CLIENT` et `rejets.csv`) ainsi que l'export des clients valides (`clients-valides.csv`).

## Prérequis
- Java 17+
- Maven 3.9+

## Exécution

```bash
mvn clean spring-boot:run
```

## Console Web H2
Une fois l'application démarrée :
- **URL** : `http://localhost:8080/h2-console`
- **JDBC URL** : `jdbc:h2:mem:clientsdb`
- **User Name** : `sa`
- **Password** : *(vide)*

## Captures d'écran (`screenshots_batch/`)
- `screenshots_batch/fig01_prerequis.png` — Vérification de l'environnement (`java -version`, `mvn -version`, arborescence `src`)
- `screenshots_batch/fig02_batch_logs.png` — Logs d'exécution Spring Batch (`[REJET]`, `[METRICS]`, `Statut du Job : COMPLETED`)
- `screenshots_batch/fig03_h2_client.png` — Table `CLIENT` dans la console H2
- `screenshots_batch/fig04_h2_rejet.png` — Table `REJET_CLIENT` dans la console H2
- `screenshots_batch/fig05_csv_outputs.png` — Contenu de `clients-valides.csv` et `rejets.csv`
- `screenshots_batch/fig06_h2_batch_meta.png` — Métadonnées Spring Batch (`BATCH_STEP_EXECUTION`)
