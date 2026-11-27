PROJET : Gestion des réservations de salles
(Swing, Threads, Sockets TCP, JDBC, Sérialisation, Fichiers)

CONTENU : ReservationServer.jar, ReservationClient.jar, ReservationDB.sql
PRÉREQUIS : Java 11 ou plus, MySQL démarré

1. BASE DE DONNÉES (une seule fois) : exécuter ReservationDB.sql
   Il crée la base, l'utilisateur "projetds" SANS mot de passe, les tables et les données.
   Linux :   sudo mysql < ReservationDB.sql
   Windows : mysql -u root -p < ReservationDB.sql
             (ou MySQL Workbench : File > Open SQL Script > exécuter avec l'éclair)
   Aucun mot de passe n'est ensuite demandé par l'application.

2. SERVEUR (port 5000) :   java -jar ReservationServer.jar
   (ou run_server.sh / run_server.bat)
3. CLIENT :                java -jar ReservationClient.jar
   (ou run_client.sh / run_client.bat ; lancer plusieurs fois pour plusieurs clients)
   Si le pare-feu Windows le demande, autoriser Java.

COMPTES DE TEST (champs pré-remplis) :
   admin@ensa.ma / admin123   (ADMIN : onglet « Administration des salles »)
   imane@ensa.ma / 1234       (USER)
   karim@ensa.ma / 1234       (USER)

FICHIERS GÉNÉRÉS (dans le dossier de lancement) :
   logs.txt (journal), reservations.csv (export), reservations.dat (sauvegarde sérialisée)

Code source : dossier src/ (compilation : compile.sh ou compile.bat)
