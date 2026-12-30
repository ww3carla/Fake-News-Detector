# Fake News Detector

Aplicație Spring Boot care clasifică știri în limba engleză drept FAKE sau REAL. Compară frecvențele cuvintelor din text cu cele din articolele false și reale, folosind similaritatea cosinus.

## Cerințe

- Java 23
- Maven 3.9 sau IntelliJ IDEA (are Maven inclus)

## Setul de date

`WELFake_Dataset.csv` are aproximativ 245 MB, peste limita de 100 MB pe fișier a GitHub, deci nu este în repo. Fără el aplicația se oprește la pornire cu un mesaj de eroare.

1. Descarcă `WELFake_Dataset.csv` de pe [Zenodo](https://zenodo.org/record/4561253).
2. Pune fișierul în `src/main/resources/data/`, fără să-i schimbi numele.
3. Repornește aplicația.

### Etichetele

În fișier, **`0` = real și `1` = fake**. Descrierea de pe Zenodo spune invers, dar datele o contrazic:

- Zenodo anunță 35.028 de articole reale și 37.106 false. În fișier, 35.028 de rânduri au eticheta `0` și 37.106 au eticheta `1`.
- Din 21.256 de articole cu „(Reuters)” în primele 200 de caractere, 21.252 au eticheta `0`.

## Cheia NewsAPI

Este necesară doar pentru `GET /api/news/latest`. Se obține de pe [newsapi.org](https://newsapi.org) și se pune în variabila de mediu `NEWSAPI_KEY`:

```powershell
$env:NEWSAPI_KEY = "cheia-ta"
```

În IntelliJ: *Run > Edit Configurations > Environment variables*. Fără cheie, restul aplicației funcționează, iar acest endpoint răspunde cu 503.

## Rulare și teste

```powershell
mvn spring-boot:run
mvn test
```

Aplicația pornește la <http://localhost:8080>. Testele nu au nevoie de setul de date sau de cheie.

## Evaluare

La fiecare pornire, aplicația elimină textele duplicate, împarte articolele în 80% antrenare și 20% test (seed fix, 42), se antrenează pe prima parte și scrie în log rezultatele pe a doua. FAKE este clasa pozitivă.

| Metrică | Valoare |
|---|---|
| Acuratețe | 84,44% |
| Precizie | 83,23% |
| Recall | 83,03% |
| F1 | 83,13% |

Matricea de confuzie pe 12.735 de articole de test:

| | Prezis FAKE | Prezis REAL |
|---|---|---|
| **De fapt fake** | 4.884 | 998 |
| **De fapt real** | 984 | 5.869 |

### Limitări

- Multe articole reale vin de la Reuters și conțin numele agenției, deci modelul poate învăța sursa, nu veridicitatea. Pe știri din alte surse rezultatele pot fi mai slabe.
- Modelul compară vocabularul și nu verifică faptele.
- Un text fără niciun cuvânt cunoscut primește REAL, pentru că ambele scoruri sunt 0.
- `confidence` este ponderea scorului câștigător în suma celor două scoruri, nu o probabilitate.
