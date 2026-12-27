# 发布版 R8 规则：Xposed 模块有几处由框架/反射按名字定位，必须 keep。

# LSPosed 按 META-INF/xposed/java_init.list 反射实例化模块入口
-keep class com.artk.tool.entry.** { *; }

# libxposed service 的 XposedProvider 由框架按 Manifest 类名拉起
-keep class io.github.libxposed.service.** { *; }

# L10n 反射 R.string 字段名（s_<md5> 资源名）建表，字段名绝不能被重命名
-keep class com.artk.tool.R$string { *; }
-keepclassmembers class com.artk.tool.R$string { public static final int *; }
-keepclassmembers class **.R$* { public static <fields>; }

# 注解、泛型签名与 Kotlin 元数据；保留行号并用 mapping 还原崩溃栈
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-renamesourcefileattribute

# 难辨标识符字典：提高人肉阅读反编译结果的成本
-obfuscationdictionary proguard-dictionary.txt
