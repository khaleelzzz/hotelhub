"""Builds docs/HotelHub-Design.pdf: inserts the real acceptance-scenario output, then prints with Chrome.

Usage (from the project root, after compiling into ./out):
    python3 docs/design/build_pdf.py
"""
import html
import os
import re
import subprocess

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
DESIGN = os.path.join(ROOT, "docs", "design")

out = subprocess.run(["java", "-cp", "out", "edu.najah.hotelhub.app.Main", "--scenarios"], cwd=ROOT,
                     capture_output=True, text=True).stdout
rows = []
for m in re.finditer(r"^(\w\d)\s+(PASS|FAIL) (.*)\n\s+expected: (.*)\n\s+actual  : (.*)$", out, re.M):
    sid, verdict, scen, exp, act = (html.escape(x) for x in m.groups())
    cls = "pass" if verdict == "PASS" else ""
    rows.append(f"<tr><td>{sid}</td><td>{scen}</td><td>{exp}</td><td>{act}</td><td class='{cls}'>{verdict}</td></tr>")
summary = re.search(r"(\d+ / \d+) scenarios passed", out).group(1)
rows.append(f"<tr><td colspan='5'><b>{summary} scenarios passed</b></td></tr>")

page = open(os.path.join(DESIGN, "design.html")).read().replace("<!--SCENARIOS-->", "\n".join(rows))
head, rest = page.split("<body>", 1)
before, rest = rest.split("<!--FIGURES-START-->", 1)
figures, after = rest.split("<!--FIGURES-END-->", 1)
landscape_css = ("<style>@page { size: A4 landscape; margin: 10mm; } .wide { page-break-before: auto; "
                 "page-break-after: always; } .wide:last-child { page-break-after: auto; }</style>")
parts = [head + "<body>" + before + "</body></html>",
         head + landscape_css + "<body>" + figures.strip() + "</body></html>",
         head + "<body>" + after]
from pypdf import PdfWriter
writer = PdfWriter()
for i, part in enumerate(parts):
    built = os.path.join(DESIGN, f"design.part{i}.html")
    part_pdf = os.path.join(DESIGN, f"design.part{i}.pdf")
    open(built, "w").write(part)
    subprocess.run(["google-chrome", "--headless", "--no-sandbox", "--disable-gpu",
                    "--allow-file-access-from-files", "--no-pdf-header-footer",
                    f"--print-to-pdf={part_pdf}", "file://" + built], check=True, capture_output=True)
    writer.append(part_pdf)
    os.remove(built)
    os.remove(part_pdf)
pdf = os.path.join(ROOT, "docs", "HotelHub-Design.pdf")
with open(pdf, "wb") as fh:
    writer.write(fh)
print("wrote", pdf, "-", len(rows) - 1, "scenarios,", summary, "passed")
