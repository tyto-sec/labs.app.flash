# Lab FlashLogin — Flash Login

> **Aviso de spoiler:** a resolução completa, com payloads, comandos e a flag, está em [`SOLUTION.md`](SOLUTION.md). Leia apenas depois de tentar resolver o laboratório.

## Visão geral

**Flash Login** é o portal de cliente de uma loja fictícia de experiências fotográficas, a **Flash Company**. O app tem catálogo, página de detalhe, área “Sobre” e um painel administrativo protegido por perfil.

| Item | Valor |
| --- | --- |
| Lab | `flashlogin` |
| App | Flash Login |
| Empresa fictícia | Flash Company |
| Setor | Fotografia / e-commerce de experiências |
| Package | `com.flashcompany.flashlogin` |
| Stack | Kotlin + Android nativo + SQLite (`SQLiteOpenHelper`) |
| Backend | Nenhum — 100% offline, sem API e sem `docker-compose.yml` |
| Armazenamento | Banco SQLite pré-populado em `assets/flashlogin.db` + sessão em `SharedPreferences` |
| Objetivo | Autenticar como `admin` explorando a falha de SQL Injection do login e ler a flag no painel administrativo |
| Formato da flag | `FLASH{...}` |

O app foi desenhado para funcionar sem rede. O APK não declara a permissão `INTERNET`, e todo o estado inicial vem de um banco SQLite determinístico incluído no APK.

## Estrutura do projeto

```text
.
├── README.md
├── SOLUTION.md                         # write-up com spoilers
├── dist/
│   └── lab-flashlogin.apk              # APK final assinado
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/flashcompany/flashlogin/
│       │   ├── data/                   # SQLiteOpenHelper, repositório, sessão, modelos
│       │   ├── ui/                     # splash, login, home, catálogo, detalhe, sobre, painel
│       │   └── util/
│       ├── res/                        # layouts, drawables, cores, strings, tema, ícones
│       └── assets/flashlogin.db        # banco SQLite pré-populado
├── keys/
│   └── flashlogin-debug.keystore       # chave fixa do laboratório
├── scripts/
│   ├── seed_db.sh                      # regenera o banco determinístico
│   ├── seed_db.sql                     # schema + seeds
│   ├── build_apk.sh                    # build + cópia para dist/
│   └── reset_lab.sh                    # desinstala, instala e inicia o lab
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
└── gradle/wrapper/
```

## Requisitos

Para compilar e instalar:

- JDK 17
- Android SDK com **Platform 37** (`platforms/android-37.0`) e **Build-Tools 37.0.0** (o `exportDebugApk` usa o `apksigner` desse Build-Tools para a re-assinatura reproduzível)
- `adb` no `PATH`
- Emulador ou dispositivo Android com API 24 ou superior
- Acesso à internet apenas na primeira build, se o Gradle precisar baixar AGP/Kotlin; o app em si não usa rede

O projeto usa o Gradle Wrapper (**Gradle 9.6.0**) e **Android Gradle Plugin 9.5.2**. O wrapper já está incluído.

O caminho do SDK fica em `local.properties`:

```properties
sdk.dir=/caminho/para/Android/Sdk
```

Se preferir não criar o arquivo, exporte `ANDROID_HOME` ou `ANDROID_SDK_ROOT` antes de compilar.

Ferramentas úteis para resolver o desafio (não são necessárias para jogar): `jadx`, `apktool` e `sqlite3`.

## Build

Na raiz do projeto:

```bash
# opcional: regenera app/src/main/assets/flashlogin.db de forma determinística
./scripts/seed_db.sh

# gera o APK e copia para dist/lab-flashlogin.apk
./gradlew assembleDebug

# alternativa equivalente
./scripts/build_apk.sh

ls -lh dist/lab-flashlogin.apk
```

O task `assembleDebug` é finalizado pelo task `exportDebugApk`, que:

1. lê `app/build/outputs/apk/debug/app-debug.apk`;
2. remove do bloco de assinatura o par não determinístico `SDKP` (`0x504b4453`) adicionado pelo AGP;
3. re-assina o APK com o `apksigner` do Build-Tools 37.0.0 usando a chave fixa do laboratório;
4. grava o resultado em `dist/lab-flashlogin.apk`.

Com o mesmo código, o mesmo seed e o Build-Tools 37.0.0, builds limpas sucessivas geram um APK byte a byte idêntico. O SHA-256 de referência desta entrega é:

```text
1d267de46d31c1cf5c9c3c7f8cff8c4bb212392687fa0d9243a06d4aff2d4691  dist/lab-flashlogin.apk
```

