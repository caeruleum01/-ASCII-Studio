const fs = require('node:fs')
const source = fs.readFileSync('../index.html','utf8')
const desktop = fs.readFileSync('desktop.js','utf8')
const policy = `<meta http-equiv="Content-Security-Policy" content="default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src blob: data:; media-src blob:; connect-src blob:">`
if(!source.includes('</script></html>'))throw Error('Unexpected editor format')
fs.writeFileSync('editor.html',source.replace('<title>',policy+'<title>').replace('</script></html>',()=>';\n'+desktop+'\n</script></html>'))
