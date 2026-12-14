# Paso 2 · Casos de prueba en CSV (Pareja 2)

Tablas del PDF [`ISO2-2026-Grupo3B2.02-Testing-P1.pdf`](../ISO2-2026-Grupo3B2.02-Testing-P1.pdf) de la Pareja 2 en formato CSV, como en `docs/paso2` del P2 y del P3. Los casos se diseñaron sobre el código del commit `a2fa129` de `develop`.

| Fichero | Apartado del PDF | Casos |
| :--- | :--- | ---: |
| `aparcamiento-combinatoria.csv` | 5 · Combinatoria (`CB-001` … `CB-437`) | 437 |
| `aparcamiento-each-use.csv` | 6 · Each use (`EU-01` … `EU-14`) | 14 |
| `aparcamiento-pairwise.csv` | 7 · Pairwise (`PW-01` … `PW-41`) | 41 |
| `aparcamiento-decisiones.csv` | 8 · Cobertura de decisiones (`DC-01` … `DC-10`) | 10 |
| `aparcamiento-mcdc.csv` | 9 · MC/DC (`MC-01` … `MC-04`) | 4 |
| `aparcamiento-conversor.csv` | Anexo A.1 · Conversión de fecha y hora (`CV-01` … `CV-16`) | 16 |

## Formato

- Columnas `caso,entrada,salida,esperado,ticket` (en el conversor, `caso,texto,esperado`).
- `entrada` y `salida` van en ISO-8601 (`2026-12-05T10:00:00`). Una celda vacía es `null`.
- `esperado` es el importe en euros (`20.00`) o el nombre de la excepción esperada (`FechaNulaException`), y `ticket` dice qué ticket provoca la excepción (`entrada` o `salida`).
- En el conversor, `texto` es lo que se teclea (`05/12/2026 10:00`) y `esperado`, la fecha y hora que debe resultar.

## Relación con el Paso 3

Son los mismos datos que leen los tests del Equipo 3 en `src/test/resources` (sin el prefijo `aparcamiento-`), con `@CsvFileSource(..., numLinesToSkip = 1)`. El Equipo 3 los pasó del PDF a CSV con [`docs/paso3/generar_casos.py`](../paso3/generar_casos.py), y en la revisión del 11/12 se comprobó que coinciden con las tablas del PDF (los 78 casos de las tablas y los 16 `CV`).
