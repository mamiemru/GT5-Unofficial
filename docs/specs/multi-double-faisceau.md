# Spec : Radiant Confluence Forge

- **Statut** : brouillon v0.57
- **Branche** : `prototype`
- **Nom** : **Radiant Confluence Forge** (« le multi » dans ce document)

Légende : **[Décidé]** a été demandé ou tranché. **[Proposé]** est une suggestion à valider.
**[Codé]** est déjà dans le prototype.

## 1. Résumé

Un multibloc transforme des items et/ou des fluides en d'autres items et/ou fluides. Pour chaque recette, il réclame des
faisceaux précis, que le joueur doit lui livrer automatiquement par un ensemble de connecteurs reliés à des chambres.

La chaîne complète comporte trois étapes :

1. **Régler** : des émetteurs produisent des faisceaux, que le joueur ajuste avec des miroirs, fusionneurs, diviseurs et
   bloqueurs jusqu'à la bonne valeur.
2. **Stocker** : une chambre alimentée en EU conserve un faisceau, sous forme d'une charge unique.
3. **Livrer** : la recette fixe les faisceaux requis, et une sensor hatch annonce celui qui est aléatoire. Le joueur ouvre
   les bonnes chambres par redstone, et le multi prend tout leur contenu en une seule fois.

Avant la chambre, les faisceaux voyagent à l'air libre, sans tuyau. Entre la chambre et le multi, ils passent par un câble
dédié.

### Noms en jeu

**[Décidé]** Tout ce qui est visible en jeu et dans le code est en anglais. Ce document garde les termes français.

| Terme de la spec | Nom anglais |
|---|---|
| Le multi | Radiant Confluence Forge |
| Faisceau | Radiant Beam |
| Valeur du faisceau | Radiance |
| Émetteur | Radiant Emitter |
| Miroir | Radiant Mirror |
| Fusionneur | Radiant Combiner |
| Diviseur | Radiant Splitter |
| Bloqueur | Radiant Absorber |
| Chambre de stockage | Radiant Containment Chamber |
| Beam hatch de la chambre | Radiant Release Hatch |
| Câble | Radiant Conduit |
| Connecteur du multi | Radiant Intake Hatch |
| Sensor hatch | Radiant Sensor Hatch |
| Hatch de validation | Confluence Trigger Hatch |

Affichage des faisceaux, dans NEI comme dans le contrôleur : **[Décidé]** une case par chambre à ouvrir, sans
multiplication. Dans NEI, elle a la couleur du faisceau. NEI donne aussi le nombre de chambres nécessaires.

## 2. Le faisceau

**[Décidé]** Un faisceau est défini par une valeur entière. Il existe sous deux formes :

| | Faisceau libre | Faisceau scellé |
|---|---|---|
| Produit par | un émetteur | une chambre |
| Nature | continu | une charge unique, prise par le multi |
| Transport | à l'air libre | par câble dédié |
| Miroir, fusionneur, diviseur, bloqueur | agissent dessus | aucun effet possible |
| Destination | une chambre | un connecteur du multi |

**[Décidé]** Un faisceau scellé ne peut plus être ni modifié ni détruit par des moyens classiques. Il ne disparaît que de
deux façons : la chambre qui le contient s'éteint, ou le multi le prend (qu'il l'utilise ou le perde, voir 6.6).

Propagation du faisceau libre :

- **[Décidé]** En ligne droite, sans tuyau. Le trait visible est un rendu purement client.
- **[Proposé]** Sans perte de valeur, sur 64 blocs au maximum.
- **[Proposé]** Un bloc opaque arrête un faisceau libre ; l'air, le verre et les blocs transparents le laissent passer.
- **[Proposé]** Deux faisceaux qui se croisent ne s'influencent pas.
- **[Proposé]** Aucun effet sur les joueurs et les créatures.

Serveur et client :

- Le **serveur** calcule la valeur, le trajet et la cible. Lui seul décide de ce qui est stocké, livré ou consommé.
- Le **client** reçoit les segments et les dessine.
- **[Proposé]** Le serveur ne synchronise que les changements et ne revérifie les obstacles que périodiquement.
- **[Proposé]** Un faisceau ne force jamais le chargement d'un chunk.

## 3. L'émetteur

- **[Décidé]** Il est alimenté en EU, et son voltage seul détermine la valeur émise. Il n'y a pas de circuit
  ni de réglage : un émetteur d'un tier donné émet toujours la même valeur.
- **[Décidé]** Le premier émetteur est en **UV**. Il n'en existe pas en dessous.
- **[Décidé]** La valeur double à peu près à chaque tier, de 3 (UV) à 25 (UIV), selon le tableau ci-dessous.
- **[Décidé]** Le dernier émetteur est en **UIV**.
- **[Décidé]** Il utilise 1 A de son tier. Fournir plus d'ampères n'a aucun effet pour l'instant.
- **[Proposé]** Il y a un émetteur par tier, comme pour les machines GT classiques.
- **[Proposé]** Il consomme cet ampère en continu. Sans énergie suffisante, il n'émet rien.

