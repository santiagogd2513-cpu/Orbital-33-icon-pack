using UnityEngine;

namespace RutaColombia.Unity {
    [RequireComponent(typeof(Rigidbody))]
    public sealed class VehicleController : MonoBehaviour {
        Rigidbody body; float steer, throttle; AudioSource audioSource;
        void Awake(){ body=GetComponent<Rigidbody>();body.mass=1680;body.drag=.08f;body.angularDrag=2.4f;body.centerOfMass=new Vector3(0,-.45f,0); audioSource=gameObject.AddComponent<AudioSource>();audioSource.loop=true;audioSource.spatialBlend=0;audioSource.volume=.65f; }
        void Start(){ var mesh=GameObject.CreatePrimitive(PrimitiveType.Cube);mesh.name="Carro";mesh.transform.SetParent(transform,false);mesh.transform.localScale=new Vector3(1.9f,.7f,4.5f);mesh.transform.localPosition=new Vector3(0,.45f,0);mesh.GetComponent<Renderer>().sharedMaterial=MakeMaterial(new Color(.03f,.14f,.24f),.8f);Destroy(mesh.GetComponent<Collider>()); }
        void FixedUpdate(){ throttle=Input.GetKey(KeyCode.W)?1:Input.GetKey(KeyCode.S)?-1:0;steer=(Input.GetKey(KeyCode.D)?1:0)-(Input.GetKey(KeyCode.A)?1:0);body.AddForce(transform.forward*throttle*5200,ForceMode.Force);body.AddTorque(Vector3.up*steer*Mathf.Clamp(body.velocity.magnitude*18,0,150),ForceMode.Force); }
        static Material MakeMaterial(Color c,float s){var m=new Material(Shader.Find("Universal Render Pipeline/Lit"));m.color=c;m.SetFloat("_Smoothness",s);return m;}
    }
}
