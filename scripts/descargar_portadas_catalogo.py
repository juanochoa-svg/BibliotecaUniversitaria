#!/usr/bin/env python3
"""Descarga portadas para los libros listados en el catalogo.

Consulta Google Books y Open Library usando titulo, autor y anio. Las portadas se
guardan en recursos para que Maven las incluya en la aplicacion JavaFX.
"""

from __future__ import annotations

import csv
import json
import re
import time
import unicodedata
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.parse import quote, urlencode
from urllib.request import Request, urlopen


ROOT = Path(__file__).resolve().parents[1]
CATALOGO = ROOT / "Títulos libros.txt"
SALIDA = ROOT / "src/main/resources/uso/proyectoconstsoftware/images/portadas_catalogo"
MANIFIESTO = SALIDA / "portadas_catalogo.csv"
USER_AGENT = "BibliotecaUniversitaria/1.0 (+https://openlibrary.org; educational project)"
MAX_TRABAJADORES = 8
TIMEOUT_CONSULTA = 8
TIMEOUT_DESCARGA = 12


def normalizar_nombre(texto: str) -> str:
    texto = unicodedata.normalize("NFKD", texto)
    texto = "".join(caracter for caracter in texto if not unicodedata.combining(caracter))
    texto = texto.lower()
    texto = re.sub(r"[^a-z0-9]+", "-", texto)
    return texto.strip("-")[:90] or "libro"


def obtener_json(url: str) -> dict:
    solicitud = Request(url, headers={"User-Agent": USER_AGENT})
    with urlopen(solicitud, timeout=TIMEOUT_CONSULTA) as respuesta:
        return json.loads(respuesta.read().decode("utf-8"))


def descargar_archivo(url: str, destino: Path) -> bool:
    solicitud = Request(url, headers={"User-Agent": USER_AGENT})
    with urlopen(solicitud, timeout=TIMEOUT_DESCARGA) as respuesta:
        tipo_contenido = respuesta.headers.get("Content-Type", "")
        datos = respuesta.read()

    if not tipo_contenido.startswith("image/") or len(datos) < 1000:
        return False

    destino.write_bytes(datos)
    return True


def autores_para_busqueda(autores: str) -> str:
    primer_autor = autores.split(",")[0].strip()
    return primer_autor or autores.strip()


def url_google_books(titulo: str, autor: str, anio: str) -> str | None:
    consulta = f'intitle:"{titulo}"'
    if autor:
        consulta = f'{consulta} inauthor:"{autores_para_busqueda(autor)}"'

    parametros = urlencode(
        {
            "q": consulta,
            "maxResults": 5,
            "printType": "books",
            "fields": "items(volumeInfo(title,authors,publishedDate,imageLinks))",
        }
    )
    datos = obtener_json(f"https://www.googleapis.com/books/v1/volumes?{parametros}")

    for item in datos.get("items", []):
        imagenes = item.get("volumeInfo", {}).get("imageLinks", {})
        url = imagenes.get("thumbnail") or imagenes.get("smallThumbnail")
        if url:
            return url.replace("http://", "https://").replace("&edge=curl", "")

    return None


def url_open_library(titulo: str, autor: str, anio: str) -> str | None:
    parametros = {
        "title": titulo,
        "limit": 5,
        "fields": "cover_i,isbn,first_publish_year,title,author_name",
    }
    if autor:
        parametros["author"] = autores_para_busqueda(autor)

    datos = obtener_json(f"https://openlibrary.org/search.json?{urlencode(parametros)}")

    for documento in datos.get("docs", []):
        cover_id = documento.get("cover_i")
        if cover_id:
            return f"https://covers.openlibrary.org/b/id/{cover_id}-L.jpg"

        isbn = next(iter(documento.get("isbn", [])), None)
        if isbn:
            return f"https://covers.openlibrary.org/b/isbn/{quote(isbn)}-L.jpg"

    return None


def url_open_library_titulo(titulo: str, autor: str, anio: str) -> str | None:
    return url_open_library(titulo, "", anio)


def url_google_books_titulo(titulo: str, autor: str, anio: str) -> str | None:
    return url_google_books(titulo, "", anio)


def urls_google_books(titulo: str, autor: str, anio: str) -> list[str]:
    url = url_google_books(titulo, autor, anio)
    return [url] if url else []


def urls_google_books_titulo(titulo: str, autor: str, anio: str) -> list[str]:
    url = url_google_books_titulo(titulo, autor, anio)
    return [url] if url else []


def urls_open_library(titulo: str, autor: str, anio: str) -> list[str]:
    parametros = {
        "title": titulo,
        "limit": 10,
        "fields": "cover_i,isbn,first_publish_year,title,author_name",
    }
    if autor:
        parametros["author"] = autores_para_busqueda(autor)

    datos = obtener_json(f"https://openlibrary.org/search.json?{urlencode(parametros)}")
    urls = []

    for documento in datos.get("docs", []):
        cover_id = documento.get("cover_i")
        if cover_id:
            urls.append(f"https://covers.openlibrary.org/b/id/{cover_id}-L.jpg")

        for isbn in documento.get("isbn", []):
            urls.append(f"https://covers.openlibrary.org/b/isbn/{quote(isbn)}-L.jpg")

    return list(dict.fromkeys(urls))


