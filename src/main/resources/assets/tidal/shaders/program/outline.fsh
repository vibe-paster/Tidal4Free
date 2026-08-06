#version 150

#define TAU 6.28318530718

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

uniform float u_ShaderTime;
uniform vec2 u_Resolution;

uniform float u_Width;

uniform int u_FillMode;
uniform float u_FillAlpha;

uniform vec4 u_GradientColor;
uniform float u_GradientFactor;

uniform float u_FlowSpeed;
uniform float u_FlowFactor;

uniform float u_LiquidIntensity;
uniform float u_LiquidFactor;

uniform float u_OutlineAlpha;

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

// ═══════════════════════════════════════════════════════════════
//  CRATERS - cellular/worley-noise crater field with fbm octaves. Adapted from a ShaderToy
//  mainImage(out vec4, in vec2)/iTime/iResolution submission; only the 3D noise path is ported
//  since FRACTAL_STEPS=6 (a compile-time #define in the original, not exposed as a config here)
//  always takes that branch - the unused 2D overloads (random, random2, craters(vec2),
//  fbm(vec2)) are dead code in this configuration and dropped. The original hash function used
//  floatBitsToUint()-based bit manipulation (GLSL 3.30+); see cr_random3 below for why that's
//  swapped for a plain sine/fract/dot hash instead - this file is #version 150.
// ═══════════════════════════════════════════════════════════════

float cr_applyCurve(float x)
{
    return x * x;
}

vec3 cr_random3(vec3 p)
{
    // The original used floatBitsToUint()-based bit hashing, which needs GLSL 3.30 - this
    // file is #version 150 (GLSL 1.50/OpenGL 3.2), and unlike some desktop drivers, Apple's
    // OpenGL implementation enforces that strictly and refuses to compile the shader at all.
    // Swapped for a plain sine/fract/dot hash instead, the same pattern already used
    // elsewhere in this codebase's shaders (see gui_fill.fsh's t2_hash/t4_n21), which only
    // needs GLSL 1.10-level builtins.
    p = vec3(
        dot(p, vec3(127.1, 311.7, 74.7)),
        dot(p, vec3(269.5, 183.3, 246.1)),
        dot(p, vec3(113.5, 271.9, 124.6)));
    return -1.0 + 2.0 * fract(sin(p) * 43758.5453123);
}

float cr_craters(vec3 st)
{
    vec3 V = floor(st);
    vec3 vf = st - V;

    float min_d = 1.0;
    for (int px = -1; px <= 1; px++)
    {
        for (int py = -1; py <= 1; py++)
        {
            for (int pz = -1; pz <= 1; pz++)
            {
                vec3 neighbor = vec3(float(px) - 0.5, float(py) - 0.5, float(pz) - 0.5);
                vec3 nAt = abs(cr_random3(V + neighbor));
                neighbor += nAt;
                neighbor += 0.5;
                vec3 vd = vf - neighbor;
                float d = dot(vd, vd);
                if (d <= min_d)
                {
                    min_d = d;
                }
            }
        }
    }

    float x = 1.0 - sqrt(min_d);
    x = 0.85 - abs(x * (0.8 * x) - 0.5) * 2.0 + x * 0.23;
    return x;
}

float cr_fbm(vec3 v)
{
    float totalNoise = 0.0;
    float amplitude = 1.0;
    float maxPossibleValue = 0.0;

    for (int i = 0; i < 6; i++)
    {
        float n = cr_craters(v * 4.0);
        n = cr_applyCurve(n);

        totalNoise += n * amplitude;
        maxPossibleValue += amplitude;

        v *= 2.0;
        amplitude *= 0.5;
    }

    return totalNoise / maxPossibleValue;
}

vec3 renderCraters(vec2 fragCoord, float iTime, vec2 iResolution)
{
    vec3 v = vec3(fragCoord / min(iResolution.x, iResolution.y), iTime * 0.025);
    float n = cr_fbm(v);
    return vec3(n, n, n);
}

