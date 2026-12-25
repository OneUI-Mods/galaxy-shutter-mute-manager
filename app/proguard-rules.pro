# クラスの再配置とアクセス最適化を許可する。
-allowaccessmodification
-repackageclasses 'o'

# Retrofit の動的プロキシと戻り値の型情報を保持する。
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses
-keep interface net.ryuya.dev.galaxyshutter.mute.manager.data.network.GitHubApiService { *; }

# Gson が生成する DTO だけを対象にする。JSON のキーは全フィールドに明記している。
-keep,allowobfuscation class net.ryuya.dev.galaxyshutter.mute.manager.data.model.GitHub*Dto {
    <init>(...);
    @com.google.gson.annotations.SerializedName <fields>;
}

# ShizukuInstaller が名前と引数型で検索する非公開メソッドと、その戻り値を保持する。
-keepclassmembers,includedescriptorclasses class rikka.shizuku.Shizuku {
    private static rikka.shizuku.ShizukuRemoteProcess newProcess(java.lang.String[],java.lang.String[],java.lang.String);
}
-keep class rikka.shizuku.ShizukuRemoteProcess {
    public static final android.os.Parcelable$Creator CREATOR;
}
