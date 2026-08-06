#version 150

#define TAU 6.28318530718

in vec4 vertexColor;

uniform vec4 ColorModulator;

uniform float u_ShaderTime;
uniform vec2 u_Resolution;

uniform int u_FillMode;
uniform float u_FillAlpha;

uniform vec4 u_GradientColor;
uniform float u_GradientFactor;

uniform float u_FlowSpeed;
uniform float u_FlowFactor;

uniform float u_LiquidIntensity;
uniform float u_LiquidFactor;

out vec4 fragColor;

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

// ═══════════════════════════════════════════════════════════════
//  NEBULA - "Galaxy Trip" by Xavier Benech (CC BY-NC-SA 3.0), adapted from ShaderToy's
//  mainImage(out vec4, in vec2)/iTime/iResolution/iMouse convention into this file's
//  gl_FragCoord/u_ShaderTime/u_Resolution uniforms. All top-level names prefixed t2_ to avoid
//  colliding with anything else in this file. The iMouse-drag camera override is dropped (this
//  fills a static GUI quad, not an interactive canvas) - the camera always uses the animated,
//  time-driven orbit.
// ═══════════════════════════════════════════════════════════════

const int T2_PASS_COUNT = 4;
const float t2_fBrightness = 2.5;
const float t2_fSteps = 121.0;
const float t2_fParticleSize = 0.015;
const float t2_fMinDist = 0.8;
const float t2_fMaxDist = 5.0;
const float t2_fRepeatMin = 1.0;
const float t2_fRepeatMax = 2.0;
const float t2_fDepthFade = 0.8;
const mat2 t2_m = mat2(0.80, 0.60, -0.60, 0.80);

float t2_random(float x)
{
    return fract(sin(x * 123.456) * 23.4567 + sin(x * 345.678) * 45.6789 + sin(x * 456.789) * 56.789);
}

vec3 t2_particleColour(const in vec3 vParticlePos, const in float fParticleSize, const in vec3 vRayDir, const in float fParticleLength)
{
    vec2 vNormDir = normalize(vRayDir.xy);
    float d1 = dot(vParticlePos.xy, vNormDir.xy) / length(vRayDir.xy);
    vec3 vClosest2d = vRayDir * d1;

    vec3 vClampedPos = vParticlePos;
    vClampedPos.z = clamp(vClosest2d.z, vParticlePos.z - fParticleLength, vParticlePos.z + fParticleLength);

    float d = dot(vClampedPos, vRayDir);
    vec3 vClosestPos = vRayDir * d;
    vec3 vDeltaPos = vClampedPos - vClosestPos;

    float fClosestDist = length(vDeltaPos) / fParticleSize;
    float fShade = clamp(1.0 - fClosestDist, 0.0, 1.0);

    if (d < 3.0)
    {
        fClosestDist = max(abs(vDeltaPos.x), abs(vDeltaPos.y)) / fParticleSize;
        float f = clamp(1.0 - 0.8 * fClosestDist, 0.0, 1.0);
        fShade += f * f * f * f;
        fShade *= fShade;
    }

    fShade = fShade * exp2(-d * t2_fDepthFade) * t2_fBrightness;
    return vec3(fShade);
}

vec3 t2_particlePos(const in vec3 vRayDir, const in float fZPos, const in float fSeed)
{
    float fAngle = atan(vRayDir.x, vRayDir.y);
    float fAngleFraction = fract(fAngle / (3.14 * 2.0));

    float fSegment = floor(fAngleFraction * t2_fSteps + fSeed) + 0.5 - fSeed;
    float fParticleAngle = fSegment / t2_fSteps * (3.14 * 2.0);

    float fSegmentPos = fSegment / t2_fSteps;
    float fRadius = t2_fMinDist + t2_random(fSegmentPos + fSeed) * (t2_fMaxDist - t2_fMinDist);

    float tunnelZ = vRayDir.z / length(vRayDir.xy / fRadius);
    tunnelZ += fZPos;

    float fRepeat = t2_fRepeatMin + t2_random(fSegmentPos + 0.1 + fSeed) * (t2_fRepeatMax - t2_fRepeatMin);
    float fParticleZ = (ceil(tunnelZ / fRepeat) - 0.5) * fRepeat - fZPos;

    return vec3(sin(fParticleAngle) * fRadius, cos(fParticleAngle) * fRadius, fParticleZ);
}

