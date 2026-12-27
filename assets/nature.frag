precision highp float;
uniform vec3 eye;
uniform sampler2D materials;
uniform sampler2D leaves;
uniform float season;
uniform vec3 sky;
uniform vec3 lightColor;
uniform float time;
uniform float night;
uniform float fog;
uniform float mist;
uniform float foam;
uniform float flow;
uniform float waterWidth;
uniform float turbulence;
uniform float rays;
uniform float exposure;
uniform float species;
varying vec3 world;
varying vec3 surfaceNormal;
varying vec3 tint;
varying vec2 uv;
varying float kind;
varying float distanceToEye;
float hash(vec3 p) { return fract(sin(dot(p,vec3(17.71,91.33,47.17)))*43758.5453); }
float noise(vec3 p) {
    vec3 f=fract(p),i=floor(p);f=f*f*(3.-2.*f);
    return mix(mix(mix(hash(i),hash(i+vec3(1,0,0)),f.x),mix(hash(i+vec3(0,1,0)),hash(i+vec3(1,1,0)),f.x),f.y),mix(mix(hash(i+vec3(0,0,1)),hash(i+vec3(1,0,1)),f.x),mix(hash(i+vec3(0,1,1)),hash(i+vec3(1,1,1)),f.x),f.y),f.z);
}
vec3 textureMaterial(vec2 p,vec2 quadrant) {
    return texture2D(materials,quadrant+vec2(.003)+fract(p)*.494).rgb;
}
vec3 triplanar(vec3 p,vec3 normal,vec2 quadrant,float scale) {
    vec3 n=abs(normal);n/=max(.001,n.x+n.y+n.z);
    return textureMaterial(p.yz*scale,quadrant)*n.x+textureMaterial(p.xz*scale,quadrant)*n.y+textureMaterial(p.xy*scale,quadrant)*n.z;
}
void main() {
    vec3 n=normalize(surfaceNormal),c=tint;
    if(kind>3.5 && kind<4.5) {
        float edge=2.19+.11*sin(world.y*3.1+time*flow*2.)+.07*sin(world.y*11.-time*flow*5.);
        if(abs(world.x/waterWidth)>edge)discard;
    }
    float alpha=1.;
    if((kind>1.5 && kind<2.5)||(kind>5.5 && kind<6.5)) {
        vec2 leafUv=(vec2(species,season)+vec2(uv.x*.5+.5,.5-uv.y*.5))/vec2(3.,4.);
        vec4 photo=texture2D(leaves,leafUv);
        if(photo.a<.48)discard;
        c=photo.rgb*(.9+.1*noise(world*31.));
        alpha=1.;
    }
    if(kind<.5) {
        float moss=noise(world*2.1),fine=noise(world*23.);
        c=mix(vec3(.08,.105,.045),vec3(.19,.27,.095),moss)*(.65+fine*.6);
        float path=1.-smoothstep(1.4,3.1,abs(world.x+.8*sin(world.z*.12)));
        c=mix(c,vec3(.23,.17,.105)*(.65+fine*.5),path*.85);
        vec3 dirt=textureMaterial(world.xz*.29,vec2(0.,.5));
        vec3 mossColor=textureMaterial(world.xz*.39,vec2(.5,.5));
        c=mix(dirt,mossColor,smoothstep(.2,.8,moss)*(1.-path*.8))*.85;
    } else if(kind<1.5) {
        c=triplanar(world,n,vec2(0.,0.),.63);
        if(species>1.5)c=mix(c,vec3(.7,.68,.57),.6);
        float ridges=noise(world*vec3(15.,1.1,15.));
        c*=.55+.75*ridges;
        c*=.75+.25*pow(abs(sin(world.y*3.+noise(world*5.)*4.)),.4);
        c=mix(c,vec3(.12,.23,.065),smoothstep(.3,.78,noise(world*3.))*(1.-smoothstep(0.,3.,world.y))*.55);
    } else if(kind>2.5 && kind<3.5) {
        float t=time*flow;
        vec2 p=world.xz;
        vec2 grad=turbulence*vec2(cos(p.x*4.+p.y*3.-t*1.7)*.035+cos(p.x*8.-p.y*5.+t*2.3)*.021,
                cos(p.x*4.+p.y*3.-t*1.7)*.028-cos(p.x*8.-p.y*5.+t*2.3)*.018);
        float fine=noise(vec3(p*21.,t*.7))-.5;
        n=normalize(vec3(-grad.x+fine*.018,1.,-grad.y+fine*.012));
        vec3 v=normalize(eye-world),l=normalize(vec3(-.4,.8,.2));
        float fresnel=.03+.6*pow(1.-max(dot(n,v),0.),4.);
        float caustic=pow(max(0.,1.-abs(sin(world.x*4.+world.z*3.+sin(world.z*5.-t)*.6))),6.);
        vec3 reflected=reflect(-v,n);
        float treeReflection=1.-smoothstep(.04,.44,reflected.y);
        vec3 reflection=mix(sky*.85,vec3(.035,.10,.06),treeReflection*.76);
        vec3 riverbed=textureMaterial(p*.3,vec2(0.,.5))*vec3(.34,.6,.45);
        c=mix(riverbed+caustic*.018,reflection,fresnel);
        c+=lightColor*pow(max(0.,dot(reflect(-l,n),v)),160.)*(1.-night*.8)*1.7;
        float rings=sin(length(vec2(world.x*.8,world.z+9.))*17.-t*7.);
        float impact=exp(-length(vec2(world.x*.65,(world.z+8.3)*.8))*.9);
        float froth=noise(vec3(world.x*9.,world.z*8.+time*flow*3.,time*.3));
        c+=smoothstep(.65,1.,rings)*impact*foam*.16;
        c=mix(c,vec3(.76,.86,.83),impact*foam*(.35+.65*froth)*.65);
    } else if(kind>3.5 && kind<4.5) {
        vec3 q=vec3(world.x*8.,world.y*2.6+time*flow*5.,world.z*4.);
        float threads=noise(q),grain=noise(q*3.7);
        float striation=pow(abs(sin(world.x*47.+sin(world.y*8.+time*flow*7.)*.45)),8.);
        c=mix(vec3(.09,.27,.26),vec3(.84,.94,.93),threads*.68+grain*.17+striation*.14);
        c+=pow(grain,6.)*.8;
        c*=.8+.2*(1.-smoothstep(0.,2.4,abs(world.x/waterWidth)));
        float foot=1.-smoothstep(.3,1.8,world.y);
        c=mix(c,vec3(.9,.96,.95),foot*foam*.5);
        n=normalize(vec3(sin(world.x*31.+world.y*5.+time*flow*8.)*.5,0.,1.));
    } else if(kind>6.5 && kind<7.5) {
        float r=length(uv);if(r>1. || mist<.01)discard;
        float wisp=noise(world*2.7+vec3(0.,time*.13,0.));
        alpha=pow(1.-r*r,2.)*.16*mist*(.4+wisp*.6);
        c=mix(vec3(.65,.78,.73),vec3(.08,.15,.23),night);
    } else if(kind>7.5 && kind<8.5) {
        float r=length(uv);if(r>1.)discard;
        alpha=pow(1.-r,2.)*(.15+.3*abs(sin(time*.8+world.x)));
        c=lightColor;
    } else if(kind>8.5) {
        c=triplanar(world,n,vec2(.5,0.),.44)*(vec3(.65)+tint*2.7);
        float r=noise(world*4.),f=noise(world*19.);
        c*=.55+r*.65+f*.25;
        c=mix(c,vec3(.07,.19,.045),smoothstep(.45,.7,r)*max(n.y,0.)*.7);
    }
    vec3 l=normalize(vec3(-.43,.78,.32));
    float diffuse=.18+.66*abs(dot(n,l));
    if(kind<2.5 || kind>5.5 && kind<6.5 || kind>8.5) c*=vec3(.52,.66,.73)*.28+lightColor*diffuse;
    c=mix(c,c*vec3(.24,.36,.56),night*.65);
    float haze=1.-exp(-distanceToEye*fog*.016);
    c=mix(c,sky,haze);
    c+=lightColor*pow(max(0.,.5+.5*sin(world.x*.8+world.z*.3-time*.04)),18.)*rays*.025;
    c*=exposure;
    gl_FragColor=vec4(pow(max(c,vec3(0.)),vec3(.8)),alpha);
}
