// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

// GlassLens paints two textures on the web. A RenderEffect has one child, so the track
// and the premultiplied labels occupy two rows of one small, local texture.
internal const val LensShader = OpticalFunctions + """
uniform float4 uTab;
uniform float uUnit;
uniform float uStride;
uniform float3 uPage;

float faceEdge(float x) {
  float a = abs(x) * 0.70710678;
  float t = 1.0 + a * (0.278393 + a * (0.230389 + a * (0.000972 + a * 0.078108)));
  float t2 = t * t;
  return 0.5 * (1.0 + sign(x) * (1.0 - 1.0 / (t2 * t2)));
}

float3 tabField(float2 p, float2 h) {
  float r = min(h.x, h.y);
  float2 v = p - clamp(p, r - h, h - r);
  float l = length(v);
  return float3(l > 1e-4 ? v / l : float2(0.0, -1.0), l - r);
}

float2 tabUv(float2 p) {
    return uCenter + p * uUnit;
}
float3 groundAt(float2 uv) {
    half4 layer = scene.eval(uv);
    return float3(layer.rgb) + uPage * (1.0 - float(layer.a));
}
float4 labelAt(float2 uv) {
    return float4(scene.eval(uv + float2(0.0, uStride)));
}

float3 tabSeen(float2 p, float2 h) {
  float3 f = tabField(p, h);
  if (f.z >= 0.0) return groundAt(tabUv(p));
  float within = -f.z;
  float size = 2.0 * min(h.x, h.y);
  float inner = min(60.0, 0.15 * size) * uTab.x * tabProfile(within, min(0.1 * size, 20.0) * uTab.x);
  float below = 9.0 * uTab.y * tabProfile(within + inner, 36.0);
  float3 ground = groundAt(tabUv(p + f.xy * (below * uTab.x - inner)));
  float material = 0.2 * size * uTab.x * tabProfile(within, 0.16 * size);
  float content = 17.5 * uTab.x * tabProfile(within + material, 11.2);
  float4 label = labelAt(tabUv((p - f.xy * (material + content)) / max(uTab.z, 1e-3)));
  label.rgb = min(label.rgb + label.a * uTab.w * 0.62 * max(ground - 0.06, 0.0), float3(label.a));
  return label.rgb + ground * (1.0 - label.a);
}

float3 tabLens(float2 p) {
  float2 h = uHalf / uUnit;
  float px = uDevicePx / uUnit;
  float3 f = tabField(p, h);
  float2 n = f.xy;
  float depth = max(-f.z, 0.0);
  float3 seen = tabSeen(p, h);
  if (depth < 14.0) {
    float2 way = float2x2(-0.258819, 0.965926, 0.965926, 0.258819) * n * (2.0 * min(h.x, h.y) * uTab.x / 57.0);
    float3 w1 = tabSeen(p + way, h);
    float3 c1 = tabSeen(p - way, h);
    float3 w2 = tabSeen(p + 2.0 * way, h);
    float3 c2 = tabSeen(p - 2.0 * way, h);
    float3 w3 = tabSeen(p + 3.0 * way, h);
    float3 c3 = tabSeen(p - 3.0 * way, h);
    float3 parted = float3(
      (w1.r + 2.0 * w2.r + 3.0 * w3.r) / 6.0,
      (3.0 * seen.g + 2.0 * (w1.g + c1.g) + w2.g + c2.g) / 9.0,
      (c1.b + 2.0 * c2.b + 3.0 * c3.b) / 6.0);
    seen = mix(seen, parted, (1.0 - depth / 14.0) * smoothstep(0.0, px, depth) * uTab.x);
  }
  return seen;
}

half4 main(float2 xy) {
    float2 p = (xy - uCenter) / uCssPx;
    float2 h = uHalf / uCssPx;
    if (abs(p.x) > h.x + 16.0 || abs(p.y) > h.y + 16.0) return half4(0.0);
    float px = 1.0 / uCssPx;
    float3 f = tabField(p, h);
    float2 n = f.xy;
    float d = f.z;
    float cover = faceCover(d, px);
    if (cover <= 0.0) {
        float sigma = mix(1.0, 3.0, uTab.x);
        float drop = tabField(p - float2(0.0, 8.0), h).z;
        float shade = 0.1 * uTab.x * (faceEdge((drop + 4.0) / sigma) - faceEdge(drop / sigma));
        return half4(0.0, 0.0, 0.0, shade);
    }
    float3 seen = tabLens((xy - uCenter) / uUnit);
    float depth = max(-d, 0.0);
    float weight = uTab.x * (1.0 - smoothstep(0.16, 0.4, depth / max(0.001, min(h.x, h.y))));
    if (weight > 0.0) {
        float3 lit = faceFinish(seen, n, d, px, uFaceLight, uFaceAim);
        lit *= 1.0 - min(faceLine(-d, px * 0.9, px) / max(cover, 1e-4), 1.0) * mix(0.16, 0.07 * (1.0 - abs(n.y)), uTab.w);
        seen = mix(seen, lit, weight);
    }
    return half4(clamp(seen, 0.0, 1.0) * cover, cover);
}
"""
