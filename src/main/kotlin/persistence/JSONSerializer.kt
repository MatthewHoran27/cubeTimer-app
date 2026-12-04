package persistence

import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

/**
 * A [Serializer] implementation that persists and retrieves objects in JSON format
 * using Jackson's [JsonMapper] with Kotlin support enabled.
 *
 * @property file The target [File] used for reading from and writing JSON data to disk.
 */
class JSONSerializer(
    private val file: File,
) : Serializer {
    // Bug fixed: Using Jackson 3's Builder pattern instead of the removed registerModule()
    private val mapper =
        JsonMapper
            .builder()
            .addModule(kotlinModule())
            .build()

    /**
     * Serializes the given [obj] into a pretty-printed JSON string and writes it to [file].
     *
     * @param obj The object to serialize and persist.
     */
    override fun write(obj: Any?) {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, obj)
    }

    /**
     * Reads JSON content from [file] and deserializes it into an instance of [classType].
     *
     * @param T The target type to deserialize into.
     * @param classType The [Class] representing the expected return type [T].
     * @return The deserialized instance of type [T].
     */
    override fun <T> read(classType: Class<T>): T = mapper.readValue(file, classType)
}
