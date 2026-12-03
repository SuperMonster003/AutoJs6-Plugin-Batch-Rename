******

### Historique Des Versions

******

# v1.1.3

###### 2026/12/04

* `Correctif` Lorsque l'apparence du plugin diffère de celle du système (par exemple un système clair et le plugin qui suit un AutoJs6 sombre), un démarrage à froid affichait d'abord le mode et la langue du système, puis basculait vers ceux du plugin. Le plugin retient désormais la dernière langue, le dernier mode et la dernière couleur de thème d'AutoJs6, si bien que le premier écran d'un démarrage à froid les utilise déjà; sur Android 12 et versions ultérieures, il indique aussi son apparence au système, si bien qu'à partir du deuxième lancement après l'installation l'écran de démarrage l'utilise d'emblée (sur Android 11 et versions antérieures, l'écran de démarrage suit toujours le système)
* `Amélioration` Réécriture des instructions affichées dans le Centre des plugins en cinq parties: prise en main, fonctionnalités principales, utilisation dans les scripts, prérequis et questions fréquentes
* `Amélioration` Remplacement des liens vers autojs6.com par leurs adresses GitHub (ce domaine expire en mars 2027)

# v1.1.2

###### 2026/11/07

* `Note` Nécessite AutoJs6 6.8.0 (5455) ou ultérieur
* `Amélioration` Dans le menu de dossier d'AutoJs6 6.8.1 et versions ultérieures, "Renommer par lot les éléments du dossier" se trouve dans le menu de premier niveau "Batch Rename" (les entrées de la barre de sélection multiple et de la boîte de dialogue de renommage, ainsi que la position dans les versions antérieures d'AutoJs6, sont inchangées)

# v1.1.1

###### 2026/10/16

* `Note` Nécessite AutoJs6 6.8.0 (5455) ou ultérieur
* `Correctif` Sur certains systèmes (comme la page d'informations de l'application de ColorOS), l'icône de l'application s'affichait sur un fond noir et se distinguait mal

# v1.1.0

###### 2026/10/16

* `Note` Nécessite AutoJs6 6.8.0 (5455) ou ultérieur
* `Fonctionnalité` Pinyin: "Caractères chinois en pinyin" dans "Nettoyage du nom" et la variable `${pinyin}`, avec tons, séparateur de syllabes, casse et initiales seules au choix; les caractères à plusieurs lectures sont résolus d'après les mots
* `Fonctionnalité` Variables de métadonnées des photos: nommer les photos d'après la date de prise de vue, l'appareil, l'objectif, l'ouverture, la vitesse d'obturation, la sensibilité ISO, le GPS et plus, 25 valeurs en tout; les lignes sans métadonnées sont signalées (activez "Variables de métadonnées" dans "Portée et format")
* `Fonctionnalité` Préréglages nommés: enregistrer les options actuelles comme préréglage et le charger d'un appui, renommer, supprimer, importer et exporter des préréglages par fichier ou presse-papiers (accès: bouton "Préréglages" de la barre supérieure)
* `Fonctionnalité` Historique des renommages: consulter, rechercher, annuler ou supprimer dans AutoJs6 les lots du gestionnaire de fichiers et des scripts, et régler le nombre de lots conservés (accès: "Plus d'options" de la barre supérieure > "Historique des renommages")
* `Fonctionnalité` Pinyin, métadonnées des photos, préréglages nommés et calcul de noms sans fichier pour l'API de script files.batchRename d'AutoJs6
* `Amélioration` Nouvelle icône du plugin
* `Amélioration` "Effacer l'historique" du menu "Plus d'options" de la barre supérieure devient "Effacer les éléments récemment utilisés" pour ne pas le confondre avec "Historique des renommages"

# v1.0.0

###### 2026/10/16

* `Note` Nécessite AutoJs6 6.8.0 (5438) ou ultérieur
* `Fonctionnalité` Renommage par lot de fichiers et de dossiers dans le gestionnaire de fichiers d'AutoJs6 (entrées: barre de sélection multiple/menu d'un dossier "Renommer par lot les éléments du dossier"/menu "Plus" de la boîte de dialogue de renommage)
* `Fonctionnalité` Rechercher et remplacer en texte brut ou par expressions régulières JavaScript, toutes les occurrences, respect de la casse et renommage du nom ou de l'extension seulement
* `Fonctionnalité` Compteurs, variables de date tirées de la date de modification ou de l'heure actuelle, chaînes aléatoires et UUID
* `Fonctionnalité` Changement de casse, normalisation Unicode, conversion de la pleine chasse en demi-chasse, remplacement des caractères interdits, suppression des espaces aux extrémités et numérotation qui prolonge les noms existants
* `Fonctionnalité` Aperçu des nouveaux noms avant de renommer, exclusion par élément ou affichage des seuls éléments qui changent, et choix de refuser, ignorer, ajouter un numéro ou remplacer l'élément existant lorsqu'un nouveau nom est pris
* `Fonctionnalité` Annulation des lots de renommage récents (AutoJs6 conserve les 20 derniers, partagés par le gestionnaire de fichiers et les scripts)
* `Fonctionnalité` Calcule les nouveaux noms pour l'API de scripts files.batchRename d'AutoJs6
* `Fonctionnalité` L'écran suit la couleur du thème, le mode sombre et la langue d'AutoJs6, et peut mémoriser les dernières options ainsi que les textes de recherche et de remplacement récents
* `Dépendance` Ajout de Jetpack Compose BOM 2026.09.00
* `Dépendance` Ajout de AndroidX Activity Compose 1.12.2
* `Dépendance` Ajout de AndroidX Core KTX 1.15.0
* `Dépendance` Ajout de Kotlin Coroutines 1.11.0
* `Dépendance` Ajout de Desugar JDK Libs 2.1.5
* `Dépendance` Ajout de Rhino (version allégée d'AutoJs6, pour les expressions régulières)
