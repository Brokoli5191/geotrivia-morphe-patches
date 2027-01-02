package app.geotrivia.patches.shared

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.logging.Logger

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val BUNDLE_SIZE_3_3_1 = 21_067_908
private const val BUNDLE_SIZE_3_5_2 = 23_411_956
private const val HERMES_MAGIC = 0x1F1903C103BC1FC6
private const val FILE_HEADER_SIZE = 128
private const val SHA1_SIZE = 20

// Flag of a function header whose values did not fit. It only points to a larger header.
private const val OVERFLOWED = 0x20

// Largest offset that fits into an entry of the string table.
private const val MAX_STRING_OFFSET = 0x7FFFFF

// The window of Morphe Desktop only shows messages of loggers below app.morphe.patcher.
internal val logger: Logger = Logger.getLogger(Patch::class.java.name)

/**
 * What differs between the versions of the bytecode format, as far as the patches need it.
 * The values were checked against the hermesc of each version.
 */
private enum class HermesFormat(
    val version: Int,
    val functionHeaderSize: Int,
    val codeSizeBits: Int,
    val functionNameBits: Int,
    val largeHeaderCodeSize: Int,
    val not: Byte,
    val ret: Byte,
    val loadConstNull: Byte,
    val jmpFalse: Byte,
    val getByIdShort: Byte,
) {
    V96(96, 16, 15, 17, 8, 0x0B, 0x5C, 0x77, 0x92.toByte(), 0x36),
    V98(98, 12, 14, 8, 12, 0x13, 0x76, 0x94.toByte(), 0xB2.toByte(), 0x44),
    V99(99, 12, 14, 8, 12, 0x13, 0x76, 0x94.toByte(), 0xB3.toByte(), 0x44),
}

/**
 * The JavaScript of the app, compiled to Hermes bytecode.
 *
 * Geotrivia 3.3.1 is patched at offsets that were tested with that build. In any other build,
 * functions and strings are looked up by name, so an app update does not break every patch. Only a
 * few details that have no name of their own are patched at offsets of 3.5.2.
 * Bytes are only overwritten, so all other offsets in the file stay valid.
 */
internal class HermesBundle(private val bytes: ByteArray) {
    private val data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

    private val format = run {
        if (bytes.size < FILE_HEADER_SIZE + SHA1_SIZE || data.getLong(0) != HERMES_MAGIC) {
            throw PatchException("$BUNDLE_PATH is not Hermes bytecode.")
        }
        val version = data.getInt(8)
        HermesFormat.entries.find { it.version == version }
            ?: throw PatchException("Hermes bytecode version $version is not supported.")
    }

    /** Whether this is one of the builds the fixed offsets of the patches belong to. */
    val isVersion331 = bytes.size == BUNDLE_SIZE_3_3_1
    val isVersion352 = bytes.size == BUNDLE_SIZE_3_5_2

    // The file header is followed by the function headers, string kinds, identifier hashes,
    // the string table, its overflow table and the text of all strings.
    private val functionCount = data.getInt(40)
    private val stringKindCount = data.getInt(44)
    private val stringCount = data.getInt(52)
    private val stringKinds = FILE_HEADER_SIZE + functionCount * format.functionHeaderSize
    private val identifierHashes = stringKinds + 4 * stringKindCount
    private val stringTable = identifierHashes + 4 * data.getInt(48)
    private val overflowStringTable = stringTable + 4 * stringCount
    private val stringStorage = overflowStringTable + 8 * data.getInt(56)
    private val stringStorageEnd = stringStorage + data.getInt(60)

    init {
        if (!sha1().contentEquals(bytes.copyOfRange(bytes.size - SHA1_SIZE, bytes.size))) {
            throw PatchException("The Hermes bundle has an unexpected SHA-1 hash.")
        }
    }

    /** Replaces [old] at [offset] with [new]. */
    fun replaceBytes(offset: Int, old: ByteArray, new: ByteArray, description: String) {
        if (!isAt(offset, old)) {
            val current = bytes.copyOfRange(offset, offset + old.size)
            throw PatchException(
                "Unexpected $description bytes at 0x${offset.toString(16)}: " +
                    "${current.toHex()} (expected ${old.toHex()}).",
            )
        }
        new.copyInto(bytes, offset)
    }

    /** Lets [functionName] return null right away. A component then renders nothing. */
    fun returnNull(functionName: String) = returnNull(findFunction(functionName))

    /** Like [returnNull], but returns false if this app version has no unique [functionName]. */
    fun returnNullIfFound(functionName: String): Boolean {
        returnNull(findFunctionOrNull(functionName) ?: return false)
        return true
    }

    private fun returnNull(function: IntRange) {
        // Opcode 0 is Unreachable. Without it, the rest would start in the middle of an instruction,
        // which a JIT could trip over.
        bytes.fill(0, function.first, function.last + 1)
        byteArrayOf(format.loadConstNull, 0, format.ret, 0).copyInto(bytes, function.first)
    }

