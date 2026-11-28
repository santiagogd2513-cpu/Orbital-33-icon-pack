#if UNITY_EDITOR
using UnityEditor;
using UnityEngine;
using UnityEngine.Rendering;
using UnityEngine.Rendering.Universal;

namespace RutaColombia.Unity.Editor {
    [InitializeOnLoad]
    static class UnityProjectSetup {
        static UnityProjectSetup() { EditorApplication.delayCall += EnsurePipeline; }
        static void EnsurePipeline() {
            const string assetPath = "Assets/Settings/UltraURP.asset";
            var pipeline = AssetDatabase.LoadAssetAtPath<UniversalRenderPipelineAsset>(assetPath);
            if (pipeline == null) {
                System.IO.Directory.CreateDirectory("Assets/Settings");
                var data = ScriptableObject.CreateInstance<UniversalRendererData>();
                AssetDatabase.CreateAsset(data, "Assets/Settings/UltraRenderer.asset");
                pipeline = UniversalRenderPipelineAsset.Create(data);
                AssetDatabase.CreateAsset(pipeline, assetPath);
                AssetDatabase.SaveAssets();
            }
            GraphicsSettings.defaultRenderPipeline = pipeline;
            QualitySettings.renderPipeline = pipeline;
        }
    }

    public static class EditorBuild {
        public static void BuildAndroid() {
            PlayerSettings.applicationIdentifier = "co.rutacolombia.unity";
            PlayerSettings.productName = "Ruta Colombia 2015 - Unity URP";
            PlayerSettings.SetScriptingBackend(BuildTargetGroup.Android, ScriptingImplementation.IL2CPP);
            PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARM64;
            EditorBuildSettings.scenes = new[] { new EditorBuildSettingsScene("Assets/Scenes/Main.unity", true) };
            BuildPipeline.BuildPlayer(new[] { "Assets/Scenes/Main.unity" }, "Build/Ruta-Colombia-Unity.apk", BuildTarget.Android, BuildOptions.None);
        }
    }
}
#endif
