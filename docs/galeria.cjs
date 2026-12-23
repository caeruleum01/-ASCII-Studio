// Ejecutar desde la raíz con Playwright y Chrome instalados.
const { chromium } = require('playwright-core')
const fs = require('node:fs')
const { pathToFileURL } = require('node:url')
const { resolve } = require('node:path')
async function generar(){
 const browser = await chromium.launch({channel:'chrome'})
 try {
  const page = await browser.newPage()
  await page.goto(pathToFileURL(resolve('index.html')).href)
  await page.setInputFiles('#file','docs/luna.webp')
  await page.waitForFunction(()=>src && !loading)
  await page.evaluate(()=>{
    play(false)
    $('ratio').value='16:9'
    $('density').value=144
    $('res').value=720
    $('gain').value=170
    $('motion').selectedIndex=1
    full=true
  })
  for(const [nombre,paleta,caracteres] of [['violeta',0,0],['binario',3,1],['hexadecimal',1,2]]){
    const png=await page.evaluate(([color,chars])=>{
      $('color').selectedIndex=color
      $('chars').selectedIndex=chars
      size()
      if(c.width!==1280||c.height!==720)throw Error('Tamaño inesperado')
      return c.toDataURL().split(',')[1]
    },[paleta,caracteres])
    const data=Buffer.from(png,'base64')
    if(data.length<15000)throw Error('Revisar la imagen '+nombre)
    fs.writeFileSync('docs/'+nombre+'.png',data)
  }
  await page.evaluate(async encoded=>{
    reset()
    $('ratio').value='1:1'
    $('density').value=64
    $('res').value=360
    $('gain').value=150
    $('color').selectedIndex=0
    $('chars').selectedIndex=0
    $('motion').selectedIndex=0
    window.logo=new Image()
    logo.src='data:image/png;base64,'+encoded
    await logo.decode()
    window.portada=document.createElement('canvas')
    portada.width=1200;portada.height=300
  },fs.readFileSync('docs/logo.png','base64'))
  for(let i=0;i<36;i++){
    const frame=await page.evaluate(i=>{
      t=i/36*Number($('secs').value)
      size()
      const b=portada.getContext('2d')
      b.fillStyle='#030309';b.fillRect(0,0,1200,300)
      b.drawImage(c,844,-30,360,360)
      b.drawImage(logo,37,58,184,184)
      b.fillStyle='#f4f2ff';b.font='bold 81px monospace'
      b.fillText('ASCII',240,165)
      b.fillStyle='#ac88ff';b.fillText('Studio',526,165)
      b.fillStyle='#66e0ff';b.font='24px monospace'
      b.fillText('Fondos animados con caracteres',244,218)
      return portada.toDataURL().split(',')[1]
    },i)
    fs.writeFileSync('frames/'+String(i).padStart(2,'0')+'.png',Buffer.from(frame,'base64'))
  }
 }finally{await browser.close()}
}
generar().catch(e=>{console.error(e);process.exitCode=1})
