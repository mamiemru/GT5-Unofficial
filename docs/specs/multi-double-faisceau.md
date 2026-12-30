# Spec : multibloc à faisceaux

- **Statut** : brouillon v0.15
- **Branche** : `prototype`
- **Nom** : à définir (« le multi » dans ce document)

Légende : **[Décidé]** a été demandé ou tranché. **[Proposé]** est une suggestion à valider.

## 1. Résumé

Un multibloc transforme des items et/ou des fluides en d'autres items et/ou fluides. Pour chaque recette, il réclame des
faisceaux précis, que le joueur doit lui livrer automatiquement par un ensemble de connecteurs reliés à des chambres.

La chaîne complète comporte trois étapes :

1. **Régler** : des émetteurs produisent des faisceaux, que le joueur ajuste avec des miroirs, fusionneurs, diviseurs et
   bloqueurs jusqu'à la bonne valeur.
2. **Stocker** : une chambre alimentée en EU conserve un faisceau, sous forme d'une charge unique.
3. **Livrer** : le multi annonce ses besoins par ses sensor hatches ; le joueur ouvre les bonnes chambres par redstone,
   et le multi prend tout leur contenu en une seule fois.

Avant la chambre, les faisceaux voyagent à l'air libre, sans tuyau. Entre la chambre et le multi, ils passent par un câble
dédié.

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

- **[Décidé]** Il est alimenté en EU, et son voltage seul détermine la valeur émise. Il n'y a pas de circuit.
- **[Décidé]** La valeur est le numéro du tier, de LV (1) à UXV (13).
- **[Décidé]** Il utilise 1 A de son tier. Fournir plus d'ampères n'a aucun effet pour l'instant.
- **[Proposé]** Il y a un émetteur par tier, comme pour les machines GT classiques.
- **[Proposé]** Il consomme cet ampère en continu. Sans énergie suffisante, il n'émet rien.

| LV | MV | HV | EV | IV | LuV | ZPM | UV | UHV | UEV | UIV | UMV | UXV |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 | 13 |

Les autres valeurs s'obtiennent avec les fusionneurs et les diviseurs.

## 4. Les utilitaires

Ils agissent sur les faisceaux libres.

| Utilitaire | Entrées | Sorties | Règle | Exemple |
|---|---|---|---|---|
| Miroir | 1 | 1 | Change la direction, valeur inchangée | 6 → 6 |
| Fusionneur | 2 | 1 | Somme des entrées | 5 + 6 → 11 |
| Diviseur | 1 | 2 | Sortie 1 : `ceil(n / 2)` ; sortie 2 : le reste | 11 → 6 et 5 |
| Bloqueur | 1 | 0 ou 1 | Redstone ON : absorbe tout. OFF : laisse passer | 5 → rien |

- **[Décidé]** Le bloqueur absorbe quand il reçoit un signal redstone.
- **[Décidé]** Le diviseur arrondit toujours sa sortie principale au supérieur.
- **[Proposé]** Le miroir dévie de 90° et s'oriente à la clé.
- **[Proposé]** Fusionneur avec une seule entrée active : il laisse passer cette valeur.
- **[Proposé]** Diviseur recevant 1 : la sortie 1 émet 1, la sortie 2 n'émet rien.
- **[Proposé]** Ce sont des blocs simples, sans consommation d'EU.
- **[Proposé]** Une boucle est détectée et n'émet rien, sinon un fusionneur réalimenté par lui-même ferait croître la
  valeur sans fin.

```
Émetteur IV (5)  ──┐
                   ├─ Fusionneur (11) ── Diviseur ─┬─ sortie 1 : 6 ── [miroirs] ── Chambre « 6 »
Émetteur LuV (6) ──┘                               └─ sortie 2 : 5 ── Bloqueur ─── Chambre « 5 »
                                                                  (ON : absorbé, OFF : stocké)
```

## 5. La chambre de stockage

- **[Décidé]** Elle stocke un faisceau et doit être alimentée en continu pour le maintenir.
- **[Décidé]** Si elle s'éteint, tout son contenu est perdu.
- **[Décidé]** Sa beam hatch s'ouvre par redstone. Une chambre ouverte met sa charge à disposition du multi.
- **[Décidé]** Pour le joueur, c'est la beam hatch qui libère le faisceau. Dans le code, c'est le multi qui vient lire les
  chambres ouvertes et vider leur charge ; le faisceau visible est un effet de rendu.
