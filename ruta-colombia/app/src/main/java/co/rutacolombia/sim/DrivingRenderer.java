package co.rutacolombia.sim;

import android.content.Context;
import android.view.Surface;
import android.view.SurfaceView;
import com.google.android.filament.*;
import com.google.android.filament.android.*;
import com.google.android.filament.utils.KTX1Loader;
import com.google.android.filament.utils.Utils;
import java.io.*;
import java.nio.*;
import java.util.*;

final class DrivingRenderer {
    final Engine engine;
    final Renderer renderer;
    final Scene scene;
    final com.google.android.filament.View view;
    final Camera camera;
    private final UiHelper ui;
    private final DisplayHelper display;
    private final int cameraEntity, sun;
    private SwapChain swapChain;
    private final Material material;
    private final ColorGrading grading;
    private final List<MaterialInstance> materials = new ArrayList<>();
    private final List<Mesh.Resource> meshes = new ArrayList<>(), carMeshes = new ArrayList<>();
    private final IndirectLight ibl;
    private final Texture iblTexture, skyTexture;
    private final Skybox sky;
    private final MaterialInstance asphalt;
    private final float[] carTransform = new float[16];
    private double cameraX, cameraY, cameraZ;
    private boolean cameraReady;
    boolean ultra = true;
    int cameraMode;
    private long lastQualityCheck;
    private double frameTimeEma;
    private int slowFrames, fastFrames;