vec3 t2_starfield(const in vec3 vRayDir, const in float fZPos, const in float fSeed, const in float fParticleLength)
{
    vec3 vParticlePos = t2_particlePos(vRayDir, fZPos, fSeed);
    return t2_particleColour(vParticlePos, t2_fParticleSize, vRayDir, fParticleLength);
}

vec3 t2_rotateX(const in vec3 vPos, const in float fAngle)
{
    float s = sin(fAngle), c = cos(fAngle);
    return vec3(vPos.x, c * vPos.y + s * vPos.z, -s * vPos.y + c * vPos.z);
}

vec3 t2_rotateY(const in vec3 vPos, const in float fAngle)
{
    float s = sin(fAngle), c = cos(fAngle);
    return vec3(c * vPos.x + s * vPos.z, vPos.y, -s * vPos.x + c * vPos.z);
}

vec3 t2_rotateZ(const in vec3 vPos, const in float fAngle)
{
    float s = sin(fAngle), c = cos(fAngle);
    return vec3(c * vPos.x + s * vPos.y, -s * vPos.x + c * vPos.y, vPos.z);
}

vec2 t2_hash(vec2 p)
{
    p = vec2(dot(p, vec2(127.1, 311.7)), dot(p, vec2(269.5, 183.3)));
    return -1.0 + 2.0 * fract(sin(p) * 43758.5453123);
}

float t2_noise(in vec2 p)
{
    const float K1 = 0.366025404;
    const float K2 = 0.211324865;

    vec2 i = floor(p + (p.x + p.y) * K1);
    vec2 a = p - i + (i.x + i.y) * K2;
    vec2 o = (a.x > a.y) ? vec2(1.0, 0.0) : vec2(0.0, 1.0);
    vec2 b = a - o + K2;
    vec2 c = a - 1.0 + 2.0 * K2;

    vec3 h = max(0.5 - vec3(dot(a, a), dot(b, b), dot(c, c)), 0.0);
    vec3 n = h * h * h * h * vec3(dot(a, t2_hash(i + 0.0)), dot(b, t2_hash(i + o)), dot(c, t2_hash(i + 1.0)));

    return dot(n, vec3(70.0));
}

float t2_fbm4(in vec2 p)
{
    float f = 0.0;
    f += 0.5000 * t2_noise(p); p = t2_m * p * 2.02;
    f += 0.2500 * t2_noise(p); p = t2_m * p * 2.03;
    f += 0.1250 * t2_noise(p); p = t2_m * p * 2.01;
    f += 0.0625 * t2_noise(p);
    return f;
}

float t2_marble(in vec2 p)
{
    return cos(p.x + t2_fbm4(p));
}

float t2_dowarp(in vec2 q, out vec2 a, out vec2 b)
{
    float ang = 1.2345 * sin(33.33);
    mat2 m1 = mat2(cos(ang), -sin(ang), sin(ang), cos(ang));
    ang = 0.2345 * sin(66.66);
    mat2 m2 = mat2(cos(ang), -sin(ang), sin(ang), cos(ang));

    a = vec2(t2_marble(m1 * q), t2_marble(m2 * q + vec2(1.12, 0.654)));

    ang = 0.543 * cos(13.33);
    m1 = mat2(cos(ang), -sin(ang), sin(ang), cos(ang));
    ang = 1.128 * cos(53.33);
    m2 = mat2(cos(ang), -sin(ang), sin(ang), cos(ang));

    b = vec2(t2_marble(m2 * (q + a)), t2_marble(m1 * (q + a)));

    return t2_marble(q + b + vec2(0.32, 1.654));
}

