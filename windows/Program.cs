using Microsoft.Web.WebView2.Core;
using Microsoft.Web.WebView2.WinForms;
using System.Reflection;

partial class Studio : Form
{
    readonly WebView2 browser = new() { Dock = DockStyle.Fill };
    readonly bool check;

    [STAThread]
    static int Main(string[] args)
    {
        ApplicationConfiguration.Initialize();
        Application.Run(new Studio(args.Contains("--check")));
        return Environment.ExitCode;
    }

    Studio(bool test)
    {
        check = test;
        Text = "ASCII Studio · Windows 3.0 · Beta 1";
        BackColor = Color.FromArgb(9,9,17);
        MinimumSize = new Size(820,580);
        Size = new Size(1220,840);
        StartPosition = FormStartPosition.CenterScreen;
        Controls.Add(browser);
        SetupDesktop();
        Shown += Start;
    }

    static string Read(string name)
    {
        using var input = new StreamReader(Assembly.GetExecutingAssembly().GetManifestResourceStream(name));
        return input.ReadToEnd();
    }

    void Finish(string result)
    {
        if(check) File.WriteAllText("check.log",result);
        else MessageBox.Show(this,result,Text);
        Environment.ExitCode = result.StartsWith("PASS ") ? 0 : 1;
        Close();
    }

    async void Start(object sender, EventArgs args)
    {
        try
        {
            string profile = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"ASCII Studio",check?"Testing3":"Windows3");
            var env = await CoreWebView2Environment.CreateAsync(null,profile,new CoreWebView2EnvironmentOptions("--disable-background-timer-throttling --disable-renderer-backgrounding --disable-backgrounding-occluded-windows"));
            await browser.EnsureCoreWebView2Async(env);
            var core = browser.CoreWebView2;
            core.Settings.AreDevToolsEnabled = false;
            core.Settings.IsWebMessageEnabled = true;
            core.Settings.AreBrowserAcceleratorKeysEnabled = false;
            core.Settings.AreDefaultContextMenusEnabled = false;
            core.NewWindowRequested += (_,e) => e.Handled = true;
            const string address="https://studio.invalid/editor";
            core.NavigationStarting += (_,e) => e.Cancel = e.Uri != address;
            core.Settings.IsStatusBarEnabled=false;
            core.PermissionRequested+=(_,e)=>e.State=CoreWebView2PermissionState.Deny;
            if(!check)core.WebMessageReceived+=(_,e)=>{
                var value=e.TryGetWebMessageAsString();
                BeginInvoke(new Action(()=>DesktopRequest(value)));
            };
            core.DownloadStarting += Save;
            if(check)
            {
                core.WebMessageReceived += (_,e) => {
                    var result=e.TryGetWebMessageAsString();
                    BeginInvoke(new Action(()=>Finish(result)));
                };
                core.NavigationCompleted += async (_,e) => {
                    if(!e.IsSuccess){ Finish(e.WebErrorStatus.ToString()); return; }
                    try{
                        Attach(Handle);
                        if(GetParent(surface.Handle)!=Handle || browser.Parent!=surface)throw new Exception("Error al montar el visor");
                        PauseDesktop(true);PauseDesktop(false);
                        RestoreEditor();
                        if(browser.Parent!=this)throw new Exception("Error al recuperar el editor");
                        await core.ExecuteScriptAsync(Read("check"));
                    }catch(Exception ex){Finish(ex.ToString());}
                };
            }
            var html = Read("editor").Replace("</script></html>", "\n"+Read("desktop")+"\n</script></html>");
            html=html.Replace("3 β3","3 · Windows β1")
                .Replace("9/19.5","16/9")
                .Replace("w=72,h=88","w=144,h=46")
                .Replace("(i-w/2)/w,y=(j-h/2)/w","(i-w/2)/55,y=(j-h/2)/55")
                .Replace("u=(r*.3+g*.59+b*.11)/255","u=(r*.3+g*.59+b*.11)/255;const exposure=Math.pow(2,+$('videoLight').value/10);u=Math.min(1,u*exposure);r=Math.min(255,r*exposure);g=Math.min(255,g*exposure);b=Math.min(255,b*exposure)")
                .Replace("c.width=225;c.height=245","c.width=320;c.height=180")
                .Replace("Se guarda la cuadrícula", "El video se guarda como captura. Se guarda la cuadrícula")
                .Replace("Al aplicar se sustituye la escena interactiva de esta beta, incluso si después cancelas el selector del sistema.","Para quitar el fondo, usa el icono junto al reloj.");
            var page=System.Text.Encoding.UTF8.GetBytes(html);
            core.AddWebResourceRequestedFilter("https://studio.invalid/*",CoreWebView2WebResourceContext.All);
            core.WebResourceRequested+=(_,e)=>{
                e.Response=e.Request.Uri==address
                    ? env.CreateWebResourceResponse(new MemoryStream(page),200,"OK","Content-Type: text/html; charset=utf-8\\r\\nCache-Control: no-store")
                    : env.CreateWebResourceResponse(null,404,"Not Found","");
            };
            core.Navigate(address);
        }
        catch(WebView2RuntimeNotFoundException)
        {
            Finish("Instala Microsoft Edge WebView2 Runtime para abrir ASCII Studio.");
        }
        catch(Exception ex){ Finish(ex.ToString()); }
    }

    void Save(object sender, CoreWebView2DownloadStartingEventArgs e)
    {
        var deferral = e.GetDeferral();
        e.Handled = true;
        BeginInvoke(new Action(() => {
            try
            {
                var name = Path.GetFileName(e.ResultFilePath);
                var ext = Path.GetExtension(name).TrimStart('.').ToLowerInvariant();
                if(ext is not ("png" or "mp4" or "webm" or "asciistudio")) { e.Cancel=true; return; }
                using var dialog = new SaveFileDialog {
                    FileName=name, DefaultExt=ext, Filter=$"Archivo {ext} (*.{ext})|*.{ext}"
                };
                if(dialog.ShowDialog(this)==DialogResult.OK) e.ResultFilePath=dialog.FileName;
                else e.Cancel=true;
            }
            finally { deferral.Complete(); }
        }));
    }
}