# 🎬 Système de Gestion de Réservations d'Événements

Application web complète pour la gestion de réservations d'événements culturels (concerts, théâtres, conférences, etc.). La plateforme permet aux organisateurs de créer des événements et aux utilisateurs de réserver des places via une interface web moderne et responsive.

## 📋 Description du Projet

Cette application est développée dans le cadre d'un mini-projet Java avancé utilisant Spring Boot et Vaadin. Elle permet de :

- **Pour les Clients** : Consulter les événements disponibles, réserver des places, gérer leurs réservations
- **Pour les Organisateurs** : Créer et gérer leurs événements, suivre les réservations, consulter les statistiques
- **Pour les Administrateurs** : Gérer tous les utilisateurs, événements et réservations, consulter les statistiques globales

## 🛠️ Technologies Utilisées

- **Backend** : Spring Boot 3.2.0
- **Frontend** : Vaadin 24.3.0 (Java)
- **Base de données** : H2 (mode embedded)
- **ORM** : Spring Data JPA / Hibernate
- **Sécurité** : Spring Security
- **Build** : Maven
- **Version Java** : 17 ou supérieure

## 📦 Prérequis

Avant de lancer l'application, assurez-vous d'avoir installé :

- **Java 17** ou supérieure
- **Maven 3.6+**
- **IDE** (IntelliJ IDEA, Eclipse, VS Code) - recommandé

### Vérification des prérequis

```bash
# Vérifier la version de Java
java -version

# Vérifier la version de Maven
mvn -version
```

## 🚀 Installation et Configuration

### 1. Cloner ou télécharger le projet

```bash
# Si vous avez accès au repository Git
git clone <repository-url>
cd "JAVA MINI PROJET"
```

### 2. Configuration de la base de données

La base de données H2 est configurée en mode **embedded (in-memory)**. La configuration se trouve dans `src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:h2:mem:eventdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# Console H2 activée pour le debug
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

**Note importante** : Les données sont stockées en mémoire et seront perdues au redémarrage de l'application. Pour une persistance permanente, modifiez l'URL vers `jdbc:h2:file:./data/eventdb`.

### 3. Compilation du projet

```bash
# Compiler le projet
mvn clean compile

# Compiler et exécuter les tests
mvn test
```

## ▶️ Lancement de l'Application

### Option 1 : Via Maven (Recommandé)

```bash
# Lancer l'application
mvn spring-boot:run
```

### Option 2 : Via l'IDE

1. Ouvrir le projet dans votre IDE
2. Localiser la classe `MainApplication.java` dans `src/main/java/com/asmaa/`
3. Exécuter la méthode `main()`

### Option 3 : Créer un JAR exécutable

```bash
# Créer le JAR
mvn clean package

# Exécuter le JAR
java -jar target/event-app-1.0-SNAPSHOT.jar
```

## 🌐 Accès à l'Application

Une fois l'application lancée :

- **Application web** : http://localhost:8081
- **Console H2** : http://localhost:8081/h2-console
  - JDBC URL : `jdbc:h2:mem:eventdb`
  - Username : `sa`
  - Password : (laisser vide)

## 👥 Comptes de Test

L'application crée automatiquement des données de test au démarrage :

### Administrateur
- **Email** : `admin@event.ma`
- **Mot de passe** : `admin123`
- **Rôle** : ADMIN

### Organisateurs
- **Email** : `organizer1@event.ma` ou `organizer2@event.ma`
- **Mot de passe** : `org123`
- **Rôle** : ORGANIZER

### Clients
- **Email** : `client1@event.ma` ou `client2@event.ma`
- **Mot de passe** : `client123`
- **Rôle** : CLIENT

## 📁 Structure du Projet

```
src/
├── main/
│   ├── java/com/asmaa/
│   │   ├── config/          # Configuration (Security, DataInitializer, I18n)
│   │   ├── data/            # DataProviders pour pagination
│   │   ├── entities/        # Entités JPA (User, Event, Reservation)
│   │   ├── entities/enums/  # Enums (UserRole, EventCategory, etc.)
│   │   ├── repositories/    # Repositories Spring Data JPA
│   │   ├── services/        # Services métier
│   │   ├── utils/           # Utilitaires (I18n)
│   │   ├── views/           # Vues Vaadin
│   │   │   ├── admin/       # Vues administrateur
│   │   │   ├── auth/        # Authentification (Login, Register)
│   │   │   ├── client/      # Vues client
│   │   │   ├── components/  # Composants réutilisables
│   │   │   ├── organizer/   # Vues organisateur
│   │   │   └── publico/     # Vues publiques
│   │   └── MainApplication.java
│   └── resources/
│       ├── application.properties  # Configuration application
│       └── messages*.properties    # Fichiers de traduction (i18n)
└── test/
    └── java/com/asmaa/
        ├── repositories/    # Tests d'intégration
        └── services/        # Tests unitaires
