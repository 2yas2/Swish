<p align="center">
  <img src="docs/swish-logo.png" alt="Swish" width="420">
</p>

Swish transforme un téléphone Android en télécommande pour un PC : souris, clics, molette, et contrôle d'un diaporama avec un pointeur laser.
Un serveur Java tourne sur le PC et reçoit les commandes du téléphone sur une connexion TCP, puis les rejoue avec `java.awt.Robot`.

Projet de L3 Informatique (CY Cergy Paris Université), réalisé en binôme.

## Équipe

| Nom | E-mail |
|---|---|
| Yassine Ait Talb | yassine.ait-talb@etu.cyu.fr |
| Youssef Boumrah | youssef.boumrah@etu.cyu.fr |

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
| `LASER <ON\|OFF>` ou `LASER <x> <y>` | x et y en millièmes de l'écran (0 à 1000) | pointeur laser rouge (voir plus bas) |
| `BYE` | aucun | ferme la session |

Toutes les commandes sauf `HELLO` et `PING` sont refusées tant que `HELLO` n'a pas été reçu.
Une commande invalide (commande inconnue, mauvais nombre d'arguments, valeur non entière ou hors bornes) est rejetée : le serveur la note dans le journal `serveur.log` et répond `REFUSED motif=<raison>`, par exemple `REFUSED motif=Phone is not defined`. La session continue.
Si le téléphone ne donne plus de nouvelles pendant 15 secondes, le serveur coupe la connexion.

### Pointeur laser côté PC

Le pointeur laser est un petit rond rouge de 10 px, affiché par le serveur dans une fenêtre sans bord, transparente et toujours au premier plan (`LaserPointer.java`).

- **`LASER ON`** : le serveur retient la position de la souris, déplace la souris dans le coin en bas à droite pour qu'elle ne gêne pas la présentation, puis affiche le rond rouge au centre de l'écran.
- **`LASER x y`** : le rond rouge se place à x/1000 de la largeur et y/1000 de la hauteur de l'écran.
- **`LASER OFF`** : le rond rouge disparaît et la souris revient exactement là où elle était avant `LASER ON`.
- Si la session se termine alors que le laser est allumé (connexion perdue, délai dépassé), le serveur fait automatiquement comme pour un `LASER OFF`.

## Versions utilisées

| Outil | Version |
|---|---|
| Android Studio | 2026.2.3 (build AI-262.10968.63.2623.17128235), la dernière version au moment du rendu |
| Gradle | 9.6.0 (wrapper fourni dans `mobile/`) |
| Android Gradle Plugin | 9.4.1 |
| Java (application) | code compilé en Java 11 (`sourceCompatibility` / `targetCompatibility`) ; Gradle tourne avec un JDK 25, téléchargé automatiquement |
| Java (serveur) | Java 17 ou plus récent, testé avec OpenJDK 21 |
| Bibliothèques | AndroidX AppCompat 1.8.0, Activity 1.8.0, ConstraintLayout 2.1.4, Material 1.14.0 |
| `minSdk` | 26 (Android 8.0) |
| `compileSdk` / `targetSdk` | 37 |

### API 30

**L'application fonctionne sur API 30.** Elle s'installe sur tout téléphone à partir d'Android 8.0 (API 26), donc API 30 comprise. Elle a été testée sur l'émulateur en API 28 (Android 9) et en API 37 : connexion, souris, présentation, laser et réglages.

**Le code n'utilise aucune fonction au-delà de l'API 26.** Android Lint ne signale aucune erreur `NewApi`. Le `minSdk` est à 26 et non plus bas pour deux raisons :
- l'attribut `android:min` du curseur de sensibilité (`SeekBar`) n'existe qu'à partir de l'API 26 ;
- l'icône adaptative de l'application aussi.

**Pourquoi `compileSdk` et `targetSdk` sont à 37 et non à 30 :**
- Ce sont les valeurs du projet créé avec la dernière version d'Android Studio.
- Les bibliothèques AndroidX utilisées (Activity 1.8, AppCompat 1.8) exigent un `compileSdk` d'au moins 34. Avec 30, le projet ne compile plus.
- Ces valeurs n'imposent pas un téléphone récent : elles indiquent seulement la version d'Android pour laquelle l'application est compilée et testée.
- Le seul effet visible de `targetSdk` 37 est l'affichage en plein écran imposé à partir d'Android 15. Les écrans le gèrent avec `android:fitsSystemWindows="true"` : rien ne passe sous la barre d'état. Sur API 30, cet attribut n'a pas d'effet particulier.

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

## Activités

L'application a 4 activités, toutes en portrait. Elles étendent `Activity` et utilisent le thème `Theme.Swish.Interface`.

| Activité | Rôle |
|---|---|
| `ConnexionActivity` | écran de lancement (`LAUNCHER`) : saisie de l'IP du PC, demande de connexion, attente de la réponse du serveur |
| `SourisActivity` | souris au gyroscope (bouton Bouger), clic gauche, double clic, clic droit, zones de défilement |
| `PresentationActivity` | diaporama : précédent, suivant, lancer (F5), quitter (Échap), pointeur laser au gyroscope |
| `ReglagesActivity` | sensibilité de la souris (5 à 60) et inversion des axes |

**`ConnexionActivity`**
- L'IP saisie est enregistrée dans les `SharedPreferences` (`swish_prefs`) et proposée au prochain lancement.
- Au clic sur « Se connecter », le bouton est désactivé pendant l'attente. L'écran souris ne s'ouvre que si le serveur répond `OK`. Sinon, un toast affiche la raison du refus.
- Cycle de vie : dans `onRestart()`, c'est-à-dire quand on revient sur cet écran depuis la souris, la session est fermée avec `Liaison.deconnecter()`. Dans `onDestroy()`, l'écouteur de connexion est retiré de `Liaison` pour éviter une fuite mémoire.

**`SourisActivity`**
- Tant que le doigt reste posé sur « Bouger », les mouvements du téléphone déplacent le curseur.
- « Clic gauche » utilise un `GestureDetector` : un appui simple envoie `CLICK L` et un double appui `CLICK DOUBLE`. « Clic droit » envoie `CLICK R`.
- Les deux zones de défilement transforment le glissement du doigt en `SCROLL n`, à raison d'un cran tous les 20 pixels.
- Cycle de vie :
  - `onResume()` relit les réglages (sensibilité, inversion) et abonne l'écran au gyroscope.
  - `onPause()` désabonne le gyroscope et arrête le mouvement en cours. La souris ne bouge donc jamais quand l'écran n'est plus visible, et le capteur ne vide pas la batterie en arrière-plan.

**`PresentationActivity`**
- Les boutons envoient `KEY PREV`, `KEY NEXT`, `KEY F5` et `KEY ESC`. Les touches Volume + et Volume − (`onKeyDown`) changent aussi de diapositive.
- L'écran reste allumé pendant la présentation (`FLAG_KEEP_SCREEN_ON`).
- Cycle de vie : `onResume()` abonne l'écran au gyroscope. `onPause()` le désabonne et éteint le laser s'il était allumé (`LASER OFF`).

**`ReglagesActivity`**
- Chaque changement est enregistré tout de suite dans les `SharedPreferences`. Au retour sur la souris, `SourisActivity.onResume()` relit les valeurs, donc les réglages s'appliquent sans redémarrer.

## Intents

**Intents explicites entre les écrans**, avec `startActivity` :
- `ConnexionActivity` → `SourisActivity`, quand le serveur a répondu `OK` ;
- `SourisActivity` → `PresentationActivity` (bouton Présentation) ;
- `SourisActivity` → `ReglagesActivity` (bouton Réglages).

Le retour se fait avec le bouton Retour d'Android, qui ferme l'activité du dessus.

**Intents vers le service**, avec `startService`. Les écrans ne les créent pas eux-mêmes : ils passent par la classe `Liaison`. Chaque intent cible `ConnexionService` et porte une action :

| Méthode de `Liaison` | Action | Extras (`putExtra`) |
|---|---|---|
| `demarrer(ip, port)` | `CONNECTER` | `ip` (String), `port` (int) |
| `envoyer(commande)` | `ENVOYER` | `COMMANDE` (String), par exemple `"MOVE 3 -2"` |
| `deconnecter()` | `DECONNECTER` | aucun |

Le service lit l'action dans `onStartCommand()`, puis récupère les extras avec `getStringExtra` et `getIntExtra`.

**Intent-filter** : seule `ConnexionActivity` déclare `MAIN` et `LAUNCHER` dans le manifest. C'est l'écran qui s'ouvre depuis l'icône de l'application.

## Service

`ConnexionService` est un service démarré (`startService`) qui garde la connexion avec le PC pendant qu'on passe d'un écran à l'autre. Il renvoie `START_NOT_STICKY` : si Android le tue, il n'est pas relancé tout seul, car il faudrait de toute façon se reconnecter.

Le réseau ne peut pas tourner sur le thread principal d'Android. Le service utilise donc 3 threads :
1. **Session** (`TacheService`) : il ouvre la socket (5 s maximum), envoie `HELLO`, puis `PING` toutes les 5 secondes.
2. **Envoi** (`TacheEnvoi`) : un thread court par commande envoyée par les écrans.
3. **Lecture** (`TacheLecture`) : il lit les réponses du serveur. La première décide : `OK` ouvre l'écran souris, `REFUSED motif=...` déclenche un toast. Les `REFUSED` suivants concernent une seule commande et sont seulement journalisés.

Cycle de vie : `onDestroy()` arrête la boucle et interrompt le thread de session, qui envoie `BYE` et ferme la socket.

## Capteurs

**Capteur utilisé** : le **gyroscope** (`Sensor.TYPE_GYROSCOPE`), dans `SourisActivity` et `PresentationActivity`.

**Pourquoi le gyroscope** : il mesure directement la vitesse de rotation du téléphone, en radians par seconde, sur chaque axe. Pour déplacer un curseur, c'est exactement ce qu'il faut : tourner le téléphone vite déplace le curseur vite, et ne plus bouger l'arrête. L'accéléromètre, lui, mesure aussi la gravité et réagit mal aux petites rotations du poignet.

**Fréquence** : `SensorManager.SENSOR_DELAY_GAME`, soit environ 50 mesures par seconde, assez pour un mouvement fluide. L'écran ne s'abonne au capteur que dans `onResume()` et se désabonne dans `onPause()`.

**Transformation des valeurs en `MOVE dx dy`** dans `SourisActivity.onSensorChanged()`, quand « Bouger » est maintenu :
1. Calcul du déplacement :
   ```java
   dx = -values[2] * sensibilite;   // rotation autour de l'axe vertical : gauche / droite
   dy = -values[0] * sensibilite;   // rotation autour de l'axe horizontal : haut / bas
   ```
   La sensibilité vient des réglages, de 5 à 60 (25 par défaut). Si « Inverser les axes » est coché, `dx` et `dy` changent de signe.
2. Les déplacements sont **cumulés** (`cumulX`, `cumulY`). Les fractions de pixel sont gardées, et les petits mouvements finissent ainsi par déplacer le curseur.
3. Au plus **un `MOVE` toutes les 20 ms**, et seulement si le déplacement fait au moins un pixel entier. On envoie la partie entière, et le reste est gardé pour la mesure suivante. Ainsi, le réseau n'est pas saturé.

**Pointeur laser** dans `PresentationActivity.onSensorChanged()` :
- À l'appui, l'appli envoie `LASER ON`, puis place le pointeur au centre avec `LASER 500 500`.
- Tant que le doigt est posé, la position est mise à jour avec `x -= values[2] * 2` et `y -= values[0] * 2`, bornée entre 0 et 100 (% de l'écran). Elle est multipliée par 10 et envoyée au plus toutes les 30 ms avec `LASER x y` (0 à 1000), ce qui donne un mouvement plus fin qu'avec des pourcentages entiers.
- Au relâchement, l'appli envoie `LASER OFF`.

**Sans gyroscope** : les boutons Bouger et Laser sont désactivés. Sur l’écran souris, un toast affiche « Gyroscope indisponible ».

## Interface

L'application utilise un thème sombre reprenant les couleurs du logo : des boutons arrondis, le cyan pour l'action principale de chaque écran et le violet pour le laser. Tous les écrans sont en portrait.
Les styles sont dans `res/values/themes.xml` et les couleurs dans `res/values/colors.xml`. Les fonds des boutons et des zones sont dans `res/drawable/`. Le logo est dans `res/drawable-nodpi/` et l'icône de l'application dans `res/mipmap-*`.

## Organisation du code

```
server/Server/src/
  Server.java              écoute sur le port, une session à la fois, délai de 15 s
  ServerSession.java       lecture des lignes, vérification des commandes
  Message.java             découpe d'une ligne en commande et arguments
  Simulation.java          actions souris et clavier (java.awt.Robot), laser
  LaserPointer.java        fenêtre du pointeur laser rouge (Swing)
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

## Sources

- Cours et TP de Mobile Computing de la L3 (activités et intents, services, capteurs, réseau sous Android).
- Documentation officielle Android (developer.android.com) : `Activity` et son cycle de vie, `Service`, `SensorManager` et `Sensor.TYPE_GYROSCOPE`, `GestureDetector`, `Handler`.
- Documentation officielle Java : `java.net.ServerSocket` et `Socket`, `java.awt.Robot`, `java.util.logging`.

## Limites connues

- Le serveur gère un seul téléphone à la fois.
- Les échanges ne sont pas chiffrés : le projet est prévu pour un réseau local.
