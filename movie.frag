#version 300 es
#extension GL_OES_EGL_image_external_essl3 : require
precision highp float;
uniform samplerExternalOES frame;
in vec2 coord;
out vec4 pixel;
void main(){pixel=vec4(texture(frame,coord).rgb,1.);}