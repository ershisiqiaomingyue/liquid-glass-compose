// Optics ported from bilalgursen/liquid-glass (64e81488), MIT.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

// Evaluate a smooth union of the anchor and the panel. In particular, no rectangular
// container background is drawn in the gap, including while the two shapes split.
internal const val PopupShader = OpticalFunctions + FieldFunctions + """
uniform float4 anchor;
uniform float4 joint;
uniform float3 tone;
uniform float4 tint;
uniform float4 uFace;
uniform float2 offset;
uniform float2 viewport;

float distanceToPanel(float2 p) {
    float d = squircle(p - uCenter, uHalf, joint.x, 1.0);
    if (joint.y < 0.05) return d;
    float a = roundRect(p - anchor.xy, anchor.zw, min(anchor.z, anchor.w));
    float neck = 1.0 - smoothstep(0.0, max(joint.z, 0.01), abs(p.x - anchor.x));
    return melt(a, d, max(0.01, joint.y * neck));
}

half4 main(float2 xy) {
    float2 p = (xy - offset) / uCssPx;
    float d = distanceToPanel(p);
    float px = 1.0 / uCssPx;
    float cover = faceCover(d, px) * joint.w;
    // The transient window is finite. Fade the shadow before it meets the
    // window boundary, including the side which overlaps a growing trigger.
    float2 room = min(p, viewport - p);
    float fade = smoothstep(0.0, 6.0, min(room.x, room.y));
    float shadow = 0.15 * exp(-max(0.0, d) * 0.30) * joint.w * fade;
    if (cover <= 0.0) return half4(0.0, 0.0, 0.0, shadow);
    float2 e = float2(0.5, 0.0);
    float2 n = normalize(float2(
        distanceToPanel(p + e) - distanceToPanel(p - e),
        distanceToPanel(p + e.yx) - distanceToPanel(p - e.yx)
    ) + float2(1e-6));
    float h = min(uHalf.x, uHalf.y);
    float pull = min(h, 60.0) * tabProfile(max(-d, 0.0), min(20.0, h * 0.5));
    half4 sampleColor = scene.eval(xy - n * pull * uCssPx);
    float3 back = float3(sampleColor.rgb) + tone * (1.0 - float(sampleColor.a));
    float luma = faceLuma(back);
    float3 glass = float3(uFace.x + luma * (uFace.y - uFace.z * luma)) + (back - luma) * uFace.w;
    float3 color = mix(glass, tint.rgb, tint.a);
    float3 lit = faceFinish(clamp(color, 0.0, 1.0), n, d, px, uFaceLight, uFaceAim);
    return half4(lit * cover, cover + shadow * (1.0 - cover));
}
"""
