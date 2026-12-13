"""Generates the class diagrams.

  python3 docs/uml/generate.py            -> docs/uml/*.puml  (PlantUML sources, the deliverable)
                                             docs/uml/render/*.png (Graphviz renders of the same model)
It first checks that the diagrams and the code agree and stops if they don't.
"""
import html
import os
import subprocess
import sys

sys.path.insert(0, os.path.dirname(__file__))
from extract_members import load_all  # noqa: E402
import model  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = os.path.join(ROOT, "docs", "uml")
RENDER = os.path.join(OUT, "render")
SRC = os.path.join(ROOT, "src", "main", "java")


def short_pkg(t):
    return t.package[len(model.BASE) + 1:] if t.package.startswith(model.BASE + ".") else t.package


NOISE = {"toString", "equals", "hashCode", "compareTo"}
TYPES = load_all(SRC)
for t in TYPES.values():
    t.short = short_pkg(t)
    t.methods = [m for m in t.methods if m[1] not in NOISE]


def all_relations():
    rels = list(model.RELATIONS)
    # exception hierarchy is derived from the code's extends clauses
    for t in TYPES.values():
        if t.short == "exception" and t.extends == [model.EXCEPTION_PARENT]:
            rels.append((t.alias, model.EXCEPTION_PARENT, "ext", "", "", ""))
    return rels


RELS = all_relations()


# ------------------------------------------------------------------ consistency check
def check_consistency():
    problems = []
    known = set(TYPES) | set(model.EXTERNAL)
    for src, dst, kind, *_ in RELS:
        for end in (src, dst):
            if end not in known:
                problems.append(f"relation end {end} is not a type in the code")
    declared = {(a, b) for a, b, k, *_ in RELS if k in ("ext", "impl")}
    for t in TYPES.values():
        for parent in t.extends + t.implements:
            parent = parent.split("<")[0].split(".")[-1]
            if parent in ("Exception",):
                continue
            if (t.alias, parent) not in declared:
                problems.append(f"code: {t.display} extends/implements {parent}, but the diagram does not show it")
    for a, b in declared:
        if a in TYPES and b in TYPES:
            t = TYPES[a]
            parents = [p.split("<")[0].split(".")[-1] for p in t.extends + t.implements]
            if b not in parents:
                problems.append(f"diagram: {a} -> {b} generalization/realization not in the code")
    covered = {p for entry in model.DIAGRAMS for p in entry[2]}
    for t in TYPES.values():
        if t.short not in covered:
            problems.append(f"{t.display} ({t.package}) is in no detailed diagram")
    for name in model.STEREOTYPES:
        if name not in TYPES:
            problems.append(f"stereotype for unknown type {name}")
    for _, _, classes in model.PATTERNS:
        for c in classes:
            if c not in TYPES:
                problems.append(f"pattern diagram lists unknown type {c}")
    return problems


# ------------------------------------------------------------------ PlantUML
def kind_keyword(t):
    if t.kind == "interface":
        return "interface"
    if t.kind == "enum":
        return "enum"
    return "abstract class" if t.abstract else "class"


def stereotypes(t, with_pattern=True):
    s = []
    if t.kind == "record":
        s.append("record")
    if with_pattern and t.alias in model.STEREOTYPES:
        s.append(model.STEREOTYPES[t.alias])
    return s


def puml_member_lines(t):
    lines = [f"  {c}" for c in t.constants]
    if t.constants and (t.fields or t.methods):
        lines.append("  --")
    for vis, name, typ in t.fields:
        lines.append(f"  {vis} {name} : {typ}")
    for vis, name, params, ret, abstract, static in t.methods:
        mod = "{static} " if static else "{abstract} " if abstract else ""
        lines.append(f"  {mod}{vis} {name}({params})" + (f" : {ret}" if ret else ""))
    return lines


def puml_decl(t, detailed):
    name = f'"{t.display}" as {t.alias}' if t.outer else t.alias
    st = "".join(f" <<{s}>>" for s in stereotypes(t))
    if not detailed:
        return [f"  {kind_keyword(t)} {name}{st}"]
    return [f"  {kind_keyword(t)} {name}{st} {{"] + ["  " + l for l in puml_member_lines(t)] + ["  }"]


PUML_ARROWS = {"ext": "<|--", "impl": "<|..", "comp": "*--", "aggr": "o--", "assoc": "-->", "dep": "..>",
               "nest": "+--"}