vec3 renderNebula(vec2 fragCoord, float iTime, vec2 iResolution)
{
    vec2 uv = fragCoord.xy / iResolution.xy;
    vec2 q = 2.0 * uv - 1.0;
    q.y *= iResolution.y / iResolution.x;

    vec3 rd = normalize(vec3(q.x, q.y, 1.0));
    vec3 euler = vec3(
        sin(iTime * 0.2) * 0.625,
        cos(iTime * 0.1) * 0.625,
        iTime * 0.1 + sin(iTime * 0.3) * 0.5);

    rd = t2_rotateX(rd, euler.x);
    rd = t2_rotateY(rd, euler.y);
    rd = t2_rotateZ(rd, euler.z);

    float pi = 3.141592654;
    q.x = 0.5 + atan(rd.z, rd.x) / (2.0 * pi);
    q.y = 0.5 - asin(rd.y) / pi + 0.512 + 0.001 * iTime;
    q *= 2.34;

    vec2 wa = vec2(0.0);
    vec2 wb = vec2(0.0);
    float f = t2_dowarp(q, wa, wb);
    f = 0.5 + 0.5 * f;

    float wc = f;
    vec3 col = vec3(wc, wc * wc, wc * wc * wc);
    wc = abs(wa.x);
    col -= vec3(wc * wc, wc, wc * wc * wc);
    wc = abs(wb.x);
    col += vec3(wc * wc * wc, wc * wc, wc);
    col *= 0.7;
    col.x = pow(col.x, 2.18);
    col.z = pow(col.z, 1.88);
    col = smoothstep(0.0, 1.0, col);
    col = 0.5 - (1.4 * col - 0.7) * (1.4 * col - 0.7);
    col = 0.75 * sqrt(col);
    col *= 1.0 - 0.5 * t2_fbm4(8.0 * q);
    col = clamp(col, 0.0, 1.0);

    float fZPos = 5.0;
    float fParticleLength = 0.0;
    float fSeed = 0.0;

    vec3 vResult = vec3(0.0);
    vec3 red = vec3(0.7, 0.4, 0.3);
    vec3 blue = vec3(0.3, 0.4, 0.7);
    float ti = 1.0 / float(T2_PASS_COUNT - 1);
    float t = 0.0;
    for (int i = 0; i < T2_PASS_COUNT; i++)
    {
        vec3 tint = mix(red, blue, t);
        vResult += 1.1 * tint * t2_starfield(rd, fZPos, fSeed, fParticleLength);
        t += ti;
        fSeed += 1.234;
        rd = t2_rotateX(rd, 0.25 * euler.x);
    }

    col += sqrt(vResult);

    vec2 r = -1.0 + 2.0 * uv;
    float vb = max(abs(r.x), abs(r.y));
    col *= (0.15 + 0.85 * (1.0 - exp(-(1.0 - vb) * 30.0)));

    return col;
}

// ═══════════════════════════════════════════════════════════════
//  TUNNEL - raymarched dot-noise tunnel, adapted from a ShaderToy mainImage(out vec4,in vec2)
//  submission using Xor's Dot Noise (https://www.shadertoy.com/view/wfsyRX) and an ACES tonemap
//  (https://www.shadertoy.com/view/Xc3yzM). The original relies on WebGL's mandated
//  zero-initialization of uninitialized locals (a browser security requirement); desktop GL
//  drivers make no such guarantee, so every local that was implicitly relying on that (the loop
//  counter and the raymarch accumulators) is explicitly initialized here instead - same math,
//  just not undefined behaviour off-browser.
// ═══════════════════════════════════════════════════════════════

vec2 t1_rot(vec2 v, float t)
{
    float s = sin(t), c = cos(t);
    return mat2(c, -s, s, c) * v;
}

vec3 t1_aces(vec3 c)
{
    mat3 m1 = mat3(0.59719, 0.07600, 0.02840, 0.35458, 0.90834, 0.13383, 0.04823, 0.01566, 0.83777);
    mat3 m2 = mat3(1.60475, -0.10208, -0.00327, -0.53108, 1.10813, -0.07276, -0.07367, -0.00605, 1.07602);
    vec3 v = m1 * c;
    vec3 aa = v * (v + 0.0245786) - 0.000090537;
    vec3 bb = v * (0.983729 * v + 0.4329510) + 0.238081;
    return m2 * (aa / bb);
}

