#version 150

#define TAU 6.28318530718

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

uniform float u_ShaderTime;
uniform vec2 u_Resolution;

uniform float u_Width;

uniform int u_GlowInside;
uniform int u_GlowQuality;
uniform float u_GlowMultiplier;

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

// CRATERS - ported from outline.fsh's own copy of this fill mode (see there for the full
// derivation notes). Kept as a separate copy rather than a shared include since this codebase's
// shader pipeline has no #include mechanism - every .fsh here is a standalone compiled program.

float cr_applyCurve(float x)
{
    return x * x;
}

vec3 cr_random3(vec3 p)
{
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

vec3 cr_renderCraters(vec2 fragCoord, float iTime, vec2 iResolution)
{
    vec3 v = vec3(fragCoord / min(iResolution.x, iResolution.y), iTime * 0.025);
    float n = cr_fbm(v);
    return vec3(n, n, n);
}

vec4 getFill(vec3 centerColor, float alpha)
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
        float a = alpha * distance + u_GradientColor.a * j;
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

        return vec4(centerColor.r / abs(sin(time - uv.y - uv.x)), centerColor.g / abs(sin(time - uv.y - uv.x)), centerColor.b / abs(sin(time - uv.y - uv.x)), alpha);
    }

    if (u_FillMode == 3)
    {
        float time = u_ShaderTime / 1000.0;
        vec2 uv = gl_FragCoord.xy / u_Resolution.xy;
        vec2 p = mod(uv * TAU, TAU) - 250.0;

        vec2 i = vec2(p);
        float c = 1.0;
        float inten = u_LiquidIntensity / 1000.0;

        for (int n = 0; n < floor(u_LiquidFactor); n++)
        {
        	float t = time * (1.0 - (3.5 / float(n + 1)));
        	i = p + vec2(cos(t - i.x) + sin(t + i.y), sin(t - i.y) + cos(t + i.x));
        	c += 1.0 / length(vec2(p.x / (sin(i.x + t) / inten), p.y / (cos(i.y + t) / inten)));
        }

        c /= floor(u_LiquidFactor);
        c = 1.17 - pow(c, 1.4);
        vec3 color = vec3(pow(abs(c), 8.0));
        color = clamp(color + centerColor, 0.0, 1.0);

        return vec4(color, alpha);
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
        return vec4(finalColor, alpha);
    }

    if (u_FillMode == 5)
    {
        float time = u_ShaderTime / 1000.0;
        vec3 col = cr_renderCraters(gl_FragCoord.xy, time, u_Resolution);
        return vec4(col, alpha);
    }

    return vec4(centerColor, alpha);
}

vec3 getSobelColor(vec2 uv)
{
    for (int r = 1; r <= u_GlowQuality * int(u_Width); r += u_GlowQuality)
    {
        float rf = float(r);
        vec2 dx = vec2(oneTexel.x * rf, 0.0);
        vec2 dy = vec2(0.0, oneTexel.y * rf);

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
        s = texture(DiffuseSampler, uv + vec2(-od.x, od.y));
        if (s.a > 0.0) return s.rgb;
        s = texture(DiffuseSampler, uv - od);
        if (s.a > 0.0) return s.rgb;
    }

    return vec3(0.0);
}

