package metier;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

// Classe sérialisable : un objet Compte peut être envoyé du client au serveur
public class Compte implements Serializable {

    private static final long serialVersionUID = 1L;

    private int code;
    private double solde;
    private Date dateCreation;

    public Compte(int code, double solde) {
        this.code = code;
        this.solde = solde;
        this.dateCreation = new Date();
    }

    public Compte(int code, double solde, Date dateCreation) {
        this.code = code;
        this.solde = solde;
        this.dateCreation = dateCreation;
    }

    public int getCode() {
        return code;
    }

    public double getSolde() {
        return solde;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    @Override
    public String toString() {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return "Compte [code = " + code + ", solde = " + solde
                + " DT, date de création = " + format.format(dateCreation) + "]";
    }
}