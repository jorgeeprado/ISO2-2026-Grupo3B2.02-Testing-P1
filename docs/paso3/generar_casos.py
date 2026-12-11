"""Paso 3 del P1: genera la combinatoria (apartado 5) y comprueba los casos con un modelo de referencia.

Los CSV de each use, pairwise, decisiones y MC/DC se copiaron de las tablas del PDF
ISO2-2026-Grupo3B2.02-Testing-P1.pdf (Pareja 2). La combinatoria solo trae 9 ejemplos en el PDF, asi que
se genera recorriendo las variables A, N, M y S en el orden del documento (CB-001 ... CB-432) y
anadiendo los 5 casos invalidos (CB-433 ... CB-437).

El modelo calcula el importe a partir del enunciado y de las decisiones D1 a D3 del README, sin usar el
codigo Java. Uso, desde la raiz del proyecto:  python docs/paso3/generar_casos.py
"""
import csv
import itertools
import os
from datetime import datetime, timedelta

RECURSOS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "src", "test", "resources")
A = [datetime(2026, 12, 5, 10, 0), datetime(2026, 12, 31, 23, 50),
     datetime(2028, 2, 28, 23, 30), datetime(2026, 3, 28, 23, 0)]
N = [0, 1, 2, 30]
M = [0, 15, 30, 31, 60, 400, 429, 430, 1439]
S = [0, 1, 59]
INVALIDOS = [(None, A[0] + timedelta(hours=1)), (A[0], None), (None, None),
             (A[0], A[0] - timedelta(seconds=1)), (A[0], A[0] - timedelta(days=1))]


def coste_centimos(entrada, salida):
    """Importe en centimos: minuto empezado (D1), 30 min gratis una vez (D2), tope de 20 EUR por bloque de 24 h (D3)."""
    segundos = int((salida - entrada).total_seconds())
    minutos = -(-segundos // 60)
    dias, resto = divmod(minutos, 1440)
    total = 2000 * dias
    if resto:
        cobrables = max(0, resto - 30) if dias == 0 else resto
        total += min(2000, 5 * cobrables)
    return total


def esperado(entrada, salida):
    if entrada is None or salida is None:
        return "FechaNulaException", "entrada" if entrada is None else "salida"
    if salida < entrada:
        return "SalidaAnteriorAEntradaException", ""
    c = coste_centimos(entrada, salida)
    return f"{c // 100}.{c % 100:02d}", ""


def iso(f):
    return "" if f is None else f.isoformat()


def escribir(nombre, filas):
    with open(os.path.join(RECURSOS, nombre), "w", newline="", encoding="utf-8") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(["caso", "entrada", "salida", "esperado", "ticket"])
        w.writerows(filas)


def combinatoria():
    filas, n = [], 0
    for a, d, m, s in itertools.product(A, N, M, S):
        n += 1
        salida = a + timedelta(days=d, minutes=m, seconds=s)
        filas.append([f"CB-{n:03d}", iso(a), iso(salida), *esperado(a, salida)])
    for entrada, salida in INVALIDOS:
        n += 1
        filas.append([f"CB-{n:03d}", iso(entrada), iso(salida), *esperado(entrada, salida)])
    return filas


def comprobar(nombre):
    errores = 0
    with open(os.path.join(RECURSOS, nombre), encoding="utf-8") as f:
        for fila in csv.DictReader(f):
            e = datetime.fromisoformat(fila["entrada"]) if fila["entrada"] else None
            s = datetime.fromisoformat(fila["salida"]) if fila["salida"] else None
            if list(esperado(e, s)) != [fila["esperado"], fila["ticket"]]:
                errores += 1
                print("  DISCREPANCIA", nombre, fila)
    return errores


if __name__ == "__main__":
    escribir("combinatoria.csv", combinatoria())
    total = 0
    for nombre in ["combinatoria.csv", "each-use.csv", "pairwise.csv", "decisiones.csv", "mcdc.csv"]:
        with open(os.path.join(RECURSOS, nombre), encoding="utf-8") as f:
            filas = sum(1 for _ in f) - 1
        print(f"{nombre}: {filas} casos, {comprobar(nombre)} discrepancias con el modelo")
        total += filas
    print("total:", total)
