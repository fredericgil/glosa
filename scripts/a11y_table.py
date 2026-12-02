#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-or-later
"""TalkBack-like tables from the accessibility captures (NFR-09, NFR-26, NFR-27; the accessibility review at code freeze).

The captures come from the instrumented test A11yCaptureTest, run on an emulator with the debug and
test APKs installed (it never runs in the normal suites):

    adb shell cmd locale set-app-locales io.github.fredericgil.glosa --locales es-ES   # Android 13+
    adb shell settings put system font_scale 2.0
    adb shell am instrument -w -e class io.github.fredericgil.glosa.A11yCaptureTest -e capture a11y \
        -e pass es_large -e theme dark -e scale 1.5 io.github.fredericgil.glosa.test/androidx.test.runner.AndroidJUnitRunner
    adb exec-out run-as io.github.fredericgil.glosa tar cf - -C files/a11y_capture es_large | tar xf - -C <out>

Usage: a11y_table.py <dir> [<dir> ...]   writes <view>.txt next to each <view>.xml and prints what it flags.

Model (an approximation of TalkBack's focus rules):
- A focus stop is an important, visible node that is clickable, long-clickable, focusable,
  screen-reader-focusable or checkable, or a heading, or a node with its own text or description and
  no actionable ancestor. "ctrl" = clickable, long-clickable or checkable; "text" = the rest.
- A stop's label is its description, else its text, else its non-actionable descendants' labels.
- Role from roleDescription, else from the class name. State from stateDescription, checked,
  selected, disabled, heading and live regions (its own or an ancestor's). Custom actions are listed.
- Order: Compose's traversal links (before/after), which the test gets by forcing Compose's
  accessibility on as TalkBack does; stops without links keep the tree's order.
- System windows (status and navigation bars) are left out.
- Flags: a control without a label, and a control smaller than 48 x 48 dp.
"""
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROLES = {
    "android.widget.Button": "button",
    "android.widget.ImageButton": "button",
    "android.widget.CheckBox": "checkbox",
    "android.widget.RadioButton": "radio button",
    "android.widget.Switch": "switch",
    "android.widget.EditText": "edit box",
    "android.widget.ImageView": "image",
    "android.widget.ProgressBar": "progress",
    "android.widget.SeekBar": "slider",
    "android.widget.Spinner": "dropdown",
    "android.widget.TabWidget": "tab",
}


def t(n, k):
    v = n.get(k)
    return v if v not in (None, "") else None


def actionable(n):
    if n.get("important") == "false" or n.get("visible") == "false":
        return False
    return any(n.get(k) == "true" for k in ("clickable", "long-clickable", "focusable", "screen-reader-focusable", "checkable"))


def own_label(n):
    return t(n, "content-desc") or t(n, "text")


def descendant_labels(n):
    out = []
    for c in n:
        if actionable(c):
            continue
        lab = own_label(c)
        if lab and c.get("important") != "false":
            out.append(lab)
        else:
            out.extend(descendant_labels(c))
    return out


def state(n):
    s = []
    if t(n, "state"):
        s.append(t(n, "state"))
    if n.get("checkable") == "true":
        s.append("checked" if n.get("checked") == "true" else "not checked")
    if n.get("selected") == "true":
        s.append("selected")
    if n.get("enabled") == "false":
        s.append("disabled")
    if n.get("heading") == "true" or (t(n, "item") or "").endswith("heading"):
        s.append("heading")
    if n.get("live"):
        s.append("live " + n.get("live"))
    elif n.get("live-container"):
        s.append("in live region " + n.get("live-container"))
    if t(n, "error"):
        s.append("error: " + t(n, "error"))
    return ", ".join(s)


def role(n):
    if t(n, "role"):
        return t(n, "role")
    r = ROLES.get(n.get("class", ""))
    if r:
        return r
    if n.get("editable") == "true":
        return "edit box"
    return ""


