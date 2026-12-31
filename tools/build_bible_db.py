#!/usr/bin/env python3
"""Construit la base SQLite hors ligne PerseeBible à partir des sources publiques.

Traductions (toutes domaine public) :
  - Louis Segond 1910 : eBible.org fraLSG_vpl.zip
  - Bible J.N. Darby : eBible.org frajnd_vpl.zip
  - Bible David Martin 1744 : scrollmapper FreBDM1744.json
  - Bible Ostervald : eBible.org fra_fob_vpl.zip
  - Bible Augustin Crampon 1923 : scrollmapper FreCrampon.json
  - Sainte Bible libre pour le monde (SBL) : eBible.org frasbl_vpl.zip
  - Bible Perret-Gentil et Rilliet (PGR) : scrollmapper FrePGR.json

Usage :
  python3 tools/build_bible_db.py
Produit :
  app/src/main/assets/persee_bible.db
  app/src/main/assets/NOTICE_BIBLES.txt
"""
from __future__ import annotations

import json
import re
import sqlite3
import urllib.request
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CACHE = ROOT / "tools" / ".cache"
ASSETS = ROOT / "app" / "src" / "main" / "assets"
DB_PATH = ASSETS / "persee_bible.db"
NOTICE_PATH = ASSETS / "NOTICE_BIBLES.txt"

SOURCES = {
    "lsg": "https://ebible.org/Scriptures/fraLSG_vpl.zip",
    "darby": "https://ebible.org/Scriptures/frajnd_vpl.zip",
    "martin": "https://raw.githubusercontent.com/scrollmapper/bible_databases/master/formats/json/FreBDM1744.json",
    "ostervald": "https://ebible.org/Scriptures/fra_fob_vpl.zip",
    "crampon": "https://raw.githubusercontent.com/scrollmapper/bible_databases/master/formats/json/FreCrampon.json",
    "sbl": "https://ebible.org/Scriptures/frasbl_vpl.zip",
    "pgr": "https://raw.githubusercontent.com/scrollmapper/bible_databases/master/formats/json/FrePGR.json",
}

