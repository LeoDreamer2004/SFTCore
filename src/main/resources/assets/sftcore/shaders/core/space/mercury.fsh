#version 150
#moj_import <sftcore:space_sky.glsl>
#moj_import <sftcore:space_sprites.glsl>

uniform sampler2D sky_lut;
uniform sampler2D sky_x;
uniform float NightFactor;

vec3 sunlight(vec3 sky, vec3 ray) {
    // Due east (+X), with the solar center on the horizon at the terminator.
    float elevation = radians(37.0 - 74.0 * smoothstep(0.13, 0.87, NightFactor));
    if (ray.y <= -0.08 || NightFactor >= 0.82) {
        return sky;
    }

    // The central 24 of 64 pixels span three vanilla suns. The glow is part of the sprite.
    vec3 center = vec3(cos(elevation), sin(elevation), 0.0);
    vec3 color = solarSprite(sky, ray, center, vec3(0.0, 0.0, 1.0), 8.0 * 0.30);
    // Blend into the limb below eye level. The terrain silhouette clips the photosphere at ground level.
    float visible = smoothstep(-0.08, 0.02, ray.y) * (1.0 - smoothstep(0.56, 0.82, NightFactor));
    return mix(sky, color, visible);
}

void main() {
    vec3 ray = normalize(worldRay);
    vec2 uv = celestialUV(ray);
    vec3 horizon = texture(sky_x, vec2(NightFactor, 0.5)).rgb;
    vec3 gradient = texture(sky_lut, vec2(NightFactor, 2.0 * uv.y)).rgb;
    vec3 color = mix(horizon, gradient, smoothstep(0.0, 0.06, ray.y));
    float stars = smoothstep(0.38, 0.89, NightFactor) * smoothstep(0.0, 0.22, ray.y);
    color = mix(color, texture(deep_field, uv).rgb, stars);
    fragColor = vec4(sunlight(color, ray), 1.0);
}