    DrivingRenderer(Context context, SurfaceView surface) throws IOException {
        Filament.init(); Utils.INSTANCE.init();
        // OpenGL is the conservative Android baseline; Vulkan device coverage is a later gate.
        engine = Engine.create(Engine.Backend.OPENGL);
        renderer = engine.createRenderer(); scene=engine.createScene(); view=engine.createView();
        cameraEntity=EntityManager.get().create(); camera=engine.createCamera(cameraEntity);
        view.setScene(scene); view.setCamera(camera);
        camera.setExposure(16,1f/125,100);
        ByteBuffer payload=asset(context,"materials/surface.filamat");
        material=new Material.Builder().payload(payload,payload.remaining()).build(engine);
        KTX1Loader.IndirectLightBundle lightBundle=KTX1Loader.INSTANCE.createIndirectLight(engine,asset(context,"environment/andes_ibl.ktx"),new KTX1Loader.Options());
        ibl=lightBundle.getIndirectLight(); iblTexture=lightBundle.getCubemap();
        if(ibl==null || iblTexture==null) throw new IOException("Entorno HDR inválido");
        ibl.setIntensity(18000); scene.setIndirectLight(ibl);
        skyTexture=KTX1Loader.INSTANCE.createTexture(engine,asset(context,"environment/andes_skybox.ktx"),new KTX1Loader.Options());
        sky=new Skybox.Builder().environment(skyTexture).intensity(18000).showSun(true).build(engine);scene.setSkybox(sky);
        grading=new ColorGrading.Builder().quality(ColorGrading.QualityLevel.ULTRA)
            .toneMapping(ColorGrading.ToneMapping.ACES).contrast(1.18f).saturation(1.16f)
            .vibrance(1.08f).build(engine);
        view.setColorGrading(grading);
        sun=EntityManager.get().create();
        new LightManager.Builder(LightManager.Type.SUN).color(1,1,1).intensity(150000)
            .direction(.55f,-.65f,-.42f).castShadows(true).sunAngularRadius(1).build(engine,sun);
        scene.addEntity(sun);
        asphalt=mat(.10f,.115f,.12f,.9f,0,.25f,0);
        makeWorld(); makeCar(); setQuality(true);
        display=new DisplayHelper(context);
        ui=new UiHelper(UiHelper.ContextErrorPolicy.DONT_CHECK);
        ui.setRenderCallback(new UiHelper.RendererCallback() {
            @Override public void onNativeWindowChanged(Surface nativeSurface) {
                if(swapChain!=null) engine.destroySwapChain(swapChain);
                swapChain=engine.createSwapChain(nativeSurface,ui.getSwapChainFlags());
                display.attach(renderer,surface.getDisplay());
            }
            @Override public void onDetachedFromSurface() {
                display.detach();
                if(swapChain!=null) { engine.destroySwapChain(swapChain); engine.flushAndWait(); swapChain=null; }
            }
            @Override public void onResized(int width,int height) {
                if(width<=0 || height<=0) return;
                camera.setProjection(58,(double)width/height,.1,2200,Camera.Fov.VERTICAL);
                view.setViewport(new Viewport(0,0,width,height));
                FilamentHelper.synchronizePendingFrames(engine);
            }
        });
        ui.attachTo(surface);
    }
    private static ByteBuffer asset(Context context,String path) throws IOException {
        try(InputStream input=context.getAssets().open(path); ByteArrayOutputStream output=new ByteArrayOutputStream()) {
            byte[] chunk=new byte[8192]; int n; while((n=input.read(chunk))!=-1) output.write(chunk,0,n);
            byte[] bytes=output.toByteArray(); ByteBuffer buffer=ByteBuffer.allocateDirect(bytes.length).order(ByteOrder.nativeOrder());buffer.put(bytes).flip();return buffer;
        }
    }
    private MaterialInstance mat(float r,float g,float b,float rough,float metal,float grain,float coat) {
        MaterialInstance m=material.createInstance();
        m.setParameter("tint",Colors.RgbType.SRGB,r,g,b);m.setParameter("roughness",rough);
        m.setParameter("metallic",metal);m.setParameter("grain",grain);m.setParameter("coat",coat);materials.add(m);return m;
    }
    private void add(Mesh mesh,MaterialInstance m,boolean shadows,boolean car) {
        Mesh.Resource r=mesh.build(engine,scene,m,shadows);meshes.add(r);if(car)carMeshes.add(r);
    }
    private void strip(Mesh mesh,double s,double length,double left,double right,double offset) {
        double a=Road.center(s),b=Road.center(s+length),y=Road.elevation(s)+offset,y2=Road.elevation(s+length)+offset;
        mesh.quad(Mesh.p(a+left,y,-s),Mesh.p(a+right,y,-s),Mesh.p(b+right,y2,-s-length),Mesh.p(b+left,y2,-s-length));
    }
    private void makeWorld() {
        MaterialInstance grass=mat(.27f,.36f,.20f,1,0,.3f,0),leaf=mat(.19f,.30f,.15f,.95f,0,.22f,0);
        MaterialInstance white=mat(.87f,.84f,.73f,.85f,0,.1f,0),yellow=mat(.97f,.65f,.10f,.7f,0,.12f,0);
        MaterialInstance bark=mat(.26f,.19f,.13f,1,0,.2f,0),steel=mat(.57f,.60f,.59f,.38f,.8f,.06f,0);
        MaterialInstance roof=mat(.42f,.17f,.09f,.95f,0,.18f,0);
        Random random=new Random(2015);
        for(int chunk=0;chunk<24;chunk++) {
            double start=chunk*1000;
            Mesh ground=new Mesh(),road=new Mesh(),lines=new Mesh(),center=new Mesh(),trees=new Mesh(),trunks=new Mesh(),rail=new Mesh();
            // Dense geometry is kept close to the car; distant sectors use a contiguous,
            // coarser grid. The old 25x20 loop made 10 m holes between tiles, which showed
            // the pale clear color as a white checkerboard at speed.
            int gridX=chunk<2?12:chunk<8?25:50, gridS=chunk<2?10:chunk<8?20:40;
            for(double s=start;s<start+1000;s+=gridS) {
                for(double x=-600;x<600;x+=gridX) {
                    ground.quad(Mesh.p(x,Road.terrain(x,-s),-s),Mesh.p(x+gridX,Road.terrain(x+gridX,-s),-s),
                        Mesh.p(x+gridX,Road.terrain(x+gridX,-s-gridS),-s-gridS),Mesh.p(x,Road.terrain(x,-s-gridS),-s-gridS));
                }
            }
            for(double s=start;s<start+1000;s+=4) {
                strip(road,s,4,-4.3,4.3,.02);strip(lines,s,4,-3.6,-3.48,.045);strip(lines,s,4,3.48,3.6,.045);
                strip(center,s,4,-.19,-.07,.05);strip(center,s,4,.07,.19,.05);
                if(((int)s)%8==0) {
                    double x=Road.center(s),y=Road.elevation(s);
                    rail.box(x-5.1,y+.65,-s,.12,.25,8.1); rail.box(x-5.1,y+.35,-s,.12,.7,.12);
                }
            }
            int treeCount=chunk<8?75:24;
            for(int t=0;t<treeCount;t++) {
                double s=start+random.nextDouble()*1000;
                double x=Road.center(s)+(random.nextBoolean()?1:-1)*(10+random.nextDouble()*320);
                double y=Road.terrain(x,-s),h=4+random.nextDouble()*10;
                trunks.box(x,y+h*.35,-s,.35,h*.7,.35);
                trees.cone(x,y+h*.35,-s,h*.38,h*.8,chunk<8?12:8);
                trees.cone(x,y+h*.60,-s,h*.28,h*.65,chunk<8?12:8);
            }
            add(ground,grass,false,false);add(road,asphalt,false,false);add(lines,white,false,false);
            add(center,yellow,false,false);add(trees,leaf,true,false);add(trunks,bark,true,false);add(rail,steel,true,false);
            if(chunk%2==0) {
                Mesh house=new Mesh(),roofs=new Mesh(); double s=start+110,x=Road.center(s)+23,y=Road.terrain(x,-s);
                house.box(x,y+2,-s,10,4,7);roofs.box(x,y+4.2,-s,11,.5,8);
                add(house,white,true,false);add(roofs,roof,true,false);
            }
            if (chunk % 4 == 0) {
                Mesh marker=new Mesh(); double s=start+520, x=Road.center(s)+7, y=Road.ground(x,-s);
                marker.box(x,y+2.1,-s,.12,4.2,2.5); marker.box(x,y+4.1,-s,.18,.28,2.7);
                add(marker,steel,true,false);
            }
        }
    }
    private void makeCar() {
        Mesh body=new Mesh(),windows=new Mesh(),rubber=new Mesh(),chrome=new Mesh(),lamps=new Mesh(),tail=new Mesh(),interior=new Mesh();
        body.box(0,.82,0,1.88,.65,4.5);body.box(0,1.35,.15,1.68,.65,2.35);
        body.box(0,.65,-2.22,1.8,.25,.2);body.box(0,.65,2.22,1.8,.25,.2);
        windows.box(0,1.43,-1.04,1.52,.43,.035);windows.box(0,1.43,1.34,1.52,.43,.035);
        for(int side:new int[]{-1,1}) {
            windows.box(side*.85,1.43,.12,.025,.43,2.03);
            body.box(side*.87,1.43,.12,.04,.5,.12);body.box(side*1.01,1.22,-.8,.25,.14,.32);
            for(double z:new double[]{-1.35,1.35}) {
                rubber.wheel(side*.9,.40,z,.39,.27);chrome.wheel(side*1.045,.4,z,.23,.025);
            }
        }
        lamps.box(-.65,.9,-2.265,.46,.19,.02);lamps.box(.65,.9,-2.265,.46,.19,.02);
        tail.box(-.65,.9,2.265,.40,.18,.02);tail.box(.65,.9,2.265,.40,.18,.02);
        chrome.box(0,.75,-2.285,.68,.2,.015);chrome.box(0,.72,2.285,.5,.16,.015);
        interior.box(0,1.02,-.55,1.45,.18,.62); interior.box(0,.83,.40,.46,.20,.95);
        interior.box(-.50,1.18,-.66,.10,.30,.25); interior.box(.50,1.18,-.66,.10,.30,.25);
        interior.wheel(-.54,1.24,-.80,.22,.08);
        add(body,mat(.06f,.20f,.32f,.25f,.65f,.015f,1),true,true);
        add(windows,mat(.08f,.14f,.18f,.09f,.25f,0,1),true,true);
        add(rubber,mat(.035f,.035f,.035f,.96f,0,.1f,0),true,true);
        add(chrome,mat(.7f,.71f,.72f,.2f,1,0,0),true,true);
        add(lamps,mat(1,.96f,.76f,.18f,.15f,0,1),false,true);
        add(tail,mat(.72f,.025f,.01f,.2f,.1f,0,1),false,true);
        add(interior,mat(.035f,.045f,.050f,.82f,0,.10f,0),false,true);
    }
    void setQuality(boolean maximum) {
        ultra=maximum;
        var ao=new com.google.android.filament.View.AmbientOcclusionOptions();ao.enabled=true;
        ao.quality=maximum?com.google.android.filament.View.QualityLevel.ULTRA:com.google.android.filament.View.QualityLevel.HIGH;
        ao.resolution=maximum?.75f:.5f;ao.radius=maximum?1.0f:.8f;view.setAmbientOcclusionOptions(ao);
        var taa=new com.google.android.filament.View.TemporalAntiAliasingOptions();taa.enabled=maximum;view.setTemporalAntiAliasingOptions(taa);
        // TAA and 4x MSAA together were spending two anti-aliasing passes on a phone.
        var msaa=new com.google.android.filament.View.MultiSampleAntiAliasingOptions();msaa.enabled=false;msaa.sampleCount=1;view.setMultiSampleAntiAliasingOptions(msaa);
        view.setAntiAliasing(com.google.android.filament.View.AntiAliasing.NONE);
        var bloom=new com.google.android.filament.View.BloomOptions();bloom.enabled=maximum;bloom.strength=.07f;bloom.resolution=256;view.setBloomOptions(bloom);
        var ssr=new com.google.android.filament.View.ScreenSpaceReflectionsOptions();ssr.enabled=maximum;ssr.maxDistance=35;ssr.stride=2;view.setScreenSpaceReflectionsOptions(ssr);
        var fog=new com.google.android.filament.View.FogOptions();fog.enabled=true;fog.distance=650;fog.density=.00022f;fog.color=new float[]{.67f,.75f,.78f};view.setFogOptions(fog);
        var quality=new com.google.android.filament.View.RenderQuality();quality.hdrColorBuffer=com.google.android.filament.View.QualityLevel.ULTRA;view.setRenderQuality(quality);
        var shadows=new LightManager.ShadowOptions();shadows.mapSize=maximum?2048:1024;shadows.shadowCascades=maximum?3:2;
        shadows.shadowFar=maximum?420:260;shadows.stable=true;shadows.screenSpaceContactShadows=maximum;
        engine.getLightManager().setShadowOptions(engine.getLightManager().getInstance(sun),shadows);
    }
    void resetCamera() { cameraReady=false; }
    boolean render(Vehicle car,long time,double dt) {
        if(!ui.isReadyToRender() || swapChain==null) return false;
        asphalt.setParameter("roughness",car.wet?.24f:.90f);asphalt.setParameter("coat",car.wet?.8f:0);
        float y=(float)car.worldY();
        android.opengl.Matrix.setIdentityM(carTransform,0);
        android.opengl.Matrix.translateM(carTransform,0,(float)car.x,y,(float)car.z);
        android.opengl.Matrix.rotateM(carTransform,0,(float)-Math.toDegrees(car.yaw),0,1,0);
        double dx=Math.sin(car.yaw),dz=-Math.cos(car.yaw);
        double grade=(Road.ground(car.x+dx,car.z+dz)-Road.ground(car.x-dx,car.z-dz))/2;
        android.opengl.Matrix.rotateM(carTransform,0,(float)Math.toDegrees(Math.atan(grade)),1,0,0);
        for(Mesh.Resource m:carMeshes) engine.getTransformManager().setTransform(engine.getTransformManager().getInstance(m.entity),carTransform);
        double follow=cameraMode==0?8:cameraMode==1?14:.25;
        double tx=car.x-dx*follow,tz=car.z-dz*follow,ty=y+(cameraMode==0?3.8:cameraMode==1?7:1.34);
        ty=Math.max(ty,Road.ground(tx,tz)+1);
        double alpha=cameraReady?1-Math.exp(-8*Math.max(.001,dt)):1;
        cameraX+=(tx-cameraX)*alpha;cameraY+=(ty-cameraY)*alpha;cameraZ+=(tz-cameraZ)*alpha;cameraReady=true;
        // Keep the chase camera outside hills when the car leaves the road. Sample
        // the segment from the vehicle to the requested camera position and lift it
        // above the first terrain intersection instead of letting it clip through.
        double safeY=cameraY;
        for(int i=1;i<=10;i++) {
            double q=i/10.0, sx=car.x+(cameraX-car.x)*q, sz=car.z+(cameraZ-car.z)*q;
            safeY=Math.max(safeY,Road.ground(sx,sz)+1.15);
        }
        cameraY=safeY;
        camera.lookAt(cameraX,cameraY,cameraZ,car.x+dx*18,y+1.22,car.z+dz*18,0,1,0);
        long begin=System.nanoTime();
        if(renderer.beginFrame(swapChain,time)) {
            renderer.render(view);renderer.endFrame();
            double frameMs=(System.nanoTime()-begin)/1_000_000.0;
            frameTimeEma=frameTimeEma==0?frameMs:frameTimeEma*.92+frameMs*.08;
            if(frameMs>28) { slowFrames++; fastFrames=0; }
            else if(frameMs<18) { fastFrames++; slowFrames=0; }
            else { slowFrames=0; fastFrames=0; }
            long now=System.nanoTime();
            if(now-lastQualityCheck>1_000_000_000L) {
                if(slowFrames>=20 && ultra) { setQuality(false); slowFrames=0; }
                else if(fastFrames>=180 && !ultra) { setQuality(true); fastFrames=0; }
                lastQualityCheck=now;
            }
            return true;
        } return false;
    }
    void destroy() {
        ui.detach();view.setScene(null);view.setCamera(null);view.setColorGrading(null);
        for(Mesh.Resource m:meshes)m.destroy(engine,scene);
        for(MaterialInstance m:materials)engine.destroyMaterialInstance(m);
        scene.remove(sun);engine.destroyEntity(sun);EntityManager.get().destroy(sun);
        scene.setSkybox(null);scene.setIndirectLight(null);
        engine.destroySkybox(sky);engine.destroyIndirectLight(ibl);engine.destroyTexture(skyTexture);engine.destroyTexture(iblTexture);
        engine.destroyMaterial(material);engine.destroyColorGrading(grading);
        engine.destroyCameraComponent(cameraEntity);EntityManager.get().destroy(cameraEntity);
        engine.destroyView(view);engine.destroyScene(scene);engine.destroyRenderer(renderer);engine.destroy();
    }
}