float t1_noise(vec3 p)
{
    const float PHI = 1.618033988;
    const mat3 GOLD = mat3(
        -0.571464913, +0.814921382, +0.096597072,
        -0.278044873, -0.303026659, +0.911518454,
        +0.772087367, +0.494042493, +0.399753815);
    return dot(cos(GOLD * p), sin(PHI * p * GOLD));
}

vec3 renderTunnel(vec2 fragCoord, float iTime, vec2 iResolution)
{
    const int AA = 2;
    vec3 color = vec3(0.0);

    for (int m = 0; m < AA; m++)
    for (int n = 0; n < AA; n++)
    {
        vec2 off = (vec2(float(m), float(n)) + 0.5) / float(AA) - 0.5;
        vec2 u = fragCoord + off;
        float t = iTime;

        vec3 p = vec3(0.0, 0.0, -1.0 - 0.5 * sin(t * 0.1));
        vec3 d = normalize(vec3(2.0 * u - iResolution.xy, iResolution.y));
        vec3 l = vec3(0.0);

        for (float i = 0.0; i < 10.0; i++)
        {
            vec3 b = p;
            b.xy = t1_rot(sin(b.xy * 0.25), t * 0.5 + b.z * 2.0);
            float s = 0.001 + abs(t1_noise(b * 20.0) / 20.0 - t1_noise(b)) * 0.7;
            s += abs(p.y * 0.2 + sin(p.z * 2.0 + (abs(p.x) * 0.5))) * 0.5;
            p += d * s;
            l += (1.0 + 1.5 * sin(i + length(p.xy * 0.1) + 2.0 + vec3(3.0, 1.5, 0.5))) / s;
        }

        color += t1_aces(l * l / 5e2);
    }

    return color / float(AA * AA);
}

// ═══════════════════════════════════════════════════════════════
//  ORB - raymarched noise-plane tunnel with a wandering light source, adapted from a heavily
//  golfed ShaderToy submission (comma-operator for-loop clauses, several locals declared
//  without an initializer - `float d,a,e,i,s,t=T;` - relying on WebGL's mandated
//  zero-initialization). Rewritten with explicit blocks/initializers for the same reason as
//  the TUNNEL shader above: desktop GL drivers don't give that guarantee. Same iteration order
//  and arithmetic, just spelled out instead of chained through the for-loop clauses.
// ═══════════════════════════════════════════════════════════════

float t3_orbDist(vec3 p, float time)
{
    float t = time * 4.0;
    return length(p - vec3(
            sin(sin(t * 0.2) + t * 0.4) * 6.0,
            1.0 + sin(sin(t * 0.5) + t * 0.2) * 4.0,
            12.0 + time + cos(t * 0.3) * 8.0));
}

// tanh() itself is GLSL 1.30+ and, per the floatBitsToUint() lesson above, not something to
// assume is present just because 150 > 130 - implemented manually with only exp() (guaranteed
// present since GLSL 1.10) instead. Uses the exp(-2|x|)-based form rather than the textbook
// (exp(2x)-1)/(exp(2x)+1) specifically to avoid exp() overflowing to infinity for large
// positive x - o here is an unbounded brightness accumulator, so x can get large.
vec4 t3_tanh(vec4 x)
{
    vec4 e = exp(-2.0 * abs(x));
    return sign(x) * (1.0 - e) / (1.0 + e);
}

vec3 renderOrb(vec2 fragCoord, float iTime, vec2 iResolution)
{
    vec4 o = vec4(0.0);
    float d = 0.0;
    float e = 0.0;
    float s = 0.0;
    float t = iTime;

    vec2 u = fragCoord;
    u = (u + u - iResolution.xy) / iResolution.y;
    u += vec2(cos(t * 0.1) * 0.3, cos(t * 0.3) * 0.1);

    for (float i = 0.0; i < 128.0; i += 1.0)
    {
        vec3 p = vec3(u * d, d + t);
        e = t3_orbDist(p, iTime) - 0.1;
        p.xy *= mat2(cos(0.1 * t + p.z / 8.0 + vec4(0.0, 33.0, 11.0, 0.0)));
        s = 4.0 - abs(p.y);

        for (float a = 0.8; a < 32.0; a += a)
        {
            p += cos(0.7 * t + p.yzx) * 0.2;
            s -= abs(dot(sin(0.1 * t + p * a), vec3(0.6) + p - p)) / a;
        }

        e = max(0.5 * e, 0.01);
        s = min(0.03 + 0.2 * abs(s), e);
        d += s;
        o += 1.0 / (s + e * 3.0);
    }

    o = t3_tanh(o / 1e1);
    return o.rgb;
}

