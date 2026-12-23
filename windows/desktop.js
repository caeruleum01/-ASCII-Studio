document.querySelector('header small').textContent='WINDOWS · 0.1 · PRELIMINAR'
document.querySelector('section p:last-child').textContent='Ctrl + O para importar · Ctrl + S para guardar el último resultado · Espacio para pausar'
const css=document.createElement('style')
css.textContent='body{max-width:1540px} @media(min-width:900px){main{grid-template-columns:minmax(0,1fr) 390px}section{position:sticky;top:16px;align-self:start}canvas{height:calc(100vh - 235px);min-height:270px}}'
document.head.append(css)
$('ratio').value='16:9'
$('density').value=144
size()
document.addEventListener('keydown',e=>{
 if(e.repeat||loading||full)return
 if(e.ctrlKey&&e.code==='KeyO'){e.preventDefault();$('file').click()}
 if(e.ctrlKey&&e.code==='KeyS'){e.preventDefault();if(!$('save').hidden)$('save').click()}
 if(e.code==='Space'&&e.target===document.body){e.preventDefault();$('pause').click()}
})