```

## 🎯 Fonctionnalités Principales

### Pages Publiques
- ✅ Page d'accueil avec événements populaires
- ✅ Liste des événements avec filtres avancés
- ✅ Détails d'un événement
- ✅ Inscription et connexion

### Espace Client
- ✅ Tableau de bord avec statistiques
- ✅ Réservation de places
- ✅ Gestion des réservations (annulation jusqu'à 48h avant)
- ✅ Modification du profil

### Espace Organisateur
- ✅ Tableau de bord avec statistiques
- ✅ Création et modification d'événements
- ✅ Gestion des réservations de ses événements
- ✅ Publication/annulation d'événements

### Espace Administrateur
- ✅ Tableau de bord global avec statistiques
- ✅ Gestion de tous les utilisateurs
- ✅ Gestion de tous les événements
- ✅ Gestion de toutes les réservations

## 🧪 Tests

Le projet inclut des tests unitaires et d'intégration :

```bash
# Exécuter tous les tests
mvn test

# Exécuter un test spécifique
mvn test -Dtest=EventServiceTest
```

**Tests disponibles** :
- `EventServiceTest` - 5 tests unitaires
- `UserServiceTest` - 7 tests unitaires
- `ReservationServiceTest` - 5 tests unitaires
- `EventRepositoryTest` - 3 tests d'intégration

## 🔒 Sécurité

- Authentification basée sur les sessions Spring Security
- Hashage des mots de passe avec BCrypt
- Contrôle d'accès par rôles (ADMIN, ORGANIZER, CLIENT)
- Routes protégées selon les permissions

## 📊 Concepts Java Avancés Utilisés

- ✅ **Streams API** : Filtrage, transformation, calculs statistiques
- ✅ **Optional** : Gestion des valeurs nulles
- ✅ **Lambda Expressions** : Listeners, comparateurs, prédicats
- ✅ **Generics** : Collections typées, composants Vaadin
- ✅ **Design Patterns** : Repository, Service Layer, Dependency Injection, Observer

## 🌍 Internationalisation (i18n)

L'application supporte l'internationalisation avec :
- Fichiers de traduction : `messages.properties` (EN) et `messages_fr.properties` (FR)
- Utilitaire `I18n.get()` pour accéder aux traductions

## 📝 Règles Métier Implémentées

- ✅ Une réservation ne peut pas dépasser 10 places
- ✅ Les réservations peuvent être annulées jusqu'à 48h avant l'événement
- ✅ Le nombre total de places réservées ne peut pas dépasser la capacité maximale
- ✅ Un événement terminé ne peut plus être modifié
- ✅ Un événement ne peut être publié que s'il a toutes les informations requises
- ✅ Le code de réservation est unique et au format EVT-XXXXX
- ✅ Le montant total = nombre de places × prix unitaire

## 🐛 Dépannage

### Port 8081 déjà utilisé

Si le port 8081 est déjà utilisé, vous pouvez :

1. **Tuer le processus** :
   ```bash
   # Windows
   netstat -ano | findstr :8081
   taskkill /F /PID <PID>
   
   # Linux/Mac
   lsof -ti:8081 | xargs kill -9
   ```

2. **Changer le port** dans `application.properties` :
   ```properties
   server.port=8082
   ```

### Erreurs de compilation

```bash
# Nettoyer et recompiler
mvn clean compile

# Vérifier les dépendances
mvn dependency:tree
```

### Base de données H2

Si vous avez des problèmes avec H2 :
- Vérifiez que la console H2 est accessible : http://localhost:8081/h2-console
- Vérifiez les logs pour les erreurs de connexion

## 📚 Documentation Supplémentaire

- **Rapport de Conformité** : `RAPPORT_CONFORMITE_CAHIER_DES_CHARGES.md`
- **Nouvelles Fonctionnalités** : `NOUVELLES_FONCTIONNALITES.md`
- **Vérification Exigences** : `VERIFICATION_EXIGENCES_PROJET.md`

## 👨‍💻 Auteur

**ASMAA** - Projet réalisé dans le cadre du Master Cyber Security

## 📄 Licence

Ce projet est un projet académique.

## 🎉 Remerciements

Merci d'avoir utilisé cette application de gestion de réservations d'événements !

---

**Date de dernière mise à jour** : 27 décembre 2025