- **[Décidé]** C'est un petit multibloc de 5*5*7: une entrée de faisceau, une beam hatch de sortie, une energy hatch.tu
- **[Décidé]** Une chambre stocke **une seule charge**, donc une seule valeur. Elle est soit vide, soit pleine.
- **[Proposé]** Une chambre vide se remplit après 5 secondes de faisceau stable. Si la valeur change pendant ce temps, le
  remplissage recommence.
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

- **[Décidé]** L'interface de la chambre indique si elle est bien reliée au multi. Sinon, elle affiche une erreur :
  - « chamber too far » si la ligne dépasse 64 câbles ;
  - « chamber not connected » dans tous les autres cas (câble absent ou coupé, embranchement, mauvaise couleur, câble non
    coloré).
- **[Proposé]** La chambre suit la ligne depuis sa beam hatch, avec les mêmes règles que le multi, uniquement quand son
  interface est ouverte et une fois par seconde.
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

**Règle de conception des recettes [Proposé]** : toute recette doit être faisable avec 9 connecteurs câblés de façon fixe.
Avec un faisceau variable, cela donne : `quantité A + (nombre de variations × quantité B) ≤ 9`. Le recâblage sert alors à
enchaîner plusieurs recettes différentes sur un même multi, ou à garder des chambres de réserve.

## 6. Le multibloc

### 6.1 Structure

| Élément | Quantité | Emplacement | Statut |
|---|---|---|---|
| Connecteur de faisceau | 1 à 9 | une face dédiée, en grille 3 × 3 | face [Décidé], taille [Proposé] |
| Sensor hatch A et B | 1 de chaque | à définir | [Proposé] |
| Hatch de validation | exactement 1 | à définir | hatch [Décidé], quantité [Proposé] |
| Input Bus / Input Hatch | au moins 1 au total | libre dans les casings | [Décidé] |
| Output Bus / Output Hatch | au moins 1 au total | libre dans les casings | [Décidé] |
| Energy Hatch | au moins 1 | libre dans les casings | [Proposé] |

Les connecteurs forment un pool :

- **[Décidé]** Il n'y a ni côté gauche ni côté droit. Tous les connecteurs sont équivalents, et leur position dans la
  face n'a pas d'importance.
- **[Décidé]** Un connecteur est relié par câble à une seule chambre, et une chambre à un seul connecteur.
- **[Proposé]** Un emplacement sans connecteur se remplit avec un casing. Un connecteur sans câble est ignoré.

Forme générale, dimensions et casings restent à définir.

### 6.2 Recettes

Une recette contient :

- des items et/ou des fluides en entrée, et des items et/ou des fluides en sortie ;
- un ou deux types de faisceau, **A** et **B**, chacun avec une valeur exacte et une quantité de charges ;
- une durée et un coût en EU/t.

L'ordre et l'emplacement ne comptent pas : seul compte l'ensemble des charges reçues.

Exemple : A = 1 charge de 6, B = 2 charges de 5. Comme une chambre ne contient qu'une charge et que tout est pris en une
fois, il faut **une chambre par charge** : ici une chambre « 6 » et deux chambres « 5 », sur trois connecteurs.

### 6.3 Recettes de haut niveau : faisceau variable

- **[Décidé]** L'un des deux faisceaux a une valeur variable, prise dans une liste connue de 3 valeurs au maximum.
- **[Proposé]** La valeur est tirée au hasard à chaque lancement de recette. La liste est visible dans NEI.
- **[Proposé]** Le tirage a lieu après la consommation des ingrédients et il est sauvegardé : on ne peut pas le relancer
  en redémarrant la machine.

Exemple : A = 1 charge de 6, B = 2 charges parmi {5, 7, 9}. Le joueur prépare une chambre « 6 » et deux chambres pour
chaque valeur de B, soit sept connecteurs, et n'ouvre que les trois bonnes chambres.

### 6.4 Déroulement

1. Les ingrédients et l'énergie sont présents : le multi fixe le nombre de parallèles, consomme les
   ingrédients et tire la valeur variable éventuelle.
2. **[Décidé]** Les sensor hatches annoncent les faisceaux requis.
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
- L'interface du multi affiche qu'il attend la validation.

Énergie pendant la pause :

