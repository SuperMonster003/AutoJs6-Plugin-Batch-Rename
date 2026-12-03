Batch Rename añade a AutoJs6 el cambio de nombre por lotes: renombre varios archivos y carpetas a la vez con buscar y reemplazar, expresiones regulares, contadores, variables de fecha, metadatos de fotos y conversión de caracteres chinos a pinyin. Cada elemento se puede previsualizar antes de renombrar, y un lote se puede deshacer después. El plugin no tiene icono en el escritorio y se usa desde el gestor de archivos de AutoJs6 o desde los scripts.

### Primeros pasos

1. Compruebe que este plugin está activado en el Centro de plugins de AutoJs6.
2. En el gestor de archivos de AutoJs6, mantenga pulsado para empezar a seleccionar, seleccione los archivos o carpetas que desea renombrar y toque "Renombrar por lotes" en la barra de selección.
3. Escriba en "Buscar" y "Reemplazar con"; la vista previa muestra al instante el nombre anterior y el nuevo de cada elemento. Desmarque un elemento para excluirlo.
4. Cuando todo sea correcto, toque "Renombrar". Si el resultado no es el esperado, toque "Deshacer el último lote" en la barra superior para recuperar los nombres anteriores.

### Funciones principales

- **Puntos de entrada**: también puede elegir "Renombrar por lotes los elementos del interior" en el menú de una carpeta, o "Renombrar por lotes..." en el menú del cuadro de diálogo de cambio de nombre.
- **Buscar y reemplazar**: texto simple o "Expresiones regulares", con "Distinguir mayúsculas" y "Todas las coincidencias"; "Aplicar a" ofrece "Solo nombre", "Solo extensión" o "Nombre y extensión".
- **Variables de reemplazo**: tras activar "Contadores", "Variables de fecha y hora" o "Cadenas aleatorias" en "Ámbito y formato", "Reemplazar con" admite variables como `${start=1;padding=3}` y `$YYYY`.
- **Chino a pinyin**: "Caracteres chinos a pinyin" en "Limpieza del nombre" convierte los caracteres chinos del nuevo nombre, con opciones de tonos, separadores y solo iniciales; la variable `${pinyin}` inserta el pinyin del nombre anterior.
- **Metadatos de fotos**: con "Variables de metadatos" activado, las fotos se pueden nombrar por fecha de captura, cámara, apertura, GPS, etc., por ejemplo `$DATE_TAKEN_YYYY`; los elementos sin metadatos se señalan.
- **Orden en los nombres**: "Formato del texto" cambia mayúsculas y minúsculas; "Limpieza del nombre" ofrece además "Ancho completo a medio ancho", "Reemplazar los caracteres no permitidos", "Quitar los espacios de los extremos", "Continuar la numeración tras los nombres existentes", etc.
- **Conflictos**: "Cuando un nombre nuevo está en uso" ofrece "No renombrar mientras haya conflictos", "Omitir los elementos en conflicto", "Añadir un número" o "Reemplazar el elemento existente"; los elementos reemplazados van a la Papelera de AutoJs6.
- **Preajustes**: el menú "Preajustes" de la barra superior carga un preajuste; "Guardar opciones como preajuste..." y "Administrar preajustes..." permiten guardar, renombrar, eliminar, importar y exportar preajustes.
- **Deshacer e historial**: "Historial de cambios de nombre" en el menú "Más opciones" abre la página de historial de AutoJs6, donde se pueden ver, deshacer o eliminar lotes anteriores.

### Uso en scripts

Los scripts usan `files.batchRename`. `plan` solo calcula un plan sin modificar ningún archivo; revíselo y después páselo a `apply`:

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

`files.batchRename(paths, options)` equivale a `plan` seguido de `apply`, y su resultado se puede pasar a `undo`:

```js
let result = files.batchRename('./notes', { search: 'draft', replace: 'final' });
let undone = files.batchRename.undo(result);
console.log(undone.state, undone.counts.restored);
```

- La opción `preset` hace referencia a un preajuste de nombres guardado en el plugin; las demás opciones indicadas se aplican encima.
- En `replace`, un `$` seguido de letras se interpreta como variable de fecha; escriba `$$` para un `$` literal, o establezca `dateTime: false`.
- Las llamadas lanzan un error cuando el plugin está desactivado o es incompatible; compruébelo antes con `files.batchRename.isAvailable()`.
- En Bun, use `host.files.batchRename` tras activar `batchrename.control` en la página de ajustes del plugin Bun Runtime.

### Requisitos

- Android 7.0 o posterior, AutoJs6 6.8.0 o posterior.
- El plugin no necesita permiso de almacenamiento: solo calcula los nombres nuevos, y AutoJs6 realiza el cambio de nombre, la comprobación de conflictos y el registro para deshacer.

### Preguntas frecuentes

**Motivos por los que algunos elementos no se renombran**

Un elemento no se renombra cuando su nombre nuevo coincide con el de otro elemento, ya está en uso, está vacío o contiene caracteres que el almacenamiento no permite; la vista previa indica el motivo. Los archivos modificados después de listarse también se omiten, para no sobrescribir los cambios más recientes.

**Motivos por los que deshacer no recupera todos los elementos**

Los elementos modificados, movidos o eliminados después del cambio de nombre no se recuperan. Cada origen conserva por defecto solo los 20 lotes más recientes, y los anteriores ya no se pueden deshacer; cámbielo a 50 o 100 con "Lotes conservados por origen" en el menú de la página "Historial de cambios de nombre".

**Motivos por los que no hay icono en el escritorio**

El plugin no tiene una entrada propia. AutoJs6 lo detecta automáticamente, y todo se hace en el gestor de archivos de AutoJs6 o en los scripts.

Consulte [Documentación de AutoJs6 > Cambio de nombre por lotes](https://supermonster003.github.io/AutoJs6-Documentation/#/files?id=m-batchrename) para todas las opciones, variables y valores devueltos, y la [página del proyecto](https://github.com/SuperMonster003/AutoJs6-Plugin-Batch-Rename) para más información.
