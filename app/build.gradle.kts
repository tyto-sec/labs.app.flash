import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Properties

plugins {
    id("com.android.application")
}

android {
    namespace = "com.flashcompany.flashlogin"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.flashcompany.flashlogin"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        getByName("debug") {
            storeFile = rootProject.file("keys/flashlogin-debug.keystore")
            storePassword = "flashlogin"
            keyAlias = "flashlogin"
            keyPassword = "flashlogin"
        }
    }

    buildTypes {
        debug {
            isDebuggable = false
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

private val APK_SIG_BLOCK_MAGIC = "APK Sig Block 42"
private val SDKP_BLOCK_ID = 0x504b4453L

private fun findEocd(data: ByteArray): Int {
    for (i in data.size - 22 downTo 0) {
        if (data[i] == 0x50.toByte() && data[i + 1] == 0x4b.toByte() &&
            data[i + 2] == 0x05.toByte() && data[i + 3] == 0x06.toByte()
        ) {
            return i
        }
    }
    error("EOCD nao encontrado no APK")
}

private fun readU32Le(data: ByteArray, offset: Int): Long {
    return (data[offset].toLong() and 0xff) or
        ((data[offset + 1].toLong() and 0xff) shl 8) or
        ((data[offset + 2].toLong() and 0xff) shl 16) or
        ((data[offset + 3].toLong() and 0xff) shl 24)
}

private fun readU64Le(data: ByteArray, offset: Int): Long {
    var value = 0L
    for (i in 0 until 8) {
        value = value or ((data[offset + i].toLong() and 0xff) shl (8 * i))
    }
    return value
}

private fun longLe(value: Long): ByteArray {
    return ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).putLong(value).array()
}

private fun intLe(value: Int): ByteArray {
    return ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array()
}

private fun stripNonDeterministicSdkpBlock(data: ByteArray): ByteArray {
    val eocd = findEocd(data)
    val cdOffset = readU32Le(data, eocd + 16)
    if (cdOffset < 32 || cdOffset + 16 > data.size) {
        return data
    }

    val magicStart = (cdOffset - 16).toInt()
    val magic = String(data, magicStart, 16, Charsets.US_ASCII)
    if (magic != APK_SIG_BLOCK_MAGIC) {
        return data
    }

    val blockSize = readU64Le(data, magicStart - 8)
    val blockStart = cdOffset - (blockSize + 8)
    val pairsEnd = cdOffset - 24
    if (blockStart < 0 || blockStart + 8 > pairsEnd) {
        error("Bloco de assinatura APK invalido")
    }

    val keptPairs = ArrayList<Pair<Long, ByteArray>>()
    var pos = blockStart + 8
    while (pos < pairsEnd) {
        val pairLength = readU64Le(data, pos.toInt())
        val pairId = readU32Le(data, (pos + 8).toInt())
        val valueLength = (pairLength - 4).toInt()
        val valueStart = (pos + 12).toInt()
        if (valueLength < 0 || valueStart + valueLength > data.size) {
            error("Par invalido no bloco de assinatura APK")
        }
        if (pairId != SDKP_BLOCK_ID) {
            keptPairs.add(pairId to data.copyOfRange(valueStart, valueStart + valueLength))
        }
        pos += 8 + pairLength
    }

    val pairsOut = ByteArrayOutputStream()
    for ((pairId, value) in keptPairs) {
        pairsOut.write(longLe((value.size + 4).toLong()))
        pairsOut.write(intLe(pairId.toInt()))
        pairsOut.write(value)
    }
    val pairsBytes = pairsOut.toByteArray()
    val newBlockSize = pairsBytes.size.toLong() + 24

    val blockOut = ByteArrayOutputStream()
    blockOut.write(longLe(newBlockSize))
    blockOut.write(pairsBytes)
    blockOut.write(longLe(newBlockSize))
    blockOut.write(APK_SIG_BLOCK_MAGIC.toByteArray(Charsets.US_ASCII))
    val newBlock = blockOut.toByteArray()

    val newCdOffset = blockStart + newBlock.size
    val out = ByteArrayOutputStream()
    out.write(data, 0, blockStart.toInt())
    out.write(newBlock)
    out.write(data, cdOffset.toInt(), data.size - cdOffset.toInt())
    val result = out.toByteArray()

    val newEocd = findEocd(result)
    ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN).putInt(newEocd + 16, newCdOffset.toInt())
    return result
}

