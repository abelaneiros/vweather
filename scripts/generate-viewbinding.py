#!/usr/bin/env python3
import argparse
import os
import re
import sys
import xml.etree.ElementTree as ET

ANDROID_NS = "{http://schemas.android.com/apk/res/android}"

ANDROID_VIEW_PACKAGE = {"View", "ViewGroup", "ViewStub", "SurfaceView", "TextureView"}
ANDROID_WEBKIT_PACKAGE = {"WebView"}
UNSUPPORTED_TAGS = {"include", "merge", "ViewStub", "fragment", "requestFocus", "tag"}


def fail(message):
    print("generate-viewbinding: " + message, file=sys.stderr)
    sys.exit(1)


def class_name_for_layout(layout):
    return "".join(part[:1].upper() + part[1:] for part in layout.split("_") if part) + "Binding"


def layout_for_class_name(binding_class):
    name = binding_class[: -len("Binding")]
    return re.sub(r"(?<!^)(?=[A-Z])", "_", name).lower()


def field_name_for_id(view_id):
    parts = [p for p in view_id.split("_") if p]
    first = parts[0]
    name = first[:1].lower() + first[1:] + "".join(p[:1].upper() + p[1:] for p in parts[1:])
    if name and name[0].isdigit():
        name = "_" + name
    return name


def java_type_for_tag(element):
    tag = element.tag
    if tag == "view":
        cls = element.get("class")
        if not cls:
            fail("<view> without class attribute")
        return cls
    if "." in tag:
        return tag
    if tag in ANDROID_VIEW_PACKAGE:
        return "android.view." + tag
    if tag in ANDROID_WEBKIT_PACKAGE:
        return "android.webkit." + tag
    return "android.widget." + tag


def view_id(element):
    value = element.get(ANDROID_NS + "id")
    if not value:
        return None
    match = re.fullmatch(r"@\+?id/([A-Za-z0-9_.]+)", value)
    return match.group(1).replace(".", "_") if match else None


def parse_layout(path):
    try:
        root = ET.parse(path).getroot()
    except ET.ParseError as e:
        fail("cannot parse %s: %s" % (path, e))
    for element in root.iter():
        if element.tag in UNSUPPORTED_TAGS:
            fail("%s: <%s> is not supported" % (path, element.tag))
    root_type = java_type_for_tag(root)
    views = []
    seen = set()
    for element in root.iter():
        vid = view_id(element)
        if vid is None or vid in seen:
            continue
        seen.add(vid)
        views.append((vid, java_type_for_tag(element), element is root))
    return root_type, views


def collect_layout_variants(res_dir, layout):
    paths = []
    for entry in sorted(os.listdir(res_dir)):
        if entry == "layout" or entry.startswith("layout-"):
            candidate = os.path.join(res_dir, entry, layout + ".xml")
            if os.path.isfile(candidate):
                paths.append(candidate)
    if not paths:
        fail("layout %s not found in %s" % (layout, res_dir))
    return paths


def merge_variants(paths):
    root_types = set()
    merged = {}
    order = []
    for path in paths:
        root_type, views = parse_layout(path)
        root_types.add(root_type)
        for vid, vtype, is_root in views:
            if vid not in merged:
                merged[vid] = [vtype, is_root, 1]
                order.append(vid)
            else:
                if merged[vid][0] != vtype:
                    merged[vid][0] = "android.view.View"
                merged[vid][1] = merged[vid][1] and is_root
                merged[vid][2] += 1
    root_type = root_types.pop() if len(root_types) == 1 else "android.view.View"
    views = []
    for vid in order:
        vtype, is_root, count = merged[vid]
        views.append((vid, vtype, is_root, count == len(paths)))
    return root_type, views


