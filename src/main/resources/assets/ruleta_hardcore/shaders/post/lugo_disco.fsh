#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform LugoDiscoConfig {
    vec4 DiscoParams;
};

layout(location = 0) out vec4 fragColor;

vec3 rgb2hsv(vec3 c) {
    vec4 K = vec4(0.0, -1.0 / 3.0, 2.0 / 3.0, -1.0);
    vec4 p = mix(vec4(c.bg, K.wz), vec4(c.gb, K.xy), step(c.b, c.g));
    vec4 q = mix(vec4(p.xyw, c.r), vec4(c.r, p.yzx), step(p.x, c.r));
    float d = q.x - min(q.w, q.y);
    float e = 1.0e-10;
    return vec3(abs(q.z + (q.w - q.y) / (6.0 * d + e)), d / (q.x + e), q.x);
}

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

void main() {
    float hueShift = DiscoParams.x;
    float intensity = DiscoParams.y;
    float beatPulse = DiscoParams.z;
    float timeSec = DiscoParams.w;

    vec4 orig = texture(InSampler, texCoord);
    if (intensity <= 0.001) {
        fragColor = vec4(orig.rgb, 1.0);
        return;
    }

    float zig = (abs(fract(texCoord.y * 14.0 + timeSec * 2.8) * 2.0 - 1.0) - 0.5) * (0.0085 + 0.006 * beatPulse);
    float bandY = fract(timeSec * 0.42);
    float band = smoothstep(0.065, 0.0, abs(texCoord.y - bandY));
    float vhsJitter = sin(texCoord.y * 190.0 + timeSec * 48.0) * band * (0.011 + 0.013 * beatPulse);

    float warpedX = clamp(texCoord.x + (zig + vhsJitter) * intensity, 0.001, 0.999);
    float warpedY = clamp(texCoord.y, 0.001, 0.999);

    float split = (0.0035 + 0.007 * beatPulse + 0.008 * band) * intensity;
    vec3 col = vec3(
        texture(InSampler, vec2(clamp(warpedX + split, 0.001, 0.999), warpedY)).r,
        texture(InSampler, vec2(warpedX, warpedY)).g,
        texture(InSampler, vec2(clamp(warpedX - split, 0.001, 0.999), warpedY)).b
    );

    vec3 hsv = rgb2hsv(col);
    hsv.x = fract(hsv.x + hueShift);
    hsv.y = clamp(hsv.y * 1.48 + 0.14, 0.0, 1.0);
    hsv.z = clamp(hsv.z * (1.0 + 0.08 * beatPulse), 0.0, 1.0);
    vec3 shifted = hsv2rgb(hsv);

    float scan = 1.0 - (0.13 * (0.5 + 0.5 * sin(texCoord.y * OutSize.y * 1.5708))) * intensity;
    shifted *= scan;

    vec3 outRgb = mix(orig.rgb, shifted, intensity);
    fragColor = vec4(outRgb, 1.0);
}
