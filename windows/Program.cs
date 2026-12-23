using Microsoft.Web.WebView2.Core;
using Microsoft.Web.WebView2.WinForms;
using System.Reflection;

class Studio : Form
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
        Text = "ASCII Studio · Windows · Preliminar";
        BackColor = Color.FromArgb(9,9,17);
        MinimumSize = new Size(820,580);
        Size = new Size(1220,840);
        StartPosition = FormStartPosition.CenterScreen;
        Controls.Add(browser);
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
            string profile = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"ASCII Studio","WebView2");
            var env = await CoreWebView2Environment.CreateAsync(null,profile,check ? new CoreWebView2EnvironmentOptions("--disable-background-timer-throttling --disable-renderer-backgrounding --disable-backgrounding-occluded-windows") : null);
            await browser.EnsureCoreWebView2Async(env);
            var core = browser.CoreWebView2;
            core.Settings.AreDevToolsEnabled = false;
            core.Settings.IsWebMessageEnabled = check;
            core.Settings.AreDefaultContextMenusEnabled = false;
            core.NewWindowRequested += (_,e) => e.Handled = true;
            core.NavigationStarting += (_,e) => e.Cancel = e.Uri != "about:blank" && !e.Uri.StartsWith("data:text/html");
            core.DownloadStarting += Save;
            if(check)
            {
                core.WebMessageReceived += (_,e) => {
                    var result=e.TryGetWebMessageAsString();
                    BeginInvoke(new Action(()=>Finish(result)));
                };
                core.NavigationCompleted += async (_,e) => {
                    if(!e.IsSuccess){ Finish(e.WebErrorStatus.ToString()); return; }
                    await core.ExecuteScriptAsync(Read("check"));
                };
            }
            var html = Read("editor").Replace("</script></html>", "\n"+Read("desktop")+"\n</script></html>");
            core.NavigateToString(html);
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
                if(ext is not ("png" or "mp4" or "webm")) { e.Cancel=true; return; }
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