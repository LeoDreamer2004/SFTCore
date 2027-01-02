const float PI = 3.14159265359;

uniform sampler2D deep_field;

in vec3 worldRay;
out vec4 fragColor;

// North is the wrap seam. Longitude repeats, latitude is clamped at the poles.
vec2 celestialUV(vec3 ray) {
    float azimuth = dot(ray.xz, ray.xz) > 1e-12 ? atan(-ray.x, ray.z) : 0.0;
    return vec2(0.5 + azimuth / (2.0 * PI), 0.5 - asin(clamp(ray.y, -1.0, 1.0)) / PI);
}

vec3 over(vec3 backdrop, vec4 layer) {
    return mix(backdrop, layer.rgb, layer.a);
}
