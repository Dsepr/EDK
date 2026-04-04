#version 120
#define PI 3.14159
#define TWOPI (2.*PI)
#define Sstep(a,p) smoothstep((a)-blur, (a)+blur, (p))

uniform float iTime;
uniform vec2 iResolution;

float sdStar(in vec2 p, in float r, in float n, in float w) {
    float m = n + w*(2.0 - n);
    float an = PI/n;
    float en = PI/m;
    vec2 racs = r * vec2(cos(an), sin(an));
    vec2 ecs = vec2(cos(en), sin(en));

    p.x = abs(p.x);
    float bn = mod(atan(p.x, p.y), 2.0 * an) - an;
    p = length(p) * vec2(cos(bn), abs(sin(bn)));

    p -= racs;
    p += ecs * clamp(-dot(p, ecs), 0.0, racs.y/ecs.y);
    return length(p)*sign(p.x);
}

vec3 hsv2rgb(vec3 c) {
    vec3 rgb = clamp(abs(mod(c.x * 6.0 + vec3(0.0, 4.0, 2.0), 6.0) - 3.0) - 1.0, 0.0, 1.0);
    rgb = rgb * rgb * (3.0 - 2.0 * rgb);
    return c.z * mix(vec3(1.0), rgb, c.y);
}

mat2 rot(float theta) {
    float s = sin(theta);
    float c = cos(theta);
    return mat2(c, -s, s, c);
}

void main() {
    vec2 uv = (gl_FragCoord.xy - 0.5 * iResolution.xy) / iResolution.y;
    float blur = 1.0 / iResolution.y;

    float starSize = 0.1;
    starSize = mix(2.0, 0.2, iTime * 0.2);
    starSize = max(0.2, starSize);

    float time = iTime;
    float N = 8.0;

    float delayT = 10.0;
    float st = -5.0;
    if (time < delayT) {
        time = st;
    } else {
        time -= delayT - st;
    }
    float dm = smoothstep(delayT/2.0, delayT, iTime);
    time -= length(uv) * dm * 2.0;

    float phase = mix(-0.25, -0.1, dm);
    float offset = 2.0 * time - 1.0 * cos(time * 2.0 - PI) + 0.5 + phase;
    float a = atan(uv.x, uv.y) + offset;

    float threshold = 0.5;
    float section = sin(a * N) * 0.5 + 0.5;
    float f = smoothstep(threshold - 0.01, threshold + 0.01, section);

    float i_val = mod(a + PI, TWOPI) / (TWOPI / N);
    float pairIndex = floor(i_val);
    float hue = pairIndex * 2.5 / N;
    vec3 c1 = hsv2rgb(vec3(hue, 0.4, 1.0));
    vec3 c2 = hsv2rgb(vec3(1.0 - hue, 1.0, 0.75));

    float starSDF = sdStar(uv * iResolution.y * rot(-offset - PI/N) / iResolution.y, starSize, 8.0, 0.85);
    vec3 baseColor = mix(vec3(0.0), mix(c1, c2, f), Sstep(0.0, starSDF));

    vec2 uv2 = uv * iResolution.y;
    float spacing = PI / N;
    float dtheta = mod(a + spacing * 0.5, spacing) - spacing * 0.5;
    float r = length(uv2);
    float dist = abs(r * sin(dtheta));
    float lineWidth = 2.0;
    float line = smoothstep(-1.0, 1.0, (dist - lineWidth) / 1.0);

    vec3 col = baseColor * line;
    gl_FragColor = vec4(col, 1.0);
}