# Regras do ProGuard/R8 (o build release está com minifyEnabled=false,
# mas estas regras protegem as classes do Wrapper caso a minificação
# seja ativada no futuro).
-keep class br.com.uol.pagseguro.plugpagservice.wrapper.** { *; }
