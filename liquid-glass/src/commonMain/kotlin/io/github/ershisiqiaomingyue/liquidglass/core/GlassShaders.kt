// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

/** The same program is compiled by Android's RuntimeShader and desktop Skia. Coordinates
 * are local to a single control. The host supplies premultiplied pixels, never a screen readback.
 */
internal const val OpticalFunctions = """
uniform shader scene;
uniform float2 uCenter;
uniform float2 uHalf;
uniform float uCssPx;
uniform float2 uLightDir;
uniform float uFaceAim;
uniform float2 uFaceLight;
const float uDevicePx = 1.0;

float tabProfile(float within, float band) {
  float t = clamp(within / max(band, 1e-4), 0.0, 1.0);
  return 1.0 - sqrt(t * (2.0 - t));
}

float faceCover(float d, float px) {
  return 1.0 - smoothstep(-0.8 * px, 0.8 * px, d);
}

float faceLine(float d, float width, float px) {
  float line = 7.0 * (faceCover(d - width * 0.173, px) + faceCover(d - width * 0.827, px)) + 16.0 * faceCover(d - width * 0.5, px);
  return max(line / 30.0 - faceCover(d, px), 0.0);
}

float faceLuma(float3 c) { return dot(c, float3(0.2126, 0.7152, 0.0722)); }

float3 faceFinish(float3 seen, float2 n, float d, float px, float2 light, float follow) {
  if (d <= -18.0 || follow < 0.0) return seen;
  float depth = max(-d, 0.0);
  float2 from = normalize(mix(float2(0.0, -1.0), uLightDir, follow) + float2(1e-4, 0.0));
  float facing = follow > 0.0 ? dot(n, from) : -n.y;
  float flank = 1.0 - abs(facing);
  float bump = depth < 7.0 ? smoothstep(0.0, 7.0, depth) : 1.0 - smoothstep(7.0, 18.0, depth);
  seen *= 1.0 - 0.019 * (max(facing, 0.0) * bump + flank * (1.0 - smoothstep(5.0, 17.0, depth)));
  float shine = abs(facing * facing * facing);
  shine *= mix(1.0, facing > 0.0 ? 2.8 : 0.6, follow);
  seen += (1.0 - seen) * light.y * shine * max(1.0 - depth / 6.0, 0.0);
  return min(seen + light.x * shine * faceLine(-d, 1.02, px) / max(faceCover(d, px), 1e-4), float3(1.0));
}
"""

internal const val FieldFunctions = """
float roundRect(float2 p, float2 b, float r) {
  float2 q = abs(p) - b + r;
  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

float2 squircleTurn(float s, float psi) {
  float from = 1.5707963 - 0.7853982 * s;
  if (s < 1e-3 || psi <= from) return float2(1.0, 0.0);
  float span = 1.5707963 + atan(s) - from;
  float root = sqrt(1.0 + s * s);
  float m1 = s * root * span;
  float k1 = s * s * (-0.76417 + s * (0.00658 + s * (1.63745 - 0.77474 * s)));
  float k2 = s * s * (0.29963 + s * (-0.15395 + s * (0.60184 + 0.57503 * s)));
  float u = clamp((psi - from) / span, 0.0, 1.0);
  float v = 1.0 - u;
  float bump = u * u * v * v;
  float bumps = 2.0 * u * v * v - 2.0 * u * u * v;
  float at = 1.0 + u * u * ((3.0 - 2.0 * u) * (root - 1.0) + (u - 1.0) * m1) + k1 * bump + k2 * bump * u;
  float slope = u * (6.0 * v * (root - 1.0) + (3.0 * u - 2.0) * m1) + k1 * bumps + k2 * (bumps * u + bump);
  return float2(at, slope / span);
}

float squircle(float2 p, float2 b, float r, float much) {
  r = min(r, min(b.x, b.y));
  float2 q = abs(p) - b + r;
  float edge = max(q.x, q.y) - r;
  if (r < 1e-3) return edge;
  float2 s = clamp(b / r - 1.0, 0.0, 0.8125 * much);
  float span = length(q);
  if (span < 1e-4 || q.y < -s.y * q.x || q.x < -s.x * q.y) return edge;
  float phi = atan(q.y, q.x);
  bool top = phi > 0.7853982;
  float2 turn = squircleTurn(top ? s.x : s.y, top ? phi : 1.5707963 - phi);
  float slope = turn.y / turn.x;
  return max((span - r * turn.x) * inversesqrt(1.0 + slope * slope), edge);
}

float melt(float a, float b, float k) {
  float h = clamp(0.5 + 0.5 * (a - b) / k, 0.0, 1.0);
  return mix(a, b, h) - k * h * (1.0 - h);
}
"""

