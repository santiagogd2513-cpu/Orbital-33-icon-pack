package co.rutacolombia.sim;

import android.annotation.SuppressLint;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import java.util.*;

/** One canvas keeps simultaneous steering and pedal touches independent. */
final class DrivingHud extends View {
    private final MainActivity game;
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<String,RectF> buttons=new LinkedHashMap<>();
    private float scale,w,h;
    private static final int WHITE=0xfff2f0e9,GOLD=0xffe5b75e, PANEL=0xe0142633;
    DrivingHud(MainActivity game) {super(game);this.game=game;setContentDescription("Controles de conducción: dirección a la izquierda, freno y acelerador a la derecha");setFocusable(true);}
    private void text(Canvas c,String t,float x,float y,float size,int color,boolean bold) {
        ink.setColor(color);ink.setTextSize(size*scale);ink.setTypeface(bold?Typeface.create("sans-serif",Typeface.BOLD):Typeface.create("sans-serif",Typeface.NORMAL));c.drawText(t,x,y,ink);
    }
    private void panel(Canvas c,float x,float y,float width,float height,int color) {ink.setColor(color);c.drawRoundRect(x,y,x+width,y+height,12*scale,12*scale,ink);}
    private int controlColor(String key) {
        if ("gas".equals(key)) return 0xff176b62;
        if ("brake".equals(key)) return 0xff8f3d43;
        if ("left".equals(key)||"right".equals(key)) return 0xff1c5270;
        if ("camera".equals(key)||"quality".equals(key)) return 0xff665331;
        return PANEL;
    }
    private void button(Canvas c,String key,String label,float x,float y,float width,float height,boolean pressed) {
        RectF r=new RectF(x,y,x+width,y+height);buttons.put(key,r);
        int color=pressed?0xffd19d45:controlColor(key);panel(c,x,y,width,height,color);
        ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(1.5f*scale);ink.setColor(0x88ffffff);c.drawRoundRect(r,16*scale,16*scale,ink);ink.setStyle(Paint.Style.FILL);
        ink.setTextAlign(Paint.Align.CENTER);text(c,label,x+width/2,y+height/2+5*scale,14,WHITE,true);ink.setTextAlign(Paint.Align.LEFT);
    }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);w=getWidth();h=getHeight();scale=Math.min(w/960f,h/480f);buttons.clear();
        float pad=24*scale;
        panel(c,pad,pad,296*scale,66*scale,PANEL);
        text(c,"RUTA COLOMBIA",pad+16*scale,pad+24*scale,15,GOLD,true);
        text(c,"BOGOTÁ  /  MEDELLÍN · 2015",pad+16*scale,pad+47*scale,13,WHITE,false);
        button(c,"quality",game.graphics.ultra?"ULTRA":"ALTO",w-312*scale,pad,85*scale,38*scale,false);
        button(c,"camera","CÁMARA",w-217*scale,pad,90*scale,38*scale,false);
        button(c,"pause",game.paused?"VOLVER":"PAUSA",w-117*scale,pad,93*scale,38*scale,false);
        if(game.paused) {
            panel(c,w*.25f,h*.25f,w*.5f,h*.54f,0xef10222d);
            float x=w*.25f+28*scale, y=h*.25f;
            text(c,"CORDILLERA / TRAMO DE PRUEBAS",x,y+32*scale,12,GOLD,true);
            text(c,"La carretera empieza aquí.",x,y+69*scale,24,WHITE,true);
            text(c,"24 km condensados · conducción libre · coche de pruebas",x,y+98*scale,13,WHITE,false);
            text(c,"Corredor histórico recreado por sectores de 2015.",x,y+121*scale,12,0xffb6c5c9,false);
            button(c,"start","CONDUCIR",x,y+148*scale,180*scale,44*scale,true);
            button(c,"reset","REINICIAR",x+192*scale,y+148*scale,140*scale,44*scale,false);
            return;
        }
        panel(c,w/2-96*scale,h-110*scale,192*scale,86*scale,PANEL);
        text(c,game.speedText(),w/2-77*scale,h-54*scale,46,WHITE,true);
        text(c,"km/h",w/2+26*scale,h-59*scale,12,GOLD,true);
        text(c,(game.vehicle.reverse?"R":"D"+game.vehicle.gear)+"   "+(int)game.vehicle.rpm+" rpm",w/2-76*scale,h-34*scale,12,0xffb6c5c9,false);
        button(c,"left","◀",pad,h-106*scale,85*scale,82*scale,game.vehicle.steering<0);
        button(c,"right","▶",pad+98*scale,h-106*scale,85*scale,82*scale,game.vehicle.steering>0);
        button(c,"brake","FRENO",w-214*scale,h-106*scale,82*scale,82*scale,game.vehicle.brake>0);
        button(c,"gas","GAS",w-119*scale,h-132*scale,95*scale,108*scale,game.vehicle.throttle>0);
        button(c,"reverse",game.vehicle.reverse?"R → D":"D → R",w-119*scale,h-180*scale,95*scale,36*scale,false);
        button(c,"wet",game.vehicle.wet?"MOJADO":"SECO",pad,h-160*scale,85*scale,36*scale,game.vehicle.wet);
        button(c,"reset","REINICIAR",pad+98*scale,h-160*scale,100*scale,36*scale,false);
        text(c,String.format(Locale.US,"%.0f FPS · %.2f / 24.00 km",game.fps,Math.max(0,-game.vehicle.z/1000)),pad,pad+88*scale,12,WHITE,false);
        if(game.vehicle.offRoad())text(c,"FUERA DEL ASFALTO",w/2-92*scale,38*scale,13,GOLD,true);
        if(-game.vehicle.z>Road.LENGTH-16)text(c,"FIN DEL TRAMO · REINICIAR PARA VOLVER",w/2-170*scale,h*.38f,15,GOLD,true);
    }
    @Override public boolean performClick() {super.performClick();return true;}
    @Override @SuppressLint("ClickableViewAccessibility") public boolean onTouchEvent(MotionEvent event) {
        int action=event.getActionMasked(), index=event.getActionIndex();
        if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN) {
            float x=event.getX(index),y=event.getY(index);
            for(var entry:buttons.entrySet()) if(entry.getValue().contains(x,y)) {
                switch(entry.getKey()) {
                    case "start": game.paused=false; break;
                    case "pause": game.togglePause(); break;
                    case "quality": game.graphics.setQuality(!game.graphics.ultra); break;
                    case "camera": game.graphics.cameraMode=(game.graphics.cameraMode+1)%3;game.graphics.resetCamera();break;
                    case "reverse": game.vehicle.toggleReverse(); break;
                    case "wet": game.vehicle.wet=!game.vehicle.wet; break;
                    case "reset": game.reset(); break;
                    default: break;
                }
                break;
            }
        }
        game.vehicle.clearInputs();
        if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_UP) {performClick();return true;}
        if(game.paused)return true;
        for(int p=0;p<event.getPointerCount();p++) {
            if(action==MotionEvent.ACTION_POINTER_UP&&p==index)continue;
            float x=event.getX(p),y=event.getY(p);
            if(inside("left",x,y))game.vehicle.steering-=1;
            if(inside("right",x,y))game.vehicle.steering+=1;
            if(inside("gas",x,y))game.vehicle.throttle=1;
            if(inside("brake",x,y))game.vehicle.brake=1;
        }
        return true;
    }
    private boolean inside(String key,float x,float y) {RectF r=buttons.get(key);return r!=null&&r.contains(x,y);}
}