// ═══════════════════════════════════════════════════════════════
//  NETWORK - "The Universe Within" by Martijn Steinrucken / BigWings (CC BY-NC-SA 3.0),
//  adapted the same way as NEBULA/TUNNEL above. Two things dropped from the original: the
//  iChannel0 audio-FFT glow term (no audio texture exists here to sample, and with silence its
//  contribution is 0 anyway) and the iMouse-driven parallax offset (a static GUI quad has no
//  meaningful drag target - M is simply always (0,0), so every `- M*z` term it fed into just
//  drops out).
// ═══════════════════════════════════════════════════════════════

float t4_n21(vec2 p)
{
    vec3 a = fract(vec3(p.xyx) * vec3(213.897, 653.453, 253.098));
    a += dot(a, a.yzx + 79.76);
    return fract((a.x + a.y) * a.z);
}

vec2 t4_getPos(vec2 id, vec2 offs, float t)
{
    float n = t4_n21(id + offs);
    float n1 = fract(n * 10.0);
    float n2 = fract(n * 100.0);
    float a = t + n;
    return offs + vec2(sin(a * n1), cos(a * n2)) * 0.4;
}

float t4_dfLine(vec2 a, vec2 b, vec2 p)
{
    vec2 pa = p - a, ba = b - a;
    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
    return length(pa - ba * h);
}

float t4_line(vec2 a, vec2 b, vec2 uv)
{
    float r1 = 0.04;
    float r2 = 0.01;

    float d = t4_dfLine(a, b, uv);
    float d2 = length(a - b);
    float fade = smoothstep(1.5, 0.5, d2);

    fade += smoothstep(0.05, 0.02, abs(d2 - 0.75));
    return smoothstep(r1, r2, d) * fade;
}

float t4_netLayer(vec2 st, float n, float t)
{
    vec2 id = floor(st) + n;
    st = fract(st) - 0.5;

    vec2 p[9];
    int i = 0;
    for (float y = -1.0; y <= 1.0; y += 1.0)
    {
        for (float x = -1.0; x <= 1.0; x += 1.0)
        {
            p[i++] = t4_getPos(id, vec2(x, y), t);
        }
    }

    float m = 0.0;
    float sparkle = 0.0;

    for (int j = 0; j < 9; j++)
    {
        m += t4_line(p[4], p[j], st);

        float d = length(st - p[j]);

        float sVal = (0.005 / (d * d));
        sVal *= smoothstep(1.0, 0.7, d);
        float pulse = sin((fract(p[j].x) + fract(p[j].y) + t) * 5.0) * 0.4 + 0.6;
        pulse = pow(pulse, 20.0);

        sVal *= pulse;
        sparkle += sVal;
    }

    m += t4_line(p[1], p[3], st);
    m += t4_line(p[1], p[5], st);
    m += t4_line(p[7], p[5], st);
    m += t4_line(p[7], p[3], st);

    float sPhase = (sin(t + n) + sin(t * 0.1)) * 0.25 + 0.5;
    sPhase += pow(sin(t * 0.1) * 0.5 + 0.5, 50.0) * 5.0;
    m += sparkle * sPhase;

    return m;
}

