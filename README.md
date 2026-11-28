# ZeloUCSal-projeto-completo
O Zelo UCSal é um aplicativo Android, feito em Java e XML, para registrar ocorrências do campus (lâmpada queimada, vazamento, equipamento quebrado) com título, categoria, local, descrição, foto e endereço. Cada ocorrência tem um status (Aberta, Em andamento ou Resolvida) que pode ser alterado depois. Os dados ficam no próprio aparelho, em um banco SQLite, e o app funciona offline, exceto na busca do endereço pelo CEP.
Ele reúne quatro conteúdos da disciplina em um único fluxo: Activities e navegação, SQLite (CRUD), permissão e câmera e consumo de API (ViaCEP).

Abrindo o projeto e gerando o APK

1.	Descompacte ZeloUCSal-projeto-completo.zip em uma pasta sem acentos e sem espaços, por exemplo C:\Projetos\ZeloUCSal. Caminhos como C:\Users\João\... fazem o build falhar no Windows.
2.	No Android Studio, use File > Open e escolha a pasta ZeloUCSal (a que contém settings.gradle.kts).
3.	Confirme em Trust Project e espere o *Sync* terminar. Na primeira vez ele baixa o Gradle e as bibliotecas, então precisa de internet.
4.	Se aparecer "projeto Gradle não vinculado", clique em Vincular projeto Gradle e escolha o build.gradle.kts da raiz.

Rodar e gerar o APK
1.	Para testar, escolha um emulador ou um celular com depuração USB e clique em Run.
2.	Para o APK, vá em Build > Build Bundle(s) / APK(s) > Build APK(s).
3.	Quando terminar, clique em locate na notificação. O arquivo fica em app/build/outputs/apk/debug/app-debug.apk.
4.	Para instalar no celular, copie o .apk, abra-o e permita a instalação de fontes desconhecidas quando o Android pedir.