    /**
     * Makes every `a && !b` in [functionName] false if `b` is the property [negated].
     * Hermes compiles it to:
     *
     *     JmpFalse +6, rA    skips the Not, so a stays the result
     *     Not rX, rB
     *
     * The Not only runs while rA is true, so `Not rX, rA` is always false.
     *
     * It is not always visible where rB comes from, for example if a closure uses `b` too. In that
     * case the function may only have one such expression. In rare cases rB was reused for another
     * value and the wrong expression is changed, so test the result in every new app version.
     */
    fun makeAndNotFalse(functionName: String, negated: String) {
        val function = findFunction(functionName)
        val negatedIds = findStrings(negated)
        val jumps = (function.first..function.last - 5).filter {
            bytes[it] == format.jmpFalse && bytes[it + 1] == 6.toByte() && bytes[it + 3] == format.not
        }
        val matches = jumps
            .filter { lastLoadedProperty(function.first until it, bytes[it + 5]) in negatedIds }
            .ifEmpty { listOfNotNull(jumps.singleOrNull()) }
        if (matches.isEmpty()) {
            throw PatchException("Found no unique `a && !$negated` in $functionName in this app version.")
        }

        matches.forEach { bytes[it + 5] = bytes[it + 2] }
    }

    /**
     * Replaces [old] with [new], which has the same length, in all strings.
     *
     * Hermes lets strings share their text: "#202020" can also hold the text of "2020" or the
     * start of "20 km". Such strings are first pointed to another copy of their text. If there is
     * no other copy, that place stays as it is.
     */
    fun replaceText(old: String, new: String) {
        val oldText = old.toByteArray(Charsets.US_ASCII)
        val newText = new.toByteArray(Charsets.US_ASCII)
        val changedIndices = oldText.indices.filter { oldText[it] != newText[it] }

        // A string that is nothing but the old text can use the new text from anywhere.
        val copyOfNewText = findCopy(newText, emptySet(), 0)
        var replaced = false
        val changedIds = mutableSetOf<Int>()
        val places = sortedSetOf<Int>()
        forEachString { id, start, length ->
            val found = (start..start + length - oldText.size).filter { isAt(it, oldText) }
            if (found.isNotEmpty()) changedIds += id
            if (length == oldText.size && found.isNotEmpty() && copyOfNewText != null) {
                pointString(id, copyOfNewText)
                replaced = true
            } else {
                places += found
            }
        }

        val keptPlaces = places.filter { place ->
            val copies = mutableMapOf<Int, Int?>()
            forEachString { id, start, length ->
                val end = start + length
                val containsPlace = start <= place && place + oldText.size <= end
                if (!containsPlace && changedIndices.any { place + it in start until end }) {
                    copies[id] = findCopy(bytes.copyOfRange(start, end), places, oldText.size)
                }
            }
            if (null in copies.values) return@filter true

            copies.forEach { (id, copy) -> pointString(id, copy!!) }
            newText.copyInto(bytes, place)
            replaced = true
            false
        }
        updateIdentifierHashes(changedIds)

        forEachString { _, start, length ->
            if (length == oldText.size && isAt(start, oldText)) replaced = false
        }
        if (!replaced) throw PatchException("$old was not found or cannot be replaced in this app version.")
        if (keptPlaces.isNotEmpty()) {
            logger.warning("Some texts still contain $old, because other strings use the same bytes.")
        }
    }

    /** The edited file with a new hash. */
    fun toByteArray(): ByteArray {
        sha1().copyInto(bytes, bytes.size - SHA1_SIZE)
        return bytes
    }

    private fun findFunction(name: String) = findFunctionOrNull(name)
        ?: throw PatchException("Found no unique function $name in this app version.")

    /**
     * Finds the bytecode of the only function called [name]. No other function may use the same
     * bytecode, because Hermes stores identical functions only once.
     */
    private fun findFunctionOrNull(name: String): IntRange? {
        val nameIds = findStrings(name)
        val matches = mutableListOf<IntRange>()
        forEachFunction { nameId, code -> if (nameId in nameIds) matches += code }
        val function = matches.singleOrNull()

        var users = 0
        forEachFunction { _, code -> if (code.first == function?.first) users++ }
        return function?.takeIf { users == 1 }
    }

    /** The string ID of the property that [code] loads into [register] last. */
    private fun lastLoadedProperty(code: IntRange, register: Byte): Int? {
        // The opcodes of GetByIdShort, GetById and GetByIdLong follow each other. They only differ
        // in the size of the ID.
        val load = code.lastOrNull { bytes[it + 1] == register && bytes[it] - format.getByIdShort in 0..2 }
            ?: return null
        return when (bytes[load] - format.getByIdShort) {
            0 -> bytes[load + 4].toInt() and 0xFF
            1 -> data.getShort(load + 4).toInt() and 0xFFFF
            else -> data.getInt(load + 4)
        }
    }

