package rmiServer;

import rmiService.BanqueImpl;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

// Étape 2 / Étape 4 : serveur avec le registre RMI (LocateRegistry + Naming)
public class BanqueServer {

    public static void main(String[] args) {
        try {
            // Activer l'annuaire RMI sur le port 1099
            LocateRegistry.createRegistry(1099);
            System.out.println("Annuaire RMI démarré sur le port 1099");

            // Créer l'objet distant
            BanqueImpl banque = new BanqueImpl();

            // Publier l'objet dans l'annuaire
            Naming.rebind("rmi://localhost:1099/BanqueService", banque);
            System.out.println("Service bancaire publié : rmi://localhost:1099/BanqueService");
            System.out.println("Serveur prêt, en attente des clients...");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}