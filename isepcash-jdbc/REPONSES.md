# Partie 1 — Projet Maven

## Question 1 : À quoi servent groupId, artifactId et version ?

- **groupId** : identifie le groupe ou l'organisation du projet.
- **artifactId** : représente le nom du projet.
- **version** : indique la version du projet.

## Question 2 : Où Maven a-t-il rangé le fichier mysql-connector-j-9.1.0.jar ?

Maven range les bibliothèques téléchargées dans son dépôt local.

Le chemin est :

`C:\Users\pc\.m2\repository\com\mysql\mysql-connector-j\9.1.0\mysql-connector-j-9.1.0.jar`

## Question 3 : Lancez mvn dependency:tree. Quelle dépendance apparaît sans que vous l'ayez écrite ? Pourquoi est-elle là ?

La dépendance `com.mysql:mysql-connector-j` apparaît dans l'arbre des dépendances parce qu'elle est déclarée dans le fichier pom.xml. Elle permet à Java de communiquer avec MySQL grâce à JDBC.

## Question 4 : Que contient le dossier target après mvn compile ? Pourquoi ne faut-il pas le pousser sur GitHub ?

Le dossier target contient les fichiers compilés (.class), les sources générées et les informations de compilation.

Il ne faut pas le pousser sur GitHub parce que Maven peut le recréer automatiquement.