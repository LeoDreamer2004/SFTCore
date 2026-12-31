#version 150

uniform vec4 ColorModulator;

in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

void main() {
    // The mesh supplies the travelling pressure wave and signed radial projection.
    float pulse = vertexColor.r;
    float r = abs(2.0 * vertexColor.g - 1.0);
    float axial = texCoord0.x;
    float winding = texCoord0.y;
    float u = r + 0.018 * sin(axial * 3.3 + r * 12.0 + winding)
                + 0.013 * sin(axial * 7.5 - r * 21.0 - winding);
    float core = u - pulse * 0.16;
    vec3 color = mix(vec3(0.94, 1.0, 1.0), vec3(0.34, 0.99, 1.0), smoothstep(0.1, 0.36, core));
    color = mix(color, vec3(0.01, 0.68, 0.87), smoothstep(0.32, 0.58, core));
    color = mix(color, vec3(0.04, 0.24, 0.75), smoothstep(0.62, 1.0, core));
    color *= mix(vec3(0.62, 0.94, 1.0), vec3(1.10, 1.12, 1.15), pulse);
    float alpha = 1.0 - smoothstep(0.49 + pulse * 0.10, 1.0, u);

    // Three continuous filaments. Broaden subpixel lines to avoid shimmer at a distance.
    float width = max(0.042, fwidth(winding));
    float distance = abs(mod(winding + 1.047198, 2.094395) - 1.047198);
    float strand = (1.0 - smoothstep(0.0, width, distance)) * (0.042 / width);
    vec3 filament = mix(vec3(0.53, 0.97, 1.0), vec3(0.01, 0.54, 0.73), step(0.0, cos(winding)));
    color = mix(color, filament, strand * 0.8);
    alpha = max(alpha, strand * 0.78) * smoothstep(0.0, 0.32, vertexColor.b);
    fragColor = vec4(color * ColorModulator.rgb, 1.0) * (alpha * vertexColor.a * ColorModulator.a);
}
