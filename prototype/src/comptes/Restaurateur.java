package comptes;

import catalogue.Restaurant;

/** J3 fig. 13 — Restaurateur (Restaurateur 1..* --> 1 Restaurant : gère). */
public class Restaurateur extends Utilisateur {
    private final Restaurant restaurant;

    public Restaurateur(String nom, String email, String telephone, String motDePasse, Restaurant restaurant) {
        super(nom, email, telephone, motDePasse);
        this.restaurant = restaurant;
    }

    /** + getRestaurant() : Restaurant */
    public Restaurant getRestaurant() {
        return restaurant;
    }
}