private fun resolveSdkDirectory(rootDir: File): File {
    val fromEnv = System.getenv("ANDROID_HOME") ?: System.getenv("ANDROID_SDK_ROOT")
    if (!fromEnv.isNullOrBlank()) {
        val dir = File(fromEnv)
        if (dir.isDirectory) return dir
    }

    val localProperties = File(rootDir, "local.properties")
    if (localProperties.exists()) {
        val props = Properties()
        localProperties.inputStream().use { props.load(it) }
        val sdkDir = props.getProperty("sdk.dir")
        if (!sdkDir.isNullOrBlank()) {
            val dir = File(sdkDir)
            if (dir.isDirectory) return dir
        }
    }
    error("Android SDK nao encontrado. Defina sdk.dir em local.properties ou ANDROID_HOME.")
}

private fun resolveApksigner(rootDir: File): File {
    val buildToolsDir = File(resolveSdkDirectory(rootDir), "build-tools")
    val candidates = buildToolsDir.listFiles { file ->
        file.isDirectory && File(file, "apksigner").isFile
    }?.sortedBy { it.name }.orEmpty()
    val selected = candidates.firstOrNull { it.name == "37.0.0" } ?: candidates.lastOrNull()
    return selected?.let { File(it, "apksigner") }
        ?: error("apksigner nao encontrado em ${buildToolsDir.absolutePath}")
}

fun stripSdkpAndSign(unsignedApk: File, outputApk: File, workDir: File, rootDir: File) {
    if (!unsignedApk.isFile) {
        error("APK nao empacotado em ${unsignedApk.absolutePath}")
    }
    workDir.mkdirs()
    outputApk.parentFile.mkdirs()

    val unsignedBytes = unsignedApk.readBytes()
    val strippedBytes = stripNonDeterministicSdkpBlock(unsignedBytes)
    val strippedApk = File(workDir, "app-debug-stripped.apk")
    strippedApk.writeBytes(strippedBytes)

    if (outputApk.exists()) {
        outputApk.delete()
    }

    val apksigner = resolveApksigner(rootDir)
    val command = listOf(
        apksigner.absolutePath,
        "sign",
        "--ks", File(rootDir, "keys/flashlogin-debug.keystore").absolutePath,
        "--ks-key-alias", "flashlogin",
        "--ks-pass", "pass:flashlogin",
        "--key-pass", "pass:flashlogin",
        "--v1-signing-enabled", "false",
        "--v2-signing-enabled", "true",
        "--v3-signing-enabled", "false",
        "--v4-signing-enabled", "false",
        "--out", outputApk.absolutePath,
        strippedApk.absolutePath
    )

    val process = ProcessBuilder(command).redirectErrorStream(true).start()
    val processOutput = process.inputStream.bufferedReader().use { it.readText() }
    val exitCode = process.waitFor()
    if (exitCode != 0) {
        error("apksigner falhou (exit=$exitCode):\n$processOutput")
    }
    if (!outputApk.isFile || outputApk.length() == 0L) {
        error("APK final nao foi gerado em ${outputApk.absolutePath}")
    }
}

val unsignedDebugApk = layout.buildDirectory.file("outputs/apk/debug/app-debug.apk")
val exportWorkDir = layout.buildDirectory.dir("intermediates/flashlogin-export")

val exportDebugApk = tasks.register("exportDebugApk") {
    description = "Removes the non-deterministic AGP SDKP block, re-signs with the fixed lab key and copies the APK to dist/lab-flashlogin.apk"
    group = "build"

    doLast {
        stripSdkpAndSign(
            unsignedApk = unsignedDebugApk.get().asFile,
            outputApk = rootProject.layout.projectDirectory.file("dist/lab-flashlogin.apk").asFile,
            workDir = exportWorkDir.get().asFile,
            rootDir = rootProject.projectDir
        )
    }
}

tasks.matching { it.name == "assembleDebug" }.configureEach {
    finalizedBy(exportDebugApk)
}
