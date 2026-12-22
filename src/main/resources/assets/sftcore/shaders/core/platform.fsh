#version 150

uniform sampler2D Sampler0; // Packed tile and palette, see PlatformTexture
uniform sampler2D Sampler1; // Block atlas
uniform sampler2D Sampler2; // Sun
uniform sampler2D Sampler3; // Moon phases
uniform sampler2D Sampler4; // Clouds

uniform vec3 Eye;
uniform vec4 Rotation; // sin/cos of yaw and pitch
uniform vec4 Lens;     // viewport divided by focal length, focal length in pixels, tile outline
uniform vec2 Surface;  // ground layer, single spawn pad
uniform vec4 Tile;     // side, height, fog start and end
uniform vec4 Sky;      // selected RGB, orbit angle
uniform float Wind;

in vec2 texCoord0;
out vec4 fragColor;

vec3 sun;
float day;
float dusk;
vec3 horizon;

void atmosphere() {
    // Slow the orbit near the horizon where both bodies are visible from a low angle.
    vec2 orbit = normalize(vec2(cos(Sky.w), 0.55 * sin(Sky.w)));
    sun = vec3(-0.836, 0.0, -0.549) * orbit.x + vec3(0.428, 0.627, -0.651) * orbit.y;
    day = smoothstep(-0.146, 0.168, sun.y);
    dusk = 1.0 - smoothstep(0.017, 0.188, abs(sun.y));
    horizon = mix(Sky.rgb * vec3(0.22, 0.255, 0.36), mix(Sky.rgb, vec3(0.97), 0.32), day);
    horizon = mix(horizon, vec3(0.985, 0.60, 0.385), dusk * 0.91);
}

vec3 skyColor(vec3 ray) {
    vec3 mid = Sky.rgb * mix(vec3(0.114, 0.153, 0.271), vec3(0.76, 0.89, 1.0), day);
    vec3 top = Sky.rgb * mix(vec3(0.038, 0.05, 0.115), vec3(0.41, 0.61, 0.92), day);
    vec3 color = mix(horizon, mid, smoothstep(0.0, 0.245, ray.y));
    color = mix(color, top, smoothstep(0.12, 0.86, ray.y));
    if (Surface.y > 0.5) {
        color = mix(color, mix(vec3(0.025, 0.04, 0.12), mid, 0.32), smoothstep(0.02, 0.8, -ray.y));
    }
    if (ray.y < -0.45) return color;

    if (day < 1.0) {
        vec3 cell = floor(ray * 310.0);
        vec3 hash = fract(cell * vec3(0.1031, 0.103, 0.0973));
        hash += dot(hash, hash.yzx + 33.33);
        float star = fract((hash.x + hash.y) * hash.z);
        color += smoothstep(0.995, 1.0, star) * (1.0 - day) * smoothstep(0.02, 0.48, ray.y);
    }

    bool moon = dot(ray, sun) < 0.0;
    vec3 body = moon ? -sun : sun;
    vec3 right = normalize(cross(body, vec3(0.0, 1.0, 0.0)));
    vec3 up = cross(right, body);
    float facing = dot(ray, body);
    vec2 uv = vec2(dot(ray, right), -dot(ray, up)) / (max(0.01, facing) * 0.45) + 0.5;
    float visible = smoothstep(-0.18, 0.025, body.y);
    vec3 glow = moon ? vec3(0.49, 0.64, 0.94) :
        mix(vec3(1.0, 0.98, 0.79), vec3(1.0, 0.62, 0.29), dusk);
    float halo = 0.36 * pow(facing, 25.0) + 0.42 * pow(facing, 145.0);
    color = mix(color, glow, halo * visible * (moon ? 0.5 : 1.0));
    if (all(lessThan(abs(uv - 0.5), vec2(0.5)))) {
        vec4 disk = moon ? textureLod(Sampler3, uv * vec2(0.25, 0.5), 0.0) : textureLod(Sampler2, uv, 0.0);
        // The vanilla textures have opaque black margins. Screen blending keeps the pixels in the disks.
        color += (1.0 - color) * disk.rgb * disk.a * visible * smoothstep(-0.01, 0.01, ray.y);
    }
    if (ray.y > 0.0) {
        vec2 cloudUV = (Eye.xz + ray.xz * (126.0 / ray.y)) / 2816.0;
        cloudUV.x += Wind / 256.0;
        float cloud = textureLod(Sampler4, fract(cloudUV), 0.0).a;
        vec3 white = mix(vec3(0.16, 0.21, 0.33), mix(vec3(1.0), Sky.rgb, 0.08), day);
        white = mix(white, vec3(1.0, 0.72, 0.57), dusk * 0.82);
        color = mix(color, white, 0.68 * cloud * smoothstep(0.032, 0.18, ray.y));
    }
    return color;
}

