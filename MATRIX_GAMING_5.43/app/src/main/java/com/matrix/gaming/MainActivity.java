package com.matrix.gaming;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.graphics.*;
import android.content.Context;
import android.view.MotionEvent;
import java.util.Random;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        setContentView(new MatrixHome(this));
    }

    static class MatrixHome extends View {
        final Paint p = new Paint(3);
        final String[] names = {"Home","Tools","Games","World","PS2","Friends","Trophies","Media"};
        final String[] glyphs = {"⌂","▣","♟","◎","▶","●","★","▤"};
        int selected = 0;
        long start = System.currentTimeMillis();
        float downX;
        MatrixHome(Context c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }

        void paint(Canvas c, int color, float size) { p.setColor(color); p.setTextSize(size); p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD)); p.setStyle(Paint.Style.FILL); p.setShadowLayer(0,0,0,Color.TRANSPARENT); }
        @Override protected void onDraw(Canvas c) {
            float w=getWidth(), h=getHeight(), t=(System.currentTimeMillis()-start)/1000f;
            c.drawColor(Color.rgb(2,8,25));
            p.setShader(new LinearGradient(0,0,w,h, new int[]{0xff02091c,0xff06285a,0xff010817},null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p); p.setShader(null);
            // star field
            Random r=new Random(43);
            for(int i=0;i<115;i++){ float x=r.nextFloat()*w, y=r.nextFloat()*h*.76f; p.setColor(0x5588caff); c.drawCircle(x,y,r.nextFloat()*1.4f+.3f,p); }
            // luminous planet horizon
            float px=w*.73f, py=h*.28f, radius=h*.31f;
            p.setShader(new RadialGradient(px,py,radius,new int[]{0xff9bdcff,0xff1675dc,0xff061a43,0x00020a20},null,Shader.TileMode.CLAMP));
            c.drawCircle(px,py,radius,p); p.setShader(null);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.2f);
            for(int i=0;i<8;i++){ p.setColor(0x223ba8ff); c.drawArc(px-radius+i*5,py-radius+i*3,px+radius-i*5,py+radius-i*3,190,155,false,p); }
            p.setStyle(Paint.Style.FILL);
            // flowing blue energy ribbons
            for(int k=0;k<5;k++){
                Path path=new Path();
                float base=h*(.39f+k*.105f);
                path.moveTo(0,base);
                for(int x=0;x<=w;x+=12){ float y=base+(float)Math.sin(x/w*7.5+t*.8+k*.7)*h*.075f+(float)Math.sin(x/w*13-t+k)*h*.018f; path.lineTo(x,y); }
                p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(k==0?4:2.1f);
                p.setColor(k%2==0?0xaa168cff:0x8865caff); p.setShadowLayer(13,0,0,0xff087dff); c.drawPath(path,p); p.clearShadowLayer(); p.setStyle(Paint.Style.FILL);
            }
            // Header
            paint(c,Color.WHITE,h*.075f); c.drawText("PS3",w*.045f,h*.105f,p);
            paint(c,0xff33aaff,h*.047f); c.drawText("4K PRO",w*.047f,h*.155f,p);
            paint(c,Color.WHITE,h*.042f); c.drawText("◷  12:45 AM",w*.79f,h*.075f,p);
            paint(c,0xffd5eaff,h*.032f); c.drawText("MATRIX SYSTEM",w*.81f,h*.125f,p);
            // XMB icons
            float left=w*.10f, gap=w*.105f, cy=h*.49f;
            for(int i=0;i<names.length;i++){
                float x=left+i*gap;
                if(i==selected){
                    p.setColor(0x332b9dff); p.setStyle(Paint.Style.FILL); c.drawRoundRect(x-w*.045f,cy-h*.09f,x+w*.045f,cy+h*.095f,14,14,p);
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2); p.setColor(0xff42baff); p.setShadowLayer(18,0,0,0xff168cff);
                    c.drawRoundRect(x-w*.045f,cy-h*.09f,x+w*.045f,cy+h*.095f,14,14,p); p.clearShadowLayer(); p.setStyle(Paint.Style.FILL);
                }
                paint(c,i==selected?Color.WHITE:(i==4?0xff00bfff:0xffeaf4ff),h*.105f);
                c.drawText(glyphs[i],x-p.measureText(glyphs[i])/2,cy+h*.032f,p);
                if(i==selected){ paint(c,Color.WHITE,h*.044f); c.drawText(names[i],x-p.measureText(names[i])/2,cy+h*.155f,p); }
            }
            // Footer title and selected tile info
            paint(c,Color.WHITE,h*.052f); c.drawText("MATRIX GAMING",w*.04f,h*.865f,p);
            paint(c,0xffb8dfff,h*.026f); c.drawText("PLAY MORE  •  ENJOY MORE",w*.045f,h*.925f,p);
            paint(c,0xff56baff,h*.12f); c.drawText("▶",w*.89f,h*.91f,p);
            postInvalidateDelayed(40);
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_DOWN){ downX=e.getX(); return true; }
            if(e.getAction()==MotionEvent.ACTION_UP){
                float dx=e.getX()-downX;
                if(Math.abs(dx)>35) selected=Math.max(0,Math.min(names.length-1,selected+(dx<0?1:-1)));
                else { float left=getWidth()*.10f, gap=getWidth()*.105f; int n=Math.round((e.getX()-left)/gap); if(n>=0&&n<names.length) selected=n; }
                invalidate(); return true;
            }
            return true;
        }
    }
}
