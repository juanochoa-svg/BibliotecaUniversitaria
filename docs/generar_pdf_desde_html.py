from html.parser import HTMLParser
from pathlib import Path
import textwrap
import sys


class ExtractorDocumento(HTMLParser):
    def __init__(self):
        super().__init__()
        self.bloques = []
        self.etiquetas = []
        self.buffer = []

    def handle_starttag(self, tag, attrs):
        if tag in {"h1", "h2", "h3", "p", "li", "pre", "td", "th"}:
            self._cerrar_bloque()
            self.etiquetas.append(tag)
        elif tag in {"br"}:
            self.buffer.append("\n")

    def handle_endtag(self, tag):
        if tag in {"h1", "h2", "h3", "p", "li", "pre", "td", "th"}:
            self._cerrar_bloque()
            if self.etiquetas and self.etiquetas[-1] == tag:
                self.etiquetas.pop()

    def handle_data(self, data):
        if self.etiquetas:
            self.buffer.append(data)

    def _cerrar_bloque(self):
        if not self.buffer:
            return
        etiqueta = self.etiquetas[-1] if self.etiquetas else "p"
        if etiqueta == "pre":
            texto = "".join(self.buffer).strip("\n")
        else:
            texto = " ".join("".join(self.buffer).split())
        self.buffer.clear()
        if not texto:
            return
        self.bloques.append((etiqueta, texto))


def escapar_ps(texto):
    return texto.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")


def lineas_desde_bloques(bloques):
    resultado = []
    for etiqueta, texto in bloques:
        if etiqueta == "h1":
            for linea in textwrap.wrap(texto, width=58):
                resultado.append(("h1", linea))
            resultado.append(("space", ""))
        elif etiqueta == "h2":
            resultado.append(("space", ""))
            for linea in textwrap.wrap(texto, width=72):
                resultado.append(("h2", linea))
        elif etiqueta == "h3":
            resultado.append(("space", ""))
            for linea in textwrap.wrap(texto, width=86):
                resultado.append(("h3", linea))
        elif etiqueta == "li":
            for i, linea in enumerate(textwrap.wrap(texto, width=86)):
                prefijo = "- " if i == 0 else "  "
                resultado.append(("body", prefijo + linea))
        elif etiqueta in {"td", "th"}:
            for linea in textwrap.wrap(texto, width=86):
                resultado.append(("body", linea))
        elif etiqueta == "pre":
            for linea in texto.splitlines():
                for envuelta in textwrap.wrap(linea, width=78, replace_whitespace=False) or [""]:
                    resultado.append(("code", envuelta))
        else:
            for linea in textwrap.wrap(texto, width=92):
                resultado.append(("body", linea))
        resultado.append(("space", ""))
    return resultado


def escribir_postscript(lineas, destino):
    ancho, alto = 612, 792
    margen_x, margen_y = 54, 54
    y_inicial = alto - margen_y
    y_min = margen_y
    y = y_inicial
    pagina = 1

    fuentes = {
        "h1": ("/Helvetica-Bold", 18, 24),
        "h2": ("/Helvetica-Bold", 14, 20),
        "h3": ("/Helvetica-Bold", 11, 16),
        "body": ("/Helvetica", 9, 12),
        "code": ("/Courier", 8, 10),
        "space": ("/Helvetica", 9, 6),
    }

    with destino.open("w", encoding="utf-8") as ps:
        ps.write("%!PS-Adobe-3.0\n")
        ps.write(f"%%BoundingBox: 0 0 {ancho} {alto}\n")
        ps.write("%%Pages: (atend)\n")
        ps.write("%%EndComments\n")

        def nueva_pagina():
            nonlocal y, pagina
            if pagina > 1:
                ps.write("showpage\n")
            ps.write(f"%%Page: {pagina} {pagina}\n")
            y = y_inicial
            pagina += 1

        nueva_pagina()
        for estilo, texto in lineas:
            fuente, tam, avance = fuentes[estilo]
            if y - avance < y_min:
                nueva_pagina()
            if estilo != "space":
                ps.write(f"{fuente} findfont {tam} scalefont setfont\n")
                ps.write(f"{margen_x} {y} moveto ({escapar_ps(texto)}) show\n")
            y -= avance

        ps.write("showpage\n")
        ps.write(f"%%Pages: {pagina - 1}\n")
        ps.write("%%EOF\n")


def main():
    origen = Path(sys.argv[1])
    destino = Path(sys.argv[2])
    parser = ExtractorDocumento()
    parser.feed(origen.read_text(encoding="utf-8"))
    parser._cerrar_bloque()
    escribir_postscript(lineas_desde_bloques(parser.bloques), destino)


if __name__ == "__main__":
    main()
