package com.kyovo.factory.pilot.infrastructure.api

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object CompletionTimeResponseSerializer : KSerializer<CompletionTimeResponse> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("CompletionTimeResponse", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: CompletionTimeResponse) {
        val text = value.value
        if (text == null) {
            encoder.encodeNull()
            return
        }
        encoder.encodeString(text)
    }

    override fun deserialize(decoder: Decoder): CompletionTimeResponse {
        if (decoder.decodeNotNullMark()) {
            return CompletionTimeResponse(decoder.decodeString())
        }
        decoder.decodeNull()
        return CompletionTimeResponse(null)
    }
}
