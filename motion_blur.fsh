#version 150
uniform sampler2D Sampler0;
in vec2 texCoord;
in float strength;
out vec4 fragColor;
void main() {
    fragColor = vec4(texture(Sampler0, texCoord).rgb, strength);
}
