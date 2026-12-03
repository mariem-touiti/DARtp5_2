package rmiClient;

import rmiService.IBanque;

import javax.naming.Context;
import javax.naming.InitialContext;

// Étape 5 : client qui cherche l'objet distant via JNDI
// La configuration JNDI est lue dans le fichier src/jndi.properties
public class BanqueClientJNDI {

    public static void main(String[] args) {
        try {
            Context ctx = new InitialContext();

            // Lookup de l'objet distant via JNDI (au lieu de Naming.lookup)
            IBanque stub = (IBanque) ctx.lookup("BanqueService");
            System.out.println("Connecté au service bancaire via JNDI.");

            BanqueClient.menu(stub);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}