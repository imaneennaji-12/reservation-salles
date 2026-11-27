PROJET : Gestion des réservations de salles (Swing, Threads, Sockets TCP, JDBC, Sérialisation, Fichiers)

PRÉREQUIS : Java 11 ou plus, MySQL démarré (sudo systemctl start mysql)

1. Base de données (crée la base ReservationDB, l'utilisateur "projetds" SANS mot de passe, et les données) :
      sudo mysql < sql/reservationdb.sql
   (export complet de la base fourni aussi : sql/ReservationDB_export.sql)
2. Lancer le serveur (port 5000) :   bash run_server.sh
3. Lancer un client :                bash run_client.sh     (relancer pour plusieurs clients)
   ou directement :                  java -jar ReservationApp.jar

Le fichier ReservationApp.jar doit rester à côté du dossier lib/ (driver MySQL).
Aucun mot de passe MySQL à saisir : la connexion utilise l'utilisateur "projetds" sans mot de passe.
Recompiler si besoin : bash compile.sh

COMPTES DE TEST (champs de connexion pré-remplis) :
   admin@ensa.ma / admin123   (ADMIN : voit aussi l'onglet « Administration des salles »)
   imane@ensa.ma / 1234       (USER)
   karim@ensa.ma / 1234       (USER)

FICHIERS GÉNÉRÉS : logs.txt (journal), reservations.csv (export), reservations.dat (sauvegarde sérialisée)
SOUS WINDOWS :
1. Base de données (une seule fois, avec le mot de passe root du prof) :
      mysql -u root -p < sql\reservationdb.sql
   ou dans MySQL Workbench : File > Open SQL Script > sql\reservationdb.sql > exécuter (éclair)
2. Double-cliquer sur run_server.bat (laisser la fenêtre ouverte)
3. Double-cliquer sur run_client.bat (autant de fois que de clients)
Si le pare-feu Windows demande l'autorisation pour Java, cliquer sur « Autoriser ».
Le programme utilise ensuite l'utilisateur MySQL "projetds" sans mot de passe.