# Canon protestant (39 AT) + deutérocanoniques (15) + NT (27) = 81 livres.
# Codes alignés sur les abréviations VPL / USFM utilisées par eBible.
BOOKS_FR = [
    ("GEN", "Genèse", "Genesis", "AT"),
    ("EXO", "Exode", "Exodus", "AT"),
    ("LEV", "Lévitique", "Leviticus", "AT"),
    ("NUM", "Nombres", "Numbers", "AT"),
    ("DEU", "Deutéronome", "Deuteronomy", "AT"),
    ("JOS", "Josué", "Joshua", "AT"),
    ("JDG", "Juges", "Judges", "AT"),
    ("RUT", "Ruth", "Ruth", "AT"),
    ("1SA", "1 Samuel", "I Samuel", "AT"),
    ("2SA", "2 Samuel", "II Samuel", "AT"),
    ("1KI", "1 Rois", "I Kings", "AT"),
    ("2KI", "2 Rois", "II Kings", "AT"),
    ("1CH", "1 Chroniques", "I Chronicles", "AT"),
    ("2CH", "2 Chroniques", "II Chronicles", "AT"),
    ("EZR", "Esdras", "Ezra", "AT"),
    ("NEH", "Néhémie", "Nehemiah", "AT"),
    ("EST", "Esther", "Esther", "AT"),
    ("JOB", "Job", "Job", "AT"),
    ("PSA", "Psaumes", "Psalms", "AT"),
    ("PRO", "Proverbes", "Proverbs", "AT"),
    ("ECC", "Ecclésiaste", "Ecclesiastes", "AT"),
    ("SOL", "Cantique des cantiques", "Song of Solomon", "AT"),
    ("ISA", "Ésaïe", "Isaiah", "AT"),
    ("JER", "Jérémie", "Jeremiah", "AT"),
    ("LAM", "Lamentations", "Lamentations", "AT"),
    ("EZE", "Ézéchiel", "Ezekiel", "AT"),
    ("DAN", "Daniel", "Daniel", "AT"),
    ("HOS", "Osée", "Hosea", "AT"),
    ("JOE", "Joël", "Joel", "AT"),
    ("AMO", "Amos", "Amos", "AT"),
    ("OBA", "Obadia", "Obadiah", "AT"),
    ("JON", "Jonas", "Jonah", "AT"),
    ("MIC", "Michée", "Micah", "AT"),
    ("NAH", "Nahum", "Nahum", "AT"),
    ("HAB", "Habacuc", "Habakkuk", "AT"),
    ("ZEP", "Sophonie", "Zephaniah", "AT"),
    ("HAG", "Aggée", "Haggai", "AT"),
    ("ZEC", "Zacharie", "Zechariah", "AT"),
    ("MAL", "Malachie", "Malachi", "AT"),
    ("TOB", "Tobie", "Tobit", "DC"),
    ("JDT", "Judith", "Judith", "DC"),
    ("ESG", "Ajouts à Esther", "Greek Esther", "DC"),
    ("WIS", "Sagesse", "Wisdom", "DC"),
    ("SIR", "Ecclésiastique", "Sirach", "DC"),
    ("BAR", "Baruch", "Baruch", "DC"),
    ("1MA", "1 Maccabées", "I Maccabees", "DC"),
    ("2MA", "2 Maccabées", "II Maccabees", "DC"),
    ("1ES", "1 Esdras", "I Esdras", "DC"),
    ("PRM", "Prière de Manassé", "Prayer of Manasseh", "DC"),
    ("PSX", "Psaume 151", "Psalm 151", "DC"),
    ("3MA", "3 Maccabées", "III Maccabees", "DC"),
    ("4ES", "4 Esdras", "IV Esdras", "DC"),
    ("4MA", "4 Maccabées", "IV Maccabees", "DC"),
    ("DNG", "Daniel grec", "Daniel (Greek)", "DC"),
    ("MAT", "Matthieu", "Matthew", "NT"),
    ("MAR", "Marc", "Mark", "NT"),
    ("LUK", "Luc", "Luke", "NT"),
    ("JOH", "Jean", "John", "NT"),
    ("ACT", "Actes", "Acts", "NT"),
    ("ROM", "Romains", "Romans", "NT"),
    ("1CO", "1 Corinthiens", "I Corinthians", "NT"),
    ("2CO", "2 Corinthiens", "II Corinthians", "NT"),
    ("GAL", "Galates", "Galatians", "NT"),
    ("EPH", "Éphésiens", "Ephesians", "NT"),
    ("PHI", "Philippiens", "Philippians", "NT"),
    ("COL", "Colossiens", "Colossians", "NT"),
    ("1TH", "1 Thessaloniciens", "I Thessalonians", "NT"),
    ("2TH", "2 Thessaloniciens", "II Thessalonians", "NT"),
    ("1TI", "1 Timothée", "I Timothy", "NT"),
    ("2TI", "2 Timothée", "II Timothy", "NT"),
    ("TIT", "Tite", "Titus", "NT"),
    ("PHM", "Philémon", "Philemon", "NT"),
    ("HEB", "Hébreux", "Hebrews", "NT"),
    ("JAM", "Jacques", "James", "NT"),
    ("1PE", "1 Pierre", "I Peter", "NT"),
    ("2PE", "2 Pierre", "II Peter", "NT"),
    ("1JO", "1 Jean", "I John", "NT"),
    ("2JO", "2 Jean", "II John", "NT"),
    ("3JO", "3 Jean", "III John", "NT"),
    ("JUD", "Jude", "Jude", "NT"),
    ("REV", "Apocalypse", "Revelation of John", "NT"),
]

ENGLISH_TO_CODE = {en: code for code, _fr, en, _t in BOOKS_FR}

