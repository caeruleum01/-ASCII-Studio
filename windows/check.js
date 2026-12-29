(async()=>{
 window.alert=message=>window.chrome.webview.postMessage('FAIL '+message)
 const results=[]
 const clips=[]
 const wait=async test=>{
  for(let i=0;i<1800;i++){
   if(test())return
   await new Promise(resolve=>setTimeout(resolve,100))
  }
  throw Error('Tiempo agotado: '+msg.textContent)
 }
 const original=async file=>{
   const transfer=new DataTransfer()
   transfer.items.add(new File([file],$('save').download,{type:file.type}))
   $('file').files=transfer.files
   await $('file').onchange({target:$('file')})
   if(!src||(src.videoWidth||src.naturalWidth)!==1280||(src.videoHeight||src.naturalHeight)!==720)throw Error('Importación o resolución incorrecta')
 }
 if($('ratio').value!=='16:9')throw Error('Inicio escritorio')
 $('galleryMode').click()
 if($('presets').children.length!==8||$('generators').children.length!==3)throw Error('Galería')
 $('generators').querySelector('button').click()
 if(active.kind!==2)throw Error('Generador')
 localStorage.setItem(libKey,JSON.stringify([active]))
 if(library()[0].kind!==2)throw Error('Persistencia')
 localStorage.removeItem(libKey)
 desktopEvent('desktop')
 frameLive(performance.now())
 desktopEvent('move 400 300 800 600')
 if(!touch||touch.x!==liveCanvas.width/2||touch.y!==liveCanvas.height/2)throw Error('Puntero')
 for(let i=0;i<12;i++){
  $('fx').selectedIndex=i;tune();frameLive(performance.now())
  if(active.fx!==i)throw Error('Efecto '+i)
 }
 desktopEvent('pause')
 if(!suspended)throw Error('Pausa')
 desktopEvent('resume');desktopEvent('editor')
 $('editMode').click()
 $('exportBtn').click()
 $('secs').value='3'
 for(const fps of [0,60,90]){
  if(fps){
   $('fps').value=String(fps)
   if(+$('fps').value!==fps)throw Error('FPS no disponibles')
  }
  $('save').hidden=true
  $(fps?'rec':'png').click()
  await wait(()=>!$('save').hidden)
  const file=await (await fetch($('save').href)).blob()
  if(file.size<500)throw Error('Archivo vacío')
  await original(file)
  if(!fps){
   reset();size()
  }else{
   if(!Number.isFinite(v.duration)||Math.abs(v.duration-3)>.01)throw Error('Duración: '+v.duration)
   const data=await new Promise((ok,no)=>{
     const reader=new FileReader()
     reader.onload=()=>ok(reader.result.split(',')[1])
     reader.onerror=no
     reader.readAsDataURL(file)
   })
   clips.push(data)
  }
  results.push(file.type+' 1280x720 '+file.size+' '+fps)
 }
 $('sheet').close()
 $('liveMode').click()
 if(active.kind!==1)throw Error('Video interactivo')
 await wait(()=>!v.paused&&v.readyState>=2)
 $('videoLight').value='40'
 $('videoLight').oninput()
 let visible=false
 for(let i=0;i<30&&!visible;i++){
  await new Promise(resolve=>setTimeout(resolve,70))
  visible=animateGrid(active,performance.now()).length>0
 }
 if(!visible)throw Error('Video vacío, luz máxima '+sampler.getImageData(0,0,active.w,active.h).data.reduce((m,x,i)=>i%4===3?m:Math.max(m,x),0))
 $('freeze').click()
 if(active.kind||!v.paused)throw Error('Fotograma')
 return {summary:results.join(', '),clips}
})().then(r=>window.chrome.webview.postMessage('PASS '+JSON.stringify(r))).catch(e=>window.chrome.webview.postMessage('FAIL '+e))