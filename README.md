# TP5 – Activité 5-2 : Service de banque avec RMI et JNDI



## Objectif

Développer une application répartie qui gère des **comptes bancaires** avec **Java RMI**, puis utiliser **JNDI** pour l'enregistrement (binding) et la recherche (lookup) de l'objet distant.

Un compte est défini par un **code** (`int`), un **solde** (`double`) et une **date de création** (`Date`).
Le serveur offre deux services distants :
- **créer un compte** avec un code et une somme initiale (si le code n'existe pas déjà) ;
- **consulter un compte** à partir de son code.

## Structure

```
 ├── RMIBanque_Server
 │    └── src
 │         ├── metier
 │         │     └── Compte.java             // classe Serializable
 │         ├── rmiService
 │         │     ├── IBanque.java            // interface distante
 │         │     └── BanqueImpl.java         // implémentation
 │         ├── rmiServer
 │         │     ├── BanqueServer.java       // version RMI registry (Naming)
 │         │     └── BanqueServerJNDI.java   // version JNDI (étape 5)
 │         └── jndi.properties
 ├── RMIBanque_Client
 │    └── src
 │         ├── rmiClient
 │         │     ├── BanqueClient.java       // version Naming.lookup
 │         │     └── BanqueClientJNDI.java   // version JNDI (étape 5)
 │         └── jndi.properties
 └── banqueClient.jar                        // IBanque + Compte
```

## Étape 2 : Développement du serveur

### Classe `Compte` (package `metier`)
Elle implémente `Serializable`, car un objet `Compte` est **envoyé du client vers le serveur** dans `creerCompte(Compte c)`.

### Interface distante `IBanque` (package `rmiService`)

```java
public interface IBanque extends Remote {
    String creerCompte(Compte c) throws RemoteException;
    String getInfoCompte(int code) throws RemoteException;
}
```

### Implémentation `BanqueImpl`
- Hérite de `UnicastRemoteObject` et implémente `IBanque`.
- Garde tous les comptes dans une `Map<Integer, Compte>` (clé = code).
- `creerCompte` refuse un code qui existe déjà (`putIfAbsent`).
- `getInfoCompte` renvoie les informations du compte, ou un message d'erreur si le code n'existe pas.

### Serveur `BanqueServer` (package `rmiServer`)
Active l'annuaire RMI sur le port `1099`, crée un `BanqueImpl` et le publie avec `Naming.rebind("rmi://localhost:1099/BanqueService", banque)`.

## Étape 3 : Développement du client

### Exporter l'interface et la classe dans un JAR
Le client a besoin de `IBanque` et `Compte` seulement (pas de `BanqueImpl`).
Après `Build` → `Build Project`, dans le Terminal du projet serveur :

```
cd out\production\RMIBanque_Server
jar cf banqueClient.jar rmiService\IBanque.class metier\Compte.class
```

### Ajouter le JAR au projet client
`File` → `Project Structure` → `Modules` → `Dependencies` → `+` → `JARs or Directories` → choisir `banqueClient.jar` → `OK`.

### Client `BanqueClient`
Cherche l'objet distant avec `Naming.lookup("rmi://localhost:1099/BanqueService")`, puis affiche un menu :
`1` Créer un compte, `2` Consulter un compte, `0` Quitter.

## Étape 4 : Exécution (RMI registry)

1. Lancer `BanqueServer`.
2. Lancer `BanqueClient`.


Le client crée des comptes et les consulte. La création d'un compte avec un code qui existe déjà est refusée, et la consultation d'un code inexistant renvoie une erreur.

## Étape 5 : Utilisation de JNDI

Au lieu d'utiliser directement `LocateRegistry` / `Naming`, on passe par **JNDI** avec un `InitialContext`.

### Fichier `jndi.properties` (dans `src`, côté serveur et côté client)

```
java.naming.factory.initial=com.sun.jndi.rmi.registry.RegistryContextFactory
java.naming.provider.url=rmi://localhost:1099
```

`InitialContext` lit ce fichier automatiquement : il sait qu'il doit utiliser le registre RMI à l'adresse `rmi://localhost:1099`.

### Serveur `BanqueServerJNDI` : binding

```java
LocateRegistry.createRegistry(1099);   // le registre RMI sert d'annuaire à JNDI
Context ctx = new InitialContext();
ctx.rebind("BanqueService", new BanqueImpl());
```

### Client `BanqueClientJNDI` : lookup

```java
Context ctx = new InitialContext();
IBanque stub = (IBanque) ctx.lookup("BanqueService");
```

### Exécution
1. Lancer `BanqueServerJNDI`.
2. Lancer `BanqueClientJNDI`.


La communication RMI fonctionne toujours correctement avec l'enregistrement et la recherche via JNDI.

## Synthèse

Le serveur RMI gère tous les comptes de manière centralisée. Le client appelle `creerCompte` et `getInfoCompte` comme des méthodes locales, mais elles s'exécutent sur le serveur. La classe `Compte` est **sérialisable** pour pouvoir être transmise sur le réseau, et le client ne reçoit que l'interface `IBanque` et la classe `Compte` dans un JAR.
Avec **JNDI**, le code n'utilise plus directement `Naming` : il passe par une interface standard (`InitialContext`, `bind`, `lookup`). La configuration (type d'annuaire et adresse) est placée dans `jndi.properties`, ce qui permet de changer d'annuaire sans modifier le code.
