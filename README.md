# Totem Sonho de Infância — aplicativo Android para a Moderninha Smart 2 (PagBank)

Aplicativo de autoatendimento que roda **dentro** da maquininha PagBank
Moderninha Smart 2: o cliente escolhe o sabor na tela da máquina, paga
nela mesma (débito, crédito ou Pix) e recebe a **ficha impressa** — sem
celular e sem outra tela.

> **Atenção:** este APK é para **teste**. Instalar o aplicativo na
> Moderninha Smart 2 de verdade ainda exige o caminho oficial do PagBank:
> **homologação + publicação na Loja de Apps + vinculação da maquininha
> pelo número de série**. Veja a seção "O que falta" abaixo.

## O que o projeto contém

- **Fluxo do totem** (1 sorvete por pedido, R$ 10,00):
  atração → escolha do sabor → confirmação → meio de pagamento
  (Débito / Crédito / Pix) → pagamento → resultado → ficha numerada
  impressa. Volta sozinho para a atração após 60 s sem interação.
- **5 sabores** (Uva, Morango, Abacaxi, Groselha e Groselha Azul), cada um
  com a foto enviada pelo Carlos em `app/src/main/assets/flavors/`.
- **Pagamento via PlugPagServiceWrapper 1.35.0** (biblioteca oficial do
  PagSeguro para a Moderninha Smart): `doPayment` com valor em centavos,
  à vista, 1 parcela; eventos do serviço mostrados na tela ("insira o
  cartão", "digite a senha", QR Code do Pix); mensagens de erro traduzidas
  para linguagem simples.
- **Ficha impressa**: gerada como imagem (bitmap de 384 px, impressora de
  58 mm) com "SONHO DE INFÂNCIA", número da ficha, sabor, valor e
  data/hora, e impressa com `printFromFile`.
- **Área do operador** (botão "Operador" na tela de atração + PIN, padrão
  `1234` — troque na própria área do operador): pedidos do dia, resumo de
  vendas (total e por sabor), reimpressão das vias do cliente e da loja,
  estorno da última venda, preço editável, troca de PIN, modelo e número
  de série do terminal, reiniciar a maquininha.
- **Dados só no aparelho**: fichas numeradas sequenciais (não zeram ao
  reiniciar), pedidos e preço guardados no DataStore da máquina. Não há
  servidor nem nuvem.
- **Stack**: Kotlin 1.9.0, AGP 8.4.0, Gradle 8.6, compileSdk/targetSdk 34,
  minSdk 23, Java 17, Jetpack Compose (Material 3), Koin (singleton do
  `PlugPag`), `br.com.uol.pagseguro.plugpagservice.wrapper:wrapper:1.35.0`.
- **Pacote**: `br.com.sonhodeinfancia.totem` — **não trocar depois de
  homologado**, porque é o que o PagBank vincula ao terminal.

## Como compilar na nuvem (GitHub Actions, gratuito)

O build **não** é feito nesta máquina — ele roda na nuvem, de graça, a
cada push. Passos:

1. Crie uma **conta gratuita no GitHub** (https://github.com/signup),
   se ainda não tiver.
2. Crie um **repositório novo** no GitHub (pode ser público — o plano
   gratuito do GitHub Actions não cobra nada para repositórios públicos;
   para repositório privado há minutos grátis mensais que cobrem com
   folga um build de aplicativo). **Não coloque nenhuma senha, chave ou
   credencial no repositório.**
3. Envie o conteúdo desta pasta (`app/`) para o repositório, na branch
   `main`. Exemplo (na pasta do projeto, com o Git instalado):
   ```bash
   git init
   git add .
   git commit -m "Totem Sonho de Infância para Moderninha Smart 2"
   git branch -M main
   git remote add origin https://github.com/SEU-USUARIO/SEU-REPOSITORIO.git
   git push -u origin main
   ```
4. Abra a aba **Actions** do repositório no GitHub: o workflow
   `Build APK (debug)` roda sozinho e, ao terminar, o APK aparece em
   **Artifacts** como `totem-debug-apk` — baixe e instale num aparelho
   Android para testar a interface (o pagamento só funciona no terminal
   físico com o serviço PlugPag).

> Para compilar localmente (opcional): instale JDK 17 + Android SDK
> (platform-tools, build-tools 34, platform android-34), rode
> `gradle wrapper --gradle-version 8.6` uma vez para gerar o `gradlew` e
> depois `./gradlew assembleDebug`. O `gradlew` não está incluído neste
> projeto porque o build oficial é o da nuvem.

## O que ficou pronto

- [x] Projeto Android completo (telas, pagamento, impressão da ficha,
      área do operador, persistência local).
- [x] Fotos dos 5 sabores como assets (redimensionadas para 512 px).
- [x] Workflow do GitHub Actions que compila o APK de debug a cada push.
- [x] Estrutura baseada no demo oficial SmartCoffee e no plano técnico
      (`../plano-tecnico.md`).
- [x] Código revisado por leitura — **não compilado aqui** (não há
      toolchain Android nesta máquina).

## O que falta

- [ ] **Conta no GitHub** (gratuita) e repositório com o código, para a
      nuvem compilar o APK (ver "Como compilar na nuvem" acima).
- [ ] **Testar o APK** num aparelho Android (interface) e, depois, no
      terminal de homologação (pagamento e impressão de verdade).
- [ ] **Confirmar com o PagBank (PagBank Parcerias / SmartPOS)** antes de
      homologar: exigência de CNPJ, prazos e custos de homologação.
- [ ] **Homologação oficial**: contato comercial → terminal DEBUG →
      testes obrigatórios → publicação na Loja de Apps.
- [ ] **Vinculação da Moderninha Smart 2 pelo número de série** (só a
      integradora/responsável técnica pode pedir, com e-mail corporativo;
      prazo de 1 dia útil a 48h úteis conforme a fonte) e ativação com o
      código de 6 dígitos que só o dono tem.
- [ ] **Confirmar na homologação**: se a ficha personalizada imprime em
      produção com `printFromFile` (a documentação diz que a "impressão
      livre sem TerminalService foi desativada" — o `printFromFile` passa
      pelo serviço, mas só o teste no terminal DEBUG confirma) e como
      manter o app sempre em primeiro plano (modo quiosque — o demo não
      cobre).
- [ ] Lembrar: **no Pix, o cliente usa o próprio celular** para ler o QR
      Code que aparece na tela da máquina; só o cartão é 100% na máquina.

## Referências

- Plano técnico do projeto: `../plano-tecnico.md`
- PlugPagServiceWrapper: https://github.com/pagseguro/pagseguro-sdk-plugpagservicewrapper
- Documentação oficial: https://pagseguro.github.io/pagseguro-sdk-plugpagservicewrapper/
- Demo oficial SmartCoffee: https://github.com/pagseguro/pagseguro-plugpagservicewrapper-smartcoffeedemo
- Portal do desenvolvedor PagBank: https://developer.pagbank.com.br
