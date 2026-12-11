# FoodRush — projet de conception UML

- **Établissement :** INSAT, Institut National des Sciences Appliquées et de Technologie (Université de Carthage, Tunis)
- **Groupe :** Yassine Ben Ameur, Ayette Batbout, Elyes Nouira, Mohamed Omar El Ghazi, étudiants en cycle ingénieur, filière Réseaux Informatiques et Télécommunications (RT)
- **Enseignante :** Madame Sonia BOUZIDI, maître de conférences en informatique

**FoodRush : livraison de repas par application.**
Une start-up met en relation des clients, des restaurants et des livreurs indépendants dans les villes universitaires, avec des frais réduits pour les étudiants et un programme de fidélité.

Le repo contient la conception complète, rendue en trois jalons, et un prototype Java qui en implémente une partie.

## Contenu du repo

| Dossier / fichier | Contenu |
|---|---|
| [Cahier_des_charges.pdf](Cahier_des_charges.pdf) | Le sujet : exigences fonctionnelles et règles métier |
| [J1/](J1/) | **Analyse des besoins** : L1 analyse du cahier des charges (acteurs, exigences, règles RM-01 à RM-12), L2 cas d'utilisation (global et par paquetage fonctionnel), L3 descriptions textuelles des cas prioritaires |
| [J2/](J2/) | **Domaine et dynamique** : L4 activités métier, L5 modèle du domaine (classes d'analyse), L6 séquences système et machines à états (Commande, Livreur) |
| [J3/](J3/) | **Conception et architecture** : L7 classes participantes, séquences détaillées, classes de conception, paquetages, traçabilité des exigences ; L8 composants, déploiement et évolution |
| [Rapport_final_FoodRush.pdf](Rapport_final_FoodRush.pdf) | Synthèse des trois jalons |
| [prototype/](prototype/) | Prototype Java fidèle au modèle de conception (voir ci-dessous) |

Chaque jalon contient son rapport PDF et un dossier `diagrammes/` avec les sources PlantUML (`.puml`) de toutes les figures.

---

## Prototype

Le prototype implémente deux des cas prioritaires décrits en L3 :

| Cas | Acteur | Séquence détaillée suivie |
|---|---|---|
| **Passer une commande** | Client | J3 fig. 06 |
| **Traiter une commande** (accepter, signaler prête, refuser) | Restaurateur | J3 fig. 07 et 08 |

Les deux cas s'enchaînent : la commande que le client crée est celle que le restaurateur traite ensuite. On parcourt ainsi la machine à états de la Commande (J2 fig. 13) :
`PAYEE / A_PAYER_A_LA_LIVRAISON → ACCEPTEE → EN_PREPARATION → PRETE`, ou bien `→ ANNULEE` avec remboursement.

**Source de vérité :** la conception J1 + J2 + J3. J1 fournit les règles métier, J2 la machine à états de la Commande, et J3 les classes et les séquences de conception (fig. 06, 07, 08, 12 à 15 et 17). Rien n'est inventé en dehors des écarts listés plus bas.

### Lancer

Il faut Java 17 ou plus. Double-cliquez sur [prototype/lancer.bat](prototype/lancer.bat), ou tapez `.\lancer.bat` dans un terminal ouvert dans le dossier `prototype`. Le script compile puis ouvre l'application.

L'**écran d'accueil** s'ouvre. On y choisit l'application, puis on saisit le nom du compte :
- **Application client** + `Sami` : ouvre l'application client (dialogue `EcranPanier`) ;
- **Application restaurant** + `La Pizzeria` : ouvre l'application restaurant (dialogue `EcranCommandesRestaurant`).

Le bouton **← Changer d'application**, en haut à droite, ramène à l'accueil. Le **journal**, en bas de la fenêtre, affiche les notifications, les changements de statut de la commande et les appels aux systèmes externes simulés.

### Scénario de démo

1. Entrez dans l'application client avec `Sami`, puis cliquez sur **Valider le panier** : le récapitulatif s'affiche (réduction, frais de livraison, total).
2. Choisissez **CARTE**, puis **Confirmer la commande** : la commande **CMD-0001** est créée.
3. Cliquez sur **← Changer d'application**, puis entrez dans l'application restaurant avec `La Pizzeria`. Cliquez sur **Ouvrir la commande** (`CMD-0001` est déjà saisi).
4. Cliquez sur **Accepter**, puis sur **Signaler prête**.

Dans l'application client, les boutons « Remplir le panier (démo) » remettent un panier de départ. « 1 boisson (3 DT) » sert à tester le minimum de 10 DT (RM-05).

Le total dépend du jour et de l'heure (réduction étudiante du lundi au jeudi, majoration aux heures de pointe). Un lundi, mardi, mercredi ou jeudi aux heures de pointe, on retrouve exactement l'exemple de Sami du rapport : **20,200 DT**.

### Organisation du code : un paquetage Java par paquetage UML (J3 fig. 17)

```
prototype/src/
  ihm/        EcranPanier, EcranCommandesRestaurant              «boundary» (écrans Swing)
              Ui (utilitaires d'affichage, aucune logique métier)
  controle/   CtrlCommande, CtrlTraitementCommande               «control»
  commandes/  Commande, LigneCommande, StatutCommande            «entity»
  paiement/   Paiement
  comptes/    Utilisateur, Client, Restaurateur, Livreur, Panier, LignePanier, Abonnement
  catalogue/  Restaurant, Horaire, Plat, JourSemaine
  commun/     Adresse, ModePaiement
  Main.java   données de démo (Sami, 2 pizzas, 18 DT) et écran d'accueil
```

Dans les contrôles, chaque appel est commenté avec le message correspondant de la séquence détaillée (`// p := getPanier()`, `// accepter(tempsPreparation)`…).

### Règles métier implémentées

| Règle | Où |
|---|---|
| RM-01 à RM-04 : frais de livraison (2 DT, +0,5 DT/km au-delà de 3 km, +1 DT en heure de pointe, gratuits pour un abonné au-delà de 15 DT) | `Panier.calculerFraisLivraison` |
| RM-05 : 10 DT minimum | `Panier.verifierDisponibilite` |
| RM-06 : −10 % pour un étudiant, du lundi au jeudi | `Panier.calculerTotal` + `Client.estEtudiantJustifie` |
| RM-11, RM-12 : espèces refusées au-delà de 60 DT ou après un refus de livraison | `CtrlCommande.especesAutorisees` |
| EF-31 : cumul de points | `Client.crediterPoints` |
| EF-14 : code de confirmation à 4 chiffres | `Commande.genererCode` |
| Gardes de la machine à états | `Commande.accepter / refuser / marquerPrete` (toute transition absente du diagramme est refusée) |
| Ordre de la séquence : valider le panier avant de confirmer | `CtrlCommande.confirmerCommande` refuse une confirmation sans validation, et un panier validé ne sert qu'à une commande |

### Cas d'erreur couverts

Chaque erreur s'affiche dans une fenêtre d'alerte, et rien n'est enregistré.

| Situation | Message |
|---|---|
| Accueil : nom vide ou compte inconnu | « Saisissez un nom de compte. » / « Compte introuvable : … » |
| Panier < 10 DT, restaurant fermé ou plat en rupture | « Panier refusé : … (RM-05). » |
| Espèces au-delà de 60 DT ou après un refus de livraison | « Espèces refusées : … (RM-11) ou … (RM-12). » |
| Confirmer sans avoir validé le panier | impossible : le bouton reste grisé (et le contrôle refuse aussi) |
| Restaurant : numéro vide ou inconnu | « Saisissez un numéro de commande… » / « Aucune commande … » |
| Transition interdite (accepter deux fois, refuser après acceptation, « prête » avant acceptation…) | « Action impossible (…) : la commande est au statut … » |
| Temps de préparation hors limites | impossible : le champ n'accepte que 1 à 120 min |
| Erreur Java imprévue | fenêtre « Erreur inattendue » (l'appli tourne sans console) |
| Java absent au lancement | `lancer.bat` affiche « Java introuvable » |

### Ce qui est simulé ou hors périmètre

- **Acteurs externes simulés :** SystemePaiement accorde toujours le paiement, et ServiceCartographie renvoie toujours 5 km (la distance de la résidence de Sami dans le rapport).
- **Notifications :** elles s'affichent dans le journal (`>> [Notification -> …]`).
- **Persistance :** les commandes sont gardées en mémoire ; `Commande.trouver(numero)` les lit dans un registre statique. Il n'y a pas de base de données.
- **Hors du prototype :** code promo, options et suppléments, annulation au bout de 5 min sans réponse (RM-07), recherche de livreur (cas « Effectuer une livraison »). Le panier est pré-rempli, car le cas « Composer son panier » est lui aussi hors périmètre.
- **Ajouts pour la démo, sans logique métier :** l'écran d'accueil (sans mot de passe), la barre « Remplir le panier (démo) », le journal et la classe `Ui` (thème graphique).

### Écarts assumés par rapport au modèle

Chacun est le plus petit ajout nécessaire pour que le code tourne :

1. **`Commande(p, a, pa)` reçoit aussi le client.** Le modèle navigue `Commande → Client`, mais ni le constructeur ni le Panier (navigation `Client → Panier` seulement) ne le fournissent.
2. **`Panier` garde le détail de son dernier `calculerTotal`** (montant des plats, réduction, distance, frais) et l'expose par des accesseurs. Ainsi, `Commande` peut remplir ses attributs `montantPlats`, `reduction`, `distanceKm` et `fraisLivraison`, alors que `calculerMontantPlats` et `calculerFraisLivraison` restent privées comme dans le modèle.
3. **Accesseurs simples ajoutés** (`getNom`, `getPlat`, `getQuantite`, `getMode`, `getNumero`, `getStatut`…) et **`CtrlTraitementCommande.getCommandeConsultee()`** : dans la séquence fig. 07, l'écran repasse `c` au contrôle alors que `consulterCommande` ne renvoie qu'un `String`.
4. **Taux des points de fidélité :** le cahier des charges ne le fixe pas. Le prototype prend l'hypothèse de 1 point par DT entier.