- **[Décidé]** La pause consomme des EU. Si l'énergie manque, la recette échoue et ses ingrédients sont perdus.
- **[Proposé]** La consommation est la même que pendant l'exécution : EU/t de la recette, overclock et parallèles compris.
- **[Proposé]** Les charges restent dans leurs chambres, puisque le multi ne les a pas encore prises.

Durée et parallèles :

- **[Décidé]** La durée dépend de l'énergie fournie au multi et des parallèles.
- **[Proposé]** L'overclock suit les règles GT standard. Le temps de pause ne compte pas dans la durée.
- **[Décidé]** Les parallèles n'affectent pas les faisceaux : une livraison sert pour tous les parallèles.
- **[Proposé]** Ils multiplient les ingrédients, les sorties et les EU. Un échec fait donc perdre les ingrédients de tous
  les parallèles.

### 6.5 Signal des sensor hatches [Proposé]

- La sensor hatch A annonce le faisceau A, la sensor hatch B le faisceau B. Si la recette n'utilise pas B, elle reste
  éteinte.
- Chaque sensor hatch émet un signal redstone continu pendant toute la pause, et s'éteint à la lecture.
- La force du signal indique la valeur voulue : 1, 2 ou 3 selon sa position dans la liste. Pour un faisceau fixe, c'est
  toujours 1. Le joueur aiguille ce signal vers les bonnes chambres.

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
- **[Proposé]** Le contrôleur affiche la demande, ce qui a été reçu, et la cause du dernier échec.

## 7. Contraintes techniques

**[Décidé]** Ce système n'utilise pas la beamline existante (`gtnhlanth.common.beamline`, `MTEBeamCrafter` et associés) :
aucun import, aucun héritage, aucune connexion possible en jeu. Il a ses propres classes, dans son propre package.

**[Décidé]** Les noms sont provisoires. Pour pouvoir les changer sans casser les mondes **[Proposé]** :

- les noms affichés passent uniquement par les fichiers de langue ;
- les ID de MetaTileEntity et les clés NBT sont neutres, et ne changent plus une fois utilisés dans un monde.

## 8. Découpage du prototype [Proposé]

1. **Faisceaux libres** : émetteur, quatre utilitaires, rendu client.
2. **Chambre et câble** : stockage, maintien en EU, ouverture par redstone, liaison un pour un.
3. **Multi** : structure, sensor hatches, recettes à valeurs fixes.
4. **Faisceau variable** : recettes à 3 variations.

Exclus : textures définitives, équilibrage, recettes de fabrication des blocs, quêtes.

### Critères d'acceptation

Étape 1

- [ ] Un émetteur LV émet 1, un IV émet 5, un UXV émet 13 ; sans énergie, ils n'émettent rien.
- [ ] Fournir plus de 1 A ne change pas la valeur émise.
- [ ] 5 et 6 fusionnés donnent 11, puis 6 et 5 après division.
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
- [ ] La chambre indique si elle est reliée, et affiche sinon « chamber too far » (plus de 64 câbles) ou « chamber not connected »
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
- [ ] Une charge en trop, en moins ou de mauvaise valeur fait tout perdre, ingrédients compris.
- [ ] Une chambre fermée n'est jamais vidée par le multi.
- [ ] La même recette fonctionne quel que soit le connecteur utilisé par chaque chambre.
- [ ] Avec 10 chambres ou plus, un recâblage automatique pendant la pause permet de livrer la recette.
- [ ] Des recettes item seul, fluide seul et mixte fonctionnent.

Étape 4

- [ ] La force du signal correspond à la variation tirée.
- [ ] Le tirage est conservé après un rechargement du monde.

Toutes les étapes : fonctionnement sur serveur dédié, état conservé après un rechargement.

## 9. Questions ouvertes

1. **Signal** : la force redstone 1 / 2 / 3 convient-elle pour indiquer la variation ?
2. **Réglages** : portée des faisceaux, durée de remplissage et consommation des chambres.
3. **Progression** : quel tier, et pour fabriquer quoi ?
4. **Parallèles** : quel est leur nombre maximal ?
5. **Équilibrage de la fusion** : 13 émetteurs LV fusionnés valent un émetteur UXV, pour bien moins d'EU. **[Décidé]** Laissé
   tel quel pour le prototype, à revoir ensuite (par exemple une limite de valeur selon le tier du fusionneur).