O APK é assinado com a chave fixa do laboratório:

- Arquivo: `keys/flashlogin-debug.keystore`
- Alias: `flashlogin`
- Senha do keystore e da chave: `flashlogin`
- DN: `CN=Flash Login Lab, OU=CTF, O=Flash Company, L=Fortaleza, ST=CE, C=BR`

Para conferir a assinatura:

```bash
apksigner verify --print-certs dist/lab-flashlogin.apk
```

O build `debug` deste laboratório é assinado com a chave fixa e gerado com `isDebuggable = false`, para que o banco interno não possa ser puxado com `run-as` durante o desafio.

## Instalação e execução

Com um emulador ou dispositivo conectado:

```bash
adb devices
adb uninstall com.flashcompany.flashlogin 2>/dev/null || true
adb install dist/lab-flashlogin.apk
adb shell am start -n com.flashcompany.flashlogin/.ui.SplashActivity
```

Ou use o script de reset, que faz tudo isso e aceita um serial opcional:

```bash
./scripts/reset_lab.sh
./scripts/reset_lab.sh emulator-5554
```

## Como jogar

1. Abra o **Flash Login**. A splash leva para a tela de login.
2. Explore a tela de login e abra **“Conheça a Flash Company”** para ver a página **Sobre**.
3. A página Sobre lista os contatos internos e informa o acesso da conta de demonstração.
4. Entre com a conta demo para conhecer o app. No início, o cartão **Painel administrativo** aparece bloqueado; ao abri-lo, o app nega o acesso.
5. O objetivo é obter uma sessão com perfil administrativo. Para isso, inspecione o APK e descubra como a consulta de login é montada.
6. Com a sessão administrativa, abra o **Painel administrativo** e leia a flag no **Cofre de operações**.

### Regras e justiça

- Não é necessário brute force, wordlist, adivinhação de nome de arquivo ou engenharia social.
- Toda pista está no app ou no APK: telas públicas, textos, recursos e código compilado.
- A conta demo é uma isca: ela mostra o app e o painel bloqueado, mas não dá acesso à flag.
- Não altere o banco ou as preferências para “fabricar” a flag; a evidência de sucesso é o painel exibindo a flag após o login administrativo.
- O lab é isolado e offline. Não há terceiros, backend ou tráfego de rede envolvidos.

## Resetar o laboratório

Reinstalar o APK **removendo antes a versão anterior** restaura o estado inicial: a sessão em `SharedPreferences` e o banco copiado para o armazenamento interno são apagados, e o app volta a copiar o banco pré-populado na próxima tentativa de login.

```bash
# reset completo (recomendado)
./scripts/reset_lab.sh

# equivalente manual
adb uninstall com.flashcompany.flashlogin 2>/dev/null || true
adb install dist/lab-flashlogin.apk
adb shell am start -n com.flashcompany.flashlogin/.ui.SplashActivity

# alternativa sem reinstalar: limpa os dados do app
adb shell pm clear com.flashcompany.flashlogin
```

Atenção: `adb install -r dist/lab-flashlogin.apk` sozinho **não** limpa os dados. Use `uninstall` + `install`, o `reset_lab.sh` ou `pm clear`.

## Dados e determinismo

O estado inicial é fixo em `scripts/seed_db.sql` e no asset `app/src/main/assets/flashlogin.db`:

- **2 usuários internos:** `demo` (id 1) e `admin` (id 2)
- **6 experiências fotográficas**, sendo 3 em destaque
- **1 registro no cofre** com a flag de validação

Nenhuma flag, senha ou registro é gerado em tempo de execução. A mesma build e o mesmo seed produzem sempre o mesmo estado inicial. A senha da conta administrativa não é exibida na interface; o caminho pretendido é a SQL Injection.

## Scripts

| Script | Função |
| --- | --- |
| `scripts/seed_db.sh` | Recria `app/src/main/assets/flashlogin.db` a partir de `scripts/seed_db.sql` e valida as contagens esperadas |
| `scripts/build_apk.sh` | Executa `./gradlew assembleDebug` e confirma a geração de `dist/lab-flashlogin.apk` |
| `scripts/reset_lab.sh` | Desinstala, instala o APK, inicia o app e restaura o estado inicial |

## Solução

A resolução passo a passo está em **[`SOLUTION.md`](SOLUTION.md)**.

> **Spoiler:** `SOLUTION.md` contém a análise do APK, a sintaxe exata do payload, comandos `jadx`/`apktool`/`sqlite3`/`adb`, a flag e a evidência de cada etapa. Evite abrir antes de tentar.
