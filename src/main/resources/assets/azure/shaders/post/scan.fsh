#version 330

uniform sampler2D DepthSampler;

layout(std140) uniform ScanInfo {
    mat4 InvProj;
    mat4 InvRot;
    vec4 O;
    vec4 C;
    vec4 F;
    vec4 W;
};

in vec2 texCoord;
out vec4 fragColor;

void main() {
    float d = texture(DepthSampler, texCoord).r;
    if (d >= 0.9999) {
        fragColor = vec4(0.0);
        return;
    }
    vec4 p = InvProj * vec4(texCoord * 2.0 - 1.0, d * 2.0 - 1.0, 1.0);
    vec3 vp = p.xyz / p.w;
    if (p.w <= 0.0 || vp.z > -0.05 || length(vp) > 300.0) {
        fragColor = vec4(0.0);
        return;
    }
    vec3 wd = (InvRot * vec4(vp, 0.0)).xyz;
    float dist = length(wd - O.xyz);
    if (dist > O.w + 6.0) {
        fragColor = vec4(0.0);
        return;
    }
    float x = dist - O.w;
    float band = exp(-x * x / (W.x * W.x));
    float tail = x < 0.0 ? exp(x / W.y) : 0.0;
    vec3 f = fract(wd + F.xyz + 0.0005);
    vec3 e = smoothstep(vec3(0.92), vec3(0.99), max(f, 1.0 - f));
    float g = max(max(e.x * e.y, e.y * e.z), e.x * e.z);
    float v = (band * 1.5 + tail * (0.1 + g * 1.1)) * C.w;
    fragColor = vec4(C.rgb * v + vec3(band * band * 0.4 * C.w), 1.0);
}