vec4 getFill(vec3 centerColor)
{
    if (u_FillMode == 1)
    {
        float time = u_ShaderTime / 5.0;
        float distance = sqrt(gl_FragCoord.x * gl_FragCoord.x + gl_FragCoord.y * gl_FragCoord.y) + time;
        distance = distance / u_GradientFactor;
        distance = ((sin(distance) + 1.0) / 2.0);
        float j = 1.0 - distance;
        float r = centerColor.r * distance + u_GradientColor.r * j;
        float g = centerColor.g * distance + u_GradientColor.g * j;
        float b = centerColor.b * distance + u_GradientColor.b * j;
        float a = u_FillAlpha * distance + u_GradientColor.a * j;
        return vec4(r, g, b, a);
    }

    if (u_FillMode == 2)
    {
        float time = u_ShaderTime / 500.0;
        vec2 uv = (2.0 * gl_FragCoord.xy - u_Resolution.xy) / min(u_Resolution.x, u_Resolution.y);
        for (float i = 1.0; i < u_FlowSpeed; i++)
        {
            uv.x += u_FlowFactor / i * cos(i * 2.5 * uv.y + time);
            uv.y += u_FlowFactor / i * cos(i * 1.5 * uv.x + time);
        }

        return vec4(centerColor.r / abs(sin(time - uv.y - uv.x)), centerColor.g / abs(sin(time - uv.y - uv.x)), centerColor.b / abs(sin(time - uv.y - uv.x)), u_FillAlpha);
    }

    if (u_FillMode == 3)
    {
        float time = u_ShaderTime / 1000.0;
        vec2 uv = gl_FragCoord.xy / u_Resolution.xy;
        vec2 p = mod(uv * TAU, TAU) - 250.0;

        vec2 i = vec2(p);
        float c = 1.0;
        float inten = u_LiquidIntensity / 1000.0;

        for (int n = 0; n < u_LiquidFactor; n++)
        {
            float t = time * (1.0 - (3.5 / float(n + 1)));
            i = p + vec2(cos(t - i.x) + sin(t + i.y), sin(t - i.y) + cos(t + i.x));
            c += 1.0 / length(vec2(p.x / (sin(i.x + t) / inten), p.y / (cos(i.y + t) / inten)));
        }

        c /= u_LiquidFactor;
        c = 1.17 - pow(c, 1.4);
        vec3 color = vec3(pow(abs(c), 8.0));
        color = clamp(color + centerColor, 0.0, 1.0);

        return vec4(color, u_FillAlpha);
    }

    if (u_FillMode == 4)
    {
        float zoom = 1; // < 1.0 = zoom out, > 1.0 = zoom in
        vec2 uv = (gl_FragCoord.xy / u_Resolution.xy - 0.5) * zoom + 0.5;
        float theta = uv.x * 3.14159;
        float phi = uv.y * 3.14159 * 0.5;

        vec3 dir = vec3(
            cos(phi) * cos(theta),
            sin(phi),
            cos(phi) * sin(theta)
        );

        float time = u_ShaderTime / 750.0;
        float rot = time * 0.2;
        mat2 rotMat = mat2(cos(rot), -sin(rot), sin(rot), cos(rot));
        dir.xz = rotMat * dir.xz;

        float dist = length(dir.xy);
        float angle = atan(dir.y, dir.x);
        float spiral = sin(dist * 10.0 - angle * 3.0 - time * 2.0);

        float hue = fract(dist * 2.0 - time * 0.3 + angle / 6.28318);
        vec3 rainbowColor = hsv2rgb(vec3(hue, 0.8, 1.0));

        float rings = sin(dist * 20.0 - time * 3.0);
        rings = pow(max(0.0, rings), 3.0);

        vec3 finalColor = rainbowColor * (spiral * 0.3 + 0.7);
        finalColor += vec3(1.0) * rings * 0.5;

        float glow = exp(-dist * 3.0);
        finalColor += vec3(1.0, 0.9, 1.0) * glow * 0.5;
        return vec4(finalColor, u_FillAlpha);
    }

    if (u_FillMode == 5)
    {
        float time = u_ShaderTime / 1000.0;
        vec3 col = renderCraters(gl_FragCoord.xy, time, u_Resolution);
        return vec4(col, u_FillAlpha);
    }

    return vec4(centerColor, u_FillAlpha);
}

vec3 getSobelColor(vec2 uv)
{
    for (int r = 1; r <= ceil(u_Width); ++r)
     {
        vec2 dx = vec2(oneTexel.x * float(r), 0.0);
        vec2 dy = vec2(0.0, oneTexel.y * float(r));

        vec4 s = texture(DiffuseSampler, uv - dx);
        if (s.a > 0.0) return s.rgb;
        s = texture(DiffuseSampler, uv + dx);
        if (s.a > 0.0) return s.rgb;
        s = texture(DiffuseSampler, uv - dy);
        if (s.a > 0.0) return s.rgb;
        s = texture(DiffuseSampler, uv + dy);
        if (s.a > 0.0) return s.rgb;

        vec2 od = vec2(dx.x, dy.y);
        s = texture(DiffuseSampler, uv + od);
        if (s.a > 0.0) return s.rgb;
        s = texture(DiffuseSampler, uv + vec2(od.x, -od.y));
        if (s.a > 0.0) return s.rgb;
        s = texture(DiffuseSampler, uv + vec2(-od.x,  od.y));
        if (s.a > 0.0) return s.rgb;
        s = texture(DiffuseSampler, uv - od);
        if (s.a > 0.0) return s.rgb;
    }

    return vec3(0.0);
}

void main()
{
    vec2 dx = vec2(oneTexel.x * u_Width, 0.0);
    vec2 dy = vec2(0.0, oneTexel.y * u_Width);

    vec4 center = texture(DiffuseSampler, texCoord);
    vec4 left = texture(DiffuseSampler, texCoord - dx);
    vec4 right = texture(DiffuseSampler, texCoord + dx);
    vec4 up = texture(DiffuseSampler, texCoord - dy);
    vec4 down = texture(DiffuseSampler, texCoord + dy);
    float e = abs(center.a - left.a) + abs(center.a - right.a) + abs(center.a - up.a) + abs(center.a - down.a);
    float edge = clamp(e, 0.0, 1.0);

    if (center.a > 0.0)
    {
        // NONE (ordinal 6) - no shader fill; leave whatever Chams already drew for this pixel
        // untouched (blend source alpha 0.0 == pure destination-passthrough) and let only the
        // sobel outline below draw on top of it.
        fragColor = (u_FillMode == 6) ? vec4(0.0) : getFill(center.rgb);
        return;
    }

    if (edge > 0.0)
    {
        vec3 outlineRGB;
        if (u_FillMode == 4)
        {
            outlineRGB = vec3(getFill(center.rgb));
        }
        else
        {
            outlineRGB = getSobelColor(texCoord);
        }

        fragColor = vec4(outlineRGB, edge * u_OutlineAlpha);
    } else
    {
        fragColor = vec4(0.0);
    }
}
