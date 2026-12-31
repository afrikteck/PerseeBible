# Recherche — bases de données bibliques françaises hors ligne

Date : 28/12/2026 — projet PerseeBible (Android, 100 % hors ligne).

## Sources consultées

- **eBible.org** — traductions libres / domaine public, export USFM/USFX/VPL/HTML.
- **github.com/scrollmapper/bible_databases** — 140 traductions en JSON, SQL,
  SQLite, CSV, YAML, TXT, MD, Parquet ; code du dépôt sous licence MIT, mais
  **chaque traduction garde sa propre licence** (vérifiée dans l'en-tête des fichiers).

## Traductions françaises utilisables hors ligne

### Domaine public / redistribution libre — recommandées

| ID | Traduction | Complétude | Licence | Source / format |
|---|---|---|---|---|
| `fraLSG` | **Louis Segond 1910** | Bible complète (66 livres) | Domaine public | eBible.org : `fraLSG_usfm.zip`, `fraLSG_vpl.zip` |
| `frajnd` / `FreJND` | **Bible J.N. Darby** | Bible complète | Domaine public | eBible.org (`frajnd`) + scrollmapper JSON/SQLite |
| `FreBDM1744` | **Bible David Martin 1744** | Bible complète | Domaine public | scrollmapper JSON/SQLite |
| `fra_fob` | **Bible Ostervald** | Bible complète | Domaine public | eBible.org (`fra_fob_usfm.zip`) |
| `FreCrampon` | **Bible Augustin Crampon 1923** | Bible catholique complète | Domaine public | scrollmapper JSON/SQLite |
| `frasbl` | **Sainte Bible libre pour le monde (SBL)** | Bible complète | Domaine public | eBible.org (`frasbl_usfm.zip`) |
| `FrePGR` | **Bible Perret-Gentil et Rilliet** | Bible complète | Domaine public | scrollmapper JSON/SQLite |

### Domaine public — utiles en complément (pas de Bible complète)

| ID | Traduction | Contenu | Licence |
|---|---|---|---|
| `FreSynodale1921` | Version Synodale 1921 | Nouveau Testament + Psaumes | Domaine public |
| `FreStapfer1889` | Stapfer 1889 | Nouveau Testament | Domaine public |
| `FreOltramare1874` | Oltramare 1874 | Nouveau Testament | Domaine public |
| `FreGeneve1669` | Bible de Genève 1669 | Nouveau Testament | Domaine public |
| `FreLXXGiguet` / `FreLXX` | Septante de Pierre Giguet 1872 | Ancien Testament grec traduit (deutérocanoniques inclus) | Domaine public |

### Licence libre avec conditions

| ID | Traduction | Licence | Condition |
|---|---|---|---|
| `francl` | **Sainte Bible néo-Crampon Libre** (2022) | **CC BY-SA 4.0** | Attribution « Fraternité de Tibériade » + partage à l'identique de la traduction adaptée ; inclure la notice de licence dans l'app |

### À éviter sans licence

- `FreBBB` (Bovet-Bonnet 1900) : « Copyrighted; Free non-commercial distribution ».
- Traductions modernes **Segond 21, BDS, TOB, NBS, Semeur, Parole de Vie** :
  protégées par copyright, pas de redistribution libre dans une app.

## Formats et intégration Android

- **eBible.org** fournit les textes en **USFM/USFX/VPL** (et HTML) ; le format
  VPL (`\f`, `\c`, `\v` ou lignes livre/chapitre/verset) est simple à convertir.
- **scrollmapper/bible_databases** fournit directement **JSON, SQLite, SQL,
  CSV, YAML** avec arborescence `traduction > livres > chapitres > versets`.
  Attention : les noms de livres dans ces fichiers sont en anglais
  (`Genesis`, `Exodus`, `Psalms`…) ; prévoir une table de correspondance
  français (Genèse, Exode, Psaumes, Jean, etc.) et des identifiants canoniques
  stables (`GEN`, `EXO`, `PSA`, `JHN`…).
- Pour l'app hors ligne : **une base SQLite pré-remplie dans `assets/`**,
  copiée au premier lancement dans `filesDir`, avec tables :
  `translations(id, code, nom, langue, licence, ordre)`,
  `books(id, code, nom_fr, ordre, testament)`,
  `chapters(book_id, num)`,
  `verses(id, translation_id, book_id, chapter, verse, text)`,
  et éventuellement une table FTS pour la recherche plein texte.
- Poids estimé : ~5 à 10 Mo par traduction complète en texte compressé,
  beaucoup moins dans SQLite avec compression/texte seul ; commencer avec
  3 traductions (LSG 1910 + Darby + Martin 1744) donne une bonne base.

## Pile Android recommandée

- **Kotlin + Jetpack Compose (Material 3)** : natif Android, UI la plus fluide,
  animations modernes, aucune dépendance runtime externe.
- **Room + SQLite** (base pré-remplie dans `assets/`) pour la lecture hors ligne.
- Architecture simple : `data/` (Room, DB, imports), `ui/` (écrans Compose),
  `viewmodel/` (état), navigation Compose. minSdk 26 (Android 8) ou 24.
- Thème « forêt de la Persée » : verts profonds/émeraude, accents dorés/ambre,
  fonds sombres doux, typographie lisible, mode clair optionnel plus tard.