| UV | UHV | UEV | UIV |
|---|---|---|---|
| 3 | 7 | 13 | 25 |

Les autres valeurs s'obtiennent avec les fusionneurs et les diviseurs. Toutes sont accessibles dès UV, puisque diviser un 3
donne 2 et 1. Avec une seule fusion au maximum, on a déjà 14 valeurs :
3, 6, 7, 10, 13, 14, 16, 20, 25, 26, 28, 32, 38 et 50.

Les tiers s'enchaînent aussi par division : 25 donne 13 et 12, 13 donne 7 et 6, 7 donne 4 et 3.

**[Décidé]** Le coût en EU n'est pas un levier d'équilibrage : il est négligeable à ces tiers. L'intérêt d'un émetteur de
haut tier est de réduire la place et la complexité du montage.

## 4. Les utilitaires

Ils agissent sur les faisceaux libres.

| Utilitaire | Entrées | Sorties | Règle | Exemple |
|---|---|---|---|---|
| Miroir | 1 | 1 | Change la direction, valeur inchangée | 3 → 3 |
| Fusionneur | 2 | 1 | Somme des entrées | 3 + 13 → 16 |
| Diviseur | 1 | 2 | Sortie 1 : `ceil(n / 2)` ; sortie 2 : le reste | 13 → 7 et 6 |
| Bloqueur | 1 | 0 ou 1 | Redstone ON : absorbe tout. OFF : laisse passer | 13 → rien |

- **[Décidé]** Le bloqueur absorbe quand il reçoit un signal redstone.
- **[Décidé]** Le diviseur arrondit toujours sa sortie principale au supérieur.
- **[Codé]** Miroir : un faisceau reçu sur l'une des 4 faces latérales sort par l'avant, orienté à la clé. Avec plusieurs
  faisceaux à la fois, il n'émet rien.
- **[Codé]** Fusionneur : entrées sur toutes les faces sauf l'avant, sortie par l'avant. Une seule entrée active passe
  telle quelle ; à partir de trois, il n'émet rien.
- **[Codé]** Diviseur : entrée par l'arrière, sortie 1 par l'avant, sortie 2 par une face latérale marquée, choisie au
  tournevis. S'il reçoit 1, la sortie 2 n'émet rien.
- **[Codé]** Bloqueur : entrée par l'arrière, sortie par l'avant.
- **[Codé]** Ce sont des blocs simples, sans consommation d'EU.
- **[Codé]** Une machine touchée par un faisceau auquel elle a déjà contribué est dans une boucle : elle s'éteint
  5 secondes, puis réessaie.

```
Émetteur UV (3)   ──┐
                    ├─ Fusionneur (16) ── Diviseur ─┬─ sortie 1 : 8 ── [miroirs] ── Chambre « 8 »
Émetteur UEV (13) ──┘                               └─ sortie 2 : 8 ── Bloqueur ─── Chambre « 8 »
                                                                 (ON : absorbé, OFF : stocké)
```

## 5. La chambre de stockage

- **[Décidé]** Elle stocke un faisceau et doit être alimentée en continu pour le maintenir.
- **[Décidé, provisoire]** Elle consomme 1 A de ZPM en continu, vide ou pleine.
- **[Décidé]** Si elle s'éteint, tout son contenu est perdu.
- **[Décidé]** Sa beam hatch s'ouvre par redstone. Une chambre ouverte met sa charge à disposition du multi.
- **[Décidé]** Pour le joueur, c'est la beam hatch qui libère le faisceau. Dans le code, c'est le multi qui vient lire les
  chambres ouvertes et vider leur charge ; le faisceau visible est un effet de rendu.
- **[Décidé]** C'est un multibloc avec une entrée de faisceau, une beam hatch de sortie et une energy hatch.
- **[Décidé]** Forme de **cavité perlée** : trois cellules rondes en file, séparées par des cols étroits, de 7 × 8 × 13
  (largeur × hauteur × profondeur). L'inspiration est la cavité supraconductrice TESLA.
- **[Proposé]** Les deux bouts sont en Radiant Naquadah Alloy Casing. Le reste reprend les bobines, le châssis et le verre du
  multi, plus un bloc propre à la chambre : Radiant Cavity Shell, en niobium et neutronium cosmique en UHV, puis un métal par tier.
- **[Proposé]** Animation à faire : les trois cellules s'allument une par une pendant le remplissage, dans la couleur de la
  charge.
- **[Décidé]** Le contrôleur est dans le bout avant, en bas au centre, et non au sol : 2 blocs sous la hatch centrale.
  L'entrée de faisceau et la beam hatch de sortie sont obligatoirement au centre d'une face.
- **[Proposé]** Ces deux places sont le centre de la face avant et celui de la face arrière, une hatch sur chacune, dans
  l'ordre voulu par le joueur. L'energy hatch remplace n'importe quel casing des deux bouts.
