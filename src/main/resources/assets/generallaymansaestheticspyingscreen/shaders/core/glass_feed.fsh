#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:globals.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

void main() {
    // Screen-space projection of the remote camera's render target onto the glass.
    vec2 uv = gl_FragCoord.xy / ScreenSize;
    vec4 texel = texture(Sampler0, uv);
    fragColor = vec4(texel.rgb, vertexColor.a) * vec4(vertexColor.rgb, 1.0) * ColorModulator;
}
