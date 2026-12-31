# PerséeBible — Bible hors ligne pour Android

Application Android 100 % hors ligne de lecture de la Bible en français,
avec interface moderne aux couleurs « forêt de la Persée » (verts profonds,
émeraude, accents dorés).

## Pile technique

- **Kotlin** + **Jetpack Compose** (Material 3), thème sombre forêt/or
- **SQLite natif Android** avec base pré-remplie dans `app/src/main/assets/persee_bible.db`
- `minSdk 26`, `targetSdk 35`, Java 17
- Aucune permission Internet : l'application fonctionne totalement hors ligne

## Traductions intégrées (domaine public)

| Code | Traduction | Livres | Licence |
|---|---|---|---|
| `LSG1910` | Louis Segond 1910 | 66 | Domaine public |
| `JND` | Bible J.N. Darby | 66 | Domaine public |
| `MARTIN1744` | Bible David Martin 1744 | 66 | Domaine public |
| `OSTERVALD` | Bible Ostervald | 66 | Domaine public |
| `CRAMPON1923` | Bible Augustin Crampon 1923 | 73 (deutérocanoniques inclus) | Domaine public |
| `SBL` | Sainte Bible libre pour le monde | 81 | Domaine public |
| `PGR` | Bible Perret-Gentil et Rilliet | 66 | Domaine public |

Base : **7 traductions**, 81 livres (union), **229 394 versets** (~45,4 Mo).
Notices complètes dans `app/src/main/assets/NOTICE_BIBLES.txt` et
`docs/RECHERCHE_BIBLES.md`.

## Fonctionnalités

- Lecture par livre et chapitre, navigation chapitre précédent/suivant
- Suivi de lecture dynamique : le numéro du premier verset pleinement visible s'affiche dans l'en-tête (`CHAP. / VERS.`) avec une fine bordure blanche discrète sur ce verset (même fond que les autres) ; la position est mémorisée (onglet, retour, redémarrage)
- **Mode lecture immersif** : un clic sur un verset ouvre le chapitre en plein écran (texte agrandi, sans cartes ni barre d'onglets) ; la barre minimaliste (retour, livre/chapitre, verset, version) s'efface au défilement vers le bas et revient au défilement vers le haut ; le bouton Retour ou un **double-tap** n'importe où dans le texte restaure l'interface complète à la position lue
- **Onglets principaux** (Lire, Livres, Recherche, Favoris) dans une barre compacte en bas de l'écran, toujours accessible
- **Options en haut de l'onglet Lire** : barre **TRADUCTION** (7 versions : LSG 1910, Darby, Martin 1744, Ostervald, Crampon 1923, SBL, PGR) puis ligne compacte livre/chapitre/verset (ouvre le sélecteur de passage) avec flèches chapitre précédent/suivant ; l'ensemble s'efface au défilement vers le bas et revient au défilement vers le haut
- Barre **TRADUCTION** (nom court + nom complet) également en haut des onglets Livres et Recherche
- Sélecteur de passage plein écran façon Sword/MySword : colonnes **Livre · Chapitre · Verset**, filtres **Tout / AT / NT**, bouton « Ouvrir … », la liste ne saute plus au clic et la sélection verte glisse légèrement sur le livre choisi
- Onglet **Livres** avec accès direct par segments **AT / NT / Deutéroc.** (les deux premiers sont libellés « Ancien Testament » et « Nouveau Testament » quand la traduction n'a pas de deutérocanoniques) + champ de **recherche rapide de livre** (insensible aux accents et à la casse, cherche aussi les abréviations) et badges de codes
- Onglet **Favoris** avec versets favoris + **vraies notes (10 max.)** : bouton « Nouvelle note », éditeur plein écran avec titre + grand texte, ouverture d'une note par clic pour la modifier, suppression, limite de 10 avec message dédié
- Recherche plein texte dans la traduction courante (avec extrait, **termes surlignés en or**, suggestions de mots, états vides illustrés, ouverture directe ; la recherche se relance automatiquement si l'on change de traduction)
- Versets favoris persistants (ouvre le chapitre et fait défiler jusqu'au verset)
- Mise en évidence du verset ouvert depuis une recherche ou un favori
- Thème forêt de la Persée, typographie serif pour les versets, texte **blanc-gris doux** (`#D7DAD6`) plus calme que le blanc pur, cartes arrondies

## Construire et installer

```bash
export ANDROID_HOME=/opt/android-sdk ANDROID_SDK_ROOT=/opt/android-sdk
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Régénérer la base biblique

```bash
python3 tools/build_bible_db.py
```

Le script télécharge les sources publiques (eBible.org et
scrollmapper/bible_databases) dans `tools/.cache/`, construit
`app/src/main/assets/persee_bible.db` et la notice de licences.

## Structure

```
app/src/main/java/com/afrikteck/perseebible/
  MainActivity.kt
  BibleViewModel.kt
  data/BibleModels.kt
  data/BibleRepository.kt
  ui/BibleScreen.kt
  ui/theme/PerseeTheme.kt
app/src/main/assets/persee_bible.db
tools/build_bible_db.py
docs/RECHERCHE_BIBLES.md
```

## Licence

Le code source de PerséeBible est distribué sous licence **MIT** — voir [LICENSE](LICENSE).
Les traductions bibliques intégrées sont dans le domaine public ; leurs notices
sont disponibles dans `app/src/main/assets/NOTICE_BIBLES.txt` et `docs/RECHERCHE_BIBLES.md`.
