$('ratio').value='16:9'
$('density').value=144
size()
const desk=window.chrome.webview
let onDesktop=false, suspended=false
const style=document.createElement('style')
style.textContent=`
#scene{width:100%;height:100%;max-width:none;max-height:none}
#stage{display:grid;place-items:center}
body.desk #enlarge{display:none}
body.desk #scene{cursor:default}
#modos button[aria-pressed=true]{background:#7425e8}
#gallery{padding:24px clamp(18px,5vw,88px)}
.tiles{grid-template-columns:repeat(auto-fill,minmax(min(245px,44%),1fr));gap:18px}
.tile canvas{height:auto;aspect-ratio:16/9;object-fit:cover}
#tools .row{flex-wrap:wrap}
#tools button{cursor:pointer}
#tools .row button{flex:1 1 auto}
#tools summary{cursor:pointer}
#tools p{line-height:1.5}
`
document.head.append(style)
$('apply').textContent='Usar de fondo'
$('apply').onclick=()=>desk.postMessage('apply')
$('gallery').querySelector('p').textContent='Fondos infinitos · Elige una escena y mueve el ratón para probarla.'
const light=document.createElement('label')
light.className='slider'
light.hidden=true
light.innerHTML='Luz de video<input id="videoLight" type="range" min="-15" max="40" value="10"><output id="lightValue">2×</output>'
$('notice').after(light)
$('videoLight').oninput=()=>{
 $('lightValue').textContent=Math.pow(2,+$('videoLight').value/10).toFixed(1)+'×'
 rerender=true
}
const originalLoad=loadScene
loadScene=o=>{
 light.hidden=o.kind!==1
 originalLoad(o)
 $('notice').textContent=o.kind===1?'Video en bucle sin audio. Guardar escena conserva un fotograma.':'Mueve el ratón sobre la escena. El icono junto al reloj permite quitar el fondo.'
}
const originalFrame=frameLive
frameLive=now=>{if(!suspended)originalFrame(now)}
function desktopEvent(data){
 if(data==='desktop'){
  onDesktop=true
  document.body.classList.add('wide','desk')
  rerender=true
 }else if(data==='editor'){
  onDesktop=false;suspended=false
  document.body.classList.remove('wide','desk')
  $('enlarge').textContent='Ampliar'
  syncMovie();rerender=true
 }else if(data==='pause'||data==='resume'){
  suspended=data==='pause'
  if(suspended)v.pause()
  else{syncMovie();rerender=true}
 }else if(onDesktop&&!suspended&&data.startsWith('move ')){
  const [,x,y,w,h]=data.split(' ').map(Number)
  touch={x:x/w*liveCanvas.width,y:y/h*liveCanvas.height,t:performance.now(),down:false}
 }
}
desk.addEventListener('message',e=>desktopEvent(e.data))
document.addEventListener('keydown',e=>{
 if(e.repeat||loading||full||$('sheet').open)return
 if(onDesktop){if(e.key==='Escape')desk.postMessage('restore');return}
 if(e.key==='Escape'&&modeNow){e.preventDefault();backFromScene();return}
 if(e.ctrlKey&&e.code==='KeyO'){e.preventDefault();if(modeNow)switchMode(0);$('file').click()}
 if(e.ctrlKey&&e.code==='KeyS'){e.preventDefault();if(modeNow===1)$('share').click();else if(!$('save').hidden)$('save').click()}
 if(!modeNow&&e.code==='Space'&&e.target===document.body){e.preventDefault();$('pause').click()}
})
$('freeze').onclick=()=>{
 try{
  loadScene(snapshot())
 }catch(e){
  if(active?.kind===1){
   loadScene(serialScene())
   $('notice').textContent='El fotograma del editor quedó vacío. Se usó la luz del video interactivo.'
  }else $('notice').textContent=e.message
 }
}
