package persistence

/**
 * Defines a contract for serializing objects to persistent storage and
 * deserializing them back into strongly typed instances.
 */
interface Serializer {

    /**
     * Serializes and writes the given [obj] to the underlying storage medium.
     *
     * @param obj The object to serialize and persist.
     */
    fun write(obj: Any?)

    /**
     * Reads data from the underlying storage medium and deserializes it into
     * an instance of [classType].
     *
     * @param T The target type to deserialize into.
     * @param classType The [Class] representing the expected return type [T].
     * @return The deserialized instance of type [T].
     */
    fun <T> read(classType: Class<T>): T
}