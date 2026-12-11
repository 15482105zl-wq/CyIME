package com.kingzcheung.xime.clipboard.sync

import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.qrcode.QRCodeReader

/** Decode QR first, then validate the pairing protocol. Never silently treat a foreign QR as no QR. */
object PairingQrDecoder {
    sealed interface Result {
        data class PairingCode(val text: String) : Result
        /** 非配对码的二维码：文本原样带出来，交给通用处理（2026-12-10 精简改版第三轮：通用扫码）。 */
        data class OtherCode(val text: String) : Result
        data object InvalidPairingCode : Result
        /** 网盘同步的同步码（cyime://relay），交给「跨网络同步」加入同一个组。 */
        data class RelayCode(val text: String) : Result
    }

    fun decode(source: LuminanceSource): String? = (scan(source) as? Result.PairingCode)?.text

    fun scan(source: LuminanceSource, rotationFallback: Boolean = true): Result? {
        // 旋转过的码在个别尺寸下解不出来（密集码 + 特定采样格，例：改名后变长的 legacy 码在 360px 旋转时）：
        // 先试原图，常见情况一次就中；原图全失败再按 90° 逐档转回来试，不影响正常扫码速度。
        // 相机连续出帧、QR 本身不挑朝向，相机帧回调传 rotationFallback = false，省掉空帧的旋转开销。
        var rotated: LuminanceSource = source
        repeat(4) {
            scanOnce(rotated)?.let { return it }
            if (!rotationFallback) return null
            rotated = rotated.rotated90()
        }
        return null
    }

    private fun scanOnce(source: LuminanceSource): Result? {
        // ZXing's local threshold handles shadows; global histogram is useful for clean screen codes.
        // Do not lower contrast or impose a single brightness threshold on every camera.
        val reader = QRCodeReader()
        val hints = mapOf(DecodeHintType.TRY_HARDER to true)
        for (inverted in listOf(false, true)) for (local in listOf(true, false)) {
            val image = if (inverted) source.invert() else source
            val binarizer = if (local) HybridBinarizer(image) else GlobalHistogramBinarizer(image)
            val text = try { reader.decode(BinaryBitmap(binarizer), hints).text }
                catch (_: com.google.zxing.ReaderException) { continue }
                finally { reader.reset() }
            if (text.startsWith("cyime://relay?")) return if (runCatching { com.kingzcheung.xime.clipboard.sync.RelayCode.parse(text) }.isSuccess)
                Result.RelayCode(text) else Result.InvalidPairingCode
            if (!text.startsWith("cyime://pair")) return Result.OtherCode(text)
            return if (runCatching { WindowsPairingProtocol.offer(text) }.isSuccess) Result.PairingCode(text)
                else Result.InvalidPairingCode
        }
        return null
    }
}

/**
 * 逆时针转 90°。ZXing 3.5.4 的 PlanarYUVLuminanceSource 没重写 rotateCounterClockwise()
 *（基类直接抛 UnsupportedOperationException），不支持时用 matrix 手动转置再新建一个。
 * 支持旋转的源（如 RGBLuminanceSource）仍走原方法。
 */
private fun LuminanceSource.rotated90(): LuminanceSource {
    if (isRotateSupported) return rotateCounterClockwise()
    val w = width; val h = height; val src = matrix
    val out = ByteArray(w * h)
    for (y in 0 until h) for (x in 0 until w) out[(w - 1 - x) * h + y] = src[y * w + x]
    return PlanarYUVLuminanceSource(out, h, w, 0, 0, h, w, false)
}
