package catalogue;

/** J3 fig. 14 — «enumeration» JourSemaine. */
public enum JourSemaine {
    LUNDI, MARDI, MERCREDI, JEUDI, VENDREDI, SAMEDI, DIMANCHE;

    /** Correspondance avec java.time.DayOfWeek (LUNDI = 1 ... DIMANCHE = 7). */
    public static JourSemaine de(java.time.DayOfWeek j) {
        return values()[j.getValue() - 1];
    }
}
