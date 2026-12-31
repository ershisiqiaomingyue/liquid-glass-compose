// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

// controls/glass/runtime.ts. The canvas is the control's own track and mark.
// Android RuntimeShader has no textureLod, so small mip footprints use a five-tap filter.
internal const val ControlShader = """
uniform shader scene;
uniform float2 pivot;
uniform float2 bounds;
uniform float scale;
uniform float2 warp;
uniform float4 lens;        // radius, bevel, refraction, channel split
uniform float4 frost;       // frost, blur at centre, blur at rim, top reflection
uniform float3 finish;      // inside shade, rim, caustic
uniform float3 dropShadow;        // opacity, softness, drop
uniform float3 page;
uniform float2 light;
uniform float2 lamp;

float sdf(float2 p) {
    float2 q = abs(p) - bounds + lens.x;
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - lens.x;
}
float elevation(float d) {
    float t = pow(clamp(-d / lens.y, 0.0, 1.0), 1.0 / 1.4);
    return sqrt(t * (2.0 - t));
}
float dimLight(float v) { return pow(clamp(v, 0.0, 1.0), 1.0 / 2.2); }
float3 atPixel(float2 xy) {
    half4 c = scene.eval(xy);
    return float3(c.rgb) + page * (1.0 - float(c.a));
}
float3 blurred(float2 xy, float lod) {
    float2 s = float2(0.55 * max(exp2(lod) - 1.0, 0.0), 0.0);
    float3 a = atPixel(xy);
    if (s.x < 0.2) return a;
    return a * 0.4 + (atPixel(xy + s) + atPixel(xy - s) + atPixel(xy + s.yx) + atPixel(xy - s.yx)) * .15;
}
half4 main(float2 xy) {
    float2 p = (xy - pivot) / (scale * float2(1.0 + warp.x, 1.0 - warp.x * .45));
    float d = sdf(p);
    half4 base = scene.eval(xy);
    float pixel = 1.0 / scale;
    float keep = 1.0;
    if (dropShadow.x > 0.0) {
        float a = 1.0 - smoothstep(-6.0, dropShadow.y, sdf(p - float2(0.0, dropShadow.z)));
        float b = 1.0 - smoothstep(-10.0, dropShadow.y * 1.5, sdf(p - float2(0.0, dropShadow.z * 1.6)));
        float fade = .08 + .92 * smoothstep(-.1, .9, p.y / bounds.y);
        keep = dimLight(1.0 - clamp((a+b) * dropShadow.x * fade * smoothstep(-4.0, 14.0, d), 0.0, .85));
    }
    half4 outside = half4(base.rgb * keep, base.a + (1.0 - base.a) * (1.0 - keep));
    if (d > pixel) return outside;
    float2 e = float2(1.25, 0.0);
    float dx = sdf(p + e);
    float dy = sdf(p + e.yx);
    float h = elevation(d);
    float3 n = normalize(float3(-(float2(elevation(dx), elevation(dy)) - h) * (42.0 / 1.25), 1.0));
    float depth = clamp(1.0 - h, 0.0, 1.0);
    float edge = 1.0 - smoothstep(0.0, lens.y * .35, -d);
    float2 slope = float2(dx, dy) - d;
    float2 dir = slope / max(length(slope), 1e-5);
    float2 bend = -dir * lens.z * pow(edge, 1.6) * scale;
    float2 where = pivot + (p + float2(warp.y, 0.0)) * scale + bend;
    float3 glass = mix(float3(1.0), float3(.913725, .921569, .937255), pow(depth, 1.6));
    if (frost.x < .999) {
        float lod = max(0.0, mix(frost.y, frost.z, pow(edge, 1.3)) + log2(scale / 2.27));
        float3 through = blurred(where, lod);
        if (edge > 0.001) {
            float2 split = bend * (lens.w * .35);
            through.r = blurred(where + split, lod).r;
            through.b = blurred(where - split, lod).b;
        }
        float2 q = p / bounds;
        float reflec = (1.0 - smoothstep(-.05, .75, q.y)) * (1.0 - .12*q.x) * frost.w * .6 + .02;
        through *= pow(clamp(1.0 - float3(1.0, 1.0, .72) * reflec, 0.0, 1.0), float3(1.0/2.2));
        glass = mix(through, glass, frost.x);
    }
    float top = max(-dir.y, 0.0);
    float bottom = max(dir.y, 0.0);
    float left = max(-dir.x, 0.0);
    float right = max(dir.x, 0.0);
    float r = d / lens.y;
    float shoulder = (r + .45) / .26;
    glass *= dimLight(1.0 - smoothstep(-.19, -.024, r) * (top + .6*left + .3*right + .15*bottom) * finish.x * 2.2);
    glass *= dimLight(1.0 - smoothstep(-.73, -.13, r) * left * finish.x * 2.0);
    glass *= dimLight(1.0 - exp(-shoulder*shoulder) * (.9*right+.5*top+.4*left+.3*bottom) * finish.x * 1.5);
    float facing = max(0.0, dot(dir, light));
    float away = max(0.0, -dot(dir, light));
    float lean = .4 * lamp.x;
    float3 warm = mix(float3(.82,.9,1.08), float3(1.2,.95,.78), 1.0 - smoothstep(-.5, .1, p.x / bounds.x));
    float3 rim = mix(float3(1.0), warm, bottom * .6);
    rim = mix(rim, float3(.12, .6, 1.2), mix(left, away, lean) * .85);
    float width = max(pixel * 1.1, 1.0);
    float line = 1.0 - smoothstep(0.0, width * 1.6, abs(d + width * 1.8));
    float shine = right*right * exp(-p.y*p.y / 900.0) * .9 + bottom*bottom*.2 + left*left*.55;
    float spark = mix(shine, .9*facing*facing + .55*away*away, lean);
    glass += rim * (line * spark * finish.y + pow(max(0.0, 1.0 - n.z), 6.0) * mix(right, facing, lean) * .02);
    glass += float3(1.0, .92, .86) * smoothstep(.72,.98,depth) * bottom * finish.z;
    glass = mix(glass, float3(1.0), lamp.y * max(0.0, 1.0-length(p)/max(bounds.x, bounds.y)));
    float mask = 1.0 - smoothstep(-pixel, pixel, d);
    return mix(outside, half4(clamp(glass, 0.0, 1.0),1.0), mask);
}
"""
