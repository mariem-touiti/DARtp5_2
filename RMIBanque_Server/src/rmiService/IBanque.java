package rmiService;

import metier.Compte;

import java.rmi.Remote;
import java.rmi.RemoteException;

// Interface distante du service bancaire
public interface IBanque extends Remote {

    String creerCompte(Compte c) throws RemoteException;

    String getInfoCompte(int code) throws RemoteException;
}