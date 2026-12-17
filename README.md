# CO2 Dashboard - Backend Spring Boot

Backend du **Dashboard d'analyse des emissions de CO2** pour le transport des employes.

## Stack

| Composant | Version |
|-----------|---------|
| Java | **8** |
| Spring Boot | 2.7.18 |
| Base de donnees | **SQL Server (LTRMS)** |
| Build | Maven |
| IDE | **Eclipse** (Enterprise Java and Web Developers) |

> Spring Boot 3 necessite Java 17+. Ce projet utilise Spring Boot 2.7 pour garantir la compatibilite avec Java 8.

---

## 1. Ouvrir le projet dans Eclipse

1. **File → Import…**
2. **Maven → Existing Maven Projects** → **Next**
3. **Root Directory** : `..\co2-dashboard`
4. Cochez `pom.xml` → **Finish**
5. Attendez la fin du telechargement Maven (barre de progression en bas a droite).

Si **Existing Maven Projects** n'apparait pas :
- **Help → Eclipse Marketplace** → installez **m2e** (Maven Integration) → redemarrez Eclipse.

---

## 2. Configurer Java 8 dans Eclipse

1. **Window → Preferences → Java → Installed JREs**
2. **Add…** → **Standard VM** → repertoire JDK 8 (ex. `C:\Program Files\Java\jdk1.8.0_181`)
3. Cochez-le comme JRE par defaut → **Apply**

Pour le projet :
1. Clic droit sur **co2-dashboard** → **Properties**
2. **Java Build Path → Libraries** → JRE system library = **JavaSE-1.8**
3. **Java Compiler** → cochez *Enable project specific settings* → compliance level **1.8**

---

## 3. Installer Lombok dans Eclipse (requis)

Sans Lombok, l'erreur `builder() is undefined` peut apparaitre au demarrage.

1. Telechargez https://projectlombok.org/download
2. Lancez `lombok.jar` (double-clic ou `java -jar lombok.jar`)
3. Selectionnez votre installation Eclipse → **Install / Update**
4. **Fermez completement Eclipse**, puis rouvrez-le.

Puis activez le traitement des annotations :
1. Clic droit projet → **Properties**
2. **Java Compiler → Annotation Processing**
3. Cochez **Enable project specific settings**
4. Cochez **Enable annotation processing** → **Apply**

Enfin :
- Clic droit projet → **Maven → Update Project…** → **Force Update** → OK.
- **Project → Clean…** → co2-dashboard.

---

## 4. Installer et demarrer SQL Server (LTRMS)

### Option A — Docker (recommandee)

```bash
cd co2-dashboard
docker compose up -d
```

Avant de lancer Docker, creez un fichier `.env` a la racine (il n'est pas versionne) en copiant `.env.example`, et choisissez un mot de passe SA (8 caracteres minimum, majuscule, minuscule, chiffre et symbole). Docker Compose et Spring Boot lisent la meme variable `DB_PASSWORD` (sous Windows PowerShell pour Spring : `$env:DB_PASSWORD="..."`).

Attendez que SQL Server soit pret (~30 s), puis restaurez le dump LTRMS :

1. Copiez `ltrms_db.sql` sur la machine (fourni par l'employeur).
2. Restaurez le script via **Azure Data Studio**, **SSMS** ou `sqlcmd` (le dump cree la base `ltrms_db`) :

```bash
sqlcmd -S localhost,1433 -U sa -P "$DB_PASSWORD" -i ltrms_db.sql
```

> Le fichier SQL peut prendre plusieurs minutes. Les tables LTRMS existantes ne sont pas modifiees par l'application ; seules les tables `co2_*` sont creees au demarrage.

### Option B — SQL Server deja installe

Utilisez une instance locale ou distante et restaurez `ltrms_db.sql` (base resultante : `ltrms_db`).

### Connexion (dans `application.yml`)

| Parametre | Valeur |
|-----------|--------|
| URL | `jdbc:sqlserver://localhost:1433;databaseName=ltrms_db;encrypt=false;trustServerCertificate=true` |
| User | `sa` |
| Password | variable d'environnement `DB_PASSWORD` |

### Donnees lues par le dashboard

| LTRMS | Usage CO2 |
|-------|-----------|
| `agency` | Agences (filtres) |
| `navigation_route` | Circuits (distance km) |
| `daily_shift_plan_recap` | Planning agrege (bus std/mini, employes, shifts) |

Tables **ajoutees** par le module CO2 : `co2_vehicle_emission_factor`, `co2_shift_coefficient`.

---

## 5. Lancer l'application

1. Ouvrez `src/main/java/com/transport/co2/Co2DashboardApplication.java`
2. Clic droit → **Run As → Java Application**

Ou, si **Spring Tools** est installe (Eclipse Marketplace → "Spring Tools 4") :
- Clic droit → **Run As → Spring Boot App**

Au premier demarrage :
- Hibernate cree les tables CO2 (`co2_vehicle_emission_factor`, `co2_shift_coefficient`) si absentes.
- Le **DataSeeder** insere les parametres CO2 par defaut si les tables CO2 sont vides.

Periode de demonstration dans le dump : **septembre 2026** (`startDate=2026-09-01`, `endDate=2026-09-30`).

### URLs

| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Documentation API |
| http://localhost:8080/api/dashboard/kpis?startDate=2026-09-01&endDate=2026-09-30 | KPIs |
| http://localhost:8080/api/admin/co2/vehicle-factors | Facteurs vehicules |

---

## 6. Tests

Les tests utilisent H2 en memoire (PostgreSQL n'est pas necessaire) :

```bash
mvn test
```

Ou dans Eclipse : clic droit sur `Co2CalculationServiceTest` → **Run As → JUnit Test**

---

## Structure API

### Admin — `/api/admin/co2`
- Facteurs vehicules (CRUD + desactivation)
- Coefficients shifts (CRUD)

### Dashboard — `/api/dashboard`
Filtres disponibles : `startDate`, `endDate`, `agencyId`, `circuitId`, `vehicleType`, `shift`

- `GET /kpis`
- `GET /charts/emissions-by-circuit`
- `GET /charts/emissions-by-agency`
- `GET /charts/emissions-by-shift`
- `GET /charts/monthly-evolution`

---

## Depannage Eclipse

| Probleme | Solution |
|----------|----------|
| `Connection refused` SQL Server | `docker compose up -d` et attendez le demarrage du conteneur. |
| `builder() is undefined` | Installez Lombok dans Eclipse, activez l'annotation processing, puis faites un Clean. |
| `release version 17 not supported` | Le SDK du projet doit etre configure en Java 8 (et non Java 20). |
| Erreurs Maven / dependances | Clic droit projet → Maven → Update Project (Force Update). |
| Tables CO2 vides | Relancez l'application (seeder CO2 si `co2_vehicle_emission_factor` est vide). |
| KPIs a zero | Verifiez la plage de dates (ex. sept. 2026) et que `daily_shift_plan_recap` contient des lignes. |
