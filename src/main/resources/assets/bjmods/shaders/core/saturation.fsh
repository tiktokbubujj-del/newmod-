#version 150
uniform sampler2D Sampler0;
uniform float Saturation;
uniform float Mode;
in vec2 uv;
out vec4 fragColor;
void main() {
    vec3 c = texture(Sampler0, uv).rgb;
    c = clamp(mix(vec3(dot(c, vec3(0.299, 0.587, 0.114))), c, Saturation), 0.0, 1.0);
    if (Mode > 0.5) {
        // symulacja widzenia, a potem przeniesienie utraconej różnicy na widoczne kanały
        vec3 s;
        if (Mode < 1.5)      s = vec3(dot(c, vec3(0.567, 0.433, 0.0)), dot(c, vec3(0.558, 0.442, 0.0)), dot(c, vec3(0.0, 0.242, 0.758)));
        else if (Mode < 2.5) s = vec3(dot(c, vec3(0.625, 0.375, 0.0)), dot(c, vec3(0.70, 0.30, 0.0)), dot(c, vec3(0.0, 0.30, 0.70)));
        else                 s = vec3(dot(c, vec3(0.95, 0.05, 0.0)), dot(c, vec3(0.0, 0.433, 0.567)), dot(c, vec3(0.0, 0.475, 0.525)));
        vec3 e = c - s;
        if (Mode < 2.5) c += vec3(0.0, 0.7 * e.r + e.g, 0.7 * e.r + e.b);
        else            c += vec3(e.r + 0.7 * e.b, e.g + 0.7 * e.b, 0.0);
    }
    fragColor = vec4(clamp(c, 0.0, 1.0), 1.0);
}
