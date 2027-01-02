package org.leodreamer.sftcore.client.molecule;

import org.leodreamer.sftcore.client.molecule.MoleculeDiagram.Label;
import org.leodreamer.sftcore.client.molecule.MoleculeDiagram.Stroke;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.util.GsonHelper;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.molecule.MoleculeDiagram.SKELETON;

/**
 * Compiles the tables in assets/sftcore/molecules.json on the resource reload worker.
 * An atom is [x, y, optional label, optional side] in GUI pixels. Omit the label for skeletal carbon,
 * use two * endpoints for a repeat unit, or R for an unspecified substituent. A third * on the bond between
 * two comonomers separates their m and n brackets. The side positions H or charge.
 * Bonds are [first, second, optional order] using zero-based indices. Each aromatic ring lists its
 * six indices in perimeter order and uses the double bonds already defined in the bond table.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class MoleculeLayout {

    private static final Pattern LABEL = Pattern.compile("([A-Z][a-z]{0,2})(H[2-9]?)?([2-9]?[+-])?");
    private static final float SCRIPT = 0.75f;
    private static final int PADDING = 3;
    private static final int COMPONENT_GAP = 10;

    private final List<Stroke> bonds = new ArrayList<>();
    private final List<Stroke> alternating = new ArrayList<>();
    private final List<Stroke> circles = new ArrayList<>();
    private final List<Label> labels = new ArrayList<>();
    private float left = Float.POSITIVE_INFINITY;
    private float top = Float.POSITIVE_INFINITY;
    private float right = Float.NEGATIVE_INFINITY;
    private float bottom = Float.NEGATIVE_INFINITY;

    private record Atom(float x, float y, float gap) {}

    private MoleculeLayout() {}

    // A mixture lists rows of structure IDs. Keep each component's repeat brackets and aromatic alternatives local.
    static MoleculeDiagram mixture(JsonArray rows, Map<String, MoleculeDiagram> structures) {
        if (rows.isEmpty() || rows.size() > 4) {
            throw new IllegalArgumentException("Expected 1 to 4 component rows");
        }
        var layout = new MoleculeLayout();
        int y = 0;
        for (var row : rows) {
            var ids = row.getAsJsonArray();
            if (ids.isEmpty() || ids.size() > 6) {
                throw new IllegalArgumentException("Expected 1 to 6 components per row");
            }
            var parts = new ArrayList<MoleculeDiagram>(ids.size());
            int width = (ids.size() - 1) * COMPONENT_GAP;
            int height = 0;
            for (var id : ids) {
                var part = structures.get(id.getAsString());
                if (part == null) {
                    throw new IllegalArgumentException("Unknown component " + id);
                }
                parts.add(part);
                width += part.width();
                height = Math.max(height, part.height());
            }
            int x = -width / 2;
            for (int i = 0; i < parts.size(); i++) {
                if (i > 0) {
                    layout.text("+", x + COMPONENT_GAP / 2f, y + height / 2f, 1, SKELETON);
                    x += COMPONENT_GAP;
                }
                var part = parts.get(i);
                layout.place(part, x, y + (height - part.height()) / 2);
                x += part.width();
            }
            y += height + 4;
        }
        return layout.finish();
    }

    private void place(MoleculeDiagram part, int x, int y) {
        include(x + PADDING, y + PADDING, 0, 0);
        include(x + part.width() - PADDING, y + part.height() - PADDING, 0, 0);
        float dx = x - part.left();
        float dy = y - part.top();
        translate(part.bonds(), bonds, dx, dy);
        translate(part.alternating(), alternating, dx, dy);
        translate(part.circles(), circles, dx, dy);
        for (var label : part.labels()) {
            text(label.text(), label.x() + dx, label.y() + dy, label.scale(), label.color());
        }
    }

    private static void translate(List<Stroke> source, List<Stroke> target, float dx, float dy) {
        for (var line : source) {
            target.add(line.offset(dx, dy));
        }
    }

    static MoleculeDiagram compile(JsonObject source) {
        var layout = new MoleculeLayout();
        var atoms = layout.readAtoms(GsonHelper.getAsJsonArray(source, "atoms"));
        // A delocalized charge belongs outside the repeat bracket, not on a particular atom.
        if (source.has("charge")) {
            String charge = GsonHelper.getAsString(source, "charge");
            if (!"+".equals(charge) && !"-".equals(charge)) {
                throw new IllegalArgumentException("Expected a positive or negative charge");
            }
            layout.text(charge, layout.right, layout.top, SCRIPT, SKELETON);
        }
        var orders = readBonds(GsonHelper.getAsJsonArray(source, "bonds"), atoms.length);
        if (source.has("rings")) {
            layout.aromaticRings(GsonHelper.getAsJsonArray(source, "rings"), atoms, orders);
        }
        for (int i = 0; i < atoms.length; i++) {
            for (int j = i + 1; j < atoms.length; j++) {
                if (orders[i][j] != 0) {
                    layout.bond(atoms[i], atoms[j], orders[i][j]);
                }
            }
        }
        return layout.finish();
    }

    private Atom[] readAtoms(JsonArray entries) {
        if (entries.isEmpty() || entries.size() > 128) {
            throw new IllegalArgumentException("Expected 1 to 128 atoms");
        }
        var atoms = new Atom[entries.size()];
        var ends = new ArrayList<Float>(2);
        for (int i = 0; i < atoms.length; i++) {
            var entry = entries.get(i).getAsJsonArray();
            float x = coordinate(entry, 0);
            float y = coordinate(entry, 1);
            include(x, y, 1, 1);
            // Slightly overlap the ends of adjoining strokes to close corners at small GUI scales.
            float gap = -0.45f;
            if (entry.size() > 2) {
                String label = entry.get(2).getAsString();
                if ("*".equals(label)) {
                    ends.add(x);
                } else {
                    gap = label(x, y, label, entry.size() > 3 ? entry.get(3).getAsString() : "right");
                }
            }
            atoms[i] = new Atom(x, y, gap);
        }
        if (!ends.isEmpty()) {
            brackets(ends);
        }
        return atoms;
    }

    private static float coordinate(JsonArray entry, int index) {
        float value = entry.get(index).getAsFloat();
        if (!Float.isFinite(value) || Math.abs(value) > 1024) {
            throw new IllegalArgumentException("Invalid atom coordinate");
        }
        return value;
    }

    private static byte[][] readBonds(JsonArray entries, int count) {
        var orders = new byte[count][count];
        for (var value : entries) {
            var entry = value.getAsJsonArray();
            int a = entry.get(0).getAsInt();
            int b = entry.get(1).getAsInt();
            int order = entry.size() > 2 ? entry.get(2).getAsInt() : 1;
            if (a < 0 || b < 0 || a >= count || b >= count || a == b || order < 1 || order > 3 || orders[a][b] != 0) {
                throw new IllegalArgumentException("Invalid or duplicate bond " + entry);
            }
            orders[a][b] = orders[b][a] = (byte) order;
        }
        return orders;
    }

    private void bond(Atom a, Atom b, int order) {
        var line = Stroke.between(a.x, a.y, b.x, b.y);
        float dx = line.normalY();
        float dy = -line.normalX();
        float startX = a.x + dx * a.gap;
        float startY = a.y + dy * a.gap;
        float endX = b.x - dx * b.gap;
        float endY = b.y - dy * b.gap;
        if ((endX - startX) * dx + (endY - startY) * dy <= 0) {
            throw new IllegalArgumentException("Bond too short for its labels");
        }
        for (int i = 0; i < order; i++) {
            float offset = (i - (order - 1) * 0.5f) * 3.0f;
            float ox = -dy * offset;
            float oy = dx * offset;
            bonds.add(new Stroke(startX + ox, startY + oy, endX + ox, endY + oy, -dy, dx));
        }
    }

    // Draw the perimeter once. Only the inner strokes change when toggling aromatic circles.
    private void aromaticRings(JsonArray entries, Atom[] atoms, byte[][] orders) {
        var uses = new int[atoms.length];
        var rings = new ArrayList<int[]>();
        for (var entry : entries) {
            var ring = entry.getAsJsonArray();
            if (ring.size() != 6) {
                throw new IllegalArgumentException("Expected a six-membered ring");
            }
            var ids = new int[6];
            for (int i = 0; i < ids.length; i++) {
                ids[i] = ring.get(i).getAsInt();
                if (ids[i] < 0 || ids[i] >= atoms.length) {
                    throw new IllegalArgumentException("Unknown ring atom " + ids[i]);
                }
                uses[ids[i]]++;
            }
            rings.add(ids);
        }
        for (var ids : rings) {
            float cx = 0;
            float cy = 0;
            boolean fused = false;
            for (int id : ids) {
                cx += atoms[id].x / 6;
                cy += atoms[id].y / 6;
                fused |= uses[id] > 1;
            }
            if (!fused) {
                circle(cx, cy, (float) Math.hypot(atoms[ids[0]].x - cx, atoms[ids[0]].y - cy) * 0.55f);
            }
            for (int i = 0; i < ids.length; i++) {
                int a = ids[i];
                int b = ids[(i + 1) % ids.length];
                if (orders[a][b] == 2) {
                    var start = atoms[a];
                    var end = atoms[b];
                    var inner = Stroke.between(
                        cx + (start.x - cx) * 0.74f, cy + (start.y - cy) * 0.74f,
                        cx + (end.x - cx) * 0.74f, cy + (end.y - cy) * 0.74f
                    );
                    (fused ? bonds : alternating).add(inner);
                    orders[a][b] = orders[b][a] = 1;
                } else if (orders[a][b] != 1) {
                    throw new IllegalArgumentException("Invalid aromatic ring edge");
                }
            }
        }
    }

    private void circle(float x, float y, float radius) {
        float previousX = x + radius;
        float previousY = y;
        for (int i = 1; i <= 24; i++) {
            double angle = i * Math.PI / 12;
            float nextX = x + radius * (float) Math.cos(angle);
            float nextY = y + radius * (float) Math.sin(angle);
            circles.add(Stroke.between(previousX, previousY, nextX, nextY));
            previousX = nextX;
            previousY = nextY;
        }
    }

    private void brackets(List<Float> ends) {
        if (ends.size() < 2 || ends.size() > 3) {
            throw new IllegalArgumentException("Expected two endpoints and at most one copolymer junction");
        }
        ends.sort(Float::compare);
        top -= 3;
        bottom += 3;
        for (int i = 1; i < ends.size(); i++) {
            float start = ends.get(i - 1) + 5;
            float end = ends.get(i) - 5;
            if (end - start < 8) {
                throw new IllegalArgumentException("Repeat unit too narrow");
            }
            bracket(start, 4);
            bracket(end, -4);
        }
        float baseline = bottom + 2;
        if (ends.size() == 3) {
            text("m", ends.get(1) - 1, baseline, SCRIPT, SKELETON);
        }
        text("n", ends.getLast() - 1, baseline, SCRIPT, SKELETON);
    }

    private void bracket(float x, int tick) {
        bonds.add(Stroke.between(x, top, x, bottom));
        bonds.add(Stroke.between(x, top, x + tick, top));
        bonds.add(Stroke.between(x, bottom, x + tick, bottom));
    }

    // The supplied coordinate is the heavy atom. Hydrogen and charge must not move that anchor.
    private float label(float x, float y, String label, String side) {
        var parts = LABEL.matcher(label);
        if (!parts.matches()) {
            throw new IllegalArgumentException("Invalid atom label " + label);
        }
        String element = parts.group(1);
        String hydrogen = parts.group(2);
        String charge = parts.group(3);
        int color = color(element);
        text(element, x, y, 1, color);
        float edge = element.length() * 3;
        float gap = Math.max(5.5f, edge + 1);
        if (hydrogen != null) {
            boolean numbered = hydrogen.length() == 2;
            float hx = x;
            float hy = y;
            switch (side) {
                case "left" -> hx -= edge + (numbered ? 7 : 3);
                case "right" -> {
                    hx += edge + 3;
                    edge += numbered ? 10 : 6;
                }
                case "up" -> hy -= 9;
                case "down" -> hy += 9;
                default -> throw new IllegalArgumentException("Unknown hydrogen position " + side);
            }
            text("H", hx, hy, 1, color("H"));
            if (numbered) {
                text(hydrogen.substring(1), hx + 5, hy + 3, SCRIPT, color("H"));
            }
        }
        if (charge != null) {
            float offset = edge + charge.length() * 2;
            switch (hydrogen == null ? side : "right") {
                case "right" -> text(charge, x + offset, y - 5, SCRIPT, color);
                case "left" -> text(charge, x - offset, y - 5, SCRIPT, color);
                case "up" -> text(charge, x, y - 8, SCRIPT, color);
                default -> throw new IllegalArgumentException("Unknown charge position " + side);
            }
        }
        return gap;
    }

    private static int color(String element) {
        return switch (element) {
            case "H" -> 0xFFF8FAFF;
            case "O" -> 0xFFFF7474;
            case "N" -> 0xFF6EACFF;
            case "P" -> 0xFFFFA34D;
            case "S" -> 0xFFFFDC60;
            case "F" -> 0xFF71F2D6;
            case "Cl" -> 0xFF7CE77A;
            case "Si" -> 0xFFFFBB82;
            case "Ca" -> 0xFFC89AFF;
            default -> SKELETON;
        };
    }

    private void text(String text, float x, float y, float scale, int color) {
        labels.add(new Label(text, x, y, scale, color));
        include(x, y, text.length() * 3 * scale, 4 * scale);
    }

    private void include(float x, float y, float halfWidth, float halfHeight) {
        left = Math.min(left, x - halfWidth);
        right = Math.max(right, x + halfWidth);
        top = Math.min(top, y - halfHeight);
        bottom = Math.max(bottom, y + halfHeight);
    }

    private MoleculeDiagram finish() {
        return new MoleculeDiagram(
            left - PADDING, top - PADDING, (int) Math.ceil(right - left) + 2 * PADDING,
            (int) Math.ceil(bottom - top) + 2 * PADDING,
            List.copyOf(bonds), List.copyOf(alternating), List.copyOf(circles), List.copyOf(labels)
        );
    }
}
