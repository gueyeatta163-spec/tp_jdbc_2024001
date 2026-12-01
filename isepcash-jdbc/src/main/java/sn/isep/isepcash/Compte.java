
package sn.isep.isepcash;

public class Compte {

    private String numero;
    private String titulaire;
    private String type;
    private long solde;

    // Constructeur
    public Compte(String numero, String titulaire, String type, long solde) {
        this.numero = numero;
        this.titulaire = titulaire;
        this.type = type;
        this.solde = solde;
    }

    // Accesseur numero
    public String getNumero() {
        return numero;
    }

    // Accesseur titulaire
    public String getTitulaire() {
        return titulaire;
    }

    // Accesseur type
    public String getType() {
        return type;
    }

    // Accesseur solde
    public long getSolde() {
        return solde;
    }

    // Affichage du compte
    @Override
    public String toString() {
        return "[" + type + "] " + numero + " " + titulaire + " " + solde + " FCFA";
    }
}