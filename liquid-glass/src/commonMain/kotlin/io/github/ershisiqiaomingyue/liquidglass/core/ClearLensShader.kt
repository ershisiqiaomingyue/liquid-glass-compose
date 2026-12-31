// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

// The travelling lens samples the track and its labels. The untinted button samples
// only its backdrop, keeping the icon and label on top. Compile out the unused path.
private const val ClearOptics = """
uniform shader scene;
uniform float2 uCenter;
uniform float2 uHalf;
uniform float uUnit;
uniform float uCssPx;
uniform float2 uPointer;
uniform float2 uInteraction; // pressure, dark surface
uniform float3 uPage;

float lensDistance(float2 p, float2 h) {
    float r = min(h.x, h.y);
    float2 q = abs(p) - h + r;
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
}
float lensHeight(float d, float bevel) {
    float t = pow(clamp(-d / bevel, 0.0, 1.0), 1.0 / 1.4);
    return sqrt(t * (2.0 - t));
}
float3 readLayer(float2 xy) {
    half4 c = scene.eval(xy);
    return float3(c.rgb) + uPage * (1.0 - float(c.a));
}
float3 sampleLayer(float2 xy, float radius) {
    float2 v = float2(.84, .42) * radius;
    float2 w = float2(-v.y, v.x);
    return readLayer(xy) * .36 +
        (readLayer(xy - v) + readLayer(xy + v) + readLayer(xy - w) + readLayer(xy + w)) * .16;
}
half4 main(float2 xy) {
    float2 p = (xy - uCenter) / uUnit;
    float2 h = uHalf / uUnit;
    float pc = uInteraction.x;
    float strength = button ? 1.0 : pc;
    float d = lensDistance(p, h);
    float pixel = 1.0 / uUnit;
    float cover = 1.0 - smoothstep(-pixel * .8, pixel * .8, d);
    if (cover <= 0.0) {
        if (button) return half4(0.0);
        float drop = 19.8 * mix(.5, 1.0, pc);
        float sigma = 30.6 * mix(.6, 1.0, pc);
        float penumbra = 1.0 - smoothstep(-8.0, sigma, lensDistance(p - float2(0.0, drop), h));
        float fade = 1.0 - smoothstep(h.y + 1.5, h.y + 15.0, p.y);
        return half4(0.0, 0.0, 0.0, .095 * pc * penumbra * fade);
    }
    float2 diff = float2(lensDistance(p + float2(1.25, 0.0), h), lensDistance(p + float2(0.0, 1.25), h));
    float2 dir = normalize(diff - d + float2(1e-5));
    float bevel = button ? mix(50.4, 62.0, pc) : mix(33.6, 55.8, pc);
    float tall = lensHeight(d, bevel);
    float2 grad = float2(lensHeight(diff.x, bevel), lensHeight(diff.y, bevel)) - tall;
    float3 normal = normalize(float3(-grad * (42.0 / 1.25), 1.0));
    float depth = 1.0 - tall;
    float edge = 1.0 - smoothstep(0.0, bevel * .35, -d);
    float amount = button ? mix(44.0, 37.0, pc) : mix(6.0, 37.0, pc) * .9 * mix(.06, 1.0, pc);
    float2 bend = -dir * amount * pow(edge, 1.6);
    float2 at = uCenter + ((button ? p : p / (1.0 + .12 * pc * tall)) + bend) * uUnit;
    float lod = strength * mix(.35, 2.2, pow(edge, 1.3));
    float radius = strength * .42 * exp2(lod) * uCssPx;
    float3 glass = sampleLayer(at, radius);
    if (edge > .002) {
        float2 split = bend * (.12 * strength * .35 * uUnit);
        glass.r = sampleLayer(at + split, radius).r;
        glass.b = sampleLayer(at - split, radius).b;
    }
    float up = clamp(-dir.y, 0.0, 1.0);
    float down = clamp(dir.y, 0.0, 1.0);
    float right = clamp(dir.x, 0.0, 1.0);
    float left = clamp(-dir.x, 0.0, 1.0);
    float top = ((1.0 - smoothstep(-.05, .75, .5 + .5 * p.y / h.y)) * .18 + .02) * strength;
    float inner = .10 * strength;
    float shoulder = (d / bevel + .45) / .26;
    float shade = (1.0 - smoothstep(-.19, -.024, d / bevel) * (up + .6*left + .3*right + .15*down) * inner * 2.2)
        * (1.0 - smoothstep(-.73, -.13, d / bevel) * left * inner * 2.0)
        * (1.0 - exp(-shoulder*shoulder) * (.9*right+.5*up+.4*left+.3*down) * inner * 1.5);
    glass *= pow(max(float3(0.0), (1.0 - float3(1.0, 1.0, .72) * top) * shade), float3(1.0/2.2));
    float rimW = max(pixel * 1.1, 1.0);
    float line = 1.0 - smoothstep(0.0, rimW * 1.6, abs(d + rimW * 1.8));
    float studio = right*right * exp(-p.y*p.y / 900.0) * .9 + down*down*.2 + left*left*.55;
    float aimed = dot(dir, normalize(float2(uPointer.x / uHalf.x, -1.0)));
    float glint = mix(studio, aimed*aimed * (aimed > 0.0 ? .90 : .55), .40 * pc);
    float fresnel = pow(clamp(1.0 - normal.z, 0.0, 1.0), 6.0);
    float edgeLight = line * .55 * glint + fresnel * .02 * right;
    float spread = clamp(1.8 * max(uHalf.x, uHalf.y) / uCssPx, 36.0, 180.0);
    float lamp = max(0.0, 1.0 - length(xy - uCenter - uPointer) / (spread * uCssPx));
    glass += strength * edgeLight;
    glass += float3(1.0, .92, .86) * smoothstep(.72, .98, depth) * down * .08 * strength;
    glass = mix(glass, float3(1.0), pc * mix(.30, .16, uInteraction.y) * lamp);
    float edgeShade = 1.0 - smoothstep(0.0, 8.0, abs(d));
    if (!button) glass *= 1.0 - (1.0 - uInteraction.y) * pc * edgeShade * .075;
    return half4(clamp(glass, 0.0, 1.0) * cover, cover);
}
"""

internal const val ClearLensShader = "const bool button = false;\n" + ClearOptics
internal const val ClearButtonShader = "const bool button = true;\n" + ClearOptics