ivec4 dataAt(ivec2 p) {
    return ivec4(texelFetch(Sampler0, p, 0) * 255.0 + 0.5);
}

ivec2 unpackPair(ivec4 bytes) {
    return bytes.xz + 256 * bytes.yw;
}

vec4 blockColor(int index, int row, vec2 uv, bool side, float footprint) {
    ivec2 origin = unpackPair(dataAt(ivec2(index, row + (side ? 1 : 0))));
    ivec2 sizes = unpackPair(dataAt(ivec2(index, row + 2)));
    float size = float(side ? sizes.y : sizes.x);
    float lod = clamp(log2(max(1.0, size * footprint)), 0.0, log2(size));
    float border = exp2(ceil(lod)) * 0.5;
    vec2 pos = vec2(origin) + clamp(uv * size, vec2(border), vec2(size - border));
    return textureLod(Sampler1, pos / vec2(textureSize(Sampler1, 0)), lod);
}

// A small number of non-cubic shapes use exact box intersections inside the visited cell.
void box(vec3 origin, vec3 inv, vec3 low, vec3 high, inout float nearest, inout int face) {
    vec3 a = (low - origin) * inv;
    vec3 b = (high - origin) * inv;
    vec3 entry = min(a, b);
    vec3 exitPoint = max(a, b);
    float t = max(max(entry.x, entry.y), entry.z);
    if (t >= 0.0 && t < nearest && t < min(min(exitPoint.x, exitPoint.y), exitPoint.z)) {
        nearest = t;
        face = t == entry.y ? 1 : t == entry.x ? 0 : 2;
    }
}

bool detail(int kind, vec3 origin, vec3 inv, inout float hit, inout int face) {
    float nearest = 1e8;
    if (kind == 8) {
        box(origin, inv, vec3(0.0), vec3(1.0, 0.5, 1.0), nearest, face);
    } else {
        box(origin, inv, vec3(0.375, 0.0, 0.375), vec3(0.625, 1.0, 0.625), nearest, face);
        if (kind == 5 || kind == 6) {
            vec3 low = kind == 5 ? vec3(0, 6, 7) / 16.0 : vec3(7, 6, 0) / 16.0;
            vec3 high = kind == 5 ? vec3(16, 9, 9) / 16.0 : vec3(9, 9, 16) / 16.0;
            vec3 offset = vec3(0.0, 0.375, 0.0);
            box(origin, inv, low, high, nearest, face);
            box(origin, inv, low + offset, high + offset, nearest, face);
        }
    }
    if (nearest >= 1e8) return false;
    hit = nearest;
    return true;
}

