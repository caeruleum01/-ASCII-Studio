using System.Runtime.InteropServices;
using System.Text;

partial class Studio
{
    [DllImport("user32.dll", CharSet=CharSet.Unicode)]
    static extern IntPtr FindWindowEx(IntPtr parent, IntPtr after, string cls, string title);
    [DllImport("user32.dll", SetLastError=true)]
    static extern IntPtr SetParent(IntPtr child, IntPtr parent);
    [DllImport("user32.dll")] static extern IntPtr GetParent(IntPtr child);
    [DllImport("user32.dll")] static extern bool IsWindow(IntPtr h);
    [DllImport("user32.dll")] static extern bool IsWindowVisible(IntPtr h);
    [DllImport("user32.dll")] static extern IntPtr WindowFromPoint(Point p);
    [DllImport("user32.dll")] static extern IntPtr GetAncestor(IntPtr h, uint flags);
    [DllImport("user32.dll", CharSet=CharSet.Unicode)]
    static extern int GetClassName(IntPtr h, StringBuilder s, int count);
    [DllImport("user32.dll")] static extern bool ScreenToClient(IntPtr h, ref Point p);
    [DllImport("user32.dll", CharSet=CharSet.Unicode)]
    static extern IntPtr SendMessageTimeout(IntPtr hwnd,uint msg,IntPtr w,IntPtr l,uint flags,uint ms,out IntPtr result);

    // Explorer owns this undocumented layer. Never attach above the icon view.
    static IntPtr DesktopLayer()
    {
        var prog=FindWindowEx(0,0,"Progman",null);
        if(prog==0)return 0;
        SendMessageTimeout(prog,0x052C,13,0,2,700,out _);
        SendMessageTimeout(prog,0x052C,13,1,2,700,out _);
        var icon=FindWindowEx(prog,0,"SHELLDLL_DefView",null);
        if(icon!=0){
            var layer=FindWindowEx(prog,icon,"WorkerW",null);
            if(layer!=0 && IsWindowVisible(layer))return layer;
        }
        for(IntPtr top=FindWindowEx(0,0,null,null);top!=0;top=FindWindowEx(0,top,null,null)){
            if(FindWindowEx(top,0,"SHELLDLL_DefView",null)==0)continue;
            var layer=FindWindowEx(0,top,"WorkerW",null);
            if(layer!=0 && IsWindowVisible(layer) && FindWindowEx(layer,0,"SHELLDLL_DefView",null)==0)return layer;
        }
        return 0;
    }

    readonly System.Windows.Forms.Timer clock=new(){Interval=33};
    readonly NotifyIcon tray=new(){Icon=SystemIcons.Application,Text="ASCII Studio · Volver al editor"};
    readonly ToolStripMenuItem pauseItem=new("Pausar");
    Form surface;
    IntPtr layer;
    Point? previous;
    bool paused;
    void SetupDesktop()
    {
        var menu=new ContextMenuStrip();
        menu.Items.Add("Volver al editor",null,(_,_)=>RestoreEditor());
        menu.Items.Add(pauseItem);
        pauseItem.Click+=(_,_)=>PauseDesktop(!paused);
        menu.Items.Add("Salir",null,(_,_)=>Close());
        tray.ContextMenuStrip=menu;
        tray.DoubleClick+=(_,_)=>RestoreEditor();
        clock.Tick+=(_,_)=>PollDesktop();
        FormClosing+=(_,_)=>{
            clock.Stop();
            tray.Visible=false;
            if(surface!=null && !browser.IsDisposed)Controls.Add(browser);
            surface?.Dispose();
            surface=null;
            tray.Dispose();clock.Dispose();menu.Dispose();
        };
    }
    void Message(string value)=>browser.CoreWebView2.PostWebMessageAsString(value);
    void PauseDesktop(bool state)
    {
        paused=state;
        pauseItem.Text=state?"Reanudar":"Pausar";
        Message(state?"pause":"resume");
    }
    void FitDesktop()
    {
        var screen=Screen.PrimaryScreen.Bounds;
        var p=screen.Location;
        if(!ScreenToClient(layer,ref p))throw new InvalidOperationException();
        surface.Bounds=new Rectangle(p,screen.Size);
    }
    void Attach(IntPtr target)
    {
        if(surface!=null)return;
        if(target==0)throw new InvalidOperationException();
        layer=target;
        surface=new Form{TopLevel=false,FormBorderStyle=FormBorderStyle.None,BackColor=Color.Black,ShowInTaskbar=false};
        SetParent(surface.Handle,layer);
        if(GetParent(surface.Handle)!=layer)throw new InvalidOperationException();
        FitDesktop();
        surface.Controls.Add(browser);
        surface.Show();
        if(!check){
            tray.Visible=true;
            Hide();
            clock.Start();
            tray.ShowBalloonTip(4000,"ASCII Studio","Doble clic aquí para volver al editor.",ToolTipIcon.Info);
        }
        Message("desktop");
    }
    void RestoreEditor()
    {
        clock.Stop();tray.Visible=false;
        if(surface==null)return;
        if(browser.IsDisposed){Close();return;}
        Controls.Add(browser);
        surface.Dispose();surface=null;previous=null;
        paused=false;pauseItem.Text="Pausar";
        Show();Activate();
        Message("editor");
    }
    void PollDesktop()
    {
        if(surface==null)return;
        if(!IsWindow(layer)||!IsWindowVisible(layer)||surface.IsDisposed){RestoreEditor();return;}
        if(paused)return;
        var point=Cursor.Position;
        if(point==previous)return;
        previous=point;
        var root=GetAncestor(WindowFromPoint(point),2);
        var cls=new StringBuilder(80);
        GetClassName(root,cls,80);
        if(cls.ToString() is not ("WorkerW" or "Progman"))return;
        var p=browser.PointToClient(point);
        if(browser.ClientRectangle.Contains(p))Message($"move {p.X} {p.Y} {browser.Width} {browser.Height}");
    }
    void DesktopRequest(string value)
    {
        if(value=="restore"){RestoreEditor();return;}
        if(value!="apply"||surface!=null)return;
        try{Attach(DesktopLayer());}
        catch{
            RestoreEditor();
            MessageBox.Show(this,"No se encontró una capa compatible detrás de los iconos. Puedes usar Ampliar en el editor.","ASCII Studio");
        }
    }
}