def puml_relation(src, dst, kind, m1, m2, label):
    lab = f" : {label}" if label else ""
    if kind in ("ext", "impl"):
        return f"{dst} {PUML_ARROWS[kind]} {src}{lab}"
    q1 = f' "{m1}"' if m1 else ""
    q2 = f' "{m2}" ' if m2 else " "
    return f"{src}{q1} {PUML_ARROWS[kind]}{q2}{dst}{lab}"


def write_puml(filename, title, detailed, refs, rels):
    lines = ["@startuml", f"title {title}", "set separator none", "skinparam classAttributeIconSize 0",
             "skinparam shadowing false", "skinparam linetype ortho" if len(detailed) > 30 else "",
             "hide empty members", ""]
    by_pkg = {}
    for alias in sorted(detailed | refs):
        if alias in TYPES:
            by_pkg.setdefault(TYPES[alias].package, []).append(alias)
    for pkg in sorted(by_pkg):
        lines.append(f'package "{pkg}" {{')
        for alias in by_pkg[pkg]:
            lines += puml_decl(TYPES[alias], alias in detailed)
        lines.append("}")
    for ext in sorted(set(refs) & set(model.EXTERNAL)):
        lines.append(f'package "{model.EXTERNAL[ext]}" {{\n  class {ext}\n}}')
    lines.append("")
    lines += [puml_relation(*r) for r in rels]
    lines.append("@enduml")
    with open(os.path.join(OUT, filename + ".puml"), "w") as fh:
        fh.write("\n".join(l for l in lines if l is not None) + "\n")


# ------------------------------------------------------------------ Graphviz render
HEADER_COLORS = {"interface": "#DCEFD9", "enum": "#F6E7C8", "record": "#ECE6F5", "abstract": "#FFF4C2",
                 "class": "#DCE8F5"}


def esc(s):
    return html.escape(s, quote=False)


def dot_label(t, detailed, show_members=True):
    kind = "abstract" if t.abstract else t.kind
    color = HEADER_COLORS.get(kind, "#DCE8F5")
    st = []
    if t.kind in ("interface", "enum"):
        st.append(t.kind)
    st += stereotypes(t)
    head = "".join(f'<FONT POINT-SIZE="11">«{esc(s)}»</FONT><BR/>' for s in st)
    name = esc(t.display)
    name = f"<I>{name}</I>" if t.abstract or t.kind == "interface" else name
    rows = [f'<TR><TD BGCOLOR="{color}">{head}<B>{name}</B></TD></TR>']
    if detailed and show_members:
        attrs = [esc(c) for c in t.constants] + [esc(f"{v} {n}: {ty}") for v, n, ty in t.fields]
        meths = []
        for v, n, p, r, ab, stc in t.methods:
            text = esc(f"{v} {n}({p})" + (f": {r}" if r else ""))
            text = f"<U>{text}</U>" if stc else f"<I>{text}</I>" if ab else text
            meths.append(text)
        if attrs:
            rows.append('<TR><TD ALIGN="LEFT" BALIGN="LEFT">' + "<BR/>".join(attrs) + "</TD></TR>")
        if meths:
            rows.append('<TR><TD ALIGN="LEFT" BALIGN="LEFT">' + "<BR/>".join(meths) + "</TD></TR>")
    border = "1" if detailed else "1"
    bg = "white" if detailed else "#F4F4F4"
    return (f'<<TABLE BORDER="{border}" CELLBORDER="1" CELLSPACING="0" CELLPADDING="3" BGCOLOR="{bg}">'
            + "".join(rows) + "</TABLE>>")


DOT_EDGE = {
    "ext": 'arrowhead=empty color="#1F4E9A" penwidth=1.8',
    "impl": 'arrowhead=empty style=dashed color="#2E7D32" penwidth=1.6',
    "comp": 'dir=both arrowtail=diamond arrowhead=none color="#6A1B9A"',
    "aggr": 'dir=both arrowtail=odiamond arrowhead=none color="#6A1B9A"',
    "assoc": 'arrowhead=vee color="#333333"',
    "dep": 'arrowhead=vee style=dashed color="#888888" fontcolor="#666666"',
    "nest": 'arrowhead=odot',
}


