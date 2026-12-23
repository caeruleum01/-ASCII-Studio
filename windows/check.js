(async()=>{
 const wait=async test=>{
  for(let i=0;i<150;i++){
   if(test())return
   await new Promise(resolve=>setTimeout(resolve,100))
  }
  throw Error('Timeout '+test+' '+msg.textContent)
 }
 const results=[]
 $('secs').value='3'
 for(const id of ['png','rec']){
  $('save').hidden=true
  $(id).click()
  await wait(()=>!$('save').hidden)
  const file=await (await fetch($('save').href)).blob()
  if(file.size<500)throw Error('Empty output')
  const transfer=new DataTransfer()
  transfer.items.add(new File([file],$('save').download,{type:file.type}))
  $('file').files=transfer.files
  await $('file').onchange({target:$('file')})
  if(!src||(src.videoWidth||src.naturalWidth)!==1280||(src.videoHeight||src.naturalHeight)!==720)throw Error('Import or dimensions')
  results.push(file.type+' 1280x720 '+file.size)
 }
 window.chrome.webview.postMessage('PASS '+results.join(', '))
})().catch(e=>window.chrome.webview.postMessage('FAIL '+e))