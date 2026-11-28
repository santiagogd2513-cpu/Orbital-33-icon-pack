using UnityEngine;

namespace RutaColombia.Unity {
    public sealed class ProceduralRoute : MonoBehaviour {
        public void Build(float length, int quality) {
            var road = new GameObject("Carretera principal"); road.transform.SetParent(transform);
            var mesh = new Mesh { name = "Ruta_Bogota_Medellin" };
            int segments = quality >= 2 ? 720 : 360;
            var vertices = new Vector3[(segments + 1) * 6]; var tris = new int[segments * 6 * 3];
            for (int i=0;i<=segments;i++) {
                float s=i/(float)segments*length, z=-s, c=42*Mathf.Sin(s/210)+22*Mathf.Sin(s/91);
                float y=18*Mathf.Sin(s/370)+6*Mathf.Sin(s/140)+8*Mathf.Sin(s/1100);
                int k=i*6; vertices[k]=new Vector3(c-4.3f,y,z); vertices[k+1]=new Vector3(c+4.3f,y,z);
                vertices[k+2]=new Vector3(c-90,y-4,z); vertices[k+3]=new Vector3(c-4.3f,y,z);
                vertices[k+4]=new Vector3(c+4.3f,y,z); vertices[k+5]=new Vector3(c+90,y-4,z);
            }
            int t=0; for(int i=0;i<segments;i++) { int a=i*6,b=(i+1)*6; tris[t++]=a;tris[t++]=b;tris[t++]=b+1; tris[t++]=a;tris[t++]=b+1;tris[t++]=a+1; for(int side=0;side<2;side++){int o=side==0?2:4;tris[t++]=a+o;tris[t++]=b+o;tris[t++]=b+o+1;tris[t++]=a+o;tris[t++]=b+o+1;tris[t++]=a+o+1;}}
            mesh.vertices=vertices;mesh.triangles=tris;mesh.RecalculateNormals(); var mf=road.AddComponent<MeshFilter>();mf.sharedMesh=mesh;var mr=road.AddComponent<MeshRenderer>();mr.sharedMaterial=MakeMaterial(new Color(.055f,.075f,.07f),.85f);
            var col=road.AddComponent<MeshCollider>();col.sharedMesh=mesh;
            for(int i=0;i<Mathf.Min(quality>=2?180:90,segments/3);i++){float s=(i+.3f)/(segments/3f)*length;float c=42*Mathf.Sin(s/210)+22*Mathf.Sin(s/91);float y=18*Mathf.Sin(s/370)+6*Mathf.Sin(s/140)+8*Mathf.Sin(s/1100);var tree=GameObject.CreatePrimitive(PrimitiveType.Cylinder);tree.name="Vegetación";tree.transform.SetParent(transform);tree.transform.position=new Vector3(c+(i%2==0?1:-1)*(12+(i%11)*5),y+2,-s);tree.transform.localScale=new Vector3(.35f,2,.35f);tree.GetComponent<Renderer>().sharedMaterial=MakeMaterial(new Color(.09f,.18f,.07f),1);Object.Destroy(tree.GetComponent<Collider>());}
        }
        static Material MakeMaterial(Color c,float smooth){var m=new Material(Shader.Find("Universal Render Pipeline/Lit"));m.color=c;m.SetFloat("_Smoothness",smooth);return m;}
    }
}