vec3 renderNetwork(vec2 fragCoord, float iTime, vec2 iResolution)
{
    const float T4_NUM_LAYERS = 4.0;

    vec2 uv = (fragCoord - iResolution.xy * 0.5) / iResolution.y;

    float t = iTime * 0.1;

    float s = sin(t);
    float c = cos(t);
    mat2 rot = mat2(c, -s, s, c);
    vec2 st = uv * rot;

    float m = 0.0;
    for (float i = 0.0; i < 1.0; i += 1.0 / T4_NUM_LAYERS)
    {
        float z = fract(t + i);
        float size = mix(15.0, 1.0, z);
        float fade = smoothstep(0.0, 0.6, z) * smoothstep(1.0, 0.8, z);

        m += fade * t4_netLayer(st * size, i, iTime);
    }

    vec3 baseCol = vec3(s, cos(t * 0.4), -sin(t * 0.24)) * 0.4 + 0.6;
    vec3 col = baseCol * m;

    col *= 1.0 - dot(uv, uv);
    float tmod = mod(iTime, 230.0);
    col *= smoothstep(0.0, 20.0, tmod) * smoothstep(224.0, 200.0, tmod);

    return col;
}

// ═══════════════════════════════════════════════════════════════
//  CRATERS - cellular/worley-noise crater field with fbm octaves. Same port as the one added
//  to assets/tidal/shaders/program/outline.fsh (see that file for the full port notes) - only
//  the 3D noise path is used, unused 2D overloads dropped, and the hash function's original
//  floatBitsToUint()-based bit manipulation (GLSL 3.30+) replaced with a plain sine/fract/dot
//  hash, since this file is #version 150.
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
    // Swapped for the same sine/fract/dot hash pattern already used elsewhere in this file
    // (t2_hash/t4_n21), which only needs GLSL 1.10-level builtins.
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

// ═══════════════════════════════════════════════════════════════
//  FRACTAL - Mandelbox-style raymarched tunnel. Ported from a user-supplied GLSL snippet that
//  had clearly been run through a shader fuzzer/test-case reducer at some point (GraphicsFuzz-style
//  `_GLF_*` macros, an always-false `injectionSwitch` branch, a dead early-return/discard) -
//  that harness boilerplate is stripped since none of it does anything. One consequence of
//  whatever mutation pass produced this variant: `a2` is computed but never actually fed into
//  rot1/rot2 (a1 = 0.0 is used instead, making both rotations the identity matrix) - kept
//  exactly as given rather than "fixed", since this is the specific look that was asked for.
// ═══════════════════════════════════════════════════════════════

vec3 renderFractal(vec2 fragCoord, float iTime, vec2 iResolution)
{
    vec2 uv = fragCoord / iResolution - 0.5;
    uv.y *= iResolution.y / iResolution.x;
    vec3 dir = vec3(uv * 1.4, 1.0);
    float a2 = iTime * 20.0 + 0.5;
    float a1 = 0.0;
    mat2 rot1 = mat2(cos(a1), sin(a1), -sin(a1), cos(a1));
    mat2 rot2 = rot1;
    dir.xz *= rot1;
    dir.xy *= rot2;
    vec3 from = vec3(0.0, 0.0, 0.0);
    from += vec3(1.25 * sin(iTime), -1.03 * iTime, -2.0);
    from.xz *= rot1;
    from.xy *= rot2;
    float s = 0.1;
    float fade = 0.07;
    vec3 v = vec3(0.4);
    for (int r = 0; r < 12; r++)
    {
        vec3 p = from + s * dir * 1.5;
        p = abs(vec3(0.750) - mod(p, vec3(0.750 * 2.0)));
        p.x += float(r * r) * 0.01;
        p.y += float(r) * 0.02;
        float pa = 0.0;
        float a = 0.0;
        for (int i = 0; i < 15; i++)
        {
            p = abs(p) / dot(p, p) - 0.340;
            a += abs(length(p) - pa * 0.2);
            pa = length(p);
        }
        a *= a * a * 2.0;
        v += vec3(s, s * s, s * s * s * s) * a * 0.0017 * fade;
        fade *= 0.960;
        s += 0.110;
    }
    v = mix(vec3(length(v)), v, 0.8);
    return v * 0.01;
}

// ═══════════════════════════════════════════════════════════════
//  STARFIELD - "Star Nest"-style volumetric raymarched nebula/starfield tunnel, ported from a
//  user-supplied GLSL snippet. `mouse` was live cursor input in the original; kept as the same
//  time-driven stand-in the source used as its own fallback, since this fills a static GUI quad
//  with no cursor context. `triangle()` was defined in the source but never actually called
//  anywhere, so it's dropped instead of carried over as dead code. The original also normalized
//  its UVs against a hardcoded 512x512 canvas (`gl_FragCoord.xy / vec2(512)`) rather than the
//  real resolution uniform - swapped for iResolution here so it actually fills GUI rects of any
//  size correctly instead of only looking right at exactly 512x512.
// ═══════════════════════════════════════════════════════════════