TRANSLATIONS = [
    {
        "code": "LSG1910",
        "name": "Louis Segond 1910",
        "short_name": "LSG 1910",
        "license": "Domaine public",
        "source": "eBible.org — fraLSG (USFM/VPL)",
        "kind": "vpl",
    },
    {
        "code": "JND",
        "name": "Bible J.N. Darby",
        "short_name": "Darby",
        "license": "Domaine public",
        "source": "eBible.org — frajnd (USFM/VPL)",
        "kind": "vpl",
    },
    {
        "code": "MARTIN1744",
        "name": "Bible David Martin 1744",
        "short_name": "Martin 1744",
        "license": "Domaine public",
        "source": "scrollmapper/bible_databases — FreBDM1744 (JSON)",
        "kind": "json",
    },
    {
        "code": "OSTERVALD",
        "name": "Bible Ostervald",
        "short_name": "Ostervald",
        "license": "Domaine public",
        "source": "eBible.org — fra_fob (USFM/VPL)",
        "kind": "vpl",
    },
    {
        "code": "CRAMPON1923",
        "name": "Bible Augustin Crampon 1923",
        "short_name": "Crampon 1923",
        "license": "Domaine public",
        "source": "scrollmapper/bible_databases — FreCrampon (JSON)",
        "kind": "json",
    },
    {
        "code": "SBL",
        "name": "Sainte Bible libre pour le monde",
        "short_name": "SBL",
        "license": "Domaine public",
        "source": "eBible.org — frasbl (USFM/VPL)",
        "kind": "vpl",
    },
    {
        "code": "PGR",
        "name": "Bible Perret-Gentil et Rilliet",
        "short_name": "PGR",
        "license": "Domaine public",
        "source": "scrollmapper/bible_databases — FrePGR (JSON)",
        "kind": "json",
    },
]

VPL_RE = re.compile(r"^([1-3]?[A-Z0-9]{2,4}) (\d+):(\d+) (.*)$")


def download(name: str, url: str) -> Path:
    CACHE.mkdir(parents=True, exist_ok=True)
    dest = CACHE / name
    if not dest.exists() or dest.stat().st_size == 0:
        print(f"Téléchargement {url} ...")
        req = urllib.request.Request(url, headers={"User-Agent": "PerseeBible-builder/1.0"})
        with urllib.request.urlopen(req, timeout=120) as r:
            data = r.read()
        dest.write_bytes(data)
    return dest


def read_vpl_zip(path: Path) -> list[tuple[str, int, int, str]]:
    with zipfile.ZipFile(path) as z:
        name = next(n for n in z.namelist() if n.endswith("_vpl.txt"))
        text = z.read(name).decode("utf-8-sig")
    rows = []
    for line in text.splitlines():
        m = VPL_RE.match(line)
        if not m:
            continue
        code, ch, v, txt = m.groups()
        rows.append((code, int(ch), int(v), txt.strip()))
    return rows


def read_json_bible(path: Path) -> list[tuple[str, int, int, str]]:
    data = json.loads(path.read_text(encoding="utf-8"))
    rows = []
    for book in data["books"]:
        name = book["name"]
        code = ENGLISH_TO_CODE.get(name)
        if code is None:
            raise ValueError(f"Livre anglais non mappé dans {path.name}: {name!r}")
        for ch in book["chapters"]:
            chapter = int(ch["chapter"])
            for v in ch["verses"]:
                rows.append((code, chapter, int(v["verse"]), str(v["text"]).strip()))
    return rows


