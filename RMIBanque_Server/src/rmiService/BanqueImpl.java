package rmiService;

import metier.Compte;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Implémentation du service bancaire
public class BanqueImpl extends UnicastRemoteObject implements IBanque {

    // Tous les comptes gérés par le serveur (code -> compte)
    private Map<Integer, Compte> comptes = new ConcurrentHashMap<>();

    public BanqueImpl() throws RemoteException {
        super();
    }

    @Override
    public String creerCompte(Compte c) throws RemoteException {
        // putIfAbsent : ajoute le compte seulement si le code n'existe pas déjà
        if (comptes.putIfAbsent(c.getCode(), c) != null) {
            System.out.println("Création refusée : le compte " + c.getCode() + " existe déjà");
            return "Erreur : le compte " + c.getCode() + " existe déjà.";
        }

        System.out.println("Compte créé : " + c);
        return "Compte " + c.getCode() + " créé avec succès (solde : " + c.getSolde() + " DT).";
    }

    @Override
    public String getInfoCompte(int code) throws RemoteException {
        Compte c = comptes.get(code);
        System.out.println("Consultation du compte " + code);

        if (c == null) {
            return "Erreur : aucun compte avec le code " + code + ".";
        }
        return c.toString();
    }
}