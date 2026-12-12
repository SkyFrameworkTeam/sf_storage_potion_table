# sf_storage_potion_table — "Sophisticated Storage: Potion Table"

## ¿Ya existía en Sophisticated?
No. Sophisticated NeoForge reciente (Backpacks 3.26 / Storage 1.6) trae **Alchemy Upgrade** y **Advanced Alchemy Upgrade**,
pero esas mejoras **beben** pociones/comida con efectos automáticamente (según condiciones); no fabrican pociones.
La "Chipped: Alchemy Bench Upgrade" es de compatibilidad con Chipped (bloques decorativos). Las versiones Fabric de tu
modpack (port Backpacks 3.23.4 / Storage 1.3.7.9) no tienen ninguna de las dos. Ninguna versión tiene un soporte de
pociones, así que esto no duplica nada.

## Qué hace
Mejora con pestaña "Pociones": combustible (polvo de blaze), ingrediente y 3 botellas, mismas reglas que el soporte de
pociones vanilla 1.21.1 (1 polvo = 20 tandas, 20 s por tanda, mezclas de `PotionBrewing` — en NeoForge incluye las
recetas de destilado de otros mods). Destila mientras el bloque (cofre, barril, caja...) esté en una zona cargada (tick del bloque).
Una por almacén (no se puede poner en mochilas). Receta: ` S ` / `BUB` / ` G ` (S soporte de pociones, B vara de blaze, U base de mejora de
Storage, G frasco).

## Diseño técnico
- Las 5 ranuras y el progreso se guardan **dentro del ítem de mejora** con componentes vanilla (`minecraft:container` +
  `minecraft:custom_data`), así el código es el mismo en Fabric y NeoForge y no depende de la API de inventarios de
  Sophisticated (que cambia entre el port Fabric y NeoForge). Las APIs de mejora que uso (UpgradeItemBase,
  UpgradeWrapperBase, ITickableUpgrade, UpgradeContainerBase, UpgradeSettingsTab) son idénticas en ambas versiones
  (comprobado con javap).
- Fabric necesita un access widener (`Slot.x/y` mutables) y NeoForge un access transformer equivalente: la pestaña de
  Sophisticated coloca las ranuras moviéndolas.
- Depende solo de Sophisticated Storage + Sophisticated Core. La versión Backpacks es otro jar con otro paquete (se pueden instalar
  las dos a la vez). Se genera desde la de Backpacks con `sf_mods/_tools/sync_potion_table.py`.

## Config `config/sf_storage_potion_table.json`
`speedMultiplier` (1.0).

## Pruebas
- NeoForge, servidor dev con Sophisticated Storage real: la mejora entra en un cofre de Sophisticated Storage colocado en el mundo y el propio cofre destila 3 pociones raras en 20 s. Todo OK (prueba retirada). Nota: sin jugadores conectados vanilla deja de hacer tick a los bloques a los 15 s; en un servidor con gente no pasa.
- Fabric: compila; access widener remapeado a intermediary dentro del jar. Sin prueba en ejecución.
- La pestaña no se ha visto con un cliente real (marcos y barras dibujados a mano: puede necesitar retoques de píxeles).

## Prueba de cliente (2026-11-08)
Cliente NeoForge automatizado (`sf_mods/_neoforge_clienttest`) con capturas: la pestaña se dibuja bien.