def main() -> None:
    ASSETS.mkdir(parents=True, exist_ok=True)
    lsg_zip = download("fraLSG_vpl.zip", SOURCES["lsg"])
    darby_zip = download("frajnd_vpl.zip", SOURCES["darby"])
    martin_json = download("FreBDM1744.json", SOURCES["martin"])
    ostervald_zip = download("fra_fob_vpl.zip", SOURCES["ostervald"])
    crampon_json = download("FreCrampon.json", SOURCES["crampon"])
    sbl_zip = download("frasbl_vpl.zip", SOURCES["sbl"])
    pgr_json = download("FrePGR.json", SOURCES["pgr"])

    datasets = {
        "LSG1910": read_vpl_zip(lsg_zip),
        "JND": read_vpl_zip(darby_zip),
        "MARTIN1744": read_json_bible(martin_json),
        "OSTERVALD": read_vpl_zip(ostervald_zip),
        "CRAMPON1923": read_json_bible(crampon_json),
        "SBL": read_vpl_zip(sbl_zip),
        "PGR": read_json_bible(pgr_json),
    }

    if DB_PATH.exists():
        DB_PATH.unlink()
    con = sqlite3.connect(DB_PATH)
    con.executescript(
        """
        PRAGMA page_size = 4096;
        PRAGMA journal_mode = OFF;
        PRAGMA synchronous = OFF;
        CREATE TABLE translations (
            id INTEGER PRIMARY KEY,
            code TEXT NOT NULL UNIQUE,
            name TEXT NOT NULL,
            short_name TEXT NOT NULL,
            language TEXT NOT NULL DEFAULT 'fr',
            license TEXT NOT NULL,
            source TEXT NOT NULL,
            sort_order INTEGER NOT NULL
        );
        CREATE TABLE books (
            id INTEGER PRIMARY KEY,
            code TEXT NOT NULL UNIQUE,
            name_fr TEXT NOT NULL,
            name_en TEXT NOT NULL,
            testament TEXT NOT NULL,
            sort_order INTEGER NOT NULL
        );
        CREATE TABLE verses (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            translation_id INTEGER NOT NULL REFERENCES translations(id),
            book_id INTEGER NOT NULL REFERENCES books(id),
            chapter INTEGER NOT NULL,
            verse INTEGER NOT NULL,
            text TEXT NOT NULL,
            UNIQUE(translation_id, book_id, chapter, verse)
        );
        CREATE INDEX idx_verses_lookup
            ON verses(translation_id, book_id, chapter, verse);
        CREATE INDEX idx_verses_text
            ON verses(translation_id, book_id, chapter);
        """
    )

    book_id = {code: i + 1 for i, (code, *_rest) in enumerate(BOOKS_FR)}
    for i, (code, name_fr, name_en, testament) in enumerate(BOOKS_FR, start=1):
        con.execute(
            "INSERT INTO books(id, code, name_fr, name_en, testament, sort_order) VALUES (?,?,?,?,?,?)",
            (i, code, name_fr, name_en, testament, i),
        )

    for order, tr in enumerate(TRANSLATIONS, start=1):
        row = con.execute(
            "INSERT INTO translations(code, name, short_name, license, source, sort_order) VALUES (?,?,?,?,?,?)",
            (tr["code"], tr["name"], tr["short_name"], tr["license"], tr["source"], order),
        )
        tid = row.lastrowid
        rows = datasets[tr["code"]]
        batch = []
        for code, chapter, verse, text in rows:
            bid = book_id.get(code)
            if bid is None:
                raise ValueError(f"Code livre inconnu dans {tr['code']}: {code}")
            batch.append((tid, bid, chapter, verse, text))
        con.executemany(
            "INSERT INTO verses(translation_id, book_id, chapter, verse, text) VALUES (?,?,?,?,?)",
            batch,
        )
        n = len(batch)
        n_books = len({r[1] for r in batch})
        n_chapters = len({(r[1], r[2]) for r in batch})
        print(f"{tr['code']}: {n} versets, {n_chapters} chapitres, {n_books} livres")

    con.commit()
    con.execute("VACUUM")
    con.close()

    NOTICE_PATH.write_text(
        """PerseeBible — traductions bibliques intégrées (hors ligne)

1. Louis Segond 1910 (LSG1910)
   Source : eBible.org — https://ebible.org/find/details.php?id=fraLSG
   Licence : Domaine public (public domain).

2. Bible J.N. Darby (JND)
   Source : eBible.org — https://ebible.org/find/details.php?id=frajnd
   Licence : Domaine public (public domain).

3. Bible David Martin 1744 (MARTIN1744)
   Source : github.com/scrollmapper/bible_databases — formats/json/FreBDM1744.json
   Licence : Domaine public (public domain).

4. Bible Ostervald (OSTERVALD)
   Source : eBible.org — https://ebible.org/find/details.php?id=fra_fob
   Licence : Domaine public (public domain).

5. Bible Augustin Crampon 1923 (CRAMPON1923)
   Source : github.com/scrollmapper/bible_databases — formats/json/FreCrampon.json
   Licence : Domaine public (public domain). Canon catholique (73 livres).

6. Sainte Bible libre pour le monde (SBL)
   Source : eBible.org — https://ebible.org/find/details.php?id=frasbl
   Licence : Domaine public (public domain).

7. Bible Perret-Gentil et Rilliet (PGR)
   Source : github.com/scrollmapper/bible_databases — formats/json/FrePGR.json
   Licence : Domaine public (public domain).

Les textes sont convertis en base SQLite locale pour une lecture 100 % hors ligne.
""",
        encoding="utf-8",
    )
    print(f"Base créée : {DB_PATH} ({DB_PATH.stat().st_size / 1024 / 1024:.1f} Mo)")
    print(f"Notice     : {NOTICE_PATH}")


if __name__ == "__main__":
    main()
