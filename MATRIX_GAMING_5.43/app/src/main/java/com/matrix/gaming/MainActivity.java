package com.matrix.gaming;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.graphics.*;
import android.content.Context;
import android.content.Intent;
import android.app.AlertDialog;
import android.widget.Toast;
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

    void openSection(int index) {
        String[] titles = {"Home","Tools","Games","World","PS2","Friends","Trophies","Media"};
        String[] details = {
            "MATRIX GAMING home screen.",
            "Tools: app settings, display options and controller setup.",
            "Games: your local game library. Add games from device storage.",
            "World: MATRIX project information and update status.",
            "PS2: launch the integrated ARMSX2 emulator.",
            "Friends: local player profiles and multiplayer information.",
            "Trophies: achievements tracked by supported games.",
            "Media: browse screenshots and videos saved on your device."
        };
        if (index == 4) {
            try {
                Intent intent = new Intent();
                intent.setClassName(getPackageName(), "com.armsx2.Main");
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "PS2 engine is not integrated in this build yet.", Toast.LENGTH_LONG).show();
            }
            return;
        }
        new AlertDialog.Builder(this)
            .setTitle(titles[index])
            .setMessage(details[index])
            .setPositiveButton("OK", null)
            .show();
    }

    static class MatrixHome extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final String[] names = {"Home","Tools","Games","World","PS2","Friends","Trophies","Media"};
        final String[] glyphs = {"⌂","▣","♟","◎","▶","●","★","▤"};
        final float[] sx = new float[150], sy = new float[150], speed = new float[150], radius = new float[150], phase = new float[150];
        int selected = 0;
        long start = System.currentTimeMillis();
        float downX;
        MatrixHome(Context c) {
            super(c);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            Random r = new Random(543);
            for (int i=0;i<sx.length;i++) {
                sx[i]=r.nextFloat(); sy[i]=r.nextFloat();
                speed[i]=8+r.nextFloat()*32; radius[i]=.5f+r.nextFloat()*2.1f;
                phase[i]=r.nextFloat()*6.28f;
            }
        }
        void text(Canvas c, int color, float size) {
            p.setShader(null); p.setColor(color); p.setTextSize(size);
            p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            p.setStyle(Paint.Style.FILL); p.clearShadowLayer();
        }
        @Override protected void onDraw(Canvas c) {
            float w=getWidth(), h=getHeight(), t=(System.currentTimeMillis()-start)/1000f;
            c.drawColor(Color.rgb(2,8,25));
            p.setShader(new LinearGradient(0,0,w,h,new int[]{0xff02091c,0xff06285a,0xff010817},null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p); p.setShader(null);
            for(int i=0;i<sx.length;i++) {
                float x=sx[i]*w+(float)Math.sin(t*.32f+phase[i])*12;
                float y=((sy[i]*h-t*speed[i])%(h*.82f)+h*.82f)%(h*.82f);
                int a=90+(int)(100*(.5f+.5f*Math.sin(t*2+phase[i])));
                p.setColor(Color.argb(a,90,185,255)); p.setShadowLayer(7,0,0,0xff168cff);
                c.drawCircle(x,y,radius[i],p); p.clearShadowLayer();
            }
            float px=w*.73f, py=h*.27f, pr=h*.29f;
            p.setShader(new RadialGradient(px-pr*.18f,py-pr*.22f,pr*1.25f,
                new int[]{0xffe3f7ff,0xff55b9ff,0xff1162bd,0xff061a43,0x00020a20},
                new float[]{0f,.24f,.58f,.82f,1f},Shader.TileMode.CLAMP));
            c.drawCircle(px,py,pr,p); p.setShader(null);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.3f);
            for(int i=0;i<9;i++){p.setColor(0x303ba8ff);c.drawArc(px-pr+i*5,py-pr+i*3,px+pr-i*5,py+pr-i*3,190,155,false,p);}
            p.setStyle(Paint.Style.FILL);
            for(int k=0;k<6;k++){
                Path path=new Path(); float base=h*(.39f+k*.095f); path.moveTo(0,base);
                for(int x=0;x<=w;x+=8){float y=base+(float)Math.sin(x/w*7.5+t*.8+k*.7)*h*.075f+(float)Math.sin(x/w*13-t+k)*h*.018f;path.lineTo(x,y);}
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(k==0?4.2f:2.2f);p.setColor(k%2==0?0xaa168cff:0x8865caff);
                p.setShadowLayer(15,0,0,0xff087dff);c.drawPath(path,p);p.clearShadowLayer();p.setStyle(Paint.Style.FILL);
            }
            text(c,Color.WHITE,h*.075f);c.drawText("PS3",w*.045f,h*.105f,p);
            text(c,0xff33aaff,h*.047f);c.drawText("4K PRO",w*.047f,h*.155f,p);
            text(c,Color.WHITE,h*.042f);c.drawText("MATRIX",w*.82f,h*.075f,p);
            text(c,0xffd5eaff,h*.029f);c.drawText("GAMING SYSTEM",w*.81f,h*.125f,p);
            float left=w*.10f,gap=w*.105f,cy=h*.49f;
            for(int i=0;i<names.length;i++){
                float x=left+i*gap;
                if(i==selected){
                    p.setColor(0x332b9dff);p.setStyle(Paint.Style.FILL);c.drawRoundRect(x-w*.045f,cy-h*.09f,x+w*.045f,cy+h*.095f,14,14,p);
                    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(0xff42baff);p.setShadowLayer(18,0,0,0xff168cff);
                    c.drawRoundRect(x-w*.045f,cy-h*.09f,x+w*.045f,cy+h*.095f,14,14,p);p.clearShadowLayer();p.setStyle(Paint.Style.FILL);
                }
                text(c,i==selected?Color.WHITE:(i==4?0xff00bfff:0xffeaf4ff),h*.105f);
                c.drawText(glyphs[i],x-p.measureText(glyphs[i])/2,cy+h*.032f,p);
                if(i==selected){text(c,Color.WHITE,h*.044f);c.drawText(names[i],x-p.measureText(names[i])/2,cy+h*.155f,p);}
            }
            text(c,Color.WHITE,h*.052f);c.drawText("MATRIX GAMING",w*.04f,h*.865f,p);
            text(c,0xffb8dfff,h*.026f);c.drawText("PLAY MORE  •  ENJOY MORE",w*.045f,h*.925f,p);
            text(c,0xff56baff,h*.12f);c.drawText("▶",w*.89f,h*.91f,p);
            postInvalidateDelayed(33);
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();return true;}
            if(e.getAction()==MotionEvent.ACTION_UP){
                float dx=e.getX()-downX;
                if(Math.abs(dx)>35)selected=Math.max(0,Math.min(names.length-1,selected+(dx<0?1:-1)));
                else{float left=getWidth()*.10f,gap=getWidth()*.105f;int n=Math.round((e.getX()-left)/gap);if(n>=0&&n<names.length)selected=n;}
                ((MainActivity)getContext()).openSection(selected);
                invalidate();return true;
            }
            return true;
        }
    }
}