- **[Décidé]** Une chambre stocke **une seule charge**, donc une seule valeur. Elle est soit vide, soit pleine.
- **[Proposé]** Une chambre vide se remplit après 6 secondes de faisceau stable en UHV, moins avec un meilleur tier (voir 6.7).
  Si la valeur change pendant ce temps, le remplissage recommence.
- **[Proposé]** Une chambre pleine ignore le faisceau entrant. Une fois vidée, elle se remplit à nouveau toute seule.
- **[Proposé]** Ouvrir une chambre ne la vide pas : elle garde sa charge tant que le multi ne l'a pas prise.
- **[Décidé]** Sa beam hatch est reliée par câble à un connecteur du multi (voir 5.1).
- **[Proposé]** Un chunk déchargé ou un redémarrage du serveur ne compte pas comme une extinction.

### 5.1 Le câble

- **[Décidé]** Il relie la beam hatch d'une chambre à un connecteur du multi.
- **[Décidé]** Il ne se divise pas et ne fusionne pas : un câble relie exactement une chambre à un connecteur.
- **[Décidé]** C'est un simple bloc, **sans tile entity**. Il ne contient jamais de charge et ne mémorise rien : la charge
  reste dans la chambre jusqu'à ce que le multi la prenne.
- **[Décidé]** Un câble peut être coloré. Il se relie seulement aux câbles de **même couleur** : deux couleurs différentes
  ne se connectent pas, ce qui permet de faire passer des lignes côte à côte.
- **[Décidé]** Un câble **non coloré ne se connecte à rien**, pas même à un autre câble non coloré.
- **[Décidé]** Un câble cassé puis reposé conserve sa couleur.
- **[Proposé]** Un câble coloré se relie aux beam hatches et aux connecteurs adjacents, quelle que soit sa couleur.
- **[Proposé]** On le colore avec les sprays GT ou à la table de craft avec un colorant.
- **[Proposé]** Les connexions se déduisent des blocs voisins. La couleur est dans la metadata, limitée à 16 valeurs, déjà
  toutes prises par les 16 couleurs : le câble non coloré est donc un second bloc.
- **[Proposé]** Un câble qui a plus de deux connexions coupe la ligne. C'est ce qui empêche de diviser ou de fusionner.
- **[Décidé]** Lors de la lecture, le multi suit la ligne bloc par bloc, depuis chaque connecteur jusqu'à une beam hatch.
- **[Décidé]** Une ligne compte **64 blocs de câble au maximum**. Au-delà, elle ne donne rien. Le parcours est donc
  toujours borné, même si le câblage forme une boucle : au pire 9 × 64 = 576 blocs par lecture.
- **[Proposé]** Une ligne coupée, ou qui passe par un chunk non chargé, ne donne rien non plus.
- **[Proposé]** Ni coût en EU, ni perte de valeur.
- **[Proposé]** La ligne s'illumine quand le multi prend la charge (rendu client, déclenché par le multi).

**État de la liaison, affiché par la chambre**

- **[Décidé]** Un bouton de la chambre jette la charge stockée. Elle se remplit à nouveau si un faisceau entre encore.
- **[Décidé]** Un bouton du multi jette la recette en cours. **[Codé]** Les ingrédients sont perdus et le
  multi s'éteint, mais les chambres gardent leurs charges.
- **[Décidé]** L'interface de la chambre indique si elle est bien reliée au multi. Sinon, elle affiche une erreur :
  - « Chamber too far » si la ligne dépasse 64 câbles ;
  - « Chamber not connected » dans tous les autres cas (câble absent ou coupé, embranchement, mauvaise couleur, câble non
    coloré).
- **[Proposé]** La chambre suit la ligne depuis sa beam hatch, avec les mêmes règles que le multi, uniquement quand son
  interface est ouverte et une fois par seconde.
- **[Décidé]** L'interface indique aussi si la chambre est ouverte ou fermée (« Open » ou « Closed (needs redstone) »).
- Cet état est informatif : seul le parcours fait par le multi lors de la lecture compte.

### 5.2 Usage avancé : recâblage automatique

**[Décidé]** Un joueur avancé peut casser et poser des câbles avec les placers et breakers du modpack, pour brancher
d'autres chambres sur les mêmes connecteurs et en exploiter plus de 9. C'est possible, mais **jamais obligatoire**.

Exemple : deux lignes de chambres aboutissent près d'un même connecteur. Un bloc de câble posé en P1 relie la ligne 1.
Pour changer, on casse P1 et on pose P2.

```
Chambre 1 ── câble ── [P1] ─┐
                            ├─ câble ── connecteur
Chambre 2 ── câble ── [P2] ─┘
```

Ce que le système garantit pour que cela marche **[Proposé]** :