float t5_field(vec3 p, float iTime)
{
    float strength = 7.0 + 0.03 * log(1e-6 + fract(sin(iTime) * 4373.11));
    float mag = dot(p, p);
    p = abs(p) / mag + vec3(-0.5, -0.8 + 0.1 * sin(iTime * 0.7 + 2.0), -1.1 + 0.3 * cos(iTime * 0.3));
    float w = exp(0.0);
    float accum = w * exp(-strength * pow(abs(mag - 0.0), 2.3));
    float tw = w;
    return max(0.0, 5.0 * accum / tw - 0.7);
}

vec3 renderStarfield(vec2 fragCoord, float iTime, vec2 iResolution)
{
    vec2 mouse = vec2(sin(iTime) / 48.0, cos(iTime) / 48.0);

    float formuparam = 0.79;
    int iterationsCount = 14;
    int volsteps = 5;
    float stepsize = 0.390;
    float zoom = 0.900;
    float tile = 0.850;
    float brightness = 0.003;
    float distfading = 0.560;
    float saturation = 0.800;
    float transverseSpeed = zoom * 2.0;
    float cloud = 0.11;

    vec2 uv = 2.0 * fragCoord / min(iResolution.x, iResolution.y) - 1.0;

    float time2 = iTime;
    float speed = 0.01 * cos(time2 * 0.02 + 3.1415926 / 4.0);

    float a_xz = 0.9;
    float a_yz = -0.6;
    float a_xy = 0.9 + iTime * 0.08;

    mat2 rot_xz = mat2(cos(a_xz), sin(a_xz), -sin(a_xz), cos(a_xz));
    mat2 rot_yz = mat2(cos(a_yz), sin(a_yz), -sin(a_yz), cos(a_yz));
    mat2 rot_xy = mat2(cos(a_xy), sin(a_xy), -sin(a_xy), cos(a_xy));

    float v2 = 1.0;
    vec3 dir = vec3(uv * zoom, 1.0);
    vec3 from = vec3(0.0, 0.0, 0.0);
    from.x -= 5.0 * (mouse.x - 0.5);
    from.y -= 5.0 * (mouse.y - 0.5);

    vec3 forward = vec3(0.0, 0.0, 1.0);
    from.x += transverseSpeed * cos(0.01 * iTime) + 0.001 * iTime;
    from.y += transverseSpeed * sin(0.01 * iTime) + 0.001 * iTime;
    from.z += 0.003 * iTime;

    dir.xy *= rot_xy;
    forward.xy *= rot_xy;
    dir.xz *= rot_xz;
    forward.xz *= rot_xz;
    dir.yz *= rot_yz;
    forward.yz *= rot_yz;

    from.xy *= -rot_xy;
    from.xz *= rot_xz;
    from.yz *= rot_yz;

    float zooom = (time2 - 3311.0) * speed;
    from += forward * zooom;
    float sampleShift = mod(zooom, stepsize);

    float zoffset = -sampleShift;
    sampleShift /= stepsize;

    float s = 0.24;
    float s3 = s + stepsize / 2.0;
    vec3 v = vec3(0.0);
    float t3 = 0.0;

    vec3 backCol2 = vec3(0.0);
    for (int r = 0; r < volsteps; r++)
    {
        vec3 p2 = from + (s + zoffset) * dir;
        vec3 p3 = from + (s3 + zoffset) * dir;

        p2 = abs(vec3(tile) - mod(p2, vec3(tile * 2.0)));
        p3 = abs(vec3(tile) - mod(p3, vec3(tile * 2.0)));
        t3 = t5_field(p3, iTime);

        float pa = 0.0;
        float a = 0.0;
        for (int i = 0; i < iterationsCount; i++)
        {
            p2 = abs(p2) / dot(p2, p2) - formuparam;

            float D = abs(length(p2) - pa);
            a += i > 7 ? min(12.0, D) : D;
            pa = length(p2);
        }

        a *= a * a;

        float s1 = s + zoffset;

        float fade = pow(distfading, max(0.0, float(r) - sampleShift));

        v += fade;

        if (r == 0)
        {
            fade *= (1.0 - sampleShift);
        }

        if (r == volsteps - 1)
        {
            fade *= sampleShift;
        }
        v += vec3(s1, s1 * s1, s1 * s1 * s1 * s1) * a * brightness * fade;

        backCol2 += mix(0.11, 1.0, v2) * vec3(1.8 * t3 * t3 * t3, 1.4 * t3 * t3, t3) * fade;

        s += stepsize;
        s3 += stepsize;
    }

    v = mix(vec3(length(v)), v, saturation);

    vec3 forCol2 = v * 0.01;
    backCol2 *= cloud;
    backCol2.b *= 1.8;
    backCol2.r *= 0.05;

    backCol2.b = 0.5 * mix(backCol2.g, backCol2.b, 0.8);
    backCol2.g = 0.0;
    backCol2.bg = mix(backCol2.gb, backCol2.bg, 0.5 * (cos(iTime * 0.01) + 1.0));

    return forCol2 + backCol2;
}

