package rmiClient;

import metier.Compte;
import rmiService.IBanque;

import java.rmi.Naming;
import java.util.Scanner;

// Étape 3 / Étape 4 : client avec le registre RMI (Naming.lookup)
public class BanqueClient {

    public static void main(String[] args) {
        try {
            // Recherche de l'objet distant dans l'annuaire RMI
            IBanque stub = (IBanque) Naming.lookup("rmi://localhost:1099/BanqueService");
            System.out.println("Connecté au service bancaire (Naming.lookup).");

            menu(stub);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Menu commun, utilisé aussi par BanqueClientJNDI
    public static void menu(IBanque stub) throws Exception {
        Scanner clavier = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== BANQUE =====");
            System.out.println("1. Créer un compte");
            System.out.println("2. Consulter un compte");
            System.out.println("0. Quitter");
            System.out.print("Votre choix : ");
            String choix = clavier.nextLine().trim();

            switch (choix) {
                case "1": {
                    System.out.print("Code du compte : ");
                    int code = Integer.parseInt(clavier.nextLine().trim());
                    System.out.print("Somme initiale : ");
                    double solde = Double.parseDouble(clavier.nextLine().trim());

                    // L'objet Compte est sérialisé et envoyé au serveur
                    String reponse = stub.creerCompte(new Compte(code, solde));
                    System.out.println(reponse);
                    break;
                }
                case "2": {
                    System.out.print("Code du compte : ");
                    int code = Integer.parseInt(clavier.nextLine().trim());
                    System.out.println(stub.getInfoCompte(code));
                    break;
                }
                case "0":
                    System.out.println("Au revoir.");
                    return;
                default:
                    System.out.println("Choix invalide.");
            }
        }
    }
}