- La pose par une machine donne le même résultat que la pose par un joueur, sans clé ni interface.
- Casser un câble ne touche jamais à la charge, qui est dans la chambre. Le câble tombe comme un bloc normal.
- Il n'y a rien à reformer : le multi suit les lignes telles qu'elles sont au moment de la lecture (étape 4 de 6.4). Le
  joueur peut donc recâbler pendant la pause.
- Si P1 et P2 sont posés en même temps, la ligne a trois connexions : elle est coupée, et la charge manque.
- Une chambre débranchée reste alimentée, se remplit et garde sa charge.

**[Décidé]** Un recâblage raté fait rater la recette (voir 6.6). C'est au joueur de présenter les bons faisceaux au moment
où le multi lit les chambres.

**[Décidé]** Le multi lit 9 chambres au maximum par livraison. Le recâblage permet de choisir **lesquelles**.

Neuf connecteurs câblés de façon fixe suffisent toujours pour une recette donnée, d'après les limites de 6.2 et 6.3 :

- des faisceaux fixes seuls : 6 chambres au plus ;
- des faisceaux fixes et un aléatoire : 5 + 3 variations = 8 chambres au plus.

Le recâblage sert à enchaîner plusieurs recettes différentes sur un même multi, ou à garder des chambres de réserve.

## 6. Le multibloc

### 6.1 Structure

| Élément | Quantité | Emplacement | Statut |
|---|---|---|---|
| Connecteur de faisceau | 1 à 9 | une face dédiée, en grille 3 × 3 | face [Décidé], taille [Proposé] |
| Sensor hatch | exactement 1 | à définir | [Proposé] |
| Hatch de validation | exactement 1 | à définir | hatch [Décidé], quantité [Proposé] |
| Input Bus / Input Hatch | au moins 1 au total | libre dans les casings | [Décidé] |
| Output Bus / Output Hatch | au moins 1 au total | libre dans les casings | [Décidé] |
| Energy Hatch | au moins 1 | libre dans les casings | [Proposé] |

Les connecteurs forment un pool :

- **[Décidé]** Il n'y a ni côté gauche ni côté droit. Tous les connecteurs sont équivalents, et leur position dans la
  face n'a pas d'importance.
- **[Décidé]** Un connecteur est relié par câble à une seule chambre, et une chambre à un seul connecteur.
- **[Proposé]** Un emplacement sans connecteur se remplit avec un casing. Un connecteur sans câble est ignoré.

**[Décidé]** Forme de **hohlraum** : un four cylindrique couché, doublé d'or, de 11 × 12 × 15 (largeur × hauteur × profondeur).
Les faisceaux entrent par l'arrière. L'inspiration est Pike et al., « A photon-photon collider in a vacuum hohlraum »
(Nature Photonics, 2014).