def urls_open_library_titulo(titulo: str, autor: str, anio: str) -> list[str]:
    return urls_open_library(titulo, "", anio)


def urls_open_library_general(titulo: str, autor: str, anio: str) -> list[str]:
    consulta = f"{titulo} {autores_para_busqueda(autor)}".strip()
    parametros = {
        "q": consulta,
        "limit": 10,
        "fields": "cover_i,isbn,first_publish_year,title,author_name",
    }
    datos = obtener_json(f"https://openlibrary.org/search.json?{urlencode(parametros)}")
    urls = []

    for documento in datos.get("docs", []):
        cover_id = documento.get("cover_i")
        if cover_id:
            urls.append(f"https://covers.openlibrary.org/b/id/{cover_id}-L.jpg")

        for isbn in documento.get("isbn", []):
            urls.append(f"https://covers.openlibrary.org/b/isbn/{quote(isbn)}-L.jpg")

    return list(dict.fromkeys(urls))


def leer_catalogo() -> list[dict[str, str]]:
    with CATALOGO.open(encoding="utf-8-sig", newline="") as archivo:
        next(archivo, None)
        lector = csv.reader(archivo, delimiter=";")
        return [
            {
                "titulo": fila[0].strip(),
                "autor": fila[1].strip(),
                "anio": fila[2].strip(),
                "edicion": fila[3].strip(),
                "lugar": fila[4].strip(),
            }
            for fila in lector
            if len(fila) >= 5
        ]


def descargar_portada(indice: int, libro: dict[str, str]) -> dict[str, str | int]:
    nombre_base = f"{indice:03d}-{normalizar_nombre(libro['titulo'])}"
    destino = SALIDA / f"{nombre_base}.jpg"
    estado = "existente" if destino.exists() else "pendiente"
    fuente = ""
    url = ""

    if not destino.exists():
        for nombre_fuente, buscador in (
            ("open_library", urls_open_library),
            ("open_library_titulo", urls_open_library_titulo),
            ("open_library_general", urls_open_library_general),
            ("google_books", urls_google_books),
            ("google_books_titulo", urls_google_books_titulo),
        ):
            try:
                for url in buscador(libro["titulo"], libro["autor"], libro["anio"]):
                    try:
                        if descargar_archivo(url, destino):
                            estado = "descargada"
                            fuente = nombre_fuente
                            break
                    except (HTTPError, URLError, TimeoutError) as error:
                        estado = f"error: {error.__class__.__name__}"

                if destino.exists():
                    break
            except (HTTPError, URLError, TimeoutError, json.JSONDecodeError) as error:
                estado = f"error: {error.__class__.__name__}"

            time.sleep(0.1)

        if estado == "pendiente":
            estado = "sin_portada"

    return {
        "id": indice,
        "titulo": libro["titulo"],
        "autor": libro["autor"],
        "anio": libro["anio"],
        "archivo": destino.name if destino.exists() else "",
        "estado": estado,
        "fuente": fuente,
        "url": url,
    }


def main() -> int:
    SALIDA.mkdir(parents=True, exist_ok=True)
    libros = leer_catalogo()
    filas_manifiesto = []

    with ThreadPoolExecutor(max_workers=MAX_TRABAJADORES) as ejecutor:
        tareas = {
            ejecutor.submit(descargar_portada, indice, libro): libro
            for indice, libro in enumerate(libros, start=1)
        }

        for tarea in as_completed(tareas):
            fila = tarea.result()
            filas_manifiesto.append(fila)
            print(f"{fila['id']:03d}: {fila['estado']} - {fila['titulo']}", flush=True)

    filas_manifiesto.sort(key=lambda fila: int(fila["id"]))

    with MANIFIESTO.open("w", encoding="utf-8", newline="") as archivo:
        campos = ["id", "titulo", "autor", "anio", "archivo", "estado", "fuente", "url"]
        escritor = csv.DictWriter(archivo, fieldnames=campos)
        escritor.writeheader()
        escritor.writerows(filas_manifiesto)

    descargadas = sum(1 for fila in filas_manifiesto if fila["archivo"])
    faltantes = len(filas_manifiesto) - descargadas
    print(f"\nPortadas disponibles: {descargadas}/{len(filas_manifiesto)}")
    print(f"Sin portada descargada: {faltantes}")
    print(f"Manifiesto: {MANIFIESTO.relative_to(ROOT)}")
    return 0 if faltantes == 0 else 1


if __name__ == "__main__":
    raise SystemExit(main())