def write_dot(filename, title, detailed, refs, rels, show_members=True, rankdir="BT"):
    out = [f'digraph "{filename}" {{',
           f'  graph [rankdir={rankdir} fontname="Helvetica" fontsize=16 labelloc=t label="{esc(title)}" '
           f'nodesep=0.45 ranksep=0.75 splines=true newrank=true]',
           '  node [shape=plain fontname="Helvetica" fontsize=13]',
           '  edge [fontname="Helvetica" fontsize=12 color="#444444" penwidth=1.3 arrowsize=1.1]']
    by_pkg = {}
    for alias in sorted(detailed | refs):
        pkg = TYPES[alias].package if alias in TYPES else model.EXTERNAL.get(alias, "")
        by_pkg.setdefault(pkg, []).append(alias)
    for i, pkg in enumerate(sorted(by_pkg)):
        out.append(f'  subgraph cluster_{i} {{ label="{pkg}" fontsize=11 style="rounded" color="#999999" '
                   f'fontcolor="#555555"')
        for alias in by_pkg[pkg]:
            if alias in TYPES:
                out.append(f'    {alias} [label={dot_label(TYPES[alias], alias in detailed, show_members)}]')
            else:
                out.append(f'    {alias} [label=<<TABLE BORDER="1" CELLBORDER="0" BGCOLOR="#F4F4F4">'
                           f'<TR><TD><B>{alias}</B></TD></TR></TABLE>>]')
        out.append("  }")
    for src, dst, kind, m1, m2, label in rels:
        attrs = [DOT_EDGE[kind]]
        if m1:
            attrs.append(f'taillabel="{m1}"')
        if m2:
            attrs.append(f'headlabel="{m2}"')
        if label:
            attrs.append(f'label="{esc(label)}"')
        if kind == "dep" and label in ("pay", "cancel", "checkIn", "checkOut", "markNoShow"):
            attrs.append('color="#7A5C00" fontcolor="#7A5C00"')
        out.append(f"  {src} -> {dst} [{' '.join(attrs)} labeldistance=1.6]")
    out.append("}")
    text = "\n".join(out)
    best = None
    for direction in ("BT", "RL"):
        for stagger in (0, 3, 5):
            variant = text.replace(f"rankdir={rankdir}", f"rankdir={direction}")
            if stagger:
                variant = subprocess.run(["unflatten", "-f", "-l", str(stagger), "-c", str(stagger)],
                                         input=variant, capture_output=True, text=True, check=True).stdout
            size = subprocess.run(["dot", "-Tplain"], input=variant, capture_output=True, text=True,
                                  check=True).stdout.split("\n")[0].split()
            w, h = float(size[2]), float(size[3])
            score = abs((w / h) - 1.45) + 0.02 * max(w, h * 1.45) / 10
            if best is None or score < best[0]:
                best = (score, variant)
    path = os.path.join(RENDER, filename + ".dot")
    with open(path, "w") as fh:
        fh.write(best[1])
    subprocess.run(["dot", "-Tpng", "-Gdpi=130", path, "-o", os.path.join(RENDER, filename + ".png")], check=True)
    subprocess.run(["dot", "-Tsvg", path, "-o", os.path.join(RENDER, filename + ".svg")], check=True)


# ------------------------------------------------------------------ package overview
PATTERN_OF_PACKAGE = {
    "model": "Builder (Booking.Builder), Memento (BookingSnapshot)",
    "model.state": "State", "model.factory": "Factory Method", "pricing": "Strategy + Decorator",
    "refund": "Strategy", "payment.adapter": "Adapter", "notification": "Observer", "command": "Command",
    "repository": "Repository", "app": "Composition root (dependency injection)",
}


def package_dependencies():
    deps = set()
    for src, dst, kind, *_ in RELS:
        if src in TYPES and dst in TYPES:
            a, b = TYPES[src].short, TYPES[dst].short
            if a != b and b != "exception":
                deps.add((a, b))
    return sorted(deps)


