# ISO2-2026-Grupo3B2.02-Testing-P1 · Coste de un aparcamiento

> **Asignatura:** Ingeniería del Software II (curso 2026/27), ESI Ciudad Real (UCLM) · **Grupo:** 3B2.02
> **Trabajo:** segundo ejercicio de teoría y segunda parte de las prácticas (Parte Testing), entrega el **martes 15/12/2026**
> **Repositorio principal del grupo:** [2026-ISO2-3B2.02](https://github.com/jorgeeprado/2026-ISO2-3B2.02) · [wiki Parte Testing](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Parte-Testing)

## Quién hace cada paso

| Paso | Qué es | Equipo | Dónde | Estado |
| :--- | :--- | :--- | :--- | :--- |
| **1** | Implementar el programa (Maven, SOLID) | **Pareja 1:** Jorge Prado Novillo y Carlos de la Dueña Marques | rama `develop` | ✅ 05/12/2026 |
| **2** | Diseñar los casos de prueba (apartados de ET.02.01) | **Pareja 2:** Pedro de la Fuente Pintado y Pablo Sánchez Orozco | `docs/ISO2-2026-Grupo3B2.02-Testing-P1.pdf` y wiki | ⏳ hasta el 10/12 |
| **3** | Implementar los casos en JUnit con Surefire y JaCoCo ≥ 80 % | **Equipo 3:** Javier Gómez-Lobo, Marcos Díaz-Pavón e Inés Ballesteros | rama `hotfix` y wiki | ⏳ hasta el 14/12 |

## Enunciado (ET.02.02 · Primer problema)

> Se trata de escribir y probar un método que, aceptando dos objetos de tipo fecha/hora (representando el ticket de entrada y el de salida de un aparcamiento), devuelva el coste total de la estancia. En caso de que la fecha de salida sea anterior a la de entrada, o se pasen objetos nulos, se tiene que lanzar una excepción que indique esta situación. Valore la posibilidad de realizar estas comprobaciones a nivel de constructor, usando los métodos que aseguran el encapsulamiento. Además, complete lo que se necesite para incluir los siguientes aspectos:
>
> - La interfaz de usuario será en línea de comandos. Desarrolle un componente con clases y métodos específicos para leer datos de teclado y escribir en pantalla.
> - Las reglas de negocio estipulan que los primeros 30 minutos son gratuitos. A partir de ahí, se cobra a 0,05 € el minuto, con un tope máximo diario de 20 €.
> - Utilice excepciones para controlar el flujo del programa donde sea necesario.
> - No acople las clases de la lógica de dominio con la interfaz de usuario.

El enunciado completo está en [`docs/enunciado/T2_ESP_2026-27v1.1.pdf`](docs/enunciado/T2_ESP_2026-27v1.1.pdf).

## Decisiones de diseño

El enunciado deja varios casos abiertos («es tu diseño, es tu decisión»). Estas son las decisiones de la Pareja 1:

| # | Caso abierto | Decisión | Dónde está en el código |
| :-: | :--- | :--- | :--- |
| D1 | ¿Cómo se cuentan los minutos? | Se cobra **cada minuto empezado** («minuto o fracción»): 30 min y 1 s cuentan como 31 min. | `Estancia.minutosFacturables()` |
| D2 | ¿Cómo se aplican los 30 minutos gratis? | Se descuentan **una sola vez, al principio**. Hasta 30 min, la estancia es gratis; el minuto 31 cuesta 0,05 €. | `TarifaEstandar.costeDeUnDia(...)` |
| D3 | ¿Qué es un «día» para el tope de 20 €? | Cada **bloque de 24 horas contado desde la entrada**, no el día natural. Ningún bloque cuesta más de 20 €. Así, 25 h cuestan 20 € + 60 min × 0,05 € = 23 €. | `TarifaEstandar.calcularCoste(...)` |
| D4 | ¿Salida igual a la entrada? | Es válida y cuesta 0,00 €. | `Estancia` |
| D5 | ¿Dónde se valida? | En el **constructor de `Estancia`**, que es inmutable. Fecha nula → `FechaNulaException`; salida anterior a la entrada → `SalidaAnteriorAEntradaException`. Las dos heredan de `EstanciaInvalidaException`, que es comprobada. | `Estancia` y excepciones del paquete `dominio` |
| D6 | ¿Cómo se representan los importes? | `BigDecimal` con 2 decimales, para evitar los errores de redondeo de `double`. | `TarifaEstandar` |
| D7 | ¿Qué formato se pide en la consola? | `dd/MM/aaaa HH:mm`, estricto: rechaza fechas imposibles como 31/02/2026. Si el texto no vale, se avisa y se vuelve a pedir (`FormatoFechaInvalidoException`). | `ConversorFechaHora` y `AplicacionAparcamiento` |
| D8 | ¿Zonas horarias y cambios de hora? | No se tienen en cuenta: las fechas son `LocalDateTime`, la hora local del ticket. | `Estancia` |
| D9 | ¿Tildes en la consola? | Los mensajes de pantalla van **sin tildes** para que se lean bien en cualquier consola de Windows: cmd, PowerShell, Git Bash o un IDE. | `ui` |

## Diseño

```mermaid
classDiagram
    direction LR
    class Main
    namespace ui {
        class AplicacionAparcamiento {
            +ejecutar()
        }
        class Consola {
            +leerLinea(mensaje) String
            +escribir(texto)
        }
        class ConversorFechaHora {
            +convertir(texto) LocalDateTime
        }
    }
    namespace dominio {
        class CalculadoraAparcamiento {
            +calcularCoste(entrada, salida) BigDecimal
            +descripcionTarifa() String
        }
        class Tarifa {
            <<interface>>
            +calcularCoste(estancia) BigDecimal
            +descripcion() String
        }
        class TarifaEstandar
        class Estancia {
            +Estancia(entrada, salida)
            +minutosFacturables() long
        }
        class EstanciaInvalidaException
        class FechaNulaException
        class SalidaAnteriorAEntradaException
    }
    Main ..> AplicacionAparcamiento : crea
    Main ..> TarifaEstandar : crea
    AplicacionAparcamiento --> Consola
    AplicacionAparcamiento --> ConversorFechaHora
    AplicacionAparcamiento --> CalculadoraAparcamiento
    CalculadoraAparcamiento --> Tarifa
    TarifaEstandar ..|> Tarifa
    CalculadoraAparcamiento ..> Estancia : crea y valida
    EstanciaInvalidaException <|-- FechaNulaException
    EstanciaInvalidaException <|-- SalidaAnteriorAEntradaException
```

| Principio SOLID | Cómo se aplica |
| :--- | :--- |
| **S** · Responsabilidad única | `Estancia` valida y mide la estancia, `TarifaEstandar` pone precio, `Consola` lee y escribe, `ConversorFechaHora` interpreta el texto y `AplicacionAparcamiento` coordina el diálogo. |
| **O** · Abierto/cerrado | Para cambiar la tarifa, por ejemplo una de fin de semana, basta con otra clase que implemente `Tarifa`; no se toca nada más. |
| **L** · Sustitución de Liskov | Cualquier `Tarifa` sirve a `CalculadoraAparcamiento`, y las dos excepciones concretas se tratan como `EstanciaInvalidaException`. |
| **I** · Segregación de interfaces | `Tarifa` solo tiene lo que necesita la calculadora: calcular y describirse. |
| **D** · Inversión de dependencias | La calculadora depende de la interfaz `Tarifa`, y la interfaz de usuario recibe sus piezas por constructor. Solo `Main` conoce las implementaciones. El dominio no importa nada del paquete `ui`. |

**El método del enunciado** es `CalculadoraAparcamiento.calcularCoste(LocalDateTime entrada, LocalDateTime salida)`. La lógica de negocio está en `TarifaEstandar.calcularCoste(Estancia)` y en `Estancia.minutosFacturables()`.

## Cómo compilar y ejecutar

Hace falta un **JDK 17 o superior**. Maven no hace falta: el repositorio trae el *Maven Wrapper* (`mvnw`).

```bash
# Compilar y empaquetar
./mvnw -B package        # Windows (cmd o PowerShell): mvnw.cmd -B package

# Ejecutar
java -jar target/aparcamiento.jar
```

Ejemplo de uso:

```text
=== Aparcamiento - Calculo del coste de una estancia ===
Los primeros 30 minutos son gratis; despues, 0,05 EUR por minuto (minuto o fraccion), con un maximo de 20,00 EUR por cada dia de 24 horas.
Ticket de ENTRADA (dd/MM/aaaa HH:mm): 05/12/2026 10:00
Ticket de SALIDA  (dd/MM/aaaa HH:mm): 06/12/2026 11:00
Coste de la estancia: 23,00 EUR
Calcular otra estancia? (s/n): n
Hasta pronto!
```

## Ejemplos del comportamiento

Ejemplos de lo que devuelve el programa con las decisiones anteriores. No son los casos de prueba: esos los diseña la Pareja 2 en el Paso 2.

| Entrada | Salida | Coste | Por qué |
| :--- | :--- | ---: | :--- |
| 05/12/2026 10:00 | 05/12/2026 10:00 | 0,00 € | Salida igual a la entrada (D4) |
| 05/12/2026 10:00 | 05/12/2026 10:30 | 0,00 € | Dentro de los 30 minutos gratis |
| 05/12/2026 10:00:00 | 05/12/2026 10:30:01 | 0,05 € | 30 min y 1 s cuentan como 31 min (D1) |
| 05/12/2026 10:00 | 05/12/2026 11:00 | 1,50 € | 60 − 30 = 30 min × 0,05 € |
| 05/12/2026 10:00 | 05/12/2026 17:09 | 19,95 € | 399 min cobrables, justo por debajo del tope |
| 05/12/2026 10:00 | 05/12/2026 17:10 | 20,00 € | 400 min cobrables: se alcanza el tope diario |
| 05/12/2026 10:00 | 06/12/2026 10:00 | 20,00 € | 24 h justas: un día con tope |
| 05/12/2026 10:00 | 06/12/2026 10:01 | 20,05 € | El segundo día empieza a contar sin minutos gratis (D2 y D3) |
| 05/12/2026 10:00 | 06/12/2026 11:00 | 23,00 € | 20 € + 60 min × 0,05 € |
| 05/12/2026 10:00 | 07/12/2026 18:00 | 60,00 € | Dos días con tope y un tercero que también lo alcanza |
| 31/12/2026 23:50 | 01/01/2027 00:40 | 1,00 € | Cambio de año: 50 − 30 = 20 min |
| `null` o salida anterior a la entrada | | Excepción | `FechaNulaException` o `SalidaAnteriorAEntradaException` (D5) |

## Ramas

| Rama | Contenido |
| :--- | :--- |
| `main` | README y enunciado |
| `develop` | Código del programa (Paso 1) |
| `hotfix` | Tests JUnit, informes de Surefire y JaCoCo y carpeta `target/` versionada (Paso 3, Equipo 3) |

## Uso de IA

La Pareja 1 preparó el código y este README con ayuda de Claude Code (Anthropic), como en el resto del proyecto del grupo. Jorge Prado y Carlos de la Dueña revisaron y aprobaron cada punto de la sección *Decisiones de diseño*. Antes de publicarlo, el proyecto se compiló y se probó en la consola con los ejemplos de la tabla anterior.
