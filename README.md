# Swish

Swish transforme un téléphone Android en télécommande pour un PC : souris, clics, molette, et contrôle d'un diaporama avec un pointeur laser.
Un serveur Java tourne sur le PC et reçoit les commandes du téléphone sur une connexion TCP, puis les rejoue avec `java.awt.Robot`.

Projet de L3 Informatique (CY Cergy Paris Université), réalisé en binôme.

## Fonctionnement

```
Téléphone Android                          PC
┌──────────────────────┐   TCP (5050)   ┌──────────────────────┐
│ écrans (souris,      │                │ Server               │
│ présentation, ...)   │  HELLO, PING,  │  └ ServerSession     │
│   └ Liaison          │  MOVE, CLICK…  │      └ Simulation    │
│       └ ConnexionService ───────────▶ │        (java.awt.Robot)
└──────────────────────┘ ◀─ OK, REFUSED,└──────────────────────┘
                              PONG
```

- Les écrans n'ont pas à connaître le réseau : ils appellent `Liaison.envoyer("...")`.
- `ConnexionService` est un service Android qui tourne sur trois threads. Le premier ouvre la socket, envoie `HELLO` puis un `PING` toutes les 5 secondes, et envoie `BYE` à la fermeture. Le deuxième envoie les commandes des écrans. Le troisième lit les réponses du serveur.
- À la connexion, l'application attend la réponse au `HELLO`. Si le serveur répond `OK`, l'écran de la souris s'ouvre. Sinon, l'écran de connexion affiche la raison dans un toast : `REFUSED` du serveur, serveur injoignable (5 s), ou pas de réponse (15 s).
- Côté PC, `Server` accepte les connexions, `ServerSession` lit et vérifie chaque ligne, et `Simulation` déplace la souris et appuie sur les touches.

## Protocole

Une commande par ligne en texte, avec les arguments séparés par des espaces. Une ligne fait au plus 256 caractères.

| Commande | Arguments | Effet |
|---|---|---|
| `HELLO <modèle>` | nom du téléphone | ouvre la session, répond `OK` ou `REFUSED motif=...` |
| `PING` | aucun | répond `PONG` (maintien de la connexion) |
| `MOVE <dx> <dy>` | entiers | déplace la souris, bornée aux limites de l'écran |
| `CLICK <L\|R\|DOUBLE>` | | clic gauche, clic droit ou double clic |
| `SCROLL <n>` | entier entre -64 et 64 | molette |
| `KEY <PREV\|NEXT\|F5\|ESC>` | | touches du diaporama |
| `LASER <ON\|OFF>` ou `LASER <x> <y>` | x et y en % de l'écran (0 à 100) | pointeur laser |
| `BYE` | aucun | ferme la session |

Toutes les commandes sauf `HELLO` et `PING` sont refusées tant que `HELLO` n'a pas été reçu.
Une commande invalide (commande inconnue, mauvais nombre d'arguments, valeur non entière ou hors bornes) est rejetée : le serveur la note dans le journal `serveur.log` et répond `REFUSED motif=<raison>`, par exemple `REFUSED motif=Phone is not defined`. La session continue.
Si le téléphone ne donne plus de nouvelles pendant 15 secondes, le serveur coupe la connexion.

## Lancer le projet

**Serveur** (Java 17 ou plus récent, sur le PC à piloter) :

```bash
cd server/Server/src
javac *.java
java Server          # port 5050 par défaut
java Server 6000     # ou un autre port
```

**Application** : ouvrir le dossier `mobile/` dans Android Studio et l'installer sur un téléphone (Android 8.0 minimum).
Dans l'écran de connexion, saisir l'adresse IP du PC. Le téléphone et le PC doivent être sur le même réseau.

Pour tester avec l'émulateur d'Android Studio, faire `adb reverse tcp:5050 tcp:5050` puis se connecter à `127.0.0.1`.

## Interface

L'application utilise un thème sombre reprenant les couleurs du logo : des boutons arrondis, le cyan pour l'action principale de chaque écran et le violet pour le laser. Tous les écrans sont en portrait.
Les styles sont dans `res/values/themes.xml` et les couleurs dans `res/values/colors.xml`. Les fonds des boutons et des zones sont dans `res/drawable/`. Le logo est dans `res/drawable-nodpi/` et l'icône de l'application dans `res/mipmap-*`.

## Organisation du code

```
server/Server/src/
  Server.java              écoute sur le port, une session à la fois, délai de 15 s
  ServerSession.java       lecture des lignes, vérification des commandes
  Message.java             découpe d'une ligne en commande et arguments
  Simulation.java          actions souris et clavier (java.awt.Robot)
  ProtocoleException.java  erreur de protocole
mobile/app/src/main/java/fr/cyu/swish/
  ConnexionActivity.java   saisie de l'adresse du PC
  ConnexionService.java    service réseau (threads de session, d'envoi et de lecture)
  Liaison.java             lien entre les écrans et le service, résultat de la connexion
  SourisActivity.java      souris au gyroscope, clics, molette
  PresentationActivity.java  diaporama et pointeur laser
  ReglagesActivity.java    sensibilité, inversion des axes
```

## Répartition

- **Yassine Ait Talb** : serveur Java, protocole, service de connexion Android et liaison avec les écrans.
- **Youssef Boumrah** : écrans de l'application (souris, présentation, réglages) et thème.

## Limites connues

- Le serveur gère un seul téléphone à la fois.
- Les échanges ne sont pas chiffrés : le projet est prévu pour un réseau local.
