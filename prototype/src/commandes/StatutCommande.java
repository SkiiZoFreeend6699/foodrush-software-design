package commandes;

/** J3 fig. 15 — «enumeration» StatutCommande : les états de la machine à états (J2 fig. 13). */
public enum StatutCommande {
    A_PAYER_A_LA_LIVRAISON,
    PAYEE,
    ACCEPTEE,
    EN_PREPARATION,
    PRETE,
    EN_LIVRAISON,
    LIVREE,
    ANNULEE,
    EN_RECLAMATION,
    REMBOURSEE
}
