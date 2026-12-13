"""Reads the Java sources and lists each type's fields and methods (with UML visibility).

Only the member lists come from the code. Relationships, multiplicities, stereotypes and pattern
notes are written by hand in model.py. check_consistency() confirms that diagrams and code agree.
"""
import os
import re

VIS = {"public": "+", "protected": "#", "private": "-", "": "~"}
TYPE_DECL = re.compile(
    r"^(?P<indent> *)(?P<mods>(?:(?:public|protected|private|abstract|final|static|sealed)\s+)*)"
    r"(?P<kind>class|interface|enum|record|@interface)\s+(?P<name>\w+)"
    r"(?P<params>\((?P<components>[^)]*)\))?"
    r"(?:\s+extends\s+(?P<extends>[\w.<>, ]+?))?"
    r"(?:\s+implements\s+(?P<implements>[\w.<>, ]+?))?\s*\{",
    re.M | re.S)
FIELD = re.compile(r"^(?P<mods>(?:(?:public|protected|private|static|final)\s+)+)(?P<type>[\w<>\[\], .?]+?)\s+"
                   r"(?P<name>\w+)\s*(?:=.*)?;$")
METHOD = re.compile(r"^(?P<mods>(?:(?:public|protected|private|static|abstract|default|final)\s+)*)"
                    r"(?:<[^>]+>\s+)?(?P<ret>[\w<>\[\], .?]+?\s+)?(?P<name>\w+)\((?P<params>[^)]*)\)"
                    r"\s*(?:throws [\w, .]+)?\s*(?:[{;]|$)")
ENUM_CONST = re.compile(r"^(?P<name>[A-Z][A-Z0-9_]*)\s*(\(.*\))?\s*[,;]?$")
KEYWORDS = {"return", "if", "for", "while", "switch", "throw", "new", "else", "try", "catch", "super", "this"}


class JType:
    def __init__(self, name, package, kind, mods, extends, implements, components, outer=None):
        self.name = name
        self.package = package
        self.kind = kind
        self.abstract = "abstract" in mods
        self.extends = extends
        self.implements = implements
        self.outer = outer
        self.fields = []        # (vis, name, type)
        self.methods = []       # (vis, name, params, ret, abstract, static)
        self.constants = []
        if components:
            for comp in split_params(components):
                t, n = comp.rsplit(" ", 1)
                self.fields.append(("-", n, simplify(t)))

    @property
    def display(self):
        return f"{self.outer}.{self.name}" if self.outer else self.name

    @property
    def alias(self):
        return f"{self.outer}{self.name}" if self.outer else self.name


def split_params(text):
    text = " ".join(text.split())
    parts, depth, cur = [], 0, ""
    for ch in text:
        if ch == "<":
            depth += 1
        elif ch == ">":
            depth -= 1
        if ch == "," and depth == 0:
            parts.append(cur.strip())
            cur = ""
        else:
            cur += ch
    if cur.strip():
        parts.append(cur.strip())
    return [p.replace("final ", "") for p in parts]


def simplify(t):
    return " ".join(t.replace("java.util.", "").split())


def join_logical_lines(lines):
    out, buf = [], ""
    for line in lines:
        buf = (buf + " " + line.strip()) if buf else line
        code = re.sub(r'"(?:\\.|[^"\\])*"', '""', buf)
        if code.count("(") <= code.count(")"):
            out.append(buf)
            buf = ""
    if buf:
        out.append(buf)
    return out


def parse_file(path, package):
    text = open(path).read()
    types = []
    stack = []      # (indent, JType)
    for m in TYPE_DECL.finditer(text):
        indent = len(m.group("indent"))
        while stack and stack[-1][0] >= indent:
            stack.pop()
        outer = stack[-1][1].name if stack else None
        ext = [e.strip() for e in (m.group("extends") or "").split(",") if e.strip()]
        imp = [e.strip() for e in (m.group("implements") or "").split(",") if e.strip()]
        jt = JType(m.group("name"), package, m.group("kind"), m.group("mods"), ext, imp,
                   m.group("components") if m.group("kind") == "record" else None, outer)
        jt._indent = indent
        jt._start = m.end()
        types.append(jt)
        stack.append((indent, jt))
    lines = text.split("\n")
    for jt in types:
        member_indent = jt._indent + 4
        body = text[jt._start:]
        body_lines = join_logical_lines(body.split("\n"))
        in_enum_constants = jt.kind == "enum"
        for line in body_lines:
            stripped = line.strip()
            if not stripped or stripped.startswith(("//", "*", "/*", "@")):
                continue
            indent = len(line) - len(line.lstrip(" "))
            if indent < member_indent and stripped.startswith("}"):
                break
            if indent != member_indent:
                continue
            if in_enum_constants:
                em = ENUM_CONST.match(stripped)
                if em:
                    jt.constants.append(em.group("name"))
                    if stripped.endswith(";"):
                        in_enum_constants = False
                    continue
                in_enum_constants = False
            if re.match(r"(public |private |protected |static |final |abstract )*(class|interface|enum|record) ", stripped):
                continue
            fm = FIELD.match(stripped)
            if fm and "(" not in fm.group("type"):
                mods = fm.group("mods").split()
                if "static" in mods and "final" in mods:
                    continue            # constants are not shown
                vis = next((v for v in ("public", "protected", "private") if v in mods), "")
                jt.fields.append((VIS[vis], fm.group("name"), simplify(fm.group("type"))))
                continue
            mm = METHOD.match(stripped)
            if mm and mm.group("name") not in KEYWORDS:
                mods = mm.group("mods").split()
                ret = (mm.group("ret") or "").strip()
                if ret in KEYWORDS or ret.startswith(("return", "new ")):
                    continue
                name = mm.group("name")
                vis = next((v for v in ("public", "protected", "private") if v in mods), "")
                if jt.kind == "interface" and not vis:
                    vis = "public"
                if vis == "private":
                    continue            # private helpers are not shown
                params = []
                for p in split_params(mm.group("params")):
                    if " " in p:
                        t, n = p.rsplit(" ", 1)
                        params.append(f"{n}: {simplify(t)}")
                is_ctor = not ret and name == jt.name
                if is_ctor and jt.kind == "enum":
                    continue
                if not ret and not is_ctor:
                    continue
                jt.methods.append((VIS[vis], name, ", ".join(params), "" if is_ctor else simplify(ret),
                                   "abstract" in mods or (jt.kind == "interface" and stripped.endswith(";")),
                                   "static" in mods))
    for jt in types:
        del jt._indent, jt._start
    return types


def load_all(src_root):
    result = {}
    for dirpath, _, files in os.walk(src_root):
        for f in files:
            if f.endswith(".java"):
                path = os.path.join(dirpath, f)
                pkg_line = re.search(r"^package ([\w.]+);", open(path).read(), re.M)
                package = pkg_line.group(1) if pkg_line else ""
                for jt in parse_file(path, package):
                    result[jt.alias] = jt
    return result


if __name__ == "__main__":
    import sys
    types = load_all(sys.argv[1])
    for alias in sorted(types):
        t = types[alias]
        print(t.package, t.kind, t.display, "abstract" if t.abstract else "", t.extends, t.implements)
        for f in t.fields:
            print("    F", f)
        for m in t.methods:
            print("    M", m)
        if t.constants:
            print("    C", t.constants)