    private inline fun forEachFunction(action: (nameId: Int, code: IntRange) -> Unit) {
        for (index in 0 until functionCount) {
            val header = FILE_HEADER_SIZE + index * format.functionHeaderSize
            val offset = data.getInt(header) and 0x1FFFFFF
            val sizeAndName = data.getInt(header + 4)
            val nameId = sizeAndName ushr format.codeSizeBits and (1 shl format.functionNameBits) - 1
            val flags = bytes[header + format.functionHeaderSize - 1].toInt()

            if (flags and OVERFLOWED == 0) {
                val size = sizeAndName and (1 shl format.codeSizeBits) - 1
                action(nameId, offset until offset + size)
            } else {
                val largeHeader = when (format) {
                    HermesFormat.V96 -> (data.getInt(header + 8) and 0x1FFFFFF shl 16) or offset
                    HermesFormat.V98, HermesFormat.V99 -> (nameId shl 24) or offset
                }
                val largeOffset = data.getInt(largeHeader)
                val largeSize = data.getInt(largeHeader + format.largeHeaderCodeSize)
                val largeNameId = data.getInt(largeHeader + format.largeHeaderCodeSize + 4)
                action(largeNameId, largeOffset until largeOffset + largeSize)
            }
        }
    }

    /** The IDs of all strings that are exactly [text]. */
    private fun findStrings(text: String): Set<Int> {
        val expected = text.toByteArray(Charsets.US_ASCII)
        val ids = mutableSetOf<Int>()
        forEachString { id, start, length ->
            if (length == expected.size && isAt(start, expected)) ids += id
        }
        return ids
    }

    /** Visits all ASCII strings. The text of UTF-16 strings is stored separately from these. */
    private inline fun forEachString(action: (id: Int, start: Int, length: Int) -> Unit) {
        for (id in 0 until stringCount) {
            val entry = data.getInt(stringTable + 4 * id)
            if (entry and 1 != 0) continue
            val offset = entry ushr 1 and MAX_STRING_OFFSET
            val length = entry ushr 24
            if (length < 0xFF) {
                action(id, stringStorage + offset, length)
            } else {
                val overflow = overflowStringTable + 8 * offset
                action(id, stringStorage + data.getInt(overflow), data.getInt(overflow + 4))
            }
        }
    }

    /** Finds [text] at any offset a string can point to, except where it touches one of [places]. */
    private fun findCopy(text: ByteArray, places: Set<Int>, placeSize: Int): Int? {
        val end = minOf(stringStorageEnd, stringStorage + MAX_STRING_OFFSET) - text.size
        return (stringStorage..end).firstOrNull { copy ->
            isAt(copy, text) && places.none { it < copy + text.size && copy < it + placeSize }
        }
    }

    private fun pointString(id: Int, start: Int) {
        val position = stringTable + 4 * id
        val entry = data.getInt(position)
        val offset = start - stringStorage
        if (entry ushr 24 < 0xFF) {
            data.putInt(position, (entry and 0xFFFFFF.inv()) or (offset shl 1))
        } else {
            data.putInt(overflowStringTable + 8 * (entry ushr 1 and MAX_STRING_OFFSET), offset)
        }
    }

    /**
     * The file has a hash for every string that is used as a property name. With an outdated hash,
     * a property would not be found if its name is only put together at runtime.
     */
    private fun updateIdentifierHashes(ids: Set<Int>) {
        val hashOffsets = mutableMapOf<Int, Int>()
        var id = 0
        var hashOffset = identifierHashes
        for (index in 0 until stringKindCount) {
            // The highest bit is set for property names, the others are the number of strings.
            val kind = data.getInt(stringKinds + 4 * index)
            repeat(kind and Int.MAX_VALUE) {
                if (kind < 0) {
                    if (id in ids) hashOffsets[id] = hashOffset
                    hashOffset += 4
                }
                id++
            }
        }

        forEachString { stringId, start, length ->
            val offset = hashOffsets[stringId] ?: return@forEachString
            var hash = 0
            for (position in start until start + length) {
                hash += bytes[position]
                hash += hash shl 10
                hash = hash xor (hash ushr 6)
            }
            data.putInt(offset, hash)
        }
    }

    private fun isAt(offset: Int, expected: ByteArray): Boolean {
        for (index in expected.indices) {
            if (bytes[offset + index] != expected[index]) return false
        }
        return true
    }

    private fun sha1() = MessageDigest.getInstance("SHA-1").run {
        update(bytes, 0, bytes.size - SHA1_SIZE)
        digest()
    }
}

/** Edits the JavaScript of the app. The file stays as it is if [edit] throws. */
internal fun editHermesBundle(edit: HermesBundle.() -> Unit) {
    val file = resourceFile(BUNDLE_PATH)
    val bundle = HermesBundle(file.readBytes())
    bundle.edit()
    file.writeBytes(bundle.toByteArray())
}

private fun ByteArray.toHex() = joinToString(" ") { "%02X".format(it) }
