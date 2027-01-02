#version 150

in vec3 Position;
uniform mat4 InverseViewProjection;

out vec3 worldRay;

void main() {
    // Unproject the far plane so view bobbing does not translate the celestial sphere.
    worldRay = (InverseViewProjection * vec4(Position.xy, 1.0, 1.0)).xyz;
    gl_Position = vec4(Position.xy, 0.99999, 1.0);
}
