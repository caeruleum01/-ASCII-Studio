#version 300 es
precision mediump float;
uniform sampler2D glyphs;
in vec2 uv;
in vec3 tint;
out vec4 pixel;
void main(){pixel=vec4(tint,texture(glyphs,uv).a);}