package util

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.loadPatchesFromJar
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import java.util.zip.ZipFile
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking

/**
 * Development helper: apply the atvTools patches of this bundle to a local
 * atvTools APK and verify the patched dex.
 *
 * Run with:
 *   ./gradlew :patches:testPatchAtvTools --args="<input.apk> [output.apk] [tmpdir]"
 *
 * Without arguments it patches the atvTools 1.3.2 base APK kept next to the
 * repository and checks that:
 *   - the billing state is seeded with the synthetic purchase (constructor
 *     and billing callback),
 *   - the interstitial loader early-returns,
 *   - the native-ad readiness probe is forced to false.
 *
 * The manifest changes are verified separately with aapt2, e.g.:
 *   aapt2 dump xmltree --file AndroidManifest.xml <output.apk>
 */
private const val PACKAGE_NAME = "dev.vodik7.atvtools"
private const val FAKE_PURCHASE_TOKEN = "local_unlock_token"

fun main(args: Array<String>) {
    val defaultDir = File("C:/Users/Boris/Desktop/Project/TmpFolder")
    val input = File(args.getOrNull(0) ?: defaultDir.resolve("work/orig_install/base.apk").path)
    val output = File(args.getOrNull(1) ?: defaultDir.resolve("work/e2e_atv_patched.apk").path)
    val tmp = File(args.getOrNull(2) ?: defaultDir.resolve("work/e2e-atv-tmp").path)
    require(input.exists()) { "input not found: $input" }

    // build/libs may still hold older releases; take the most recently built bundle.
    val bundle = File("build/libs").listFiles { file ->
        !file.name.contains("javadoc") && !file.name.contains("sources") && file.name.endsWith(".mpp")
    }!!.maxByOrNull { it.lastModified() }!!
    println("bundle: ${bundle.name}")

    val patches = loadPatchesFromJar(setOf(bundle))
        .filter { patch ->
            patch.compatibility?.any { it.packageName == PACKAGE_NAME } == true
        }
    println("atvTools patches loaded: " + patches.map { it.name })
    check(patches.size == 3) { "expected 3 atvTools patches, got ${patches.size}" }

    Patcher(PatcherConfig(apkFile = input, temporaryFilesPath = tmp)).use { patcher ->
        patcher += patches.toSet()
        val results = runBlocking { patcher.invoke().toList() }
        for (result in results) {
            val outcome = result.exception?.let { "FAILED: ${it.message}" } ?: "ok"
            println("patch \"${result.patch.name}\": $outcome")
        }
        check(results.all { it.exception == null }) { "patching failed" }
        patcher.writeApk(output)
    }
    println("wrote ${output.absolutePath}")

    verifyPatched(output)
    println("E2E OK")
}

private fun verifyPatched(apk: File) {
    val opcodes = Opcodes.getDefault()
    val classes = mutableListOf<ClassDef>()
    ZipFile(apk).use { zip ->
        for (entry in zip.entries()) {
            if (!entry.name.matches(Regex("classes\\d*\\.dex"))) continue
            val dex = File.createTempFile("morphe-e2e-atv-", ".dex")
            dex.deleteOnExit()
            zip.getInputStream(entry).use { input -> dex.outputStream().use(input::copyTo) }
            val dexFile = DexFileFactory.loadDexFile(dex, opcodes)
            classes += dexFile.classes
            dex.delete()
        }
    }

    val billing = classes.first { it.type == "Lm8/e;" }

    // 1a. The constructor seeds the synthetic purchase instead of the empty list.
    val constructor = billing.methods.first { method ->
        method.name == "<init>" &&
            method.parameterTypes == listOf("Ldev/vodik7/atvtools/App;", "Ljava/util/List;")
    }
    check(constructor.referencesString(FAKE_PURCHASE_TOKEN)) {
        "the m8/e constructor does not seed the synthetic purchase"
    }
    check(!constructor.referencesField("b", "LZ8/w;")) {
        "the m8/e constructor still reads the empty purchase list (Z8/w.b)"
    }
    println("verify: m8/e constructor seeds the synthetic purchase")

    // 1b. The billing callback re-injects it when Play returns empty.
    val billingCallback = billing.methods.first { method ->
        method.name == "e" &&
            method.parameterTypes == listOf("Ljava/util/ArrayList;", "I", "Ljava/util/ArrayList;")
    }
    check(billingCallback.referencesString(FAKE_PURCHASE_TOKEN)) {
        "the m8/e billing callback does not re-inject the synthetic purchase"
    }
    println("verify: m8/e billing callback re-injects the synthetic purchase")

    // 2. The interstitial loader early-returns.
    val mainActivity = classes.first { it.type == "Ldev/vodik7/atvtools/MainActivity;" }
    val interstitial = mainActivity.methods.first { method ->
        method.name == "n" && method.returnType == "V" && method.parameterTypes.isEmpty()
    }
    check(interstitial.firstInstructionOpcode() == Opcode.RETURN_VOID) {
        "the interstitial loader does not early-return"
    }
    println("verify: interstitial loader early-returns")

    // 3. The native-ad readiness probe is forced to false.
    val adHost = classes.first { it.type == "Lr8/d;" }
    val adRenderer = adHost.methods.first { method ->
        method.name == "a" && method.parameterTypes == listOf("I", "Li0/s;")
    }
    val instructions: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction> =
        adRenderer.implementation!!.instructions.toList()
    val probeForced = instructions.zipWithNext().any { pair ->
        val current = pair.first
        val next = pair.second
        current is ReferenceInstruction &&
            current.opcode == Opcode.INVOKE_VIRTUAL &&
            (current.reference as? MethodReference)?.let { reference ->
                reference.definingClass == "Li0/s;" && reference.name == "R"
            } == true &&
            next.opcode == Opcode.CONST_4
    }
    check(probeForced) {
        "the native-ad readiness probe is not forced to false"
    }
    println("verify: native-ad readiness probe forced to false")
}

private fun Method.firstInstructionOpcode(): Opcode? =
    implementation?.instructions?.firstOrNull()?.opcode

private fun Method.referencesString(token: String): Boolean =
    implementation?.instructions
        ?.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? StringReference
        }
        ?.any { it.getString().contains(token) }
        ?: false

private fun Method.referencesField(name: String, definingClass: String): Boolean =
    implementation?.instructions
        ?.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? FieldReference
        }
        ?.any { it.name == name && it.definingClass == definingClass }
        ?: false