private const val SurfaceFunctions = """
uniform float4 uCorners;
uniform float4 uFace;
uniform float4 uFaceBend;
uniform float4 uFaceTint;
uniform float uTinted;
uniform float4 uProfile; // smoothing, clear split, liquid mode, px to frost
uniform float2 uGlow; // strength, radius
uniform float2 uPointer;
uniform float2 uRoom;
uniform float3 uPage;
uniform float uRim;
uniform float uEdgeLight;

float field(float2 p) {
    float r = p.x < 0.0 ? (p.y < 0.0 ? uCorners.x : uCorners.w)
                        : (p.y < 0.0 ? uCorners.y : uCorners.z);
    if (uProfile.x > 0.0) return squircle(p, uHalf, r, uProfile.x);
    return roundRect(p, uHalf, r);
}

// The gaussian stage precedes this pass. Clamp within the local padded layer to keep
// out-of-bounds transparent pixels from tinting the corners black.
float3 picture(float2 p) {
    half4 s = scene.eval(clamp(p, float2(0.5), uRoom - 0.5));
    return float3(s.rgb) + uPage * (1.0 - float(s.a));
}

float3 faceGlass(float3 frost, float2 local, float2 n, float d) {
  float px = uDevicePx / uCssPx;
  float dist = d / uCssPx;
  float within = max(-dist, 0.0);
  float halfMin = min(uHalf.x, uHalf.y) / uCssPx;
  float luma = faceLuma(frost);
  float most = max(max(frost.r, frost.g), frost.b);
  float chroma = most - min(min(frost.r, frost.g), frost.b);
  float saturation = uFace.w * (1.0 - 0.38 * smoothstep(0.12, 0.72, chroma));
  float3 seen = uFace.x > 0.0 ? clamp(float3(uFace.x + luma * (uFace.y - uFace.z * luma)) + (frost - luma) * saturation, 0.0, 1.0) : frost;
  if (within < 1.0 && uFace.x > 0.0 && uFaceAim >= 0.0) {
    float outer = max(16.0, halfMin * 0.5) * tabProfile(within, max(16.0, halfMin * 0.4));
    seen = mix(seen, picture(uCenter + local + n * outer * uCssPx), 0.6 * (1.0 - within));
  }
  if (uFaceTint.a > 0.0) {
    float dye = mix(0.75 + 0.5 * faceLuma(seen), 1.0, uTinted);
    seen = mix(seen, clamp(uFaceTint.rgb * dye, 0.0, 1.0), uFaceTint.a);
  }
  float3 lit = faceFinish(seen, n, dist, px, uFaceLight, uFaceAim);
  bool crisp = uProfile.w <= 0.0;
  float reach = min(crisp ? 5.0 : 12.0, 0.6 * halfMin);
  if (within < reach && uFaceAim >= 0.0) {
    float wash = 1.0 - within / reach;
    float2 edge = uCenter + local - n * d;
    float2 ray = n * 60.0 * uCssPx;
    float3 nearby;
    if (crisp) {
      float2 side = float2(-ray.y, ray.x) * 0.1;
      nearby = 0.24 * picture(edge + ray * 0.24 - side) + 0.22 * picture(edge + ray * 0.4 + side) + 0.2 * picture(edge + ray * 0.57) + 0.18 * picture(edge + ray * 0.76 - side) + 0.16 * picture(edge + ray * 0.98 + side);
    } else {
      float3 farColor = picture(edge + ray);
      nearby = max(0.42 * picture(edge + ray * 0.33) + 0.34 * picture(edge + ray * 0.66) + 0.24 * farColor, 0.62 * farColor);
    }
    float hue = max(max(nearby.r, nearby.g), nearby.b) - min(min(nearby.r, nearby.g), nearby.b);
    if (hue > 0.008) {
      float3 delta = max(nearby - picture(edge), float3(0.0));
      float peak = max(max(delta.r, delta.g), delta.b);
      if (peak > 0.0) {
        float bevel = faceLine(-dist, 1.2, px) / max(faceCover(dist, px), 1e-4);
        float2 off = (local - n * d - float2(0.0)) / uHalf;
        float glint = 1.0 - smoothstep(0.0, 0.75, abs(dot(off, float2(-n.y, n.x))));
        lit += (1.0 - lit) * delta * (crisp ? 0.55 : inversesqrt(0.05 + peak)) * smoothstep(0.008, 0.075, hue) * (0.3 * wash * wash + (0.66 + 0.2 * glint) * bevel);
      }
    }
  }
  return lit;
}

half4 main(float2 xy) {
    float2 p = xy - uCenter;
    float d = field(p);
    if (d > 1.0) return half4(0.0);
    float t = max(-d, 0.0);
    float h = max(min(uHalf.x, uHalf.y), 0.5);
    float band = clamp(uFaceBend.x * uCssPx, min(uCssPx, h), h);
    float2 n = float2(0.0, -1.0);
    if (t < max(18.0 * uCssPx, band) || uProfile.z > 0.0) {
        float2 e = float2(0.5 * uCssPx, 0.0);
        n = normalize(float2(field(p + e.xy) - field(p - e.xy),
                             field(p + e.yx) - field(p - e.yx)) + float2(1e-6));
    }
    float pull = h * uFaceBend.y * tabProfile(t, band);
    float2 bend = -n * pull;
    float split = uProfile.y * pull / max(h * uFaceBend.y, 1e-3);
    if (uProfile.z > 1.5) {
        // Radial card bend: a short, steep roll from the rim, in host-relative units.
        float ratio = clamp(1.0 - abs(d) / (0.7 * h), 0.0, 1.0);
        bend = -p / max(length(p), 1e-4) * uHalf * pow(ratio, 12.0) * uFaceBend.y;
        split = 0.0;
    } else if (uProfile.z > 0.5) {
        float edge = 1.0 - smoothstep(0.0, band, t);
        float x = pow(clamp(t / band, 0.0, 1.0), 1.0 / 1.4);
        float elevation = sqrt(x * (2.0 - x));
        bend = -n * (h * uFaceBend.y * pow(edge, 1.3)) - p * (1.0 - 1.0 / (1.0 + uFaceBend.w * elevation));
        split = uProfile.y * edge * 0.35;
    }
    float3 frost = picture(xy + bend);
    if (split > 0.001) {
        frost.r = picture(xy + bend * (1.0 - split)).r;
        frost.b = picture(xy + bend * (1.0 + split)).b;
    }
    float3 lit = faceGlass(frost * (1.0 - uFaceBend.z), p, n, d);
    // Optional light sources are evaluated only on the face. The backdrop stays untouched.
    if (uRim > 0.0) {
        float facing = dot(n, normalize(float2(-0.54, -0.84)));
        float s = t / uCssPx;
        float rim = (0.035 + 0.24 * pow(abs(facing), 3.0)) * exp(-s * 1.55);
        float2 loc = p / max(uHalf, float2(0.5));
        float falloff = clamp(0.47 - 0.35 * loc.y - 0.18 * loc.x, 0.0, 1.0);
        lit += uRim * (1.0 - lit) * (rim + 0.044 * falloff * falloff);
        if (uEdgeLight != 0.0) {
            float2 ray = (p + bend) / max(uHalf, float2(0.5));
            float2 a = (ray - float2(-0.95, -0.77)) * float2(1.1, 1.55);
            float2 b = (ray - float2(0.86, 0.91)) * float2(1.6, 1.24);
            float spec = pow(abs(dot(n, float2(-0.63, -0.7766))), 4.0);
            float3 cool = float3(0.48, 0.76, 1.0);
            float3 warm = float3(0.86, 0.65, 1.0);
            float3 wash = exp(-dot(a,a)) * cool + exp(-dot(b,b)) * warm;
            float3 edge = mix(warm, cool, 0.5 + 0.5 * facing);
            float3 gleam = edge * spec * (0.48 * exp(-s * 0.46) + 0.14 * exp(-s * 0.09));
            if (uEdgeLight > 0.0) {
                lit += (1.0 - lit) * (wash * 0.22 + gleam);
            } else {
                lit *= 1.0 - (1.0 - wash) * 0.05;
                lit = mix(lit, edge, 0.16 * max(wash.r, wash.b) + 0.55 * gleam.b);
            }
        }
    }
    if (uGlow.x > 0.0) {
        float2 delta = (p - uPointer) / max(1.0, uGlow.y);
        float glow = uGlow.x * exp(-dot(delta, delta));
        float luma = max(faceLuma(lit), 0.0001);
        lit *= pow(luma, 1.0 / (1.0 + glow)) / luma;
    }
    float cover = faceCover(d, 1.0);
    return half4(clamp(lit, 0.0, 1.0) * cover, cover);
}
"""

internal const val SurfaceShader = OpticalFunctions + FieldFunctions + SurfaceFunctions
