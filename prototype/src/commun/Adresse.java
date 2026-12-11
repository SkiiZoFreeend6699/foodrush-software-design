package commun;

/** J3 fig. 14 — Adresse (paquetage commun). */
public class Adresse {
    private String rue;
    private String ville;
    private String codePostal;
    private double latitude;
    private double longitude;

    public Adresse(String rue, String ville, String codePostal, double latitude, double longitude) {
        this.rue = rue;
        this.ville = ville;
        this.codePostal = codePostal;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        return rue + ", " + codePostal + " " + ville;
    }
}
