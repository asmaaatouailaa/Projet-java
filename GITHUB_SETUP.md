# 🚀 Guide pour Publier sur GitHub

## 📋 Étapes pour Publier le Projet sur GitHub

### Étape 1 : Initialiser Git (si pas déjà fait)

```powershell
# Initialiser le dépôt Git
git init

# Vérifier le statut
git status
```

### Étape 2 : Ajouter tous les fichiers

```powershell
# Ajouter tous les fichiers
git add .

# Vérifier ce qui sera commité
git status
```

### Étape 3 : Premier Commit

```powershell
# Créer le premier commit
git commit -m "Initial commit: Event Management System - Spring Boot + Vaadin"
```

### Étape 4 : Créer un Repository sur GitHub

1. Allez sur **https://github.com**
2. Cliquez sur le bouton **"+"** en haut à droite
3. Sélectionnez **"New repository"**
4. Remplissez :
   - **Repository name :** `event-management-system` (ou votre nom)
   - **Description :** `Système de gestion de réservations d'événements - Spring Boot + Vaadin`
   - **Visibility :** Public ou Private (selon votre choix)
   - **NE PAS** cocher "Initialize with README" (vous avez déjà un README)
5. Cliquez sur **"Create repository"**

### Étape 5 : Lier le Repository Local à GitHub

GitHub vous donnera des commandes. Utilisez celles-ci :

```powershell
# Ajouter le remote GitHub (remplacez USERNAME et REPO_NAME)
git remote add origin https://github.com/USERNAME/REPO_NAME.git

# Vérifier le remote
git remote -v
```

**Exemple :**
```powershell
git remote add origin https://github.com/asmaa/event-management-system.git
```

### Étape 6 : Pousser le Code sur GitHub

```powershell
# Pousser sur la branche main
git branch -M main
git push -u origin main
```

Si vous utilisez `master` au lieu de `main` :
```powershell
git branch -M master
git push -u origin master
```

---

## 🔐 Authentification GitHub

### Option 1 : Personal Access Token (Recommandé)

1. Allez sur **GitHub Settings** > **Developer settings** > **Personal access tokens** > **Tokens (classic)**
2. Cliquez sur **"Generate new token (classic)"**
3. Donnez un nom et sélectionnez les permissions : `repo`
4. Copiez le token généré
5. Utilisez-le comme mot de passe lors du `git push`

### Option 2 : GitHub CLI

```powershell
# Installer GitHub CLI (si pas déjà installé)
# Puis :
gh auth login
```

### Option 3 : SSH (Avancé)

```powershell
# Générer une clé SSH
ssh-keygen -t ed25519 -C "votre_email@example.com"

# Ajouter la clé à GitHub
# Settings > SSH and GPG keys > New SSH key
```

---

## 📝 Commandes Complètes (Copier-Coller)

```powershell
# 1. Initialiser Git
git init

# 2. Ajouter tous les fichiers
git add .

# 3. Premier commit
git commit -m "Initial commit: Event Management System"

# 4. Créer le repo sur GitHub (via le site web)
# https://github.com/new

# 5. Ajouter le remote (remplacez USERNAME/REPO_NAME)
git remote add origin https://github.com/USERNAME/REPO_NAME.git

# 6. Pousser le code
git branch -M main
git push -u origin main
```

---

## ✅ Vérification

Après le push, vérifiez sur GitHub :
- ✅ Tous les fichiers sont présents
- ✅ README.md s'affiche correctement
- ✅ Le code source est visible
- ✅ Les fichiers sensibles (data/, target/) sont ignorés

---

## 🔄 Commandes pour Mises à Jour Futures

```powershell
# Ajouter les changements
git add .

# Commit avec message
git commit -m "Description des changements"

# Pousser sur GitHub
git push
```

---

## ⚠️ Fichiers Ignorés (ne seront PAS sur GitHub)

- `target/` - Fichiers compilés
- `node_modules/` - Dépendances npm
- `data/*.mv.db` - Base de données H2
- `.idea/`, `.vscode/` - Configurations IDE
- `screenshots/` - (optionnel, décommentez dans .gitignore si vous voulez les exclure)

---

## 📚 Ressources

- **GitHub Docs :** https://docs.github.com
- **Git Cheat Sheet :** https://education.github.com/git-cheat-sheet-education.pdf

---

**Date :** 30 décembre 2025

