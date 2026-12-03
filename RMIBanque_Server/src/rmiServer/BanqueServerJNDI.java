package rmiServer;

import rmiService.BanqueImpl;

import javax.naming.Context;
import javax.naming.InitialContext;
import java.rmi.registry.LocateRegistry;

// Étape 5 : serveur qui enregistre l'objet distant via JNDI
// La configuration JNDI est lue dans le fichier src/jndi.properties
public class BanqueServerJNDI {

    public static void main(String[] args) {
        try {
            // Le registre RMI doit être actif : JNDI l'utilise comme annuaire
            LocateRegistry.createRegistry(1099);
            System.out.println("Annuaire RMI démarré sur le port 1099");

            BanqueImpl banque = new BanqueImpl();

            // Contexte JNDI (lit jndi.properties automatiquement)
            Context ctx = new InitialContext();

            // Binding de l'objet distant via JNDI
            ctx.rebind("BanqueService", banque);

            System.out.println("Service bancaire enregistré via JNDI sous le nom : BanqueService");
            System.out.println("Fournisseur JNDI : " + ctx.getEnvironment().get(Context.PROVIDER_URL));
            System.out.println("Serveur prêt, en attente des clients...");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}