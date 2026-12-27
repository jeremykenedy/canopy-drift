precision highp float;
uniform float time;uniform float night;uniform vec2 resolution;varying vec2 uv;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float noise(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(hash(i),hash(i+vec2(1.,0.)),f.x),mix(hash(i+vec2(0.,1.)),hash(i+vec2(1.,1.)),f.x),f.y);}
void main(){
 vec3 horizon=vec3(.70,.76,.72),zenith=vec3(.23,.43,.62);
 vec3 c=mix(horizon,zenith,smoothstep(0.,1.,uv.y));
 vec2 p=uv*vec2(9.,4.)+vec2(time*.008,0.);
 float clouds=noise(p)*.6+noise(p*2.3)*.27+noise(p*5.1)*.13;
 c=mix(c,vec3(.87,.89,.84),smoothstep(.48,.76,clouds)*.65);
 vec2 s=(uv-vec2(.24,.78))*vec2(resolution.x/resolution.y,1.);
 float sun=exp(-dot(s,s)*1000.);
 c+=vec3(1.,.82,.55)*(exp(-length(s)*7.)*.16+sun*.85);
 vec3 dusk=mix(vec3(.75,.45,.24),vec3(.16,.20,.32),uv.y);
 if(night>.1 && night<.5)c=mix(c,dusk,.6);
 if(night>.5)c=mix(vec3(.025,.04,.065),vec3(.005,.012,.028),uv.y)+vec3(.12,.17,.22)*sun;
 gl_FragColor=vec4(c,1.);
}
