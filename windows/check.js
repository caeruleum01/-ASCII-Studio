(async()=>{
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
 return {summary:results.join(', '),clips}
})().then(r=>window.chrome.webview.postMessage('PASS '+JSON.stringify(r))).catch(e=>window.chrome.webview.postMessage('FAIL '+e))