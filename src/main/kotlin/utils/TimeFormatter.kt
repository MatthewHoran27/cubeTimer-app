package utils

fun formatCubeTime(nanos: Long): String {
    val totalMillis = nanos / 1_000_000
    val minutes = totalMillis / 60_000
    val seconds = (totalMillis % 60_000) / 1_000
    val millis = totalMillis % 1_000

    return if (minutes > 0) {
        String.format("%d:%02d.%03d", minutes, seconds, millis)
    } else {
        String.format("%02d.%03d", seconds, millis)
    }
}