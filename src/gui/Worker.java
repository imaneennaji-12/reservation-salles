package gui;

import javax.swing.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class Worker {

    public static <T> void run(Callable<T> tache, Consumer<T> succes, Consumer<Exception> erreur) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tache.call();                     // thread en arrière-plan
            }
            @Override
            protected void done() {                      // thread de l'interface (EDT)
                try {
                    succes.accept(get());
                } catch (ExecutionException e) {
                    erreur.accept(e.getCause() instanceof Exception ? (Exception) e.getCause() : e);
                } catch (InterruptedException e) {
                    erreur.accept(e);
                }
            }
        }.execute();
    }

    // Message standard en cas de perte de connexion (test n°5 du sujet)
    public static void erreurReseau(java.awt.Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent,
                "Connexion avec le serveur perdue ou impossible.\n" + e.getMessage(),
                "Erreur réseau", JOptionPane.ERROR_MESSAGE);
    }
}