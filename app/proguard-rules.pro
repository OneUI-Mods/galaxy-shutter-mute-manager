# ==============================================================================
# Galaxy Shutter Mute Manager R8 最適化ルール
# ==============================================================================

# 積極的なインライン化・アクセス最適化・内部パッケージ集約を有効化
-optimizationpasses 5
-allowaccessmodification
-repackageclasses 'o'

# Shizuku の Binder・AIDL・Provider および newProcess リフレクション呼び出しを保持
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }

# Retrofit + Gson（ジェネリック型情報・アノテーション・API インターフェース・モデルを保持）
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses
-keep interface net.ryuya.dev.galaxyshutter.mute.manager.data.network.GitHubApiService { *; }
-keep class net.ryuya.dev.galaxyshutter.mute.manager.data.model.** { *; }
-keep class retrofit2.** { *; }
-keep class com.google.gson.** { *; }

# OkHttp / Okio のオプション依存に対する警告抑止
-dontwarn okhttp3.**
-dontwarn okio.**
