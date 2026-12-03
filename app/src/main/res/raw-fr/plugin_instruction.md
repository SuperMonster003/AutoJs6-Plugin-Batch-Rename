Batch Rename ajoute à AutoJs6 le renommage par lot: renommez plusieurs fichiers et dossiers en une fois par recherche et remplacement, expressions régulières, compteurs, variables de date, métadonnées des photos et conversion des caractères chinois en pinyin. Chaque élément peut être prévisualisé avant le renommage, et un lot peut être annulé ensuite. Le plugin n'a pas d'icône sur l'écran d'accueil et s'utilise depuis le gestionnaire de fichiers d'AutoJs6 ou depuis les scripts.

### Prise en main

1. Vérifiez que ce plugin est activé dans le Centre des plugins d'AutoJs6.
2. Dans le gestionnaire de fichiers d'AutoJs6, appuyez longuement pour lancer la sélection, sélectionnez les fichiers ou dossiers à renommer, puis appuyez sur "Renommer par lot" dans la barre de sélection.
3. Saisissez le texte dans "Rechercher" et "Remplacer par"; l'aperçu affiche aussitôt l'ancien et le nouveau nom de chaque élément. Décochez un élément pour l'exclure.
4. Lorsque tout est correct, appuyez sur "Renommer". Si le résultat ne convient pas, appuyez sur "Annuler le dernier lot" dans la barre supérieure pour rétablir les anciens noms.

### Fonctionnalités principales

- **Points d'entrée**: vous pouvez aussi choisir "Renommer par lot les éléments du dossier" dans le menu d'un dossier, ou "Renommer par lot..." dans le menu de la boîte de dialogue de renommage.
- **Recherche et remplacement**: texte simple ou "Expressions régulières", avec "Respecter la casse" et "Toutes les occurrences"; "Appliquer à" propose "Nom seul", "Extension seule" ou "Nom et extension".
- **Variables de remplacement**: après avoir activé "Compteurs", "Variables de date et d'heure" ou "Chaînes aléatoires" dans "Portée et format", "Remplacer par" accepte des variables comme `${start=1;padding=3}` et `$YYYY`.
- **Chinois en pinyin**: "Caractères chinois en pinyin" dans "Nettoyage du nom" convertit les caractères chinois du nouveau nom, avec des options pour les tons, les séparateurs et les initiales seules; la variable `${pinyin}` insère le pinyin de l'ancien nom.
- **Métadonnées des photos**: avec "Variables de métadonnées" activé, les photos peuvent être nommées d'après la date de prise de vue, l'appareil, l'ouverture, le GPS, etc., par exemple `$DATE_TAKEN_YYYY`; les éléments sans métadonnées sont signalés.
- **Mise en ordre des noms**: "Mise en forme du texte" change la casse; "Nettoyage du nom" propose aussi "Pleine chasse en demi-chasse", "Remplacer les caractères interdits", "Supprimer les espaces aux extrémités", "Continuer la numérotation après les noms existants", etc.
- **Conflits**: "Quand un nouveau nom est pris" propose "Ne pas renommer tant qu'il reste des conflits", "Ignorer les éléments en conflit", "Ajouter un numéro" ou "Remplacer l'élément existant"; les éléments remplacés vont dans la Corbeille d'AutoJs6.
- **Préréglages**: le menu "Préréglages" de la barre supérieure charge un préréglage; "Enregistrer les options comme préréglage..." et "Gérer les préréglages..." permettent d'enregistrer, renommer, supprimer, importer et exporter des préréglages.
- **Annulation et historique**: "Historique des renommages" dans le menu "Plus d'options" ouvre la page d'historique d'AutoJs6, où les lots passés peuvent être consultés, annulés ou supprimés.

### Utilisation dans les scripts

Les scripts utilisent `files.batchRename`. `plan` calcule seulement un plan sans modifier aucun fichier; vérifiez-le, puis passez-le à `apply`:

```js
let plan = files.batchRename.plan('./camera', {
    search: /^IMG_\d+/,
    replace: '$YYYY-$MM-$DD_${start=1;padding=3}',
    enumerate: true,
    includeFolders: false,
});
plan.items.filter(it => it.status === 'rename').forEach(it => console.log(it.name, '->', it.newName));
if (!plan.rejected) {
    let result = files.batchRename.apply(plan);
    console.log(result.counts.renamed);
}
```

`files.batchRename(paths, options)` équivaut à `plan` suivi de `apply`, et son résultat peut être passé à `undo`:

```js
let result = files.batchRename('./notes', { search: 'draft', replace: 'final' });
let undone = files.batchRename.undo(result);
console.log(undone.state, undone.counts.restored);
```

- L'option `preset` désigne un préréglage de nommage enregistré dans le plugin; les autres options fournies s'appliquent par-dessus.
- Dans `replace`, un `$` suivi de lettres est lu comme une variable de date; écrivez `$$` pour un `$` littéral, ou définissez `dateTime: false`.
- Les appels lèvent une erreur lorsque le plugin est désactivé ou incompatible; vérifiez d'abord avec `files.batchRename.isAvailable()`.
- Dans Bun, utilisez `host.files.batchRename` après avoir activé `batchrename.control` dans la page de paramètres du plugin Bun Runtime.

### Prérequis

- Android 7.0 ou version ultérieure, AutoJs6 6.8.0 ou version ultérieure.
- Le plugin n'a besoin d'aucune autorisation de stockage: il calcule seulement les nouveaux noms, tandis qu'AutoJs6 effectue le renommage, la vérification des conflits et l'enregistrement pour l'annulation.

### Questions fréquentes

**Raisons pour lesquelles certains éléments ne sont pas renommés**

Un élément n'est pas renommé lorsque son nouveau nom est identique à celui d'un autre élément, déjà pris, vide ou contient des caractères que le stockage n'autorise pas; l'aperçu en indique la raison. Les fichiers modifiés après avoir été listés sont aussi ignorés, afin de ne pas écraser les modifications plus récentes.

**Raisons pour lesquelles l'annulation ne rétablit pas tous les éléments**

Les éléments modifiés, déplacés ou supprimés après le renommage ne sont pas rétablis. Chaque source ne conserve par défaut que les 20 derniers lots, et les lots plus anciens ne peuvent plus être annulés; passez à 50 ou 100 avec "Lots conservés par source" dans le menu de la page "Historique des renommages".

**Raisons de l'absence d'icône sur l'écran d'accueil**

Le plugin n'a pas d'entrée propre. AutoJs6 le découvre automatiquement, et tout se fait dans le gestionnaire de fichiers d'AutoJs6 ou dans les scripts.

Toutes les options, variables et valeurs de retour sont décrites dans [Documentation AutoJs6 > Renommage par lot](https://supermonster003.github.io/AutoJs6-Documentation/#/files?id=m-batchrename); les autres informations se trouvent sur la [page du projet](https://github.com/SuperMonster003/AutoJs6-Plugin-Batch-Rename).
