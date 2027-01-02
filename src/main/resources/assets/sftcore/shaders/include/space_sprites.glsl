uniform sampler2D sun;

// Project onto a square at unit distance. Sample whole source pixels even at oblique angles.
bool spritePixel(vec3 ray, vec3 center, vec3 right, float width, ivec2 size, out ivec2 pixel) {
    float facing = dot(ray, center);
    if (facing <= 0.0) {
        return false;
    }
    vec2 offset = vec2(dot(ray, right), dot(ray, cross(center, right)));
    vec2 uv = 0.5 + offset / (width * facing);
    if (any(lessThan(uv, vec2(0.0))) || any(greaterThanEqual(uv, vec2(1.0)))) {
        return false;
    }
    pixel = ivec2(uv * vec2(size));
    return true;
}

vec3 solarSprite(vec3 sky, vec3 ray, vec3 center, vec3 right, float width) {
    ivec2 pixel;
    if (spritePixel(ray, center, right, width, textureSize(sun, 0), pixel)) {
        return over(sky, texelFetch(sun, pixel, 0));
    }
    return sky;
}
