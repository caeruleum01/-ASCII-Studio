// Decodificar cada archivo y comprobar tanto la duración como el instante de cada cuadro.
const fs=require('node:fs')
const {execFileSync}=require('node:child_process')
const input=fs.readFileSync('check.log','utf8')
if(!input.startsWith('PASS '))throw Error(input.slice(0,180))
const {summary,clips}=JSON.parse(input.slice(5))
console.log(summary)
const probe=process.argv[2]||'ffprobe'
if(clips.length!==2)throw Error('Faltan videos')
for(const [i,fps] of [60,90].entries()){
 const path='control-'+fps+'.video'
 fs.writeFileSync(path,Buffer.from(clips[i],'base64'))
 const info=JSON.parse(execFileSync(probe,['-v','error','-select_streams','v:0','-show_frames','-show_entries','frame=best_effort_timestamp_time:stream=codec_name,width,height:format=duration','-of','json',path],{encoding:'utf8'}))
 const {frames,streams:[st],format}=info
 const duration=+format.duration
 const drift=Math.max(...frames.map((frame,k)=>Math.abs(Number(frame.best_effort_timestamp_time)-k/fps)))
 console.log('MEDICION',fps,st.codec_name,st.width,st.height,frames.length,duration,drift)
 if(st.width!==1280||st.height!==720||frames.length!==3*fps||!(Math.abs(duration-3)<.005)||!(drift<.0011))throw Error('Error de sincronización')
 fs.unlinkSync(path)
}
fs.unlinkSync('check.log')
