precision highp float;
attribute vec3 position;
attribute vec3 normal;
attribute vec3 color;
attribute vec2 texcoord;
attribute float material;
uniform mat4 viewProjection;
uniform vec3 eye;
uniform float time;
uniform float wind;
uniform float direction;
uniform float flow;
uniform float waterWidth;
uniform float turbulence;
uniform float leafSize;
uniform float sway;
varying vec3 world;
varying vec3 surfaceNormal;
varying vec3 tint;
varying vec2 uv;
varying float kind;
varying float distanceToEye;
void main() {
    vec3 p=position;
    vec3 n=normal;
    if(material>1.5 && material<2.5) {
        float bend=sin(p.z*.58+time*.73)+.4*sin(p.x*.94+time*1.31);
        p.x+=bend*wind*.17*sway;
        p.z+=cos(p.x*.6+time*.49)*wind*.07*sway;
    }
    if(material>2.5 && material<3.5) {
        p.y+=turbulence*.028*sin(p.x*3.+p.z*2.-time*flow*2.1)+turbulence*.012*sin(p.x*7.-p.z*4.+time*flow*3.3);
    }
    if(material>3.5 && material<4.5) {
        float edge=(1.-smoothstep(1.8,2.4,abs(p.x)));
        p.x*=waterWidth;
        p.z+=.022*(8.2-p.y)*(8.2-p.y)+edge*(.045*sin(p.x*14.+p.y*3.+time*flow*6.)+.024*sin(p.x*31.-p.y*7.-time*flow*9.));
    }
    if(material>5.5 && material<8.5) {
        float seed=normal.y+position.y*2.13+position.z*.42;
        float t=time*(.35+wind*.65);
        if(material<6.5) {
            p.y=13.-mod(13.-p.y+t*(.5+.35*sin(seed)),15.);
            p.x=mod(p.x+15.+t*direction*.3+sin(t*.47+seed)*1.15,30.)-15.;
            p.z+=sin(t*.19+seed)*.9;
            float a=seed+t*(.6+sin(seed)*.4);
            vec2 corner=mat2(cos(a),-sin(a),sin(a),cos(a))*texcoord;
            p+=vec3(corner.x,corner.y,cos(a)*corner.x*.3)*normal.x*leafSize;
            n=normalize(vec3(sin(a)*.65,cos(a)*.3,1.));
        } else if(material<7.5) {
            float life=mod(time*.23+seed,1.);
            p.y=life*3.3;
            p.x+=sin(seed*13.+life*3.)*life;
            p.z+=life*1.1;
            p+=vec3(texcoord,0.)*normal.x*(.5+life*3.);
        } else {
            p+=vec3(sin(time*.21+seed),cos(time*.17+seed),sin(time*.11+seed))*.3;
            p+=vec3(texcoord,0.)*normal.x;
        }
    }
    world=p;surfaceNormal=n;tint=color;uv=texcoord;kind=material;
    distanceToEye=length(eye-p);
    gl_Position=viewProjection*vec4(p,1.);
}
