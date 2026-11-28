package co.rutacolombia.sim;

import com.google.android.filament.*;
import java.nio.*;
import java.util.*;

/** Batched flat-shaded geometry; tangent frames carry the lighting normal. */
final class Mesh {
    private float[] data = new float[8192];
    private int count;
    private float minX=Float.MAX_VALUE,minY=Float.MAX_VALUE,minZ=Float.MAX_VALUE;
    private float maxX=-Float.MAX_VALUE,maxY=-Float.MAX_VALUE,maxZ=-Float.MAX_VALUE;
    void tri(float[] a, float[] b, float[] c) {
        float ux=b[0]-a[0],uy=b[1]-a[1],uz=b[2]-a[2];
        float vx=c[0]-a[0],vy=c[1]-a[1],vz=c[2]-a[2];
        float nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;
        float len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
        if(len < .00001f) return;
        nx/=len; ny/=len; nz/=len;
        float qx=-ny,qy=nx,qz=0,qw=1+nz;
        if(qw < .00001f) { qx=1; qy=0; qw=0.000001f; }
        float ql=(float)Math.sqrt(qx*qx+qy*qy+qz*qz+qw*qw);
        for(float[] p:new float[][]{a,b,c}) {
            if(count+7>data.length) data=Arrays.copyOf(data,data.length*2);
            data[count++]=p[0]; data[count++]=p[1]; data[count++]=p[2];
            data[count++]=qx/ql; data[count++]=qy/ql; data[count++]=qz/ql; data[count++]=qw/ql;
            minX=Math.min(minX,p[0]); minY=Math.min(minY,p[1]); minZ=Math.min(minZ,p[2]);
            maxX=Math.max(maxX,p[0]); maxY=Math.max(maxY,p[1]); maxZ=Math.max(maxZ,p[2]);
        }
    }
    static float[] p(double x,double y,double z) { return new float[]{(float)x,(float)y,(float)z}; }
    void quad(float[] a,float[] b,float[] c,float[] d) { tri(a,b,c); tri(a,c,d); }
    void box(double x,double y,double z,double w,double h,double d) {
        float[] a=p(x-w/2,y-h/2,z-d/2),b=p(x+w/2,y-h/2,z-d/2),c=p(x+w/2,y+h/2,z-d/2),e=p(x-w/2,y+h/2,z-d/2);
        float[] f=p(x-w/2,y-h/2,z+d/2),g=p(x+w/2,y-h/2,z+d/2),j=p(x+w/2,y+h/2,z+d/2),k=p(x-w/2,y+h/2,z+d/2);
        quad(b,a,e,c); quad(f,g,j,k); quad(a,f,k,e); quad(g,b,c,j); quad(e,k,j,c); quad(a,b,g,f);
    }
    void cone(double x,double y,double z,double radius,double height,int sides) {
        for(int i=0;i<sides;i++) {
            double a=i*Math.PI*2/sides,b=(i+1)*Math.PI*2/sides;
            tri(p(x+radius*Math.cos(b),y,z+radius*Math.sin(b)),p(x+radius*Math.cos(a),y,z+radius*Math.sin(a)),p(x,y+height,z));
        }
    }
    void wheel(double x,double y,double z,double radius,double width) {
        for(int i=0;i<20;i++) {
            double a=i*Math.PI/10,b=(i+1)*Math.PI/10;
            float[] p1=p(x-width/2,y+radius*Math.cos(a),z+radius*Math.sin(a));
            float[] p2=p(x+width/2,y+radius*Math.cos(a),z+radius*Math.sin(a));
            float[] p3=p(x+width/2,y+radius*Math.cos(b),z+radius*Math.sin(b));
            float[] p4=p(x-width/2,y+radius*Math.cos(b),z+radius*Math.sin(b));
            quad(p1,p4,p3,p2); tri(p(x-width/2,y,z),p4,p1); tri(p(x+width/2,y,z),p2,p3);
        }
    }
    static final class Resource {
        final int entity; final VertexBuffer vertices; final IndexBuffer indices;
        Resource(int e,VertexBuffer v,IndexBuffer i) { entity=e;vertices=v;indices=i; }
        void destroy(Engine engine,Scene scene) { scene.remove(entity);engine.destroyEntity(entity);EntityManager.get().destroy(entity);engine.destroyVertexBuffer(vertices);engine.destroyIndexBuffer(indices); }
    }
    Resource build(Engine engine,Scene scene,MaterialInstance material,boolean shadows) {
        int n=count/7;
        FloatBuffer vb=ByteBuffer.allocateDirect(count*4).order(ByteOrder.nativeOrder()).asFloatBuffer();vb.put(data,0,count).flip();
        IntBuffer ib=ByteBuffer.allocateDirect(n*4).order(ByteOrder.nativeOrder()).asIntBuffer();for(int i=0;i<n;i++) ib.put(i);ib.flip();
        VertexBuffer vertices=new VertexBuffer.Builder().vertexCount(n).bufferCount(1)
            .attribute(VertexBuffer.VertexAttribute.POSITION,0,VertexBuffer.AttributeType.FLOAT3,0,28)
            .attribute(VertexBuffer.VertexAttribute.TANGENTS,0,VertexBuffer.AttributeType.FLOAT4,12,28).build(engine);
        vertices.setBufferAt(engine,0,vb);
        IndexBuffer indices=new IndexBuffer.Builder().indexCount(n).bufferType(IndexBuffer.Builder.IndexType.UINT).build(engine);indices.setBuffer(engine,ib);
        int entity=EntityManager.get().create();
        new RenderableManager.Builder(1).boundingBox(new Box((minX+maxX)/2,(minY+maxY)/2,(minZ+maxZ)/2,Math.max(.01f,(maxX-minX)/2),Math.max(.01f,(maxY-minY)/2),Math.max(.01f,(maxZ-minZ)/2)))
            .geometry(0,RenderableManager.PrimitiveType.TRIANGLES,vertices,indices).material(0,material)
            .castShadows(shadows).receiveShadows(true).build(engine,entity);
        scene.addEntity(entity); return new Resource(entity,vertices,indices);
    }
}
