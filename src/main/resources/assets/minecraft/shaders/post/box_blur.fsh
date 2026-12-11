#version 330

#moj_import <minecraft:globals.glsl>

uniform sampler2D InSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform BlurConfig {
    vec2 BlurDir;
    float Radius;
};

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec2 st = BlurDir / InSize;
    float r = Radius >= 0.5 ? round(Radius) : float(MenuBlurRadius);
    if (r < 0.5) {
        fragColor = texture(InSampler, texCoord);
        return;
    }
    float sg = max(r * 0.6, 0.8);
    float k = -0.5 / (sg * sg);
    int n = int(ceil(sg * 3.0));
    vec4 s = texture(InSampler, texCoord);
    float tw = 1.0;
    for (int i = 1; i <= n; i += 2) {
        float a = float(i);
        float w1 = exp(a * a * k);
        float w2 = exp((a + 1.0) * (a + 1.0) * k);
        float w = w1 + w2;
        float o = (a * w1 + (a + 1.0) * w2) / w;
        s += (texture(InSampler, texCoord + st * o) + texture(InSampler, texCoord - st * o)) * w;
        tw += 2.0 * w;
    }
    fragColor = s / tw;
}
