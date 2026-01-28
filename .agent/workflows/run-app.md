---
description: Comment lancer l'application Chatbot RAG
---

Pour lancer l'application, suivez ces étapes :

1.  **Prérequis** :
    - Assurez-vous que **Docker Desktop** est installé et en cours d'exécution.
    - Vous avez besoin d'une clé API OpenAI.

2.  **Configuration de la clé API** :
    Dans votre terminal (PowerShell ou CMD), définissez votre clé :
    ```powershell
    $env:OPENAI_API_KEY="votre_cle_ici"
    ```

3.  **Lancement de l'application** :
    Placez-vous à la racine du projet (`spring-ai-rag-chatbot-main/spring-ai-rag-chatbot-main`) et exécutez :
    ```powershell
    ./mvnw spring-boot:run
    ```

4.  **Accès** :
    Une fois l'application démarrée, ouvrez votre navigateur sur :
    [http://localhost:8080](http://localhost:8080)

> [!NOTE]
> La base de données PostgreSQL (pgvector) démarrera automatiquement via Docker Compose grâce à l'intégration Spring Boot.
