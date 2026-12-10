package lab1.domain

/** Ресурс с заранее заданным максимальным объёмом. */
data class Resource(val path: ResourcePath, val maxVolume: Volume)
