Batch Rename adds batch renaming to AutoJs6: rename many files and folders at once with search and replace, regular expressions, counters, date variables, photo metadata and Chinese-to-pinyin conversion. Every item can be previewed before renaming, and a batch can be undone afterwards. The plugin has no launcher icon and is used from the AutoJs6 file manager or from scripts.

### Getting started

1. Make sure this plugin is enabled in the AutoJs6 Plugin Center.
2. In the AutoJs6 file manager, long-press to start selecting, select the files or folders to rename, and tap "Batch rename" in the selection bar.
3. Type into "Search for" and "Replace with"; the preview lists the old and new name of each item as you type. Uncheck an item to exclude it.
4. When everything looks right, tap "Rename". If the result is not what you expected, tap "Undo last batch" in the top bar to restore the old names.

### Main features

- **Entry points**: you can also choose "Batch rename items inside" from a folder's menu, or "Batch rename..." from the menu of the rename dialog.
- **Search and replace**: plain text or "Regular expressions", with "Match case" and "Match all occurrences"; "Apply to" offers "Name only", "Extension only" or "Name and extension".
- **Replacement variables**: after enabling "Counters", "Date and time variables" or "Random strings" in "Scope and format", "Replace with" accepts variables such as `${start=1;padding=3}` and `$YYYY`.
- **Chinese to pinyin**: "Chinese characters to pinyin" in "Name cleanup" converts Chinese characters in the new name, with options for tones, separators and initials only; the `${pinyin}` variable inserts the pinyin of the old name.
- **Photo metadata**: with "Metadata variables" on, photos can be named by capture time, camera, aperture, GPS and more, such as `$DATE_TAKEN_YYYY`; items without metadata are marked.
- **Name tidying**: "Text formatting" changes letter case; "Name cleanup" also offers "Full-width to half-width", "Replace characters that are not allowed", "Trim spaces", "Continue numbering after existing names" and more.
- **Conflicts**: "When a new name is taken" offers "Do not rename while conflicts remain", "Skip conflicting items", "Add a number" or "Replace the existing item"; replaced items go to the AutoJs6 Trash.
- **Presets**: the "Presets" menu in the top bar loads a preset; "Save options as preset..." and "Manage presets..." save, rename, delete, import and export presets.
- **Undo and history**: "Rename history" in the "More options" menu opens the AutoJs6 history page, where past batches can be viewed, undone or deleted.

### Using it in scripts

Scripts use `files.batchRename`. `plan` only computes a plan without changing any file; check it, then pass it to `apply`:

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

`files.batchRename(paths, options)` is the same as `plan` followed by `apply`, and its result can be passed to `undo`:

```js
let result = files.batchRename('./notes', { search: 'draft', replace: 'final' });
let undone = files.batchRename.undo(result);
console.log(undone.state, undone.counts.restored);
```

- The `preset` option refers to a naming preset saved in the plugin; other options given are applied on top of it.
- In `replace`, a `$` followed by letters is read as a date variable; write `$$` for a literal `$`, or set `dateTime: false`.
- Calls throw an error when the plugin is disabled or incompatible; check first with `files.batchRename.isAvailable()`.
- In Bun, use `host.files.batchRename` after turning on `batchrename.control` in the settings page of the Bun Runtime plugin.

### Requirements

- Android 7.0 or later, AutoJs6 6.8.0 or later.
- The plugin needs no storage permission: it only computes new names, while AutoJs6 performs the renaming, conflict checks and undo records.

### FAQ

**Why some items are not renamed**

An item is not renamed when its new name duplicates another item's, is already taken, is empty or contains characters the storage does not allow; the preview shows the reason. Files changed after they were listed are skipped as well, so newer changes are not overwritten.

**Why undo does not restore every item**

Items changed, moved or deleted after renaming are not restored. Each source keeps only the latest 20 batches by default, and older batches cannot be undone; change it to 50 or 100 with "Batches kept per source" in the menu of the "Rename history" page.

**Why there is no launcher icon**

The plugin has no entry of its own. AutoJs6 discovers it automatically, and everything is done in the AutoJs6 file manager or in scripts.

See [AutoJs6 documentation > Batch rename](https://supermonster003.github.io/AutoJs6-Documentation/#/files?id=m-batchrename) for all options, variables and return values, and the [project homepage](https://github.com/SuperMonster003/AutoJs6-Plugin-Batch-Rename) for other information.
