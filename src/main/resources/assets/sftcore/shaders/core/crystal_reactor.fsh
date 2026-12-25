#version 150

uniform vec4 ColorModulator;

in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

void main() {
    vec4 color = vertexColor * ColorModulator;
    // U = 2 marks the crystal's solid facets.
    if (texCoord0.x > 1.5) {
        if (!gl_FrontFacing) discard;
        fragColor = vec4(color.rgb * color.a, color.a);
        return;
    }

    // The ribbon varies only across its width. No caps or longitudinal fade at the joints.
    bool ribbon = texCoord0.y > 1.5;
    vec2 offset = ribbon ? vec2(texCoord0.x, 0.0) : texCoord0;
    float r2 = dot(offset, offset);
    float star = 6.0 * abs(offset.x * offset.y);
    float core = 1.0 - smoothstep(0.002, 0.023, r2 + star);
    float halo = max(0.0, 1.0 - r2) / (1.0 + 13.0 * r2);
    vec4 glow = vec4(color.rgb * 0.78, ribbon ? 0.3 : 0.46) * halo;
    fragColor = mix(glow, vec4(0.96, 1.0, 1.0, 1.0), core) * color.a;
}
