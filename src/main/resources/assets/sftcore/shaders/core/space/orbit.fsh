#version 150
#moj_import <sftcore:space_sky.glsl>

uniform sampler2D surface;
uniform sampler2D clouds;
uniform sampler2D terminator;
uniform sampler2D city_lights;
uniform sampler2D airglow;

// The artwork covers the near limb, not an equirectangular planet. Fit that arc to a
// spherical cap, then let the unpainted back turn into night instead of repeating the map.
vec3 earth(vec3 sky, vec3 ray) {
    const float dip = radians(62.0);
    const float radius = radians(67.0);
    const vec3 axis = vec3(0.0, -sin(dip), cos(dip));
    const vec3 down = vec3(0.0, -cos(dip), -sin(dip));
    float r = acos(clamp(dot(ray, axis), -1.0, 1.0)) / radius;
    if (r > 1.35) {
        return sky;
    }
    vec2 disk = vec2(-ray.x, dot(ray, down));
    disk *= r / max(length(disk), 0.000001);
    float edge = 1.0 - r;
    vec3 night = mix(sky, vec3(0.006, 0.013, 0.036), smoothstep(-0.001, 0.001, edge));
    night = mix(night, vec3(0.11, 0.34, 0.67), 0.44 * exp(-95.0 * abs(edge)));
    float unpainted = max(smoothstep(0.74, 1.0, abs(disk.x)), smoothstep(-0.28, 0.66, disk.y));
    if (unpainted >= 1.0) {
        return night;
    }

    // Inverse of the source's elliptical limb. A single UV keeps all five layers registered.
    float x = 0.49 * disk.x;
    float limb = 2.39 - 0.11 * x - sqrt(2.047 * 2.047 - 4.0 * x * x);
    float depth = disk.y + sqrt(max(0.0, 1.0 - disk.x * disk.x));
    float v = depth > 0.0 ? 1.0 - (1.0 - limb) * exp(-1.65 * depth) : limb + depth;
    vec2 uv = vec2(0.5 + x, v);
    vec3 color = over(sky, texture(surface, uv));
    color = over(color, texture(clouds, uv));
    color = over(color, texture(terminator, uv));
    color = over(color, texture(city_lights, uv));
    color = over(color, texture(airglow, uv));
    return mix(color, night, unpainted);
}

void main() {
    vec3 ray = normalize(worldRay);
    vec3 sky = texture(deep_field, celestialUV(ray)).rgb;
    fragColor = vec4(earth(sky, ray), 1.0);
}