def custom_actions(n):
    acts = (n.get("actions") or "").split("|")
    return [a[len("custom:"):] for a in acts if a.startswith("custom:")]


def size_flag(n):
    dp = n.get("dp") or "0x0"
    w, h = (int(x) for x in dp.split("x"))
    return dp, (w < 48 or h < 48)


def walk(n, has_actionable_ancestor, rows, depth, live=None):
    if n.get("visible") == "false":
        return
    if live and not n.get("live"):
        n.set("live-container", live)
    live = n.get("live") or live
    is_act = actionable(n)
    heading = n.get("heading") == "true"
    if is_act:
        lab = own_label(n) or " ".join(descendant_labels(n))
        control = any(n.get(k) == "true" for k in ("clickable", "long-clickable", "checkable"))
        rows.append(("ctrl" if control else "text", n, lab))
    elif (heading or own_label(n)) and not has_actionable_ancestor and n.get("important") != "false":
        rows.append(("text", n, own_label(n) or " ".join(descendant_labels(n))))
    for c in n:
        walk(c, has_actionable_ancestor or is_act, rows, depth + 1, live)


def talkback_order(w, rows):
    """Reorders the stops that Compose links with traversal before/after, keeping the others in tree order."""
    nxt = {}
    for n in w.iter("node"):
        k = n.get("key")
        if n.get("before"):
            nxt[k] = n.get("before")
        if n.get("after"):
            nxt.setdefault(n.get("after"), k)
    targets = set(nxt.values())
    pos, i = {}, 0
    for head in [k for k in nxt if k not in targets]:
        k = head
        while k is not None and k not in pos:
            pos[k] = i
            i += 1
            k = nxt.get(k)
    slots = [j for j, r in enumerate(rows) if r[1].get("key") in pos]
    linked = sorted((rows[j] for j in slots), key=lambda r: pos[r[1].get("key")])
    out = list(rows)
    for j, r in zip(slots, linked):
        out[j] = r
    return out


def table(path):
    root = ET.parse(path).getroot()
    lines = [f"# {root.get('view')} — sdk {root.get('sdk')}, locale {root.get('locale')}, font scale {root.get('font-scale')}"]
    problems = []
    for w in root.findall("window"):
        if w.get("type") == "system":
            continue
        rows = []
        for top in w:
            walk(top, False, rows, 0)
        if not rows:
            continue
        rows = talkback_order(w, rows)
        lines.append(f"## window {w.get('index')} {w.get('type')} active={w.get('active')} title={w.get('title')!r}")
        for i, (kind, n, lab) in enumerate(rows, 1):
            dp, small = size_flag(n)
            parts = [f"{i:3d}", kind, repr(lab) if lab else "<NO LABEL>", role(n), state(n)]
            acts = custom_actions(n)
            if acts:
                parts.append("actions: " + "; ".join(acts))
            if t(n, "hint"):
                parts.append("hint: " + t(n, "hint"))
            if t(n, "pane-title"):
                parts.append("pane: " + t(n, "pane-title"))
            parts.append(dp + (" <48dp" if kind == "ctrl" and small else ""))
            lines.append(" | ".join(p for p in parts if p))
            if kind == "ctrl" and not lab:
                problems.append(f"{root.get('view')}: control without label ({n.get('class')}, {n.get('bounds')})")
            if kind == "ctrl" and small and n.get("editable") != "true":
                problems.append(f"{root.get('view')}: '{lab}' {dp}")
    Path(path).with_suffix(".txt").write_text("\n".join(lines) + "\n")
    return problems


def main():
    for d in sys.argv[1:]:
        allp = []
        for f in sorted(Path(d).glob("*.xml")):
            allp += table(f)
        print(f"{d}: {len(list(Path(d).glob('*.xml')))} views; flagged: {len(allp)}")
        for p in allp:
            print("  " + p)


if __name__ == "__main__":
    main()