def write_package_overview():
    title = "HotelHub - package overview (key classes; every class is in the package diagrams)"
    packages = list(model.OVERVIEW)
    deps = [d for d in package_dependencies() if d[0] in packages and d[1] in packages]
    pid = {p: "P_" + p.replace(".", "_") for p in packages}

    # PlantUML
    lines = ["@startuml", f"title {title}", "set separator none", "skinparam shadowing false",
             "hide members", ""]
    for p in packages:
        full = p if "." in p and p.startswith("com.") else f"{model.BASE}.{p}"
        lines.append(f'package "{full}" as {pid[p]} {{')
        for c in model.OVERVIEW[p]:
            t = TYPES[c]
            name = f'"{t.display}" as {t.alias}' if t.outer else t.alias
            st = "".join(f" <<{x}>>" for x in stereotypes(t))
            lines.append(f"  {kind_keyword(t)} {name}{st}")
        lines.append("}")
    lines.append("")
    lines += [f"{pid[a]} ..> {pid[b]}" for a, b in deps]
    lines.append("@enduml")
    with open(os.path.join(OUT, "01-overview.puml"), "w") as fh:
        fh.write("\n".join(lines) + "\n")

    # Graphviz
    out = [f'digraph overview {{',
           f'  graph [rankdir=TB fontname="Helvetica" fontsize=20 labelloc=t label="{esc(title)}" '
           f'nodesep=0.5 ranksep=0.9 splines=true]',
           '  node [shape=plain fontname="Helvetica" fontsize=13]',
           '  edge [color="#7A8AA0" penwidth=1.4 arrowhead=vee arrowsize=1.1 style=dashed]']
    for p in packages:
        full = p if p.startswith("com.") else f"{model.BASE}.{p}"
        rows = [f'<TR><TD BGCOLOR="#2B5797" ALIGN="LEFT"><FONT COLOR="white"><B>{esc(full)}</B></FONT></TD></TR>']
        if p in PATTERN_OF_PACKAGE:
            rows.append(f'<TR><TD BGCOLOR="#FFF4C2" ALIGN="LEFT"><I>{esc(PATTERN_OF_PACKAGE[p])}</I></TD></TR>')
        items = []
        for c in model.OVERVIEW[p]:
            t = TYPES[c]
            label = esc(t.display)
            label = f"<I>{label}</I>" if t.abstract or t.kind == "interface" else label
            role = model.STEREOTYPES.get(c)
            items.append(label + (f' <FONT POINT-SIZE="11" COLOR="#555555">«{esc(role)}»</FONT>' if role else ""))
        rows.append('<TR><TD ALIGN="LEFT" BALIGN="LEFT">' + "<BR/>".join(items) + "</TD></TR>")
        out.append(f'  {pid[p]} [label=<<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="5" '
                   f'BGCOLOR="white">{"".join(rows)}</TABLE>>]')
    for a, b in deps:
        out.append(f"  {pid[a]} -> {pid[b]}")
    out.append("}")
    path = os.path.join(RENDER, "01-overview.dot")
    with open(path, "w") as fh:
        fh.write("\n".join(out))
    subprocess.run(["dot", "-Tpng", "-Gdpi=110", path, "-o", os.path.join(RENDER, "01-overview.png")], check=True)
    subprocess.run(["dot", "-Tsvg", path, "-o", os.path.join(RENDER, "01-overview.svg")], check=True)


# ------------------------------------------------------------------ main
def relations_touching(detailed):
    rels, refs = [], set()
    for r in RELS:
        src, dst = r[0], r[1]
        if src in detailed or (dst in detailed and r[2] in ("ext", "impl")):
            rels.append(r)
            refs.update(x for x in (src, dst) if x not in detailed)
    return rels, refs


def main():
    problems = check_consistency()
    if problems:
        print("CONSISTENCY PROBLEMS:")
        print("\n".join("  " + p for p in problems))
        sys.exit(1)
    os.makedirs(RENDER, exist_ok=True)
    produced = []

    write_package_overview()
    produced.append("01-overview")

    split = {}
    for entry in model.DIAGRAMS:
        if len(entry) == 4:
            split.setdefault(tuple(entry[2]), set()).update(entry[3])
    for pkgs, listed in split.items():
        missing = {a for a, t in TYPES.items() if t.short in pkgs} - listed
        if missing:
            print("CONSISTENCY PROBLEMS: split diagrams of", pkgs, "miss", missing)
            sys.exit(1)
    for entry in model.DIAGRAMS:
        name, title, pkgs = entry[:3]
        detailed = {a for a, t in TYPES.items() if t.short in pkgs}
        if len(entry) == 4:
            detailed &= set(entry[3])
        rels, refs = relations_touching(detailed)
        write_puml(name, title, detailed, refs, rels)
        write_dot(name, title, detailed, refs, rels)
        produced.append(name)

    for name, title, classes in model.PATTERNS:
        cs = set(classes)
        rels = [r for r in RELS if r[0] in cs and r[1] in cs]
        write_dot(name, title + " pattern", set(), cs, rels, show_members=False)

    print(f"OK: {len(TYPES)} types, {len(RELS)} relationships, consistent with the code")
    print("diagrams:", ", ".join(produced))


if __name__ == "__main__":
    main()
