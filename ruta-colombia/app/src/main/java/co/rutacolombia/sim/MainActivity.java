package co.rutacolombia.sim;

import android.app.Activity;
import android.os.Bundle;
import android.view.Choreographer;
import android.view.SurfaceView;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.util.Locale;

public final class MainActivity extends Activity implements Choreographer.FrameCallback {
    final Vehicle vehicle = new Vehicle();
    private Soundscape soundscape;
    DrivingRenderer graphics;
    private DrivingHud hud;
    boolean paused=true;
    private boolean active;
    private long previous, fpsStart;
    private double accumulator;
    private int frames;
    float fps;
    private final Choreographer scheduler=Choreographer.getInstance();
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        immersive();
        FrameLayout root=new FrameLayout(this);
        SurfaceView surface=new SurfaceView(this);
        root.addView(surface,new FrameLayout.LayoutParams(-1,-1));setContentView(root);
        restore();
        try {
            graphics=new DrivingRenderer(this,surface);
            soundscape=new Soundscape();
            graphics.setQuality(getPreferences(MODE_PRIVATE).getBoolean("ultra",true));
            hud=new DrivingHud(this);root.addView(hud,new FrameLayout.LayoutParams(-1,-1));
        } catch(Exception | LinkageError error) {
            android.util.Log.e("RutaColombia","Unable to initialize Filament",error);
            TextView message=new TextView(this);message.setTextColor(0xffffffff);message.setPadding(40,40,40,40);
            message.setText("No se pudo iniciar el renderizado.\n"+error.getClass().getSimpleName()+": "+error.getMessage());root.addView(message);
        }
    }
    @SuppressWarnings("deprecation") private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
            |android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            |android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            |android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
    @Override public void onWindowFocusChanged(boolean focused) { super.onWindowFocusChanged(focused);if(focused)immersive();else { paused=true;vehicle.clearInputs(); } }
    @Override protected void onResume() {
        super.onResume();active=true;previous=0;accumulator=0;fpsStart=0;frames=0;
        if(soundscape!=null)soundscape.start();
        scheduler.removeFrameCallback(this);scheduler.postFrameCallback(this);
    }
    @Override protected void onPause() {
        active=false;scheduler.removeFrameCallback(this);paused=true;vehicle.clearInputs();
        if(soundscape!=null)soundscape.stop();save();super.onPause();
    }
    @Override protected void onDestroy() { scheduler.removeFrameCallback(this);if(soundscape!=null)soundscape.destroy();if(graphics!=null)graphics.destroy();super.onDestroy(); }
    @Override public void doFrame(long nanos) {
        if(!active)return;
        scheduler.postFrameCallback(this);
        if(graphics==null)return;
        double elapsed=previous==0?0:Math.min(.1,(nanos-previous)/1e9);previous=nanos;
        if(!paused) {
            accumulator+=elapsed;
            while(accumulator>=1.0/120) { vehicle.step(1.0/120);accumulator-=1.0/120; }
        } else accumulator=0;
        if(soundscape!=null)soundscape.update(vehicle);
        if(graphics.render(vehicle,nanos,elapsed))frames++;
        if(fpsStart==0)fpsStart=nanos;
        if(nanos-fpsStart>=500_000_000L) {fps=(float)(frames*1e9/(nanos-fpsStart));frames=0;fpsStart=nanos;}
        hud.invalidate();
    }
    void togglePause() { paused=!paused;vehicle.clearInputs(); }
    void reset() { vehicle.reset();graphics.resetCamera();accumulator=0; }
    @Override @SuppressWarnings("deprecation") public void onBackPressed() { if(!paused) {paused=true;vehicle.clearInputs();}else super.onBackPressed(); }
    private void save() {
        var p=getPreferences(MODE_PRIVATE).edit();
        p.putFloat("x",(float)vehicle.x).putFloat("z",(float)vehicle.z).putFloat("yaw",(float)vehicle.yaw);
        if(graphics!=null)p.putBoolean("ultra",graphics.ultra);p.apply();
    }
    private void restore() {
        var p=getPreferences(MODE_PRIVATE);float x=p.getFloat("x",(float)vehicle.x),z=p.getFloat("z",(float)vehicle.z),yaw=p.getFloat("yaw",0);
        if(Float.isFinite(x)&&Float.isFinite(z)&&Float.isFinite(yaw)&&z < -4&&z > -Road.LENGTH+15&&Math.abs(x)<550) {vehicle.x=x;vehicle.z=z;vehicle.yaw=yaw;}
    }
    String speedText() { return String.format(Locale.US,"%03d",Math.round(Math.abs(vehicle.speed)*3.6)); }
}
