#version 300 es
precision highp float;
layout(location=0) in vec3 cell;
layout(location=1) in vec3 color;
layout(location=2) in vec3 source;
uniform vec2 screen, grid, extent, finger, atlas;
uniform vec4 motion; // radius, age, intensity, time in seconds
uniform int fx, idle, kind;
uniform sampler2D movie;
uniform float aspect;
out vec2 uv;
out vec3 tint;
void main(){
 vec2 corner=vec2(gl_VertexID&1,gl_VertexID>>1);
 vec2 stepPx=extent/grid;
 float i=cell.x,j=cell.y,t=motion.w;
 vec2 p=(cell.xy+0.5)*stepPx;
 if(idle==1)p.y+=stepPx.y*.6*sin(t*1.7+i*.19);
 if(idle==2)p.y=mod(p.y+t*.16*extent.y*(1.+sin(i*7.)*.25),extent.y);
 p+=(screen-extent)*.5;
 float R=motion.x,age=motion.y,amp=motion.z;
 float glow=fx==3?.21:1.,blend=0.;
 if(amp>0.){
  vec2 delta=p-finger;
  float d=length(delta),q=d/R,F=max(0.,1.-q)*amp;
  float push=0.,a=0.;
  if(fx==0){
   float z=q-age*1.8,ring=exp(-z*z*32.)*amp;
   push=.19*R*ring;glow+=2.*ring;
  }else if(F>0.){
   if(fx==1)push=.65*R*F;
   if(fx==2)push=-d*F*1.6;
   if(fx==3)glow+=2.7*F;
   if(fx==4)blend=min(1.,2.8*F);
   if(fx==5){p.x+=R*.45*F*sin(j*75.+floor(t/.07));glow+=F;}
   if(fx==6)p+=R*F*vec2(sin(i*78.+j*45.),cos(i*34.+j*65.));
   if(fx==7)a=F*4.;
   if(fx==8){a=F*7.;delta*=1.-F;glow+=F*2.;}
   if(fx==9)p+=R*.23*F*vec2(sin(12.*q-age*10.),cos(7.*q-age*9.));
   if(fx==10){push=R*F*.35;glow+=F*2.;p.y-=R*F*.65;}
   if(fx==11){float spark=exp(-abs(delta.x/R-.14*sin(j*.8+floor(t*14.)))*23.);glow+=spark*F*6.;p.x+=R*F*spark*.17;}
   if(a!=0.)p=finger+mat2(cos(a),sin(a),-sin(a),cos(a))*delta;
  }
  p+=push*delta/max(.001,d);
 }
 vec2 pos=p+(corner-.5)*stepPx.x*2.528;
 gl_Position=vec4(pos/screen*vec2(2.,-2.)+vec2(-1.,1.),0.,1.);
 float id=cell.z;
 if(kind==0&&cell.z<.5&&atlas.x==10.&&length(color)==0.)gl_Position=vec4(2.,2.,0.,1.);
 vec3 dye=color,raw=source;
 if(kind>0){
  vec2 st=(cell.xy+.5)/grid;
  vec2 z=(st-.5)*vec2(1.,1./aspect);
  float r=length(z),u=0.;
  if(kind==1){
   raw=textureLod(movie,st,0.).rgb;
   u=dot(raw,vec3(.3,.59,.11));
   dye=raw;
  }else{
   if(kind==2)u=.48+.24*sin(z.y*14.+t+3.*sin(6.*z.x-t*.63))+.28*cos(7.*z.x+t*.7+sin(z.y*9.+t));
   if(kind==3)u=pow(.5+.5*cos(29.*r-t*2.+3.*sin(atan(z.y,z.x)*4.+t*.7+r*9.)),4.);
   if(kind==4)u=pow(.5+.5*sin(17.*z.x+2.*sin(z.y*5.+t)+t*.8),3.)*(.5+.5*cos(8.*z.y+t*.9));
   u=clamp(u,0.,1.);
   dye=(kind==2?vec3(.85*u,.95,1.):kind==3?vec3(1.,.4+.45*u,.23):vec3(.35,1.,.68))*u;
   raw=vec3(u,.3*u,1.-.5*u);
  }
  id=min(9.,floor(u*10.));
  if(id<.5)gl_Position=vec4(2.,2.,0.,1.);
 }
 uv=(vec2(mod(id,atlas.x),floor(id/atlas.x))+corner)/atlas;
 tint=min(vec3(1.),mix(dye,raw,blend)*glow);
}