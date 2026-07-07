# CO2 Dashboard - Backend Spring Boot

Backend du **Dashboard d'analyse des emissions de CO2** pour le transport des employes.

## Stack

| Composant | Version |
|-----------|---------|
| Java | **8** |
| Spring Boot | 2.7.18 |
| Base de donnees | **PostgreSQL** |
| Build | Maven |
| IDE | **Eclipse** (Enterprise Java and Web Developers) |

> Spring Boot 3 necessite Java 17+. Ce projet utilise Spring Boot 2.7 pour garantir la compatibilite avec Java 8.

---

## 1. Ouvrir le projet dans Eclipse

1. **File → Import…**
2. **Maven → Existing Maven Projects** → **Next**
3. **Root Directory** : `D:\Users\k2gh\OneDrive\Bureau\stage\co2-dashboard`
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

## 4. Installer et demarrer PostgreSQL

### Option A — Docker (recommandee)

```bash
cd co2-dashboard
docker compose up -d
```

### Option B — PostgreSQL installe localement

1. Installez PostgreSQL 15+ depuis https://www.postgresql.org/download/
2. Creez la base et l'utilisateur (via pgAdmin ou `psql`) :

```sql
CREATE DATABASE co2_dashboard;
CREATE USER co2_user WITH PASSWORD 'co2_password';
GRANT ALL PRIVILEGES ON DATABASE co2_dashboard TO co2_user;
```

### Connexion (dans `application.yml`)

| Parametre | Valeur |
|-----------|--------|
| URL | `jdbc:postgresql://localhost:5432/co2_dashboard` |
| User | `co2_user` |
| Password | `co2_password` |

### Voir les tables dans Eclipse (optionnel)

1. **Window → Show View → Other… → Data Management → Data Source Explorer**
2. Clic droit **Databases** → **New… → PostgreSQL**
3. Host `localhost`, port `5432`, database `co2_dashboard`, user/password
4. **Test Connection** → **Finish**

Les tables (`agencies`, `circuits`, `planning`, etc.) apparaissent apres le premier lancement de l'application.

---

## 5. Lancer l'application

1. Ouvrez `src/main/java/com/transport/co2/Co2DashboardApplication.java`
2. Clic droit → **Run As → Java Application**

Ou, si **Spring Tools** est installe (Eclipse Marketplace → "Spring Tools 4") :
- Clic droit → **Run As → Spring Boot App**

Au premier demarrage :
- Hibernate cree les tables (`ddl-auto: update`).
- Le **DataSeeder** insere les donnees de demonstration.

### URLs

| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Documentation API |
| http://localhost:8080/api/dashboard/kpis?startDate=2025-05-01&endDate=2025-05-31 | KPIs |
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
| `Connection refused` PostgreSQL | `docker compose up -d` ou demarrez le service PostgreSQL. |
| `builder() is undefined` | Installez Lombok dans Eclipse, activez l'annotation processing, puis faites un Clean. |
| `release version 17 not supported` | Le SDK du projet doit etre configure en Java 8 (et non Java 20). |
| Erreurs Maven / dependances | Clic droit projet → Maven → Update Project (Force Update). |
| Tables vides | Relancez l'application (le seeder s'execute uniquement si `agencies` est vide). |