- **[Décidé]** Contrôleur au centre en bas de l'avant, grille des connecteurs au centre de la face arrière.
- **[Proposé]** Coque en Radiant Naquadah Alloy Casing, où se placent librement les autres hatches.
- **[Décidé]** Quatre blocs propres au multi, avec leurs textures : Radiant Hohlraum Lining (doublure d'or), Radiant Focusing
  Coil (anneaux), Radiant Support Frame (socle) et Radiant Viewport Glass (bande sur le dessus, pour voir l'intérieur).
- **[Décidé]** Ils se fabriquent en UHV. **[Codé]** À l'assembleur, pour un coût à la hauteur du tier (voir 6.7).
- **[Proposé]** Pas de maintenance.
- **[Proposé]** Animation à faire : le cœur prend la couleur du faisceau aléatoire pendant la pause, et chaque charge entre
  avec sa couleur à la livraison.

### 6.2 Recettes

Une recette contient :

- des items et/ou des fluides en entrée, et des items et/ou des fluides en sortie ;
- un ou plusieurs faisceaux fixes, chacun avec une valeur exacte et une quantité de charges, et un faisceau aléatoire éventuel
  en plus (voir 6.3) ;
- une durée et un coût en EU/t.

| | Faisceau fixe | Faisceau aléatoire |
|---|---|---|
| Valeurs différentes par recette | 1 à 6, dans la limite des charges | 0 ou 1 [Décidé] |
| Valeur | 1 à 50 [Décidé] | 1 à 15 (limite du signal redstone) |
| Quantité de charges | 1 à 4 [Décidé] | toujours 1 [Décidé] |

**[Décidé]** Une recette demande **6 charges au maximum** en tout, faisceau aléatoire compris.

Les valeurs élevées dépassent ce que produit un seul émetteur : le joueur doit construire une infrastructure de
fusionneurs et de diviseurs.

L'ordre et l'emplacement ne comptent pas : seul compte l'ensemble des charges reçues.

Exemple : A = 1 charge de 6, B = 2 charges de 5. Comme une chambre ne contient qu'une charge et que tout est pris en une
fois, il faut **une chambre par charge** : ici une chambre « 6 » et deux chambres « 5 », sur trois connecteurs.

#### Recettes réelles

**[Décidé]** Les premières vraies recettes sont les composants des circuits optiques, d'après les recettes du pack
(NewHorizonsCoreMod). **[Codé]** Toutes durent 20 s. Les ingrédients sont ceux du pack, le rendement est meilleur : environ
+25 % en UHV, +50 % en UEV, +75 % en UIV et +100 % en UMV.

**[Décidé]** La difficulté des faisceaux monte avec le tier :

| Tier | Charges livrées | Chambres | Faisceaux |
|---|---|---|---|
| UHV | 2 | 2 | deux valeurs différentes |
| UEV | 3 | 3 | deux valeurs à composer |
| UIV | 4 | 5 | deux ou trois valeurs fixes et un aléatoire à 2 valeurs |
| UMV | 6 | 8 | quatre ou cinq valeurs fixes et un aléatoire à 3 valeurs proches |

- **[Décidé]** Le nombre de chambres monte à chaque tier.
- **[Décidé]** En UMV, les valeurs aléatoires sont proches : le joueur doit lire le signal au niveau près.
- **[Codé]** Deux recettes d'un même item n'ont jamais de valeur en commun.
- **[Décidé]** En UMV, les valeurs fixes sont longues à fabriquer, et la plupart coûtent moins de machines avec un diviseur.

| Sortie | Tier | Entrée principale | Quantité | Faisceaux |
|---|---|---|---|---|
| Raw Exposed Optical Chip | UEV | 8 wafers | 144 | 16 × 2, 10 × 1 |
| Optical CPU Containment Housing | UEV | 8 circuit boards | 12 | 20 × 2, 13 × 1 |
| Optical CPU Containment Housing | UIV | 16 circuit boards | 28 | 28 × 2, 16 × 1, aléatoire 3 ou 10 |
| Optical CPU Containment Housing | UMV | 16 circuit boards | 32 | 47, 44, 40, 36, 24, aléatoire 11, 12 ou 14 |
| Optically Perfected CPU | UHV | 4 puces, 4 boîtiers | 5 | 10 × 1, 7 × 1 |
| Optically Perfected CPU | UEV | 8 puces, 8 boîtiers | 12 | 23 × 2, 14 × 1 |
| Optically Perfected CPU | UIV | 16 puces, 16 boîtiers | 28 | 32, 27, 20, aléatoire 5 ou 13 |
| Optically Perfected CPU | UMV | 16 puces, 16 boîtiers | 32 | 49, 46, 43, 37, 30, aléatoire 8, 9 ou 11 |
| Optically Compatible Memory | UHV | 4 mémoires | 10 | 7 × 1, 3 × 1 |
| Optically Compatible Memory | UEV | 8 mémoires | 24 | 26 × 2, 17 × 1 |
| Optically Compatible Memory | UIV | 16 mémoires | 56 | 38, 31, 28, aléatoire 4 ou 10 |
| Optically Compatible Memory | UMV | 16 mémoires | 64 | 46, 42, 34 × 2, 21, aléatoire 12, 13 ou 15 |

- **[Décidé]** Les puces n'ont qu'une recette, en UEV. Un multi plus avancé peut la lancer plus vite.
- **[Décidé]** Pas de circuit programmable : les matériaux des boîtiers montent à chaque tier et distinguent les recettes.
  UEV : Vibrant Alloy, Bedrockium. UIV : Infinity, Cosmic Neutronium. UMV : Cosmic Neutronium, Infinity,
  Transcendent Metal.
- **[Décidé]** Pas de recette UXV : la forge UXV sert à lancer les autres plus vite.
- **[Codé]** La mémoire ne demande plus de Solar Light Splitter : les faisceaux font ce travail.

### 6.3 Recettes de haut niveau : faisceau aléatoire

- **[Décidé]** Une recette a 0 ou 1 faisceau aléatoire, toujours en une seule charge.
- **[Décidé]** Sa valeur est prise dans une liste connue de 3 valeurs au maximum.
- **[Proposé]** Elle est tirée à chaque lancement de recette. La liste est visible dans NEI.
- **[Proposé]** Le tirage a lieu après la consommation des ingrédients et il est sauvegardé : on ne peut pas le relancer
  en redémarrant la machine.

Exemple : A = 4 charges de 40, B = 1 charge parmi {5, 7, 9}. Le joueur prépare quatre chambres « 40 » et une chambre par
valeur de B, soit sept connecteurs, et n'ouvre que les cinq bonnes chambres.

### 6.4 Déroulement

1. Les ingrédients et l'énergie sont présents : le multi fixe le nombre de parallèles, consomme les
   ingrédients et tire la valeur aléatoire éventuelle.
2. **[Décidé]** La sensor hatch annonce la valeur du faisceau aléatoire, s'il y en a un.
3. **[Décidé]** La recette est lancée mais **en pause**. Le joueur ouvre ses chambres et recâble si besoin, sans limite de
   temps.
4. **[Décidé]** Un signal redstone dans la **hatch de validation** indique que les chambres sont prêtes. Le multi
   interroge alors **une seule fois** les chambres reliées à ses connecteurs, retient toutes celles qui sont ouvertes et
   prend toutes leurs charges.
5. Si le compte est exact, la recette s'exécute et produit ses sorties. Sinon, voir 6.6.

La lecture, la comparaison et la prise des charges se font dans le même tick, pour qu'aucune chambre ne change d'état
entre-temps.

Hatch de validation **[Proposé]** :

- Elle réagit au passage de OFF à ON, et seulement pendant la pause. Un signal resté allumé depuis la recette précédente
  ne déclenche rien.
- **[Décidé]** Pendant la pause, l'interface du contrôleur affiche les faisceaux requis avec leurs quantités, y compris la
  valeur aléatoire tirée.
- **[Décidé]** Dans le contrôleur, la couleur des cases dit seulement si c'est bon : vert = prêt,
  rouge = manquant, gris = pas demandé.
- **[Décidé]** Chaque case indique si sa charge est prête (✔) ou manquante (✘). Les charges en trop, 9 au plus, ont leur
  propre rangée en dessous, sous « Not needed ». C'est informatif : seule la lecture au déclenchement compte.

Énergie pendant la pause :

- **[Décidé]** La pause consomme des EU. Si l'énergie manque, la recette échoue et ses ingrédients sont perdus.
- **[Décidé]** La consommation est la même que pendant l'exécution : EU/t de la recette, overclock et parallèles compris.
- **[Proposé]** Les charges restent dans leurs chambres, puisque le multi ne les a pas encore prises.

Durée et parallèles :

- **[Décidé]** Une recette n'est jamais accélérée sous **5 secondes**, avant le bonus du tier (voir 6.7).
  Une recette plus courte n'est pas overclockée.
- **[Décidé]** L'énergie sert dans cet ordre : jusqu'à **256 parallèles**, puis l'overclock (chaque ×4 d'énergie divise la
  durée par 2) jusqu'à la durée minimale, puis encore plus de parallèles. Les ingrédients restent une limite.
- **[Décidé]** Après la durée minimale, 4 fois plus d'énergie donne **2 fois plus de parallèles**, le rendement d'un overclock.
  Chaque parallèle coûte donc plus cher au-delà de 256. Le coût suit les parallèles réellement lancés.
- **[Décidé]** Cible : un multi UXV à 16M A vaut 24 × 32 modules Space Assembler mk3, puis la production baisse à chaque tier.
  Un module mk3 fait au mieux 410 CPU par seconde. **[Codé]** Mesuré en jeu, sans compter l'attente des faisceaux :

| Tier | Énergie | Parallèles | Durée | CPU par seconde | Modules mk3 |
|---|---|---|---|---|---|
| UHV | 65 536 A | 1 057 | 5 s | 1 057 | 2,6 |
| UEV | 262 144 A | 2 115 | 4,25 s | 5 971 | 15 |
| UIV | 1 048 576 A | 4 230 | 3,5 s | 33 840 | 83 |
| UMV | 4 194 304 A | 8 460 | 2,75 s | 98 443 | 240 |
| UXV (recette UMV) | 16 777 216 A | 16 921 | 1,75 s | 309 412 | 755 |

- **[Décidé]** Toutes les hatches d'énergie doivent être du tier de la forge, ni plus bas ni plus haut. Sinon la structure ne
  se forme pas et l'erreur donne le tier attendu.
- **[Décidé]** Même règle pour la chambre, d'après ses Radiant Cavity Shells. **[Codé]** Elle consomme 1 A de son tier.
- **[Codé]** Une recette plus basse que le tier de la forge a autant de parallèles et coûte autant d'énergie qu'une recette du
  tier de la forge. Sinon les recettes basses seraient les plus rentables.

- **[Décidé]** Le calcul de l'overclock, des EU et de la durée utilise le code commun de GT. Seules les limites sont propres à
  ce multi.
- **[Proposé]** Le temps de pause ne compte pas dans la durée.
- **[Décidé]** Les parallèles n'affectent pas les faisceaux : une livraison sert pour tous les parallèles.
- **[Proposé]** Ils multiplient les ingrédients, les sorties et les EU. Un échec fait donc perdre les ingrédients de tous
  les parallèles.

### 6.5 Signal de la sensor hatch

- **[Décidé]** Elle n'annonce que le faisceau aléatoire, par la force de son signal redstone : 0 = rien, 1 à 15 sinon.
- **[Proposé]** La force du signal **est** la valeur demandée : un signal de 7 demande un faisceau de 7.
- **[Proposé]** Le signal sort seulement par la face avant de la hatch, pour ne pas alimenter une hatch de validation voisine.
- **[Proposé]** Le signal dure toute la pause et s'éteint à la lecture.
- **[Décidé]** Les faisceaux fixes ne sont pas annoncés : le joueur les connaît par NEI et par le contrôleur, et c'est à
  lui de les fournir quand il lance la recette.
- **[Décidé]** Pas de sensor hatch réglable pour annoncer les charges fixes. Pour qu'un même parc de chambres serve plusieurs
  recettes, c'est l'automatisation qui envoie les ingrédients qui sait quelle recette part, et donc quelles chambres ouvrir.

### 6.6 Écart de livraison

**[Décidé]** Les charges prises doivent correspondre **exactement** à la demande. Au moindre écart, tout est perdu.

Pour une demande de 1 charge de 6 et 2 charges de 5 :

| Chambres ouvertes | Résultat |
|---|---|
| 6, 5, 5 (dans n'importe quel ordre) | Correct |
| 6, 5 | Une charge manque : perdu |
| 6, 5, 5, 5 | Une charge en trop : perdu |
| 6, 5, 7 | Mauvaise valeur : perdu |
| 6, 5, et une chambre ouverte mais vide ou au câble coupé | Une charge manque : perdu |

- **[Décidé]** Un écart fait perdre toutes les charges prises.
- **[Décidé]** La recette échoue et ses ingrédients sont perdus aussi.
- **[Décidé]** Après un écart, le multi s'éteint. Son interface garde le détail de l'échec jusqu'à ce que le joueur le rallume
  avec le bouton, ce qui remet l'affichage à zéro. Deux recettes ne sont donc jamais affichées en même temps.
- **[Proposé]** Le contrôleur affiche la demande, ce qui a été reçu, et la cause du dernier échec.

### 6.7 Tiers

**[Décidé]** La chambre et le multi ont des tiers. Le joueur améliore son installation en remplaçant des blocs, sans changer
la forme des machines. **[Décidé]** Plus le tier d'une recette est haut, plus elle demande de charges.

Valeurs **[Codé]**, à ajuster en jeu. **[Décidé]** Une chambre se remplit en 6 s au premier tier et en 1 s au
dernier. **[Décidé]** Le premier tier est **UHV** et le dernier **UXV**. Il n'y a pas de tier UV, faute de recettes, mais
l'émetteur UV reste :

| Tier | Charges par recette, au plus | Remplissage d'une chambre | Durée d'une recette | Durée minimale |
|---|---|---|---|---|
| UHV | 2 | 6 s | 100 % | 5 s |
| UEV | 6 | 4 s | 85 % | 4,25 s |
| UIV | 6 | 3 s | 70 % | 3,5 s |
| UMV | 6 | 2 s | 55 % | 2,75 s |
| UXV | 6 | 1 s | 35 % | 1,75 s |

- **[Codé]** Le tier de la chambre vient de ses Radiant Cavity Shells, celui du multi de ses Radiant Focusing Coils. Il y a
  une version de ces deux blocs par tier.
- **[Codé]** Le tier du multi raccourcit toutes les recettes, à EU/t égal. Abaisser seulement la durée minimale n'aurait pas
  suffi : l'overclock divise par 2, donc une recette de 20 s passerait toujours de 5 s à 2,5 s sans s'arrêter à 4 ou 3 s.
- **[Codé]** Les blocs qui donnent le tier doivent être tous du même tier dans une machine. Les bobines de la chambre
  peuvent être de n'importe quel tier, même mélangées.
- **[Codé]** Le multi refuse une recette d'un tier supérieur au sien. Le tier d'une recette est celui de son voltage.
  **[Décidé]** NEI et l'infobulle du contrôleur disent quel tier de bobine il faut.
- **[Codé]** À tier égal, la chambre se remplit plus vite que la recette la plus courte, sauf en UHV (6 s contre 5 s).
- **[Proposé]** Un tier supérieur réutilise les valeurs des tiers précédents et en ajoute une ou deux. Les anciens émetteurs
  et chambres servent donc encore : le joueur en ajoute, il ne les remplace pas.
- **[Décidé]** Les blocs coûtent cher, à la hauteur de leur tier. **[Codé]** Une bobine demande un demi field generator, une
  cavity shell un demi sensor, et chaque tier se fabrique à partir des blocs du tier précédent, qui ne sont donc pas perdus.

## 7. Contraintes techniques

**[Décidé]** Ce système n'utilise pas la beamline existante (`gtnhlanth.common.beamline`, `MTEBeamCrafter` et associés) :
aucun import, aucun héritage, aucune connexion possible en jeu. Il a ses propres classes, dans son propre package.

**[Décidé]** Les noms de la section 1 pourront encore changer. Pour pouvoir le faire sans casser les mondes **[Proposé]** :

- les noms affichés passent uniquement par les fichiers de langue ;
- les ID de MetaTileEntity et les clés NBT sont neutres, et ne changent plus une fois utilisés dans un monde.

Classes GT à réutiliser :

- `ProcessingLogic`, qui s'appuie sur `ParallelHelper` et `OverclockCalculator`, pour choisir la recette, consommer les
  ingrédients et calculer parallèles, EU/t et durée ;
- `getMaxParallelRecipes()`, qui renvoie 256, limite relevée quand l'énergie le permet ;
- `onRunningTick()`, qui prélève déjà les EU et arrête la machine s'ils manquent. La pause se greffe ici : les EU sont
  prélevés, mais la progression n'avance pas.

## 8. Découpage du prototype [Proposé]

1. **Faisceaux libres** : émetteur, quatre utilitaires, rendu client.
2. **Chambre et câble** : stockage, maintien en EU, ouverture par redstone, liaison un pour un.
3. **Multi** : structure, hatch de validation, recettes à valeurs fixes.
4. **Faisceau aléatoire** : sensor hatch et recettes à 3 variations.

Exclus : textures définitives, équilibrage, recettes de fabrication des blocs, quêtes.

### Critères d'acceptation

Étape 1

- [ ] Un émetteur UV émet 3 et un UIV émet 25 ; sans énergie, ils n'émettent rien.
- [ ] Fournir plus de 1 A ne change pas la valeur émise.
- [ ] 3 et 13 fusionnés donnent 16 ; 13 divisé donne 7 et 6.
- [ ] Le bloqueur absorbe avec un signal redstone et laisse passer sans.
- [ ] Le trait affiché correspond au trajet réel, et un bloc opaque le coupe.
- [ ] Une boucle ne bloque pas le serveur et ne fait pas croître la valeur.

Étape 2

- [ ] Une chambre alimentée stocke une charge, jamais plus ; éteinte, elle la perd.
- [ ] Une chambre ouverte garde sa charge jusqu'à la lecture par le multi, puis se remplit à nouveau.
- [ ] Une ligne avec un embranchement est coupée et ne livre rien.
- [ ] Deux lignes de couleurs différentes posées côte à côte restent indépendantes.
- [ ] Un câble cassé puis reposé par une machine rétablit la liaison, sans perte de charge.
- [ ] Une ligne de 64 câbles livre sa charge ; une ligne de 65 ne donne rien.
- [ ] La chambre indique si elle est reliée, et affiche sinon « Chamber too far » (plus de 64 câbles) ou « Chamber not connected »
  (autres cas).
- [ ] Un câble non coloré ne se connecte à rien ; un câble coloré cassé puis reposé garde sa couleur.
- [ ] Une boucle de câbles ne bloque pas le serveur.
- [ ] Le câble n'a pas de tile entity.

Étape 3

- [ ] Le multi se forme avec 1 à 9 connecteurs sur la face dédiée, et refuse un connecteur placé ailleurs.
- [ ] Une recette (1 × 6 et 2 × 5) demande et consomme exactement ces charges.
- [ ] Sans signal de validation, la recette reste en pause sans limite de temps et consomme des EU.
- [ ] Une coupure d'énergie pendant la pause fait échouer la recette, ingrédients perdus, sans vider les chambres.
- [ ] Le nombre de parallèles ne change pas les charges demandées.
- [ ] Un signal de validation resté allumé ne déclenche pas la recette suivante.
- [ ] Le contrôleur affiche les faisceaux requis et leurs quantités pendant la pause.
- [ ] Une charge en trop, en moins ou de mauvaise valeur fait tout perdre, ingrédients compris.
- [ ] Une chambre fermée n'est jamais vidée par le multi.
- [ ] La même recette fonctionne quel que soit le connecteur utilisé par chaque chambre.
- [ ] Avec 10 chambres ou plus, un recâblage automatique pendant la pause permet de livrer la recette.
- [ ] Des recettes item seul, fluide seul et mixte fonctionnent.

Étape 4

- [ ] La force du signal est égale à la valeur tirée, et vaut 0 sans faisceau aléatoire.
- [ ] Le tirage est conservé après un rechargement du monde.

Toutes les étapes : fonctionnement sur serveur dédié, état conservé après un rechargement.

## 9. Questions ouvertes

1. **Réglages** : portée des faisceaux, durée de remplissage des chambres, et leur consommation à revoir plus tard.
2. **Progression** : les recettes vont de l'UHV à l'UMV. Faut-il des émetteurs UMV et UXV ? Aucun pour l'instant.
3. **Performances** : mesurer l'effet d'un gros réseau de faisceaux sur les TPS avant d'optimiser.

### Limites assumées

**[Décidé]** Ces points ont été examinés et restent ainsi :

- la recette part dès que des ingrédients sont présents, comme sur les autres multis GT ;
- la place en sortie n'est vérifiée qu'au lancement, comme sur les autres multis GT ;
- le coût en EU est négligeable à ces tiers : le défi est l'automatisation ;
- des émetteurs de bas tier fusionnés atteignent les mêmes valeurs qu'un émetteur de haut tier ;
- une chambre arrêtée par un manque d'énergie doit être rallumée ;
- le multi lance une recette même s'il a trop peu de connecteurs pour elle : au joueur d'assumer son infrastructure.
