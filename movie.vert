#version 300 es
uniform mat4 transform;
out vec2 coord;
void main(){
 vec2 p=vec2((gl_VertexID<<1)&2,gl_VertexID&2);
 gl_Position=vec4(p*2.-1.,0.,1.);
 coord=(transform*vec4(p.x,1.-p.y,0.,1.)).xy;
}