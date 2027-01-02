#version 150
#moj_import <sftcore:space_sky.glsl>
#moj_import <sftcore:space_sprites.glsl>

uniform sampler2D jupiter_bands;
uniform sampler2D jupiter_shade;
uniform sampler2D aurora;
uniform float Longitude;
uniform float AuroraFrame;
uniform float Storm;
uniform vec3 Horizon;

vec3 jupiter(vec3 sky, vec3 ray, out float veil) {
    const float heading = radians(18.0);
    const float altitude = radians(24.0);
    const vec3 center = vec3(-sin(heading) * cos(altitude), sin(altitude), cos(heading) * cos(altitude));
    const vec3 right = vec3(-cos(heading), 0.0, -sin(heading));
    ivec2 pixel;
    if (!spritePixel(ray, center, right, 2.0 * tan(radians(18.0)), textureSize(jupiter_shade, 0), pixel)) {
        veil = 1.0;
        return sky;
    }

    // Scroll a 24-pixel window through the cloud bands. The shaded rim stays fixed.
    int width = textureSize(jupiter_bands, 0).x;
    int column = (pixel.x + int(Longitude * float(width))) % width;
    vec3 bands = texelFetch(jupiter_bands, ivec2(column, pixel.y), 0).rgb;
    veil = 0.32;
    return over(bands, texelFetch(jupiter_shade, pixel, 0));
}

vec4 curtain(vec2 uv, float frame) {
    vec2 cell = vec2(mod(frame, 4.0), floor(frame / 4.0));
    // Filter only between texel centers of this frame and interpolate in premultiplied alpha.
    vec2 size = vec2(textureSize(aurora, 0)) / 4.0;
    vec2 sampleUV = (cell + (0.5 + uv * (size - 1.0)) / size) / 4.0;
    vec4 layer = texture(aurora, sampleUV);
    return vec4(layer.rgb * layer.a, layer.a);
}

void main() {
    vec3 ray = normalize(worldRay);
    vec2 uv = celestialUV(ray);
    vec3 sky = mix(Horizon, texture(deep_field, uv).rgb, smoothstep(-0.03, 0.30, ray.y));
    float veil;
    sky = jupiter(sky, ray, veil);

    vec2 curtains = vec2(fract(uv.x * 2.0 + 0.15), (uv.y - 0.21) * 3.0);
    if (curtains.y > 0.0 && curtains.y < 1.0) {
        float frame = mod(floor(AuroraFrame), 16.0);
        vec4 a = curtain(curtains, frame);
        vec4 b = curtain(curtains, mod(frame + 1.0, 16.0));
        vec4 layer = mix(a, b, fract(AuroraFrame)) * veil * mix(0.64, 1.0, Storm);
        sky = sky * (1.0 - layer.a) + layer.rgb * mix(0.90, 1.14, Storm);
    }
    // The distant sun uses its own small sprite.
    const float heading = radians(-35.0);
    const float altitude = radians(16.2);
    const vec3 center = vec3(-sin(heading) * cos(altitude), sin(altitude), cos(heading) * cos(altitude));
    const vec3 right = vec3(-cos(heading), 0.0, -sin(heading));
    sky = solarSprite(sky, ray, center, right, 2.0 * tan(radians(2.25)));
    fragColor = vec4(sky, 1.0);
}
