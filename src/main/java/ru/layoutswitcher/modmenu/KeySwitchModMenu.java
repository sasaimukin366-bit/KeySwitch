package ru.layoutswitcher.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import ru.layoutswitcher.KeySwitchConfig;
import ru.layoutswitcher.LayoutDictionary;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class KeySwitchModMenu implements ModMenuApi {
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() { return KeySwitchMainScreen::new; }
    private static final int PANEL=0xE9161D30, EDGE=0xFF8A4DCC, ACCENT=0xFF55D6BE, FG=0xFFF3F4FF, MUTED=0xFFADB5D1;
    private static Text txt(String s) { return Text.literal(s); }
    private static void backdrop(DrawContext c,int w,int h) {
        c.fillGradient(0,0,w,h,0xFF101426,0xFF24132E);
        int gx=(int)((Util.getMeasuringTimeMs()/18L)%(w+180))-90;
        c.fillGradient(gx-100,0,gx+100,h,0x183E9BFF,0x003E9BFF);
        int x=w/2-172,y=h/2-112;
        c.fill(x-2,y-2,x+174,y+226,EDGE);
        c.fillGradient(x,y,x+172,y+224,PANEL,0xF51A203A);
        c.fill(x+14,y+43,x+158,y+45,ACCENT);
    }
    private static String lang(String id) { var l=LayoutDictionary.get(id); return l==null?id:l.name(); }

    private static final class KeySwitchMainScreen extends Screen {
        private final Screen parent;
        KeySwitchMainScreen(Screen parent) { super(txt("KeySwitch")); this.parent=parent; }
        @Override protected void init() {
            int x=width/2-145,y=height/2-52;
            addDrawableChild(ButtonWidget.builder(txt("Enabled: "+(KeySwitchConfig.isEnabled()?"ON":"OFF")),b->{
                KeySwitchConfig.setEnabled(!KeySwitchConfig.isEnabled()); b.setMessage(txt("Enabled: "+(KeySwitchConfig.isEnabled()?"ON":"OFF")));
            }).dimensions(x,y,290,34).build());
            addDrawableChild(ButtonWidget.builder(txt("When pressing /: "+lang(KeySwitchConfig.getCommandLanguage())),b->
                client.setScreen(new LanguagePickerScreen(this,true))).dimensions(x,y+47,290,34).build());
            addDrawableChild(ButtonWidget.builder(txt("When pressing T: "+lang(KeySwitchConfig.getChatLanguage())),b->
                client.setScreen(new LanguagePickerScreen(this,false))).dimensions(x,y+94,290,34).build());
        }
        @Override public void render(DrawContext c,int mx,int my,float d) {
            backdrop(c,width,height);
            c.drawCenteredTextWithShadow(textRenderer,"KEYSWITCH",width/2,height/2-88,FG);
            c.drawCenteredTextWithShadow(textRenderer,"INPUT LAYOUT CONTROL",width/2,height/2-70,MUTED);
            super.render(c,mx,my,d);
            c.drawCenteredTextWithShadow(textRenderer,"Separate layouts for chat and commands",width/2,height/2+83,MUTED);
        }
        @Override public void close() { if(client!=null)client.setScreen(parent); }
    }

    private static final class LanguagePickerScreen extends Screen {
        private static final int ROWS=7;
        private final Screen parent; private final boolean command;
        private final List<LayoutDictionary.Layout> filtered=new ArrayList<>();
        private final List<ButtonWidget> rowButtons=new ArrayList<>();
        private TextFieldWidget search; private int offset;
        LanguagePickerScreen(Screen parent,boolean command) { super(txt("Select language"));this.parent=parent;this.command=command; }
        @Override protected void init() {
            int x=width/2-145,top=height/2-132;
            search=addDrawableChild(new TextFieldWidget(textRenderer,x,top+42,290,25,txt("Search")));
            search.setPlaceholder(txt("Search language..."));
            search.setChangedListener(v->{offset=0;filter();});
            for(int i=0;i<ROWS;i++){
                final int row=i;
                rowButtons.add(addDrawableChild(ButtonWidget.builder(txt(""),b->choose(row)).dimensions(x,top+76+i*30,290,26).build()));
            }
            addDrawableChild(ButtonWidget.builder(txt("Back"),b->client.setScreen(parent)).dimensions(x,top+76+ROWS*30+7,290,27).build());
            filter();
        }
        private void filter() {
            filtered.clear(); String q=search==null?"":search.getText().trim().toLowerCase(Locale.ROOT);
            for(var l:LayoutDictionary.all()) if(q.isEmpty()||l.name().toLowerCase(Locale.ROOT).contains(q)||l.id().toLowerCase(Locale.ROOT).contains(q)) filtered.add(l);
            offset=Math.min(offset,Math.max(0,filtered.size()-ROWS));
            for(int i=0;i<rowButtons.size();i++){
                int n=offset+i; var b=rowButtons.get(i);
                if(n<filtered.size()){
                    var l=filtered.get(n); String selected=command?KeySwitchConfig.getCommandLanguage():KeySwitchConfig.getChatLanguage();
                    b.visible=true;b.active=true;b.setMessage(txt((l.id().equals(selected)?"✓  ":"    ")+l.name()));
                } else {b.visible=false;b.active=false;}
            }
        }
        private void choose(int row) {
            int n=offset+row;if(n>=filtered.size())return;String id=filtered.get(n).id();
            if(command)KeySwitchConfig.setCommandLanguage(id);else KeySwitchConfig.setChatLanguage(id);
            client.setScreen(parent);
        }
        @Override public boolean mouseScrolled(double mx,double my,double hx,double vy) {
            int old=offset;offset=Math.max(0,Math.min(offset-(int)Math.signum(vy)*2,Math.max(0,filtered.size()-ROWS)));
            if(old!=offset)filter();return true;
        }
        @Override public void render(DrawContext c,int mx,int my,float d) {
            backdrop(c,width,height);
            c.drawCenteredTextWithShadow(textRenderer,command?"COMMAND LANGUAGE":"CHAT LANGUAGE",width/2,height/2-107,FG);
            c.drawCenteredTextWithShadow(textRenderer,"Choose a language",width/2,height/2-90,MUTED);
            super.render(c,mx,my,d);
            c.drawTextWithShadow(textRenderer,filtered.isEmpty()?"No languages found":(offset+1)+"–"+Math.min(offset+ROWS,filtered.size())+" / "+filtered.size(),width/2-139,height/2+126,ACCENT);
        }
        @Override public void close(){if(client!=null)client.setScreen(parent);}
    }
}