def render(package, layout, root_type, views):
    cls = class_name_for_layout(layout)
    out = []
    out.append("package %s.databinding;" % package)
    out.append("")
    out.append("import android.view.LayoutInflater;")
    out.append("import android.view.View;")
    out.append("import android.view.ViewGroup;")
    out.append("import androidx.annotation.NonNull;")
    out.append("import androidx.annotation.Nullable;")
    out.append("import androidx.viewbinding.ViewBinding;")
    out.append("import androidx.viewbinding.ViewBindings;")
    out.append("import %s.R;" % package)
    out.append("")
    out.append("public final class %s implements ViewBinding {" % cls)
    out.append("  @NonNull")
    out.append("  private final %s rootView;" % root_type)
    out.append("")
    for vid, vtype, _, required in views:
        out.append("  @%s" % ("NonNull" if required else "Nullable"))
        out.append("  public final %s %s;" % (vtype, field_name_for_id(vid)))
        out.append("")
    params = ["@NonNull %s rootView" % root_type] + [
        "@%s %s %s" % ("NonNull" if required else "Nullable", vtype, field_name_for_id(vid))
        for vid, vtype, _, required in views
    ]
    out.append("  private %s(%s) {" % (cls, ", ".join(params)))
    out.append("    this.rootView = rootView;")
    for vid, _, _, _ in views:
        name = field_name_for_id(vid)
        out.append("    this.%s = %s;" % (name, name))
    out.append("  }")
    out.append("")
    out.append("  @Override")
    out.append("  @NonNull")
    out.append("  public %s getRoot() {" % root_type)
    out.append("    return rootView;")
    out.append("  }")
    out.append("")
    out.append("  @NonNull")
    out.append("  public static %s inflate(@NonNull LayoutInflater inflater) {" % cls)
    out.append("    return inflate(inflater, null, false);")
    out.append("  }")
    out.append("")
    out.append("  @NonNull")
    out.append("  public static %s inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, boolean attachToParent) {" % cls)
    out.append("    View root = inflater.inflate(R.layout.%s, parent, false);" % layout)
    out.append("    if (attachToParent) {")
    out.append("      parent.addView(root);")
    out.append("    }")
    out.append("    return bind(root);")
    out.append("  }")
    out.append("")
    out.append("  @NonNull")
    out.append("  public static %s bind(@NonNull View rootView) {" % cls)
    lookups = [(vid, vtype, is_root, required) for vid, vtype, is_root, required in views]
    needs_check = any(required and not is_root for _, _, is_root, required in lookups)
    indent = "      " if needs_check else "    "
    if needs_check:
        out.append("    int id;")
        out.append("    missingId: {")
    for vid, vtype, is_root, required in lookups:
        name = field_name_for_id(vid)
        if is_root:
            out.append("%s%s %s = (%s) rootView;" % (indent, vtype, name, vtype))
            continue
        if required:
            out.append("%sid = R.id.%s;" % (indent, vid))
            out.append("%s%s %s = ViewBindings.findChildViewById(rootView, id);" % (indent, vtype, name))
            out.append("%sif (%s == null) {" % (indent, name))
            out.append("%s  break missingId;" % indent)
            out.append("%s}" % indent)
        else:
            out.append("%s%s %s = ViewBindings.findChildViewById(rootView, R.id.%s);" % (indent, vtype, name, vid))
        out.append("")
    args = ["(%s) rootView" % root_type] + [field_name_for_id(vid) for vid, _, _, _ in views]
    out.append("%sreturn new %s(%s);" % (indent, cls, ", ".join(args)))
    if needs_check:
        out.append("    }")
        out.append("    String missingId = rootView.getResources().getResourceName(id);")
        out.append("    throw new NullPointerException(\"Missing required view with ID: \".concat(missingId));")
    out.append("  }")
    out.append("}")
    out.append("")
    return cls, "\n".join(out)


def find_used_bindings(src_dirs, package):
    pattern = re.compile(r"\b" + re.escape(package) + r"\.databinding\.([A-Z][A-Za-z0-9]*Binding)\b")
    found = set()
    for src in src_dirs:
        for dirpath, _, files in os.walk(src):
            for f in files:
                if f.endswith((".java", ".kt")):
                    with open(os.path.join(dirpath, f), encoding="utf-8") as fh:
                        found.update(pattern.findall(fh.read()))
    return sorted(found)


def main():
    parser = argparse.ArgumentParser(description="Generate Android View Binding classes from layout XML.")
    parser.add_argument("--res", required=True, help="res directory containing layout folders")
    parser.add_argument("--out", required=True, help="output directory for generated Java sources")
    parser.add_argument("--package", required=True, help="namespace of the R class")
    parser.add_argument("--src", action="append", default=[], help="source directory scanned for used bindings")
    parser.add_argument("--layouts", nargs="*", default=[], help="layout names to generate")
    args = parser.parse_args()

    layouts = list(args.layouts)
    for binding in find_used_bindings(args.src, args.package):
        layout = layout_for_class_name(binding)
        if layout not in layouts:
            layouts.append(layout)
    if not layouts:
        fail("no layouts to generate")

    out_dir = os.path.join(args.out, *args.package.split("."), "databinding")
    os.makedirs(out_dir, exist_ok=True)
    for name in os.listdir(out_dir):
        if name.endswith("Binding.java"):
            os.remove(os.path.join(out_dir, name))

    for layout in layouts:
        root_type, views = merge_variants(collect_layout_variants(args.res, layout))
        cls, source = render(args.package, layout, root_type, views)
        with open(os.path.join(out_dir, cls + ".java"), "w", encoding="utf-8") as fh:
            fh.write(source)
    print("generate-viewbinding: %d binding classes in %s" % (len(layouts), out_dir))


if __name__ == "__main__":
    main()