float blur(vec4 center, bool outline)
{
    if (u_Width == 0)
    {
        return 0.0;
    }

    int w = u_GlowQuality * int(u_Width);
    float fw = float(w);
    float blurred = 0.0;

    blurred += sign(texture(DiffuseSampler, texCoord + oneTexel * vec2( fw, 0.0)).a);
    blurred += sign(texture(DiffuseSampler, texCoord + oneTexel * vec2(-fw, 0.0)).a);
    blurred += sign(texture(DiffuseSampler, texCoord + oneTexel * vec2( 0.0, fw)).a);
    blurred += sign(texture(DiffuseSampler, texCoord + oneTexel * vec2( 0.0, -fw)).a);

    blurred += sign(texture(DiffuseSampler, texCoord + oneTexel * vec2(fw, fw)).a);
    blurred += sign(texture(DiffuseSampler, texCoord + oneTexel * vec2(fw, -fw)).a);
    blurred += sign(texture(DiffuseSampler, texCoord + oneTexel * vec2(-fw, fw)).a);
    blurred += sign(texture(DiffuseSampler, texCoord + oneTexel * vec2(-fw, -fw)).a);

    if (int(u_Width) > 2 && blurred == 0.0)
    {
        return 0.0;
    }

    for (int x = -w; x <= w; x += u_GlowQuality)
    {
        for (int y = -w; y <= w; y += u_GlowQuality)
        {
            if (x == 0 && y == 0) continue;

            if ((abs(x) == w && abs(y) == w) ||
                (abs(x) == w && y == 0) ||
                (abs(y) == w && x == 0))
            {
                continue;
            }

            blurred += sign(texture(DiffuseSampler, texCoord + oneTexel * vec2(float(x), float(y))).a);
        }
    }

    return clamp(blurred / max(float(((int(u_Width) * int(u_Width)) + int(u_Width)) * 4), 1.0), 0.0, 1.0) * u_GlowMultiplier;
}

void main()
{
    vec4 center = texture(DiffuseSampler, texCoord);

    if (center.a > 0.0)
    {
        // NONE (ordinal 6) - no shader fill; treat the inside as transparent so whatever Chams
        // already drew shows through. GlowInside still mixes toward the outline color near edges
        // (a pure inward glow with nothing at the transparent center), matching "glow on top of
        // cham lines" rather than an opaque flat fill.
        vec4 fill = (u_FillMode == 6) ? vec4(0.0) : getFill(center.rgb, u_FillAlpha);
        if (u_GlowInside == 1)
        {
            vec4 outline = vec4(center.rgb, u_OutlineAlpha);
            fragColor = mix(fill, outline, u_GlowMultiplier - blur(fill, false));
        } else
        {
            fragColor = fill;
        }

        return;
    }

    float glow = blur(center, true);
    if (glow == 0.0)
    {
        discard;
    }

    bool edge = false;
    for (int x = -1; x <= 1 && !edge; ++x)
    {
        for (int y = -1; y <= 1 && !edge; ++y)
        {
            if (x == 0 && y == 0) continue;

            if (texture(DiffuseSampler, texCoord + vec2(float(x), float(y)) * oneTexel).a > 0.0)
            {
                edge = true;
            }
        }
    }

    vec3 outlineRGB;
    if (u_FillMode == 4)
    {
        outlineRGB = vec3(getFill(center.rgb, u_OutlineAlpha));
    }
    else
    {
       outlineRGB = getSobelColor(texCoord);
    }

    if (outlineRGB.r + outlineRGB.g + outlineRGB.b == 0.0)
    {
        int w = max(1, u_GlowQuality * int(u_Width));
        vec2 dx = vec2(oneTexel.x * float(w), 0.0);
        vec2 dy = vec2(0.0, oneTexel.y * float(w));

        vec4 s = texture(DiffuseSampler, texCoord + dx);
        if (s.a > 0.0) outlineRGB = s.rgb;
        s = texture(DiffuseSampler, texCoord - dx);
        if (s.a > 0.0) outlineRGB = s.rgb;
        s = texture(DiffuseSampler, texCoord + dy);
        if (s.a > 0.0) outlineRGB = s.rgb;
        s = texture(DiffuseSampler, texCoord - dy);
        if (s.a > 0.0) outlineRGB = s.rgb;
    }

    if (edge)
    {
        fragColor = vec4(outlineRGB, u_OutlineAlpha);
    }
    else
    {
        fragColor = vec4(outlineRGB, glow * u_OutlineAlpha);
    }
}
