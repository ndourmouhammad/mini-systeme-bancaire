package sn.mouhammad.isi.minisystemebancaire.utils;

public class BankingUtils {

    /**
     * Calcule la mensualité d'un crédit.
     * Formule : M = P * [r(1+r)^n] / [(1+r)^n – 1]
     * Mais pour faire simple comme demandé (calcul mensualité basique) :
     * (Montant + (Montant * Taux)) / Durée
     * @param montant Le montant du crédit
     * @param tauxInteret Annuel en pourcentage (ex: 5.0 pour 5%)
     * @param dureeMois Nombre de mois
     * @return La mensualité arrondie à l'entier supérieur
     */
    public static int calculerMensualite(int montant, double tauxInteret, int dureeMois) {
        if (dureeMois <= 0) return 0;
        double interetTotal = montant * (tauxInteret / 100);
        double totalARembourser = montant + interetTotal;
        return (int) Math.ceil(totalARembourser / dureeMois);
    }

    /**
     * Génère un numéro de carte bancaire aléatoire (16 chiffres).
     */
    public static String generateCardNumber() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            sb.append((int) (Math.random() * 10));
        }
        return sb.toString();
    }

    /**
     * Génère un CVV aléatoire (3 chiffres).
     */
    public static String generateCVV() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            sb.append((int) (Math.random() * 10));
        }
        return sb.toString();
    }
    /**
     * Calcule les frais bancaires selon le type et le montant de la transaction.
     * @param montant Transaction
     * @param type Type de frais
     * @return Le montant des frais
     */
    public static int calculerFrais(int montant, sn.mouhammad.isi.minisystemebancaire.enumeration.TypeFrais type) {
        switch (type) {
            case TENUE_COMPTE: return 1000;
            case VIREMENT: return (int) (montant * 0.01); // 1%
            case RETRAIT_GAB: return 500;
            case CARTE: return 5000;
            case INCIDENT: return 2000;
            default: return 0;
        }
    }
}
