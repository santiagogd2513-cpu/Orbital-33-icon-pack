using UnityEngine;

namespace RutaColombia.Unity {
    public sealed class FollowCamera : MonoBehaviour {
        public Transform target; Vector3 velocity;
        void LateUpdate(){if(!target)return;Vector3 wanted=target.position-target.forward*8+Vector3.up*3.4f;Vector3 delta=wanted-target.position;if(Physics.SphereCast(target.position,.42f,delta.normalized,out RaycastHit hit,delta.magnitude,~0,QueryTriggerInteraction.Ignore))wanted=hit.point+hit.normal*.55f;transform.position=Vector3.SmoothDamp(transform.position,wanted,ref velocity,.10f);transform.LookAt(target.position+Vector3.up*1.15f);}
    }
}
