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
## Partie 2 — Connexion JDBC

### Question 5 — Que se passe-t-il si MySQL est arrêté ou si le mot de passe est incorrect ?

Si MySQL est arrêté, Java ne peut pas établir la connexion à la base de données. Une exception `SQLException` est déclenchée.

Si le mot de passe est incorrect, MySQL refuse la connexion et renvoie une erreur d'authentification, par exemple :

`Access denied for user 'isep'@'localhost'`

### Question 6 — Que se passe-t-il si on retire la dépendance mysql-connector-j du pom.xml ?

Java ne trouve plus le pilote JDBC de MySQL.

Lors de l'exécution, une erreur apparaît :

`No suitable driver found for jdbc:mysql://localhost:3306/isepcash`

Cela signifie que le pilote permettant à Java de communiquer avec MySQL est absent.

### Question 7 — Pourquoi ne faut-il jamais pousser un vrai mot de passe dans db.properties sur GitHub ?

Parce que le dépôt GitHub peut être accessible à d'autres personnes. Elles pourraient récupérer le mot de passe et accéder à la base de données.

Il faut donc protéger les informations sensibles et éviter de publier les vrais identifiants de connexion.
**Question 8 : Pourquoi commencer par DROP TABLE IF EXISTS ? Que se passe-t-il au deuxième lancement sans cette ligne ?**

On utilise `DROP TABLE IF EXISTS` pour supprimer la table si elle existe déjà avant de la recréer. Sans cette instruction, le deuxième lancement provoque une erreur, car la table existe déjà.

**Question 9 : Pourquoi colonnes() utilise-t-elle executeQuery et pas executeUpdate ?**

La méthode `colonnes()` utilise `executeQuery()` parce que `SHOW COLUMNS` récupère des informations sur les colonnes de la table et renvoie un `ResultSet`. `executeUpdate()` sert plutôt aux requêtes qui modifient les données ou la structure de la base.
**8. Pourquoi commencer par DROP TABLE IF EXISTS ?**

Cette instruction permet de supprimer la table si elle existe déjà avant de la recréer. Sans elle, le deuxième lancement provoque une erreur, car la table existe déjà.

**9. Pourquoi colonnes() utilise-t-elle executeQuery et pas executeUpdate ?**

Parce que `SHOW COLUMNS` récupère des informations sur les colonnes et renvoie un `ResultSet`. `executeQuery()` permet de lire ces résultats.
Lorsqu'on ajoute un compte avec un numéro déjà existant, MySQL déclenche une exception :

`java.sql.SQLIntegrityConstraintViolationException`

Message obtenu :

`Duplicate entry '771234567' for key 'PRIMARY'`

Cela signifie que le numéro existe déjà dans la table et qu'il ne peut pas être ajouté une deuxième fois, car il est la clé primaire.
Lorsqu'on essaie d'ajouter le titulaire `Ndeye N'Diaye`, MariaDB déclenche une exception :

`java.sql.SQLSyntaxErrorException`

Cela est dû à l'apostrophe dans le nom. Comme la requête SQL est construite par concaténation, l'apostrophe ferme prématurément la chaîne de caractères et provoque une erreur de syntaxe.

Pour éviter ce problème, on utilisera les requêtes préparées (`PreparedStatement`).
**12. Que se passe-t-il si on appelle `rs.getString("numero")` sans avoir appelé `rs.next()` ?**

Une exception `SQLException` est déclenchée, car le curseur du ResultSet est encore placé avant la première ligne. Il faut appeler `rs.next()` avant de lire les colonnes.

**13. Dans `trouver`, pourquoi un `if (rs.next())` suffit-il, sans `while` ?**

Parce que le numéro du compte est une clé primaire. Il est donc unique : la requête ne peut retourner qu'un seul compte au maximum.

**14. Pourquoi faire la somme en SQL avec `SUM` plutôt que de charger tous les comptes en Java ?**

Parce que SQL effectue directement le calcul dans la base de données. Cela évite de transférer tous les comptes en Java et rend le traitement plus efficace.
### Question 15 : Pourquoi écrire `solde = solde + 50000` plutôt que de lire le solde en Java, d'ajouter, puis d'écrire le résultat ?

**Réponse :**

Parce que l'opération est directement effectuée dans la base de données. Cela évite de récupérer le solde en Java, de faire le calcul manuellement et de renvoyer le résultat. C'est plus simple et cela réduit les risques de perdre une modification lorsque plusieurs opérations sont effectuées en même temps.

### Question 16 : Qu'aurait fait `bonusParType` si on avait oublié le `WHERE` ?

**Réponse :**

Sans la clause `WHERE`, la requête aurait ajouté le bonus à tous les comptes de la table, quel que soit leur type. Le nombre de lignes modifiées aurait donc correspondu au nombre total de comptes.
### Question 17

- `DELETE FROM compte` : supprime les lignes de la table. Avec `WHERE`, on choisit les lignes à supprimer.
- `TRUNCATE TABLE compte` : supprime toutes les lignes, mais conserve la structure de la table.
- `DROP TABLE compte` : supprime complètement la table et sa structure.

### Question 18

Avant un DELETE avec un WHERE compliqué, j'exécute d'abord un SELECT avec le même WHERE pour vérifier les lignes concernées.

Exemple :


SELECT * FROM compte WHERE solde = 0;
Q19 : La valeur par défaut Dakar est attribuée aux lignes existantes. La colonne courriel contient NULL car aucune valeur par défaut n'a été définie.
Q20 : Réduire titulaire à VARCHAR(5) peut provoquer une erreur, car certains noms dépassent cinq caractères. Cela évite une perte de données.
Q21 : lister() fonctionne toujours parce que cette méthode utilise uniquement numero, titulaire, type et solde. Elle ne dépend pas de courriel.