// Same fill styles as assets/tidal/shaders/program/outline.fsh's getFill() (used by the
// Shaders module's world-space entity fill), adapted to fill a flat GUI quad directly instead
// of a silhouette sampled from an offscreen texture - centerColor comes from the quad's own
// vertex color rather than a texture sample.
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
        float iTime = u_ShaderTime / 1000.0;
        vec3 col = renderNebula(gl_FragCoord.xy, iTime, u_Resolution);
        return vec4(col, u_FillAlpha);
    }

    if (u_FillMode == 6)
    {
        float iTime = u_ShaderTime / 1000.0;
        vec3 col = renderTunnel(gl_FragCoord.xy, iTime, u_Resolution);
        return vec4(col, u_FillAlpha);
    }

    if (u_FillMode == 7)
    {
        float iTime = u_ShaderTime / 1000.0;
        vec3 col = renderOrb(gl_FragCoord.xy, iTime, u_Resolution);
        return vec4(col, u_FillAlpha);
    }

    if (u_FillMode == 8)
    {
        float iTime = u_ShaderTime / 1000.0;
        vec3 col = renderNetwork(gl_FragCoord.xy, iTime, u_Resolution);
        return vec4(col, u_FillAlpha);
    }

    if (u_FillMode == 9)
    {
        float iTime = u_ShaderTime / 1000.0;
        vec3 col = renderCraters(gl_FragCoord.xy, iTime, u_Resolution);
        return vec4(col, u_FillAlpha);
    }

    if (u_FillMode == 10)
    {
        float iTime = u_ShaderTime / 1000.0;
        vec3 col = renderFractal(gl_FragCoord.xy, iTime, u_Resolution);
        return vec4(col, u_FillAlpha);
    }

    if (u_FillMode == 11)
    {
        float iTime = u_ShaderTime / 1000.0;
        vec3 col = renderStarfield(gl_FragCoord.xy, iTime, u_Resolution);
        return vec4(col, u_FillAlpha);
    }

    return vec4(centerColor, u_FillAlpha);
}

void main() {
    if (vertexColor.a == 0.0) {
        discard;
    }

    // Previously every getFill() branch's alpha came only from u_FillAlpha (a standalone slider),
    // so the shader always rendered at that fixed opacity regardless of which Color Manager color
    // the caller actually passed in for this rect (e.g. ToggleComponent's ActiveModuleColor) -
    // vertexColor.a was only ever checked for the discard above, never actually used for output.
    // Multiplying it back in here makes the shader respect whatever opacity that color was
    // configured to, same as a flat (non-shaded) fill already does, while u_FillAlpha remains a
    // separate multiplier on top for further adjustment.
    vec4 filled = getFill(vertexColor.rgb);
    fragColor = vec4(filled.rgb, filled.a * vertexColor.a) * ColorModulator;
}
