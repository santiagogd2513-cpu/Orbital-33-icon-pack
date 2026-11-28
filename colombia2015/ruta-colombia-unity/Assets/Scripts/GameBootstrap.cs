using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

namespace RutaColombia.Unity {
    public sealed class GameBootstrap : MonoBehaviour {
        public float routeLength = 24000f;
        public int quality = 2;
        void Awake() {
            Application.targetFrameRate = 60;
            QualitySettings.vSyncCount = 0;
            ConfigureQuality();
            var route = new GameObject("Cordillera Bogotá–Medellín");
            route.AddComponent<ProceduralRoute>().Build(routeLength, quality);
            var car = new GameObject("Vehículo de pruebas");
            car.transform.position = new Vector3(0, 1.1f, -18);
            car.AddComponent<VehicleController>();
            var camera = new GameObject("Cámara de persecución");
            camera.AddComponent<FollowCamera>().target = car.transform;
            var light = new GameObject("Sol colombiano").AddComponent<Light>();
            light.type = LightType.Directional; light.intensity = 1.25f;
            light.color = new Color(1f, .98f, .94f); light.shadows = LightShadows.Soft;
            light.shadowStrength = .82f; light.shadowBias = .035f;
            light.transform.rotation = Quaternion.Euler(48, -32, 0);
            var volume = new GameObject("Color y atmósfera").AddComponent<Volume>();
            volume.isGlobal = true; volume.priority = 10;
            var profile = ScriptableObject.CreateInstance<VolumeProfile>();
            profile.Add<ColorAdjustments>(true).postExposure.overrideState = true;
            profile.TryGet(out ColorAdjustments color); color.postExposure.value = .15f;
            color.contrast.overrideState = true; color.contrast.value = 14;
            color.saturation.overrideState = true; color.saturation.value = 8;
            var bloom = profile.Add<Bloom>(true); bloom.intensity.overrideState = true; bloom.intensity.value = .08f;
            volume.profile = profile;
        }
        void ConfigureQuality() {
            QualitySettings.SetQualityLevel(Mathf.Clamp(quality, 0, 5), true);
            QualitySettings.shadowDistance = quality >= 2 ? 260 : 150;
            QualitySettings.shadowCascades = quality >= 2 ? 4 : 2;
            QualitySettings.lodBias = quality >= 2 ? 1.5f : 1f;
            QualitySettings.anisotropicFiltering = AnisotropicFiltering.Enable;
            QualitySettings.antiAliasing = quality >= 2 ? 2 : 0;
        }
    }
}