// Walk within the vertical extent of the template. Only X/Z repeat, and the void never repeats.
vec3 terrain(vec3 ray) {
    vec3 inv = 1.0 / ray;
    float depth = max(0.0, (ray.y < 0.0 ? Tile.y - Eye.y : -Eye.y) * inv.y);
    vec3 positive = step(vec3(0.0), ray);
    int row = textureSize(Sampler0, 0).y - 4;
    int face = 1;
    float glass = 0.0;

    for (int i = 0; i < 256 && depth < Tile.w; ++i) {
        vec3 cell = floor(Eye + ray * (depth + 0.001));
        if (cell.y < 0.0 || cell.y >= Tile.y) break;
        if (Surface.y > 0.5 && (min(cell.x, cell.z) < 0.0 || max(cell.x, cell.z) >= Tile.x)) break;
        vec2 layer = vec2(mod(cell.y, 8.0), floor(cell.y / 8.0));
        ivec2 local = ivec2(mod(cell.xz, Tile.x));
        ivec4 data = dataAt(local + ivec2(layer * Tile.x));
        vec3 next = cell + positive;

        if (data.r == 0) {
            // Air contains the highest occupied Y + 1 in its column, 4x4 and 8x8 area.
            // Skip straight to the next area or down to the highest roof, whichever comes first.
            int region = cell.y >= float(data.a) ? 8 : cell.y >= float(data.b) ? 4 : 1;
            int top = region == 8 ? data.a : region == 4 ? data.b : data.g;
            if (cell.y >= float(top)) {
                float size = float(region);
                next.xz = (floor(cell.xz / size) + positive.xz) * size;
                next.y = ray.y < 0.0 ? float(top) : Tile.y;
            }
        } else {
            bool portal = all(equal(cell, vec3(8.0, Surface.x, 8.0)));
            int id = portal ? 0 : data.r;
            vec4 material = texelFetch(Sampler0, ivec2(id, row + 3), 0);
            int kind = int(material.a * 255.0 + 0.5);
            float hit = depth;
            if (kind < 5 || kind > 8 || detail(kind, Eye - cell, inv, hit, face)) {
                vec3 point = Eye + ray * hit;
                vec3 p = clamp(point - cell, 0.0, 1.0);
                vec2 uv = face == 1 ? p.xz : vec2(face == 0 ? p.z : p.x, 1.0 - p.y);
                float pixel = hit / Lens.z;
                float footprint = pixel * inversesqrt(max(0.06, abs(ray[face])));
                vec4 texel = blockColor(id, row, uv, face != 1, footprint);
                if (kind == 2 || kind == 3) {
                    glass = min(0.6, glass + (kind == 3 ? 0.19 : 0.08) + 0.31 * texel.a);
                } else if (kind != 9 || texel.a > 0.2) {
                    float shade = face == 1 ? (ray.y < 0.0 ? 1.04 : 0.54) :
                        (face == 0 ? (ray.x < 0.0 ? 0.70 : 0.90) : (ray.z < 0.0 ? 0.90 : 0.69));
                    vec3 color = texel.rgb * material.rgb * shade * (float(data.g) / 255.0);
                    float lit = float(data.b) / 255.0;
                    vec3 night = color * (vec3(0.29, 0.37, 0.57) + lit * vec3(0.79, 0.53, 0.12));
                    night += vec3(0.008, 0.016, 0.035) + lit * vec3(0.075, 0.047, 0.0);
                    color = mix(night, color, day);
                    if (kind == 4) color = mix(vec3(1.0, 0.93, 0.65), texel.rgb, day);
                    if (portal) color = texel.rgb;
                    color = mix(color, vec3(0.55, 0.83, 0.95), glass);
                    if (Lens.w > 0.5) {
                        vec2 edge = abs(mod(point.xz + Tile.x * 0.5, Tile.x) - Tile.x * 0.5);
                        float line = min(edge.x, edge.y) / max(pixel, 0.001);
                        if (line < 2.8) color = line < 1.6 ? vec3(1.0, 0.94, 0.42) : vec3(0.14);
                    }
                    return mix(color, horizon, smoothstep(Tile.z, Tile.w * 0.965, hit));
                }
            }
        }

        vec3 exitPoint = (next - Eye) * inv;
        depth = min(min(exitPoint.x, exitPoint.y), exitPoint.z);
        face = depth == exitPoint.y ? 1 : depth == exitPoint.x ? 0 : 2;
    }
    return skyColor(ray);
}

void main() {
    atmosphere();
    vec2 offset = (texCoord0 - 0.5) * Lens.xy * vec2(1.0, -1.0);
    float forward = Rotation.w + Rotation.z * offset.y;
    vec3 ray = normalize(vec3(Rotation.y * offset.x - Rotation.x * forward,
                               Rotation.w * offset.y - Rotation.z,
                              -Rotation.x * offset.x - Rotation.y * forward));
    // Keep axis-aligned views well defined at cell boundaries.
    ray = mix(ray, vec3(1e-6), lessThan(abs(ray), vec3(1e-6)));
    fragColor = vec4(terrain(ray), 1.0);
}
