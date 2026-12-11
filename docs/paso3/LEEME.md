# Paso 3 · Tests JUnit, Surefire y JaCoCo (Equipo 3)

Tests del Problema 1 a partir del PDF [`ISO2-2026-Grupo3B2.02-Testing-P1.pdf`](../ISO2-2026-Grupo3B2.02-Testing-P1.pdf) de la Pareja 2. Se ejecutan sobre el código del commit `2cd6147` de `develop`, con el arreglo de la issue #2.

| Clase de test | Apartado del PDF | Casos |
| :--- | :--- | ---: |
| `CombinatoriaTest` | 5 · Combinatoria (CB-001 a CB-437) | 437 |
| `EachUseTest` | 6 · Each use (EU-01 a EU-14) | 14 |
| `PairwiseTest` | 7 · Pairwise (PW-01 a PW-41) | 41 |
| `DecisionesTest` | 8 · Decisiones (DC-01 a DC-10) | 10 |
| `McdcTest` | 9 · MC/DC (MC-01 a MC-04) | 4 |
| `ConversorFechaHoraTest` | Anexo A.1 (CV-01 a CV-16) | 16 |
| `AplicacionAparcamientoTest` | Anexo A.2 (UI-01 a UI-08) | 9 |
| `ExtraTest` | Anexo A.3 (X-01 a X-03) | 3 |
| `CalculadoraAparcamientoTest` | X-04 y tarifa simulada | 3 |
| `MainTest` | No sale del PDF: `Main` cuenta para JaCoCo | 1 |

## Cómo se ejecuta

```bash
./mvnw -B clean verify site
```

Informes: `target/site/surefire-report.html` (Surefire) y `target/site/jacoco/index.html` (JaCoCo). El build falla si la cobertura de instrucciones o de ramas baja del 80 %.

## Material

- `src/test/resources/*.csv`: los casos, con las columnas `caso,entrada,salida,esperado,ticket`. Los de each use, pairwise, decisiones y MC/DC se copiaron de las tablas del PDF; la combinatoria se genera con el script.
- `docs/paso3/generar_casos.py`: genera `combinatoria.csv` y comprueba el importe de todos los casos con un modelo de referencia, sin usar el código Java (`python docs/paso3/generar_casos.py`).

## Fallo encontrado

X-01 (`LocalDateTime.MIN` a `LocalDateTime.MAX`) no terminaba, porque `TarifaEstandar` sumaba el precio día a día. Se corrigió en `hotfix` (issue #2). El resto de importes no cambia.
