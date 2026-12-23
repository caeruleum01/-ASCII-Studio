const {app, BrowserWindow, dialog} = require('electron')
const fs = require('node:fs')
const path = require('node:path')
const check = process.argv.includes('--check')
let win
app.enableSandbox()
app.whenReady().then(async()=>{
  win = new BrowserWindow({
    title:'ASCII Studio · Linux',width:1220,height:840,minWidth:800,minHeight:540,
    backgroundColor:'#090911',autoHideMenuBar:true,icon:path.join(__dirname,'icon.png'),
    webPreferences:{nodeIntegration:false,contextIsolation:true,sandbox:true,backgroundThrottling:!check}
  })
  win.removeMenu()
  const page=win.webContents
  page.setWindowOpenHandler(()=>({action:'deny'}))
  page.on('will-navigate',event=>event.preventDefault())
  page.session.setPermissionRequestHandler((web,permission,cb)=>cb(false))
  page.session.on('will-download',(event,item)=>{
    const name=item.getFilename()
    if(!item.getURL().startsWith('blob:')||!/^ASCII-\d+\.(png|mp4|webm)$/.test(name)){
      event.preventDefault()
      return
    }
    item.setSaveDialogOptions({title:'Guardar resultado',defaultPath:path.join(app.getPath('downloads'),name)})
    item.once('done',(_,state)=>{
      if(state==='interrupted')dialog.showErrorBox('ASCII Studio','No se pudo guardar el archivo.')
    })
  })
  await win.loadFile(path.join(__dirname,'editor.html'))
  if(check){
    const result=await page.executeJavaScript(fs.readFileSync(path.join(__dirname,'check.js'),'utf8'),true)
    fs.writeFileSync('check.log','PASS '+JSON.stringify(result))
    console.log('PASS Linux',result.summary)
    app.exit(0)
  }
}).catch(error=>{
  console.error(error)
  if(!check)dialog.showErrorBox('ASCII Studio',error.message)
  app.exit(1)
})
app.on('window-all-closed',()=>app.quit())
