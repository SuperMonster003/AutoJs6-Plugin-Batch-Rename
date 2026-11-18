{{ instruction_p_what }}

### {{ instruction_h3_start }}

{{ placeholder_instruction_start_steps }}

### {{ instruction_h3_features }}

{{ placeholder_instruction_features }}

### {{ instruction_h3_script }}

{{ instruction_p_script }}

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

{{ instruction_p_script_undo }}

```js
let result = files.batchRename('./notes', { search: 'draft', replace: 'final' });
let undone = files.batchRename.undo(result);
console.log(undone.state, undone.counts.restored);
```

{{ placeholder_instruction_script_notes }}

### {{ instruction_h3_requirements }}

{{ placeholder_instruction_requirements }}

### {{ instruction_h3_faq }}

{{ placeholder_instruction_faq }}

{{ instruction_